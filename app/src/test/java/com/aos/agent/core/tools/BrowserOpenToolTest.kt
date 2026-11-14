package com.aos.agent.core.tools

import com.aos.agent.core.web.BrowserNavigator
import com.aos.agent.core.web.BrowserSession
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * `browser_open` 的行为契约。
 *
 * 四件事要守住：
 * - **URL 守卫不可绕过**：内网/回环/IP 字面量一律拒绝；
 * - **驾驶态不切页**：只排队，停车后才真打开，且状态是 `queued` 不是 `ok`；
 * - **等页面建好**：开页是异步的，不等就返回会让模型紧接着读却读到"浏览器没开"；
 * - **不吞异常**：通道缺失如实报 unavailable，不假装成功。
 */
class BrowserOpenToolTest {

    /** 记录调用参数的假通道。 */
    private class FakeNavigator(
        private val result: Boolean = true,
    ) : BrowserNavigator {
        val calls = mutableListOf<Pair<String, Boolean>>()

        override suspend fun open(url: String, foreground: Boolean): Boolean {
            calls += url to foreground
            return result
        }
    }

    /** 假会话：模拟浏览器页已建好。 */
    private class FakeSession(override val isAttached: Boolean = true) : BrowserSession {
        override val isLoading: Boolean = false
        override fun currentUrl(): String? = "https://example.com"
        override fun currentTitle(): String? = "T"
        override suspend fun evaluate(script: String, timeoutMillis: Long) =
            BrowserSession.JsOutcome.Ok("{}")
    }

    private fun args(url: String): kotlinx.serialization.json.JsonObject =
        buildJsonObject { put("url", url) }

    @Test
    fun opensPublicHttpsUrlInForegroundWhenParked() = runTest {
        val navigator = FakeNavigator()
        val tool = BrowserOpenTool({ navigator }, { false }, { FakeSession() })
        val result = tool.execute(args("https://example.com/page"))
        val fields = (result as ToolResult.Ok).fields
        assertEquals("ok", fields["status"]?.jsonPrimitive?.content)
        assertEquals("https://example.com/page", fields["url"]?.jsonPrimitive?.content)
        assertEquals(true, fields["foreground"]?.jsonPrimitive?.content?.toBoolean())
        assertEquals(listOf("https://example.com/page" to true), navigator.calls)
    }

    @Test
    fun queuesInsteadOfOpeningInForegroundWhileDriving() = runTest {
        val navigator = FakeNavigator()
        val tool = BrowserOpenTool({ navigator }, { true }, { FakeSession() })
        val result = tool.execute(args("https://example.com"))
        val fields = (result as ToolResult.Ok).fields
        // 驾驶态：状态是 queued，不是 ok——不能让模型以为已经打开
        assertEquals("queued", fields["status"]?.jsonPrimitive?.content)
        // 通道收到的是后台请求
        assertEquals(listOf("https://example.com" to false), navigator.calls)
        // 且如实说明是排队的，不让模型以为已经打开
        assertTrue(
            "应说明停车后才打开：${fields["detail"]?.jsonPrimitive?.content}",
            fields["detail"]?.jsonPrimitive?.content?.contains("停车") == true,
        )
    }

    @Test
    fun addsHttpsToBareDomain() = runTest {
        val navigator = FakeNavigator()
        val tool = BrowserOpenTool({ navigator }, { false }, { FakeSession() })
        tool.execute(args("example.com"))
        assertEquals(listOf("https://example.com" to true), navigator.calls)
    }

    @Test
    fun treatsNonUrlTextAsSearchQuery() = runTest {
        val navigator = FakeNavigator()
        val tool = BrowserOpenTool({ navigator }, { false }, { FakeSession() })
        tool.execute(args("今天天气怎么样"))
        val url = navigator.calls.single().first
        assertTrue("应是搜索链接：$url", url.startsWith("https://duckduckgo.com/?q="))
    }

