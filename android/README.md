# 咸鱼快传 · Android

Android 7.0 及以上。正式安装包的应用 ID 为 `io.github.aqq567267lab.saltfish`，可以与上游应用共存。两者账号、下载队列和缓存相互隔离，安装后需自行登录。

[下载 Android v1.3.6](https://github.com/aqq567267-lab/SaltFish/releases/download/v1.3.6/SaltFish-1.3.6-Android.apk) · [更新记录](https://github.com/aqq567267-lab/SaltFish/releases/tag/v1.3.6) · [Windows 版](../README.md)

## 下载调度

夸克分享文件走内置 HTTP 分片下载路径、保持 32 线程且同时任务数至少为 2 时，调度器按分享标识的摘要分组。分卷结束网络传输后，剩余任务可以领取空闲连接。单文件最多 64 路，进程仍受全局内存预算和限速器约束。相同文件夹名称不会让不同分享互借连接。

- 新卷加入时，额外连接先完成当前片段，再停止领取新片。额外请求遇到错误时回落到常规并发。
- 重新启动后，已存在有效缓存且同一分享中有创建时间相距不足 10 分钟的已完成任务时，可恢复额外并发。
- 续传时按分片文件名、字节范围及长度检查已完成的非连续区间，跳过这些区间，只调度缺口。不完整或重叠的弹性块需重新获取。
- 续传前已保存的进度从慢连接判断和本次完成均速的分子中扣除。完成均速仍含本次探测、校验和写盘耗时。

这是连接调度优化。仅在有空余带宽和足够未领取的分片时才可能提高吞吐量。请勿据此推断固定倍速。手动的非默认线程设置、迅雷、Gopeed、HLS 和音视频合轨路径不参与该调配。

## 使用和权限

首次启动按页面说明选择需要的授权。普通内置下载优先使用系统媒体库或选定目录。通知权限用于显示下载进度。某些外部下载引擎和保存位置需要额外存储权限。安装更新包需要用户确认。移动网络下请留意流量与耗电。

在「设置 → 支持开发」可查看本分支的支付宝卡片，并通过系统文件选择器保存。首次成功完成一批下载且队列空闲时会提示一次，可直接关闭。所有功能免费。

## 从源码构建

使用 JDK 17、Android SDK Platform 36 和 Build Tools 35.0.0。在本目录运行下列命令。

~~~powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
.\gradlew.bat :app:assembleRelease
~~~

Linux 使用 `./gradlew`。设置 `YUNX_USE_MIRROR=false` 可使用官方依赖仓库。未设置发布签名时生成未签名 APK，调试版本使用本机 Android 调试密钥。使用自己的发布密钥时，按 app/build.gradle.kts 配置 SALTFISH_KEYSTORE_FILE、SALTFISH_KEYSTORE_PASSWORD、SALTFISH_KEY_ALIAS、SALTFISH_KEY_PASSWORD。私钥与口令不得提交。

正式版签名证书 SHA-256 为 `0ad6ae97886e6cf71a219b90c52110541d257b4f7bfa60502f4470035dcf5949`。该指纹用于识别发布者证书，文件本身的 SHA-256 见对应 Release。

## 来源和许可

基于 [CYQawa/YunX 的 ae85eb0](https://github.com/CYQawa/YunX/tree/ae85eb0354f12835edeb3ed219dff316bfadeb43) 独立修改。Copyright © 2026 CYQawa 及贡献者。2026 年 12 月 27 日调整了应用标识、下载调度、Room 迁移、续传算法、主题、更新源及支持入口。按 [GNU AGPL-3.0](LICENSE) 许可分发，不附带担保。请遵守各服务的使用条款，只下载有权使用的内容。
