# 2026-11-14 browser_open 落地（Phase 4）交接摘要

> 相关文档：机制 [`../mechanisms/web-access.md`](../mechanisms/web-access.md)，
> 计划 [`../dev-plans/web-access-plan.md`](../dev-plans/web-access-plan.md)。

## 这一轮做了什么

给 Agent 加了 `browser_open` 工具——它现在能自己开新页，不再只能等用户手工导航。
实现方式是新增一条**工具层 ↔ 界面层的导航通道**（`core/web/BrowserNavigator.kt`），
形态与既有的 `AskUserChannel` / `ToolConfirmer` 一致。

## 提交状态

**已提交**（2026-11-14）：`feat(browser): Agent 可自己打开新页面（browser_open）`。
改动跨 core/ui/test/文档四类，但都属于同一个功能（Agent 开新页）。

| 类别 | 文件 |
|---|---|
| 新增 | `core/web/BrowserNavigator.kt`、`core/tools/BrowserOpenTool.kt`、`ui/browser/BrowserNavigatorAdapter.kt` |
| 新增（测试） | `test/core/tools/BrowserOpenToolTest.kt`、`test/ui/browser/BrowserNavigatorAdapterTest.kt`、`androidTest/ui/browser/BrowserOpenTest.kt`、`androidTest/ui/browser/BrowserOpenAgentFlowTest.kt` |
| 搬家 | `ui/browser/BrowserInput.kt` → `core/web/BrowserInput.kt`（工具层要用它解析地址栏语义） |
| 改动 | `MainActivity.kt`、`runtime/AgentRuntime.kt`、`core/engine/PromptSections.kt`、`core/web/BrowserSessionHolder.kt`、`ui/browser/BrowserScreen.kt`、`ui/browser/BrowserViewModel.kt`、`core/tools/BrowserActTool.kt`、`core/tools/BrowserReadTool.kt`、`core/tools/WebSearchTool.kt` |
| 文档 | `.agent-rules/mechanisms/web-access.md`、`.agent-rules/dev-plans/web-access-plan.md`、本文件 |

## 关键设计决策（改之前先看这几条）

1. **排队网址只有一个消费方**：真正加载排队网址的动作在 `BrowserScreen`（那里才有 WebView）。
   `MainActivity` 只负责"停车后切到浏览器页"，**不能取走排队项**。
   上一轮的实现两处都取，结果是浏览器页永远拿不到它，页面根本不会打开。
2. **驾驶态的状态是 `queued` 不是 `ok`**：让模型以为已经打开，它就会紧接着
   `browser_read`、拿到"浏览器没开"、回头重试——触发工具循环保护。
3. **开页是异步的**：切页 → 建 WebView → 登记会话在主线程下一帧完成。
   `browser_open` 轮询 `BrowserSessionHolder.current()?.isAttached` 等就绪，超时报 `loading`。
4. **镜像缺 WebView provider 要立刻说**：会话为 null 有两种含义——"页面没开"（等一会就好）
   与"本机做不出浏览器"（永远等不到）。后者用 `BrowserSessionHolder.unavailableReason` 单独记。

## 验证状态

**JVM 单测**
- [x] 442 例，仅 `LlmStateMirrorTest.valuesWithSingleQuotesStayShellSafe` 失败
      ——**既有问题**，需要宿主 `sh` 命令，Windows 上没有，改动前即失败

**设备端（AAOS 模拟器 `Automotive_1408p_landscape_with_Google_Play`，API 35）**
- [x] 全量 68 例，仅 2 例失败，**均为既有问题**：
      - `ConfigSeedInstrumentedTest.seedLlmConfig`——需 `-e seed_base_url` 等参数，本就没传
      - `AgentForegroundServiceTest.channelId_isStableForRuntimeNotifications`——
        断言 `packageName == com.aos.agent`，debug 包带 `.debug` 后缀
- [x] `BrowserOpenTest` 5 例全绿
- [x] `BrowserOpenAgentFlowTest` 1 例全绿——**真正的端到端**：模型 SSE 发出 `browser_open`
      → 工具 → 通道 → 宿主切页 → WebView 真的加载
- [x] 手工验证：浏览器页正常渲染；驾驶态遮罩正常（"行驶中"、全屏压暗 + 居中提示）

**端到端实测的坑（测试侧）**
- 断言"是否切到浏览器页"不能用 `browser_title`（"浏览器"）——导航栏的 `nav_browser`
  **也是**"浏览器"且常驻屏幕，用它断言永远不成立。
- 模拟驾驶态要让**整个应用**处于驾驶态（`EXTRA_PREVIEW_DRIVE_RESTRICTED`），
  只在工具层伪造不够：宿主那边还停着，看到排队项就会切页。
- SSE fixture 要循环 `accept()`（引擎发两次请求）；用 `Content-Length` 而非 chunked；
  worker 线程的异常会**连带杀掉 instrumentation 进程**，必须就地吞掉。

**环境限制**
- 该 AAOS 模拟器镜像**无外网**（`eth0` DOWN、无默认网络、无 ethernet 服务），
  联网验证全走设备内 `127.0.0.1` fixture。这反而让测试不因网络波动而假失败。
- 模拟器里同时装着旧正式版 `com.aos.agent`（1.0，**无浏览器页**）与 debug 版
  `com.aos.agent.debug`（1.0-debug，有）。测新功能要认准 debug 包。

## 下一步接手要点

1. **真机复测**：模拟器验证不了联网加载与真机 WebView 差异。
2. **真机复测"行驶中排队 → 停车自动打开"的完整链路**。
3. **卸载旧正式版**（`com.aos.agent`）以免与 debug 版混淆。