    @Test
    fun rejectsInternalAddress() = runTest {
        val navigator = FakeNavigator()
        val tool = BrowserOpenTool({ navigator }, { false }, { FakeSession() })
        val result = tool.execute(args("https://192.168.0.1/"))
        val fields = (result as ToolResult.Ok).fields
        assertEquals("rejected", fields["status"]?.jsonPrimitive?.content)
        // 拒绝时不能真去打开
        assertTrue(navigator.calls.isEmpty())
    }

    @Test
    fun rejectsLoopbackAddress() = runTest {
        val navigator = FakeNavigator()
        val tool = BrowserOpenTool({ navigator }, { false }, { FakeSession() })
        val result = tool.execute(args("https://127.0.0.1/"))
        assertEquals("rejected", (result as ToolResult.Ok).fields["status"]?.jsonPrimitive?.content)
        assertTrue(navigator.calls.isEmpty())
    }

    @Test
    fun rejectsPlainHttp() = runTest {
        val navigator = FakeNavigator()
        val tool = BrowserOpenTool({ navigator }, { false }, { FakeSession() })
        val result = tool.execute(args("http://example.com"))
        assertEquals("rejected", (result as ToolResult.Ok).fields["status"]?.jsonPrimitive?.content)
        assertTrue(navigator.calls.isEmpty())
    }

    @Test
    fun reportsUnavailableWhenNoNavigatorIsInjected() = runTest {
        val tool = BrowserOpenTool({ null }, { false }, { FakeSession() })
        val result = tool.execute(args("https://example.com"))
        val fields = (result as ToolResult.Ok).fields
        assertEquals("unavailable", fields["status"]?.jsonPrimitive?.content)
    }

    @Test
    fun reportsUnavailableWhenNavigatorDeclines() = runTest {
        val navigator = FakeNavigator(result = false)
        val tool = BrowserOpenTool({ navigator }, { false }, { FakeSession() })
        val result = tool.execute(args("https://example.com"))
        assertEquals("unavailable", (result as ToolResult.Ok).fields["status"]?.jsonPrimitive?.content)
    }

    @Test
    fun missingUrlIsAnError() = runTest {
        val navigator = FakeNavigator()
        val tool = BrowserOpenTool({ navigator }, { false }, { FakeSession() })
        val result = tool.execute(buildJsonObject { })
        assertTrue(result is ToolResult.Error)
        assertTrue(navigator.calls.isEmpty())
    }

    @Test
    fun reportsLoadingWhenPageHasNotBeenCreatedYet() = runTest {
        // 页面还没建好时如实报 loading：不然模型紧接着 browser_read 会拿到 no_session，
        // 然后反复调 browser_open 触发工具循环保护。
        val navigator = FakeNavigator()
        val tool = BrowserOpenTool(
            navigator = { navigator },
            isDriveRestricted = { false },
            sessionProvider = { null },
            awaitSessionMs = 200L,
        )
        val result = tool.execute(args("https://example.com"))
        val fields = (result as ToolResult.Ok).fields
        assertEquals("loading", fields["status"]?.jsonPrimitive?.content)
        // 网址已经发出去了，只是页面还没就绪
        assertEquals(listOf("https://example.com" to true), navigator.calls)
    }

    @Test
    fun reportsUnavailableWhenDeviceHasNoBrowserSupport() = runTest {
        // 镜像缺 WebView provider 时等再久也没用，要立刻如实说明，不能让模型干等
        val navigator = FakeNavigator()
        val tool = BrowserOpenTool(
            navigator = { navigator },
            isDriveRestricted = { false },
            sessionProvider = { null },
            unavailableReason = { "本机未安装 WebView" },
            awaitSessionMs = 60_000L,
        )
        val result = tool.execute(args("https://example.com"))
        val fields = (result as ToolResult.Ok).fields
        assertEquals("unavailable", fields["status"]?.jsonPrimitive?.content)
        assertEquals(
            "本机未安装 WebView",
            fields["detail"]?.jsonPrimitive?.content,
        )
    }

    @Test
    fun permissionIsAutoSoOpeningDoesNotNeedConfirmation() {
        // 开页面不改数据，URL 也过了守卫——不该弹确认框打扰用户
        assertEquals(
            ToolPermission.Auto,
            BrowserOpenTool({ null }, { false }).permission,
        )
    }
}
