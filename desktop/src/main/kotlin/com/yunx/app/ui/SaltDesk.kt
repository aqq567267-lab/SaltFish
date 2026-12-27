package com.yunx.app.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yunx.app.data.db.DownloadTaskEntity
import com.yunx.app.data.db.LinkHistoryEntity
import com.yunx.app.data.download.DownloadSaver
import com.yunx.app.data.prefs.SettingsRepository
import com.yunx.app.ui.navigation.MainTab
import com.yunx.app.ui.items.drivePlatformLogoAsset
import com.yunx.app.ui.theme.ThemeController
import com.yunx.app.ui.viewmodel.DownloadViewModel
import com.yunx.app.util.DesktopActions

internal val grass: Color @Composable get() = if (ThemeController.colorMode == 2)
    MaterialTheme.colorScheme.primaryContainer else Color(0xFFB8EF8A)
internal val ink: Color @Composable get() = if (ThemeController.colorMode == 2)
    MaterialTheme.colorScheme.onPrimaryContainer else Color(0xFF153D27)
internal val MainTab.pageName: String get() = when(this) {
    MainTab.Resolve -> "链接解析"
    MainTab.Drive -> "我的网盘"
    MainTab.Download -> "下载管理"
    MainTab.Settings -> "偏好设置"
}

@Composable
internal fun SaltHeader(tab: MainTab, actions: @Composable RowScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.background.luminance() < .45f
    Row(Modifier.fillMaxWidth().height(72.dp).padding(start=26.dp,end=18.dp),
        verticalAlignment=Alignment.CenterVertically) {
        Text(tab.pageName, fontSize=22.sp, fontWeight=FontWeight.Bold, color=colors.onBackground,
            modifier=Modifier.weight(1f),maxLines=1,overflow=TextOverflow.Ellipsis)
        CompositionLocalProvider(LocalContentColor provides colors.onSurfaceVariant) {
            actions()
            IconButton(onClick={ ThemeController.updateDarkMode(if(dark) 1 else 2) }) {
                Canvas(Modifier.size(22.dp).semantics { contentDescription = if(dark) "浅色模式" else "深色模式" }) {
                    val r=size.width/2
                    val color=colors.onSurfaceVariant
                    if(dark) {
                        drawCircle(color,r*.43f,style=androidx.compose.ui.graphics.drawscope.Stroke(1.8.dp.toPx()))
                        repeat(8){
                            val a=it*0.785398
                            val dir=androidx.compose.ui.geometry.Offset(kotlin.math.cos(a).toFloat(),kotlin.math.sin(a).toFloat())
                            drawLine(color,center+dir*(.71f*r),center+dir*(.92f*r),1.7.dp.toPx())
                        }
                    } else {
                        val disk=androidx.compose.ui.graphics.Path().apply { addOval(androidx.compose.ui.geometry.Rect(center,r*.79f)) }
                        val cut=androidx.compose.ui.graphics.Path().apply { addOval(androidx.compose.ui.geometry.Rect(center+androidx.compose.ui.geometry.Offset(.35f*r,-.38f*r),r*.7f)) }
                        drawPath(androidx.compose.ui.graphics.Path.combine(androidx.compose.ui.graphics.PathOperation.Difference,disk,cut),color)
                    }
                }
            }
        }
    }
}

@Composable
private fun RailLink(icon:ImageVector, name:String, compact:Boolean, selected:Boolean=false, count:Int=0, click:()->Unit) {
    val colors=MaterialTheme.colorScheme
    val tint=if(selected) ink else colors.onSurfaceVariant
    Row(Modifier.fillMaxWidth().height(46.dp).clip(RoundedCornerShape(14.dp))
        .background(if(selected) grass else Color.Transparent).clickable(onClick=click)
        .padding(horizontal=if(compact) 0.dp else 15.dp),
        horizontalArrangement=if(compact) Arrangement.Center else Arrangement.Start,
        verticalAlignment=Alignment.CenterVertically) {
        Icon(icon,name,Modifier.size(22.dp),tint=tint)
        if(!compact) {
            Spacer(Modifier.width(13.dp))
            Text(name,Modifier.weight(1f),fontSize=15.sp,color=tint,fontWeight=if(selected) FontWeight.Bold else FontWeight.Medium)
            if(count>0) Text(count.toString(),color=tint,fontSize=12.sp,fontWeight=FontWeight.Bold)
        }
    }
}

@Composable
internal fun SaltRail(tab:MainTab, compact:Boolean, downloads:DownloadViewModel,
    onBookmarks:()->Unit,onSelect:(MainTab)->Unit) {
    val colors=MaterialTheme.colorScheme
    val tasks by downloads.tasks.collectAsState()
    val active=tasks.count { it.status==DownloadTaskEntity.STATUS_DOWNLOADING }
    Column(Modifier.width(if(compact) 72.dp else 190.dp).fillMaxHeight()
        .background(colors.surfaceContainerLow).verticalScroll(rememberScrollState())
        .padding(horizontal=if(compact) 10.dp else 14.dp,vertical=22.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal=6.dp),verticalAlignment=Alignment.CenterVertically) {
            Image(painterResource("icon.png"),"咸鱼快传",Modifier.size(40.dp))
            if(!compact) {
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("咸鱼快传",fontWeight=FontWeight.Bold,fontSize=19.sp,color=colors.onSurface)
                    Text("SALTFISH",fontSize=10.sp,lineHeight=14.sp,letterSpacing=2.4.sp,fontWeight=FontWeight.Bold,color=colors.primary)
                }
            }
        }
        Spacer(Modifier.height(32.dp))
        MainTab.values().filter { it != MainTab.Settings }.forEach { dest ->
            RailLink(if(tab==dest) dest.selectedIcon else dest.unselectedIcon,dest.pageName,compact,
                selected=dest==tab,count=if(dest==MainTab.Download) active else 0){onSelect(dest)}
            Spacer(Modifier.height(7.dp))
        }
        RailLink(Icons.Outlined.Bookmarks,"我的收藏",compact,click=onBookmarks)
        HorizontalDivider(Modifier.padding(horizontal=10.dp,vertical=17.dp),color=colors.outlineVariant.copy(alpha=.6f))
        RailLink(Icons.Outlined.FolderOpen,"下载目录",compact) {
            val dir=DownloadSaver.resolveSaveDir(SettingsRepository().downloadDirUri)
            if(!DesktopActions.openDirectory(dir.absolutePath)) SnackbarController.show("暂时无法打开下载目录")
        }
        Spacer(Modifier.height(7.dp))
        RailLink(MainTab.Settings.unselectedIcon,MainTab.Settings.pageName,compact,tab==MainTab.Settings){onSelect(MainTab.Settings)}
    }
    VerticalDivider(color=colors.outlineVariant.copy(alpha=.5f))
}

