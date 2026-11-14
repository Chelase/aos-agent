package com.aos.agent.ui.browser

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 导航通道的界面侧行为。
 *
 * 分支选择是这次功能的核心：停车切页、驾驶排队。
 * 走错分支的后果不一样——停车时排队等于用户看不到页面，
 * 驾驶时切页是危险动作。
 */
class BrowserNavigatorAdapterTest {

    @Test
    fun foregroundRequestShowsThePage() = runTest {
        val shown = mutableListOf<String>()
        val queued = mutableListOf<String>()
        val adapter = BrowserNavigatorAdapter(
            showForeground = { shown += it },
            enqueue = { queued += it },
            dispatcher = Dispatchers.Unconfined,
        )
        val ok = adapter.open("https://example.com", foreground = true)
        assertTrue(ok)
        assertEquals(listOf("https://example.com"), shown)
        assertTrue("前台请求不该进排队队列", queued.isEmpty())
    }

    @Test
    fun backgroundRequestIsQueuedInsteadOfShown() = runTest {
        val shown = mutableListOf<String>()
        val queued = mutableListOf<String>()
        val adapter = BrowserNavigatorAdapter(
            showForeground = { shown += it },
            enqueue = { queued += it },
            dispatcher = Dispatchers.Unconfined,
        )
        val ok = adapter.open("https://example.com", foreground = false)
        assertTrue(ok)
        assertEquals(listOf("https://example.com"), queued)
        assertTrue("后台请求不该切页", shown.isEmpty())
    }
}
