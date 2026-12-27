package com.yunx.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.yunx.app.AppContext
import com.yunx.app.data.db.DownloadTaskEntity
import com.yunx.app.ui.components.OverlayDialogRegistry
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first

// 从 classpath 读取自愿支持卡片。移除该资源即可同时关闭设置入口和首次完成提示。
internal const val SUPPORT_IMAGE = "saltfish-support.png"
internal val supportAvailable by lazy { AppContext::class.java.classLoader.getResource(SUPPORT_IMAGE) != null }
private const val SHOWN = "saltfish_first_download_support_v1"

internal class FirstBatch {
    private var prior: Map<Long,Int>? = null
    private var pending = false
    fun update(now: Map<Long,Int>): Boolean {
        val last=prior
        prior=now
        if(last==null) return false
        val completed=DownloadTaskEntity.STATUS_COMPLETED
        val running=DownloadTaskEntity.STATUS_DOWNLOADING
        val queued=DownloadTaskEntity.STATUS_PENDING
        val busy=now.values.any { it==running || it==queued }
        val success=now.any { (id,status) -> status==completed && last[id]!=completed && last[id]!=null }
        // 等到最后一个成功结果。暂停、移除或失败不触发弹窗。
        if(busy) pending=false else if(now!=last) pending=success
        return pending
    }
}

internal suspend fun waitForFirstBatch(events: Flow<List<DownloadTaskEntity>>, settleMs:Long=800L) {
    val batch=FirstBatch()
    events.map { list -> list.associate { it.id to it.status } }
        .distinctUntilChanged().map { batch.update(it) }.distinctUntilChanged()
        .transformQuiet(settleMs).first { it }
}

private fun Flow<Boolean>.transformQuiet(ms:Long):Flow<Boolean> = kotlinx.coroutines.flow.channelFlow {
    collectLatest { ready -> if(ready) { delay(ms); send(true) } }
}

@Composable
internal fun FirstDownloadSupport(tasks:Flow<List<DownloadTaskEntity>>, shutdown:Boolean,
                                  visible:Boolean, show:()->Unit, dismiss:()->Unit) {
    if(!supportAvailable) return
    val prefs=remember { AppContext.miscPrefs }
    val open by rememberUpdatedState(show)
    var awaiting by remember { mutableStateOf(false) }
    LaunchedEffect(tasks) {
        if(!prefs.getBoolean(SHOWN,false)) {
            waitForFirstBatch(tasks)
            awaiting=true
        }
    }
    val blocked=OverlayDialogRegistry.entries.isNotEmpty() || shutdown
    LaunchedEffect(awaiting,blocked,visible) {
        if(awaiting && !blocked && !visible && !prefs.getBoolean(SHOWN,false)) {
            awaiting=false
            open()
            prefs.putBoolean(SHOWN,true)
            runCatching { prefs.flush() }
        }
    }
    if(visible) {
        DisposableEffect(Unit) {
            val entry=OverlayDialogRegistry.Entry { SupportCard(dismiss) }
            OverlayDialogRegistry.add(entry)
            onDispose { OverlayDialogRegistry.remove(entry) }
        }
    }
}

@Composable
internal fun SupportCard(close:()->Unit) {
    val c=MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().background(Color(0x770F261E)).clickable(
        interactionSource=remember {MutableInteractionSource()}, indication=null,onClick=close),
        contentAlignment=Alignment.Center) {
        Surface(Modifier.padding(12.dp).widthIn(max=396.dp).clickable(
            interactionSource=remember {MutableInteractionSource()},indication=null) {},
            shape=RoundedCornerShape(24.dp),color=c.surfaceContainerLow) {
            Column(Modifier.padding(horizontal=16.dp,vertical=10.dp),horizontalAlignment=Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    Text("支持开发",Modifier.weight(1f).padding(start=6.dp),style=MaterialTheme.typography.titleMedium)
                    IconButton(onClick=close) { Icon(Icons.Filled.Close,"关闭") }
                }
                Image(painterResource(SUPPORT_IMAGE),"支付宝自愿支持收款码",
                    Modifier.weight(1f,fill=false).aspectRatio(2f/3f).clip(RoundedCornerShape(14.dp)),
                    contentScale=ContentScale.Fit)
                Spacer(Modifier.height(8.dp))
                TextButton(onClick=close,modifier=Modifier.fillMaxWidth()) { Text("关闭，继续使用") }
            }
        }
    }
}
