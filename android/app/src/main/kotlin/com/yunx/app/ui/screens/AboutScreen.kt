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

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.yunx.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit, onPreviewOnboarding: () -> Unit, modifier: Modifier = Modifier) {
    BackHandler(onBack=onBack)
    val context=LocalContext.current
    val license=remember { context.resources.openRawResource(R.raw.agpl).bufferedReader().use { it.readText() } }
    val version=remember { context.packageManager.getPackageInfo(context.packageName,0).versionName }
    Scaffold(modifier=modifier,topBar={TopAppBar(title={Text("开源许可")}, navigationIcon={
        IconButton(onClick=onBack){ Icon(Icons.AutoMirrored.Filled.ArrowBack,"返回") }
    })}) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement=Arrangement.spacedBy(12.dp)) {
            Text("咸鱼快传 · Android $version",style=MaterialTheme.typography.titleLarge)
            Text("本项目是 CYQawa/YunX 的独立修改版，2026-12-27 修改了下载调度、分片续传及界面。")
            Text("Copyright © 2026 CYQawa 及其他贡献者。软件按 GNU AGPL-3.0 提供，可按许可复制、修改和再分发，在适用法律允许的范围内不附带担保。")
            Text("源码  github.com/aqq567267-lab/SaltFish")
            TextButton(onClick=onPreviewOnboarding){Text("查看使用说明")}
            Text(license,style=MaterialTheme.typography.bodySmall)
        }
    }
}
