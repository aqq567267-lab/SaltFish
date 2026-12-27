/*
 * YunX (云析) - A network drive share-link parser and high-speed downloader for Android.
 * Copyright (C) 2026 CYQawa
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.yunx.app.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunx.app.R
import com.yunx.app.data.db.DownloadTaskEntity
import com.yunx.app.data.download.DownloadStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun MeadowHeader(hint: String) {
    Box(Modifier.fillMaxWidth().height(114.dp).clip(RoundedCornerShape(22.dp))) {
        Image(painterResource(R.drawable.meadow), null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
        Column(Modifier.align(Alignment.CenterStart).padding(start=17.dp).fillMaxWidth(.60f)) {
            Text("链接解析", fontSize=21.sp, fontWeight=FontWeight.Bold, color=Color(0xFF143E28))
            Text(hint, fontSize=13.sp, lineHeight=18.sp, color=Color(0xFF2C593D), maxLines=2)
        }
    }
}

@Composable
internal fun SaltTransferRow(tasks: List<DownloadTaskEntity>, stats: Map<Long, DownloadStats>) {
    val running = tasks.filter { it.status == DownloadTaskEntity.STATUS_DOWNLOADING }
    val speed = running.sumOf { stats[it.id]?.speed ?: 0L }
    Surface(Modifier.fillMaxWidth().padding(horizontal=16.dp,vertical=5.dp),
        color=MaterialTheme.colorScheme.primaryContainer, shape=RoundedCornerShape(20.dp)) {
        Row(Modifier.padding(horizontal=18.dp, vertical=15.dp), horizontalArrangement=Arrangement.SpaceBetween) {
            listOf("总速度" to if(speed>0) formatSpeed(speed) else "0 KB/s",
                "下载中" to running.size.toString(),
                "已完成" to tasks.count { it.status==DownloadTaskEntity.STATUS_COMPLETED }.toString()
            ).forEach { (title,value) ->
                Column {
                    Text(title,style=MaterialTheme.typography.labelMedium)
                    Text(value,fontSize=18.sp,fontWeight=FontWeight.Bold, maxLines=1)
                }
            }
        }
    }
}

internal class FirstBatch {
    private var previous: Map<Long, Int>? = null
    fun update(now: Map<Long, Int>): Boolean {
        val old = previous
        previous = now
        if (old == null || now.values.any { it == DownloadTaskEntity.STATUS_DOWNLOADING ||
                    it == DownloadTaskEntity.STATUS_PENDING }) return false
        return now.any { (id,state) -> state == DownloadTaskEntity.STATUS_COMPLETED &&
            old[id] != null && old[id] != DownloadTaskEntity.STATUS_COMPLETED }
    }
}

@Composable
internal fun FirstCompletionCard(tasks: Flow<List<DownloadTaskEntity>>, supportOpen: Boolean) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("saltfish_ui",Context.MODE_PRIVATE) }
    var show by rememberSaveable { mutableStateOf(false) }
    val manual by rememberUpdatedState(supportOpen)
    LaunchedEffect(tasks) {
        if (prefs.getBoolean("first_completed",false)) return@LaunchedEffect
        val gate = FirstBatch()
        tasks.map { it.associate { t -> t.id to t.status } }.distinctUntilChanged().collectLatest { states ->
            if (gate.update(states) && !prefs.getBoolean("first_completed",false)) {
                delay(800)
                prefs.edit().putBoolean("first_completed",true).apply()
                if (!manual) show = true
            }
        }
    }
    if (show) {
        AlertDialog(onDismissRequest={show=false}, title={Text("下载完成")},
            text={Column(Modifier.verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally) {
                Text("所有功能免费使用。若愿意支持本分支的维护，可使用支付宝扫码。")
                Spacer(Modifier.height(10.dp))
                SupportImage()
                SaveCard()
            }},
            confirmButton={TextButton(onClick={show=false}) {Text("关闭，继续使用")}})
    }
}

@Composable
private fun SupportImage() {
    Image(painterResource(R.drawable.saltfish_support),"咸鱼快传 · 支付宝自愿支持",
        Modifier.widthIn(max=340.dp).fillMaxWidth().aspectRatio(2f/3f).clip(RoundedCornerShape(16.dp)),
        contentScale=ContentScale.Fit)
}

@Composable
private fun SaveCard() {
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    val save=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri ->
        if(uri!=null) scope.launch {
            val ok=withContext(Dispatchers.IO) {
                runCatching {
                    context.resources.openRawResource(R.drawable.saltfish_support).use { input ->
                        checkNotNull(context.contentResolver.openOutputStream(uri)).use { output -> input.copyTo(output) }
                    }
                }.isSuccess
            }
            Toast.makeText(context,if(ok) "卡片已保存" else "保存失败",Toast.LENGTH_SHORT).show()
        }
    }
    TextButton(onClick={save.launch("SaltFish-support.png")}) {Text("保存收款卡片")}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportScreen(onBack:()->Unit, modifier:Modifier=Modifier) {
    BackHandler(onBack=onBack)
    Scaffold(modifier=modifier, topBar={TopAppBar(title={Text("支持开发")},navigationIcon={
        IconButton(onClick=onBack){Icon(Icons.AutoMirrored.Filled.ArrowBack,"返回")}
    })}) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)) {
            SupportImage()
            SaveCard()
            Text("支持仅用于咸鱼快传独立分支的维护。无需付款即可使用全部功能。",
                style=MaterialTheme.typography.bodyMedium)
        }
    }
}