@Composable
internal fun SaltTransferStatus(downloads:DownloadViewModel, onClick:()->Unit) {
    val colors=MaterialTheme.colorScheme
    val stats by downloads.stats.collectAsState()
    val speed=stats.values.sumOf {it.speed}
    val value=when {
        speed>=1048576 -> "%.1f MB/s".format(speed/1048576.0)
        speed>0 -> "%.1f KB/s".format(speed/1024.0)
        else -> "0 KB/s"
    }
    Row(Modifier.clip(RoundedCornerShape(12.dp)).clickable(onClick=onClick)
        .padding(horizontal=10.dp,vertical=8.dp),verticalAlignment=Alignment.CenterVertically) {
        Icon(Icons.Outlined.Speed,"下载速度",Modifier.size(19.dp),tint=colors.primary)
        Spacer(Modifier.width(6.dp))
        Text(value,fontSize=13.sp,fontWeight=FontWeight.SemiBold,color=colors.onSurfaceVariant)
    }
}

@Composable
internal fun Meadow() {
    BoxWithConstraints(Modifier.fillMaxWidth().heightIn(min=112.dp,max=175.dp).aspectRatio(5.7f,matchHeightConstraintsFirst=false)
        .background(Color(0xFFE2F9CD))) {
        val cardWidth = maxWidth
        Image(painterResource("meadow.png"),null,Modifier.fillMaxSize(),contentScale=ContentScale.FillBounds)
        Column(Modifier.align(Alignment.CenterStart).padding(start=if(cardWidth<490.dp) 14.dp else 26.dp)) {
            Text("粘贴分享链接",fontSize=if(cardWidth<490.dp) 19.sp else 26.sp,
                fontWeight=FontWeight.Bold,color=Color(0xFF123F2D))
            if(cardWidth>=530.dp) {
                Spacer(Modifier.height(7.dp))
                Text("支持网盘、视频和 GitHub 链接",fontSize=14.sp,color=Color(0xFF345C47))
            }
        }
    }
}

@Composable
internal fun RecentLinks(items:List<LinkHistoryEntity>,onHistory:()->Unit,onSelect:(LinkHistoryEntity)->Unit) {
    val c=MaterialTheme.colorScheme
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        Icon(Icons.Outlined.History,null,Modifier.size(20.dp),tint=c.primary)
        Spacer(Modifier.width(8.dp))
        Text("最近解析",Modifier.weight(1f),fontSize=17.sp,fontWeight=FontWeight.SemiBold)
        TextButton(onClick=onHistory){ Text("全部记录"); Icon(Icons.Outlined.ChevronRight,null,Modifier.size(18.dp)) }
    }
    Surface(color=c.surfaceContainerLow,shape=RoundedCornerShape(18.dp),
        border=BorderStroke(1.dp,c.outlineVariant.copy(alpha=.55f)),modifier=Modifier.fillMaxWidth()){
        Column {
            if(items.isEmpty()) Text("还没有解析记录",Modifier.padding(23.dp),color=c.onSurfaceVariant)
            items.take(4).forEachIndexed { index, item ->
                if(index>0) HorizontalDivider(Modifier.padding(horizontal=20.dp),color=c.outlineVariant.copy(alpha=.55f))
                Row(Modifier.fillMaxWidth().clickable { onSelect(item) }.padding(horizontal=18.dp,vertical=14.dp),
                    verticalAlignment=Alignment.CenterVertically) {
                    val logo=drivePlatformLogoAsset(item.platform)
                    if(logo!=null) Image(painterResource(logo),item.platform,Modifier.size(26.dp))
                    else Icon(Icons.Outlined.Link,null,Modifier.size(26.dp),tint=c.primary)
                    Spacer(Modifier.width(14.dp))
                    Text(item.title.ifBlank { runCatching { java.net.URI(item.url).host }.getOrNull() ?: "分享链接" },
                        Modifier.weight(1f),maxLines=1,overflow=TextOverflow.Ellipsis,fontSize=14.sp)
                    Spacer(Modifier.width(12.dp))
                    Text(remember(item.createTime) { java.text.SimpleDateFormat("MM-dd  HH:mm").format(java.util.Date(item.createTime)) },
                        fontSize=12.sp,color=c.onSurfaceVariant)
                    Spacer(Modifier.width(14.dp))
                    Icon(Icons.Outlined.ChevronRight,"再次解析",Modifier.size(18.dp),tint=c.outline)
                }
            }
        }
    }
}

