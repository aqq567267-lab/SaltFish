package com.yunx.app.ui

import com.yunx.app.data.db.DownloadTaskEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FirstBatchTest {
    private val running = DownloadTaskEntity.STATUS_DOWNLOADING
    private val done = DownloadTaskEntity.STATUS_COMPLETED

    @Test
    fun historyPauseFailureAndRemovalDoNotTrigger() {
        val gate = FirstBatch()
        assertFalse(gate.update(mapOf(1L to done)))
        assertFalse(gate.update(mapOf(1L to done, 2L to running)))
        assertFalse(gate.update(mapOf(1L to done, 2L to DownloadTaskEntity.STATUS_PAUSED)))
        assertFalse(gate.update(mapOf(1L to done, 2L to DownloadTaskEntity.STATUS_FAILED)))
        assertFalse(gate.update(mapOf(1L to done)))
    }

    @Test
    fun waitForLastVolume() {
        val gate = FirstBatch()
        assertFalse(gate.update(mapOf(1L to running, 2L to DownloadTaskEntity.STATUS_PENDING)))
        assertFalse(gate.update(mapOf(1L to done, 2L to running)))
        assertTrue(gate.update(mapOf(1L to done, 2L to done)))
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    @Test
    fun newTaskDuringQuietPeriodDefersPrompt() = runTest {
        val task = DownloadTaskEntity(id = 1L, fileName = "sample.bin", url = "https://example.invalid/file", status = running)
        val tasks = MutableStateFlow(listOf(task))
        val waiter = launch { waitForFirstBatch(tasks, settleMs = 800) }
        runCurrent()
        tasks.value = listOf(task.copy(status = done))
        advanceTimeBy(400)
        tasks.value = listOf(task.copy(status = done), task.copy(id = 2L))
        advanceTimeBy(1000)
        assertTrue(waiter.isActive)
        tasks.value = tasks.value.map { it.copy(status = done) }
        advanceTimeBy(801)
        assertTrue(waiter.isCompleted)
    }
}
