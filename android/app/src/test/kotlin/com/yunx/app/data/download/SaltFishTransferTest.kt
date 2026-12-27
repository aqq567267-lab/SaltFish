package com.yunx.app.data.download

import com.yunx.app.data.db.DownloadTaskEntity
import com.yunx.app.ui.screens.FirstBatch
import java.io.File
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Test
import java.nio.file.Files

class SaltFishTransferTest {
    @Test fun bandwidthIsReassignedAndReturned() {
        val group = DownloadManager.RangeShare()
        val small = DownloadManager.RangeSlot(32,64)
        val large = DownloadManager.RangeSlot(32,64)
        group.members += small
        group.members += large
        group.rebalance()
        assertEquals(32, small.workers)
        assertEquals(32, large.workers)
        group.members -= small
        group.rebalance()
        assertEquals(64,large.workers)
        group.members += small
        group.rebalance()
        assertEquals(32,large.workers)
    }

    @Test fun capAndBackoffAreRespected() {
        val slot = DownloadManager.RangeSlot(32,48)
        slot.resize(96)
        assertEquals(48,slot.workers)
        slot.stopExtras()
        slot.resize(64)
        assertEquals(32,slot.workers)
    }

    @Test fun waitingWorkersAreReleasedWhenClosing() = runBlocking {
        val slot = DownloadManager.RangeSlot(32,64)
        val extra = async(start=CoroutineStart.UNDISPATCHED) { slot.ready(46) }
        assertFalse(extra.isCompleted)
        slot.stopExtras()
        assertFalse(withTimeout(2000) { extra.await() })
        assertTrue(slot.ready(0))
    }

    @Test fun resumedRangesAreNeitherLostNorRepeated() {
        val completed = listOf(150000L..239999L, 510000L..799999L, 950000L..999999L)
        val allocator = ElasticAllocator(1000000L,100000L,32,262144L,completed)
        val fetched = generateSequence { allocator.take() }.toList()
        val all = (fetched + completed).sortedBy { it.first }
        assertEquals(100000L,all.first().first)
        assertEquals(999999L,all.last().last)
        all.zipWithNext().forEach { (a,b) -> assertEquals(a.last+1,b.first) }
        assertNull(allocator.take())
    }

    @Test fun preserveCompleteIslandsAndDiscardShortOrOverlappingSegments() {
        val dir = Files.createTempDirectory("saltfish-parts").toFile()
        try {
            fun part(key:String,n:Int) = File(dir,"seg_$key.part").writeBytes(ByteArray(n))
            part("20_29",10)
            part("25_35",11)
            part("30_39",3)
            part("50_69",20)
            part("80_90",11)
            part("bad",1)
            assertEquals(listOf(20L..29L,50L..69L),reusableSegments(dir,20L,80L))
            assertEquals(2,dir.listFiles()!!.size)
        } finally { dir.deleteRecursively() }
    }

    @Test fun promptOnlyFollowsLastSuccess() {
        val gate = FirstBatch()
        val done = DownloadTaskEntity.STATUS_COMPLETED
        val active = DownloadTaskEntity.STATUS_DOWNLOADING
        assertFalse(gate.update(mapOf(1L to done)))
        assertFalse(gate.update(mapOf(2L to active, 3L to active)))
        assertFalse(gate.update(mapOf(2L to done, 3L to active)))
        assertFalse(gate.update(mapOf(2L to done, 3L to DownloadTaskEntity.STATUS_PAUSED)))
        assertFalse(gate.update(mapOf(2L to done, 3L to DownloadTaskEntity.STATUS_FAILED)))
        assertFalse(gate.update(mapOf(2L to done, 3L to active)))
        assertTrue(gate.update(mapOf(2L to done, 3L to done)))
        assertFalse(gate.update(mapOf(2L to done, 3L to done)))
    }
}
