package com.aos.agent.core.web

/**
 * 浏览器导航通道：工具层请求打开页面，界面层负责真正切页与加载。
 *
 * **为什么需要通道**：Agent 工具跑在 runtime 里，界面跑在 Compose 里，
 * 两者之间已有的桥都是这个形态（[com.aos.agent.core.tools.AskUserChannel]、
 * [com.aos.agent.core.tools.ToolConfirmer]）。工具不能自己改 `destination`，
 * 也不该直接持有 Compose 状态。
 *
 * **为什么不用无头 WebView 自己做**：Chromium 明确声明脱离窗口的 WebView
 * 属未受支持用法（可能崩、升级即失效）。有窗口的浏览器页既是人机共用的实例，
 * 也是唯一受支持的做法。
 */
fun interface BrowserNavigator {

    /**
     * 请求打开一个 URL。
     *
     * @param url 已经过 URL 守卫的 https 公网地址。
     * @param foreground true 表示要让用户立刻看到（停车态：切到浏览器页并加载）；
     *   false 表示不能切页（驾驶态：记下来，停车后自动打开）。
     */
    suspend fun open(url: String, foreground: Boolean): Boolean
}
