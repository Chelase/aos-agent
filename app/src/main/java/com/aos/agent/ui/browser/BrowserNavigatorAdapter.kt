package com.aos.agent.ui.browser

import com.aos.agent.core.web.BrowserNavigator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 浏览器导航通道的界面侧实现。
 *
 * **抽出来是为了能单测**：分支选择（前台切页 vs 后台排队）是这次功能的核心逻辑，
 * 埋在 Composable 里就只能靠设备测试覆盖，抽出来就能直接测。
 *
 * 两个动作都由界面层决定：
 * - [showForeground]：停车态，切到浏览器页并加载，用户能看到加载过程；
 * - [enqueue]：驾驶态，不能切页，记下来停车后再打开。
 *
 * **切主线程**：通道在 runtime 的协程里被调用，而两个动作都要改 Compose 状态，
 * 从后台线程改会崩。
 */
class BrowserNavigatorAdapter(
    private val showForeground: (String) -> Unit,
    private val enqueue: (String) -> Unit,
    /** 切页要改 Compose 状态，必须在主线程。单测里换成别的调度器。 */
    private val dispatcher: kotlinx.coroutines.CoroutineDispatcher = Dispatchers.Main,
) : BrowserNavigator {

    override suspend fun open(url: String, foreground: Boolean): Boolean = withContext(dispatcher) {
        if (foreground) {
            showForeground(url)
        } else {
            enqueue(url)
        }
        true
    }
}
