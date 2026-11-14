package com.aos.agent.core.tools

import com.aos.agent.core.web.BrowserInput
import com.aos.agent.core.web.BrowserNavigator
import com.aos.agent.core.web.BrowserSession
import com.aos.agent.core.web.BrowserSessionHolder
import com.aos.agent.core.web.UrlGuard
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/**
 * 让 Agent 打开一个新页面。
 *
 * **这是 `browser_read` / `browser_act` 的前置**：那两个工具只能操作
 * 已经打开的页面，没有这一步，Agent 就只能等用户手工导航。
 *
 * 权限说明：走 `Auto`（免确认）。开页面不改数据、不提交表单，
 * URL 也必须过 [UrlGuard]（只放行 https 公网）。它唯一的影响是把用户的
 * 浏览器视图切到另一个站——这个代价在车机场景可以接受。
 *
 * **驾驶态不真加载**：开车时切页是危险动作，界面层会把 URL 记下来，
 * 停车后再打开。本工具照常返回成功，但如实说明"已排队，停车后打开"。
 */
class BrowserOpenTool(
    private val navigator: () -> BrowserNavigator?,
    private val isDriveRestricted: () -> Boolean = { false },
    /** 浏览器会话来源：用来判断页面是否已建好。 */
    private val sessionProvider: () -> BrowserSession? = { BrowserSessionHolder.current() },
    /** 本机做不出浏览器时的原因（如镜像缺 WebView provider）。 */
    private val unavailableReason: () -> String? = { BrowserSessionHolder.unavailableReason.value },
    /** 等页面建好的上限。超时就如实报 loading，不假装已经能读。 */
    private val awaitSessionMs: Long = DEFAULT_AWAIT_SESSION_MS,
) : Tool {

    override val name: String = "browser_open"
    override val version: Int = 1
    override val category: String = "web"
    override val permission: ToolPermission = ToolPermission.Auto

    override val description: String =
        "在内置浏览器里打开一个网址。url 可以是完整 https 地址、" +
            "也可以是域名（如 example.com）；不是网址的文本会当成搜索词。" +
            "打开后用 browser_read 读页面正文、用 browser_act 操作页面。" +
            "行驶中不能切页，会先记下来、停车后自动打开。" +
            "刚打开时页面可能还在加载，browser_read 若返回 loading 就过一会儿再读。"

    override val inputSchema: JsonObject = buildJsonObject {
        put("type", "object")
        put("properties", buildJsonObject {
            put("url", buildJsonObject {
                put("type", "string")
                put("description", "要打开的网址或域名，如 https://example.com 或 example.com")
            })
        })
        putJsonArray("required") { add("url") }
    }

    override suspend fun execute(args: JsonObject): ToolResult {
        val raw = args.string("url")?.trim().orEmpty()
        if (raw.isEmpty()) return ToolResult.Error("缺少 url 参数")

        // 安全边界先过守卫再解析：非 https 公网一律不放行。
        // 搜索词走内置固定端点，不经守卫（与地址栏行为一致）。
        val resolved = BrowserInput.resolve(raw) ?: return ToolResult.Error("无法解析 url：$raw")
        if (!resolved.startsWith(BrowserInput.SEARCH_PREFIX)) {
            val verdict = UrlGuard.check(resolved)
            if (!verdict.allowed) {
                return ToolResult.Ok(
                    buildJsonObject {
                        put("status", "rejected")
                        put("detail", verdict.reason)
                        put("url", resolved)
                    },
                )
            }
        }

        val channel = navigator()
            ?: return ToolResult.Ok(
                buildJsonObject {
                    put("status", "unavailable")
                    put("detail", "浏览器页不可用，无法打开新页面")
                    put("url", resolved)
                },
            )

        val driving = isDriveRestricted()
        return try {
            val opened = channel.open(resolved, foreground = !driving)
            if (!opened) {
                ToolResult.Ok(
                    buildJsonObject {
                        put("status", "unavailable")
                        put("detail", "浏览器页没有响应，未能打开新页面")
                        put("url", resolved)
                    },
                )
            } else if (driving) {
                // 驾驶态只排队，页面还没建：如实说明，不能让模型以为已经打开
                ToolResult.Ok(
                    buildJsonObject {
                        put("status", "queued")
                        put("url", resolved)
                        put("foreground", false)
                        put("detail", "行驶中已记录该网址，停车后自动打开")
                    },
                )
            } else if (!awaitSession()) {
                // 页面还没建好：先看是不是本机根本做不出浏览器——
                // 那种情况等再久也没用，要立刻如实说明，别让模型干等。
                val unsupported = unavailableReason()
                ToolResult.Ok(
                    buildJsonObject {
                        put("status", if (unsupported != null) "unavailable" else "loading")
                        put("url", resolved)
                        put(
                            "detail",
                            unsupported ?: "浏览器页还没就绪，稍后再用 browser_read 读",
                        )
                    },
                )
            } else {
                ToolResult.Ok(
                    buildJsonObject {
                        put("status", "ok")
                        put("url", resolved)
                        put("foreground", true)
                    },
                )
            }
        } catch (error: Throwable) {
            ToolResult.Error("打开失败：${error.javaClass.simpleName}")
        }
    }

    /**
     * 等浏览器页建好（WebView 已创建并登记会话）。
     *
     * **必须等**：开页是异步的——界面层切页 → 建 WebView → 登记会话，
     * 这一串发生在主线程的下一帧。不等就直接返回，模型紧接着调
     * `browser_read` 只会拿到 `no_session`，然后重复调用 `browser_open`
     * 触发工具循环保护。
     *
     * 页面已经在开着时立刻返回——会话已存在。
     */
    private suspend fun awaitSession(): Boolean {
        val deadline = System.currentTimeMillis() + awaitSessionMs
        while (System.currentTimeMillis() < deadline) {
            if (sessionProvider()?.isAttached == true) return true
            // 本机根本做不出浏览器：等再久也没用，立刻放弃
            if (unavailableReason() != null) return false
            kotlinx.coroutines.delay(POLL_INTERVAL_MS)
        }
        return sessionProvider()?.isAttached == true
    }

    private fun JsonObject.string(key: String): String? =
        (this[key] as? JsonPrimitive)?.takeIf { it !is kotlinx.serialization.json.JsonNull }?.contentOrNull

    private companion object {
        const val DEFAULT_AWAIT_SESSION_MS = 8_000L
        const val POLL_INTERVAL_MS = 150L
    }
}
