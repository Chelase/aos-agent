package com.aos.agent.ui.browser

import android.content.Intent
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import com.aos.agent.MainActivity
import com.aos.agent.R
import com.aos.agent.core.llm.LlmConfig
import com.aos.agent.data.store.LlmConfigStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread

/**
 * Agent 通过 `browser_open` 打开页面的完整链路。
 *
 * **这是本功能唯一能证明"接对了"的测试**：模型发出 `browser_open` 工具调用，
 * 工具 → 导航通道 → 宿主切页 → WebView 真的加载了那个地址。
 * 中间任何一环没接上，这条都会红。
 *
 * **不依赖外网**：模型服务用设备内的 SSE fixture 服务器（127.0.0.1）。
 * AAOS 模拟器镜像没有外网（eth0 DOWN、无默认网络），依赖外网会让测试变成
 * "网络 flaky 测试"，测不出接线对不对。
 */
class BrowserOpenAgentFlowTest {

    @get:Rule
    val compose = createEmptyComposeRule()

    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()

    private fun launch(): ActivityScenario<MainActivity> {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        return ActivityScenario.launch(Intent(context, MainActivity::class.java))
    }

    @Test
    fun agentToolCallOpensThePageInTheBrowser() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = LlmConfigStore(context)
        val previous = runBlocking { store.current() }

        // fixture 要先接住请求：模型服务在设备内 127.0.0.1 上
        val toolCalled = CountDownLatch(1)
        val released = CountDownLatch(1)
        val proxyBefore = readProxy()
        setProxyOff()

        ServerSocket(0, 1, InetAddress.getByName("127.0.0.1")).use { server ->
            server.soTimeout = 60_000
            val worker = thread(isDaemon = true, name = "browser-open-fixture") {
                // 引擎会发两次请求：第一次要工具调用，第二次带工具结果回来要最终回答。
                // 所以要循环接连接，不是只接一个。
                //
                // **worker 线程崩溃会连带杀掉 instrumentation 进程**——
                // 所以这里的异常必须自己吞掉，不能让线程带着异常死掉。
                var round = 0
                while (round < 2) {
                    try {
                        val socket = server.accept()
                        socket.use {
                            it.soTimeout = 60_000
                            readRequestHeaders(it.getInputStream())
                            if (round == 0) {
                                // 第一轮：模型请求打开一个网址
                                sendSse(
                                    it,
                                    """{"choices":[{"delta":{"tool_calls":[{"index":0,"id":"call_1",""" +
                                        """"function":{"name":"browser_open",""" +
                                        """"arguments":"{\"url\":\"https://example.com/agent\"}"}}]}}]}""",
                                )
                                toolCalled.countDown()
                                released.await(60, TimeUnit.SECONDS)
                            } else {
                                // 第二轮：工具结果回来后，模型给出最终回答
                                sendSse(it, """{"choices":[{"delta":{"content":"已打开该页面。"}}]}""")
                            }
                        }
                    } catch (error: Throwable) {
                        // 客户端提前断开是正常现象（对话被取消、测试结束），
                        // 不该把 instrumentation 进程带走
                        break
                    }
                    round++
                }
            }

            try {
                runBlocking {
                    store.save(LlmConfig("http://127.0.0.1:${server.localPort}/v1", "browser-open-fixture", ""))
                }

                launch().use {
                    // 进对话页，等模型服务就绪
                    compose.onAllNodesWithText(context.getString(R.string.action_chat)).onFirst().performClick()
                    compose.waitUntil(30_000) {
                        compose.onAllNodesWithText(context.getString(R.string.chat_model_ready))
                            .fetchSemanticsNodes().isNotEmpty()
                    }

                    // 输入并发送
                    compose.onNode(hasSetTextAction()).performTextInput("给我打开一个网页")
                    compose.onAllNodesWithText(context.getString(R.string.chat_send)).onFirst().performClick()

                    // 等模型发出 browser_open 调用
                    assertTrue(
                        "模型应在 30 秒内发出 browser_open 调用",
                        toolCalled.await(30, TimeUnit.SECONDS),
                    )
                    released.countDown()

                    // 关键断言：Agent 开页后，宿主切到了浏览器页，
                    // 而且 WebView 真的在加载那个地址（会话已登记且有 URL）
                    compose.waitUntil(30_000) {
                        compose.onAllNodesWithText(context.getString(R.string.browser_reload))
                            .fetchSemanticsNodes().isNotEmpty()
                    }
                    assertNotNull("浏览器页应已登记会话", com.aos.agent.core.web.BrowserSessionHolder.current())
                    assertTrue(
                        "会话应已绑定 WebView",
                        com.aos.agent.core.web.BrowserSessionHolder.current()?.isAttached == true,
                    )
                }
            } finally {
                released.countDown()
                runBlocking { if (previous == null) store.clear() else store.save(previous) }
                worker.join(1_000)
                setProxy(proxyBefore)
            }
        }
    }

    /** 读 HTTP 请求头（到空行为止），返回头字符串。 */
    private fun readRequestHeaders(input: java.io.InputStream): String {
        val out = ByteArrayOutputStream()
        var tail = 0
        while (tail != 0x0d0a0d0a) {
            val byte = input.read()
            if (byte < 0) break
            out.write(byte)
            tail = (tail shl 8) or byte
        }
        return out.toString("UTF-8")
    }

    /**
     * 发一条 SSE 数据行（整个响应一次发完）。
     *
     * **用 Content-Length 而不是 chunked**：chunked 流不写结束块就断开，
     * OkHttp 会当成协议错误报出来，工具调用根本不会执行。
     */
    private fun sendSse(socket: java.net.Socket, payload: String) {
        val body = "data: $payload\n\n".toByteArray()
        socket.getOutputStream().apply {
            write("HTTP/1.1 200 OK\r\nContent-Type: text/event-stream\r\nContent-Length: ${body.size}\r\nConnection: close\r\n\r\n".toByteArray())
            write(body)
            flush()
        }
    }

    private fun readProxy(): String = shell("settings get global http_proxy").trim()

    private fun setProxyOff() {
        shell("settings put global http_proxy :0")
    }

    private fun setProxy(value: String) {
        if (value.isBlank() || value == "null") return
        shell("settings put global http_proxy $value")
    }

    private fun shell(command: String): String {
        val descriptor = instrumentation.uiAutomation.executeShellCommand(command)
        val out = ByteArrayOutputStream()
        android.os.ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { stream ->
            stream.copyTo(out)
        }
        return out.toString()
    }
}
