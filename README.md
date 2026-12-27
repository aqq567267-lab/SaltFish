<div align="center">
  <img src="desktop/src/main/resources/icon.png" width="84" alt="浅草绿纸飞机">
  <h1>咸鱼快传 · SaltFish</h1>
  <p>Android 与 Windows 的分享链接解析、网盘管理与分卷下载工具</p>
  <p><a href="#构建与测试">构建与测试</a> · <a href="#支持开发">支持开发</a> · <a href="#来源与许可">来源与许可</a></p>
  <img src="desktop/src/main/resources/meadow.png" width="900" alt="纸飞机飞过草坡">
</div>

## 下载咸鱼快传

| 平台 | 安装文件 | 使用方式 |
| --- | --- | --- |
| Android 7.0 及以上 | [咸鱼快传 v1.3.6 APK](https://github.com/aqq567267-lab/SaltFish/releases/download/v1.3.6/SaltFish-1.3.6-Android.apk) | 下载 APK 后按系统提示安装 |
| Windows x64 | [咸鱼快传 v1.3.5 便携版](https://github.com/aqq567267-lab/SaltFish/releases/download/v1.3.5/SaltFish-1.3.5-Windows-x64.zip) | 完整解压后运行 SaltFish.exe |

[Android 更新说明](https://github.com/aqq567267-lab/SaltFish/releases/tag/v1.3.6) · [Windows 更新说明](https://github.com/aqq567267-lab/SaltFish/releases/tag/v1.3.5) · [Android 构建与权限](android/README.md)

## 这次优化了什么

| 使用场景 | 本分支的改动 | 用户可见效果 |
| --- | --- | --- |
| 两个大小不同的分卷同时下载 | 同一夸克分享内，按活跃任务数重新分配连接 | 默认各 32 路，小卷传完后大卷逐步增加到最多 64 路 |
| 新任务加入或额外请求失败 | 写完当前分片后再让出额度，异常时停止追加连接 | 减少为调整并发而中断传输的情况 |
| 暂停后部分区间已完成 | 校验完整分片的位置与长度，跳过已完成区间 | 减少重复下载，尤其适用于前面缺片、后面已完成的情况 |
| 恢复下载后判断慢连接 | 从判断依据中扣除原来已存的字节 | 减少正常连接被误判为过慢而重连 |
| 查看进度 | 浅草绿主题，下载页显示总速度、进行中和已完成数量 | 不必逐个文件查看速度 |

### Windows 单次实测

同一夸克大卷在小卷传完后，原版和修改版各采样 65 秒。按任务新增字节计算，平均从 **1.033 MB/s 提高到 1.675 MB/s**，约提高 **62.2%**。两段采样位于文件的不同区间。修改版剩余 131.37 MB 的完整续传含探测和收尾约 120 秒，净进度平均 1.094 MB/s。没有原版同区间的完整耗时，不能据此推算全程节省比例。

上述数据只来自 Windows。Android 的连接调配与断点恢复通过单元测试验证，尚无手机端夸克测速结果。服务端限速、网络、存储和剩余分片都会影响实际速度。

## 功能

- **链接解析**　粘贴网盘分享文字、视频或 GitHub 链接，自动识别内容，也可以从最近记录再次打开。
- **网盘管理**　在同一个窗口管理账号、浏览文件、切换列表和网格视图。
- **下载管理**　查看实时速度、任务状态和文件夹进度，支持暂停、续传和批量操作。
- **浅草绿界面**　宽窗口显示文字侧栏，窄窗口收起标签。顶栏可切换明暗模式。

## 分卷下载

夸克同一分享中的文件使用内置缓存分片下载器、默认 32 线程且允许至少两个任务并行时，一个文件传完后，另一个文件最多可用 64 路连接。连接逐步增加，用户设置的单任务线程数、全局限速和内存限制仍然生效。直写模式及外部 Gopeed 引擎不参与这项调配。

额外连接遇到分片失败时停止领取新片。续传使用原有分片计划，旧进度不计入本次慢连接判断。实际速度取决于网络、服务端限制、磁盘速度和剩余分片数量。

## 构建与测试

安卓端为 [android/](android/README.md) 下的独立 Gradle 工程。下列命令用于 Windows 桌面端。

使用 Windows x64、JDK 17 和 PowerShell。在项目根目录执行下列命令。首次构建需要联网下载 Gradle 和依赖。

~~~powershell
.\gradlew.bat :desktop:jar :desktop:test
~~~

便携版还需要 .NET Framework 4.x 的 C# 编译器，以及 Visual Studio C++ 构建工具或可在 PATH 中找到的 MinGW-w64 g++。

~~~powershell
.\portable-package.ps1
~~~

生成的程序位于 `release\SaltFish\SaltFish.exe`。分发时保留整个目录，包含运行时、许可证和声明文件。再次打包前将已有的输出目录另存到其他位置。

如果只想试用源码构建，建议先在 PowerShell 指定独立的数据目录，避免和已有安装版共用登录信息或任务记录。

~~~powershell
$env:YUNX_DESKTOP_DATA_DIR = Join-Path $env:TEMP ("SaltFish-" + [guid]::NewGuid())
.\gradlew.bat :desktop:run
~~~

便携版可能从本机已有的数据目录迁移账号和任务。请勿上传运行过的便携版中的 data 文件夹、数据库、密钥、认证备份或个人日志。

## 支持开发

本修改版的所有功能均可免费使用。自愿支持仅用于咸鱼快传独立分支的维护，不代表上游项目收款，不提供付费解锁或加速权益。

在「偏好设置 → 支持开发」可以查看支付宝卡片。首次成功下载且队列空闲后会提示一次，可直接关闭。已有的完成记录不会触发提示。

<details>
  <summary>查看咸鱼快传维护者的支付宝支持卡片</summary>
  <p align="center"><img src="desktop/src/main/resources/saltfish-support.png" width="340" alt="咸鱼快传维护者的支付宝自愿支持卡片"></p>
</details>

两端的收款卡片均随源码提供，仅支持独立分支维护者。Windows 派生版本如无需此功能，可移除 `desktop/src/main/resources/saltfish-support.png` 后重新构建，设置入口和首次提示会同时隐藏。Android 使用 android/app/src/main/res/drawable-nodpi/saltfish_support.png，派生版本请同步调整对应的卡片和代码。请勿把现有卡片当作自己的收款码。

## 来源与许可

Windows 版是 [tidain/YunX-Desktop v1.3.5](https://github.com/tidain/YunX-Desktop/tree/v1.3.5) 的独立修改版，Android 版独立修改自 [CYQawa/YunX](https://github.com/CYQawa/YunX/tree/ae85eb0354f12835edeb3ed219dff316bfadeb43)。修改日期为 2026 年 12 月 26 日至 27 日，改动包括桌面界面、下载并发调配和自愿支持入口。详见 [修改与版权声明](NOTICE.md) 和 [上游免责声明](docs/DISCLAIMER.md)。

本项目采用 [GNU AGPL-3.0](LICENSE)。在适用法律允许范围内不附带担保。分发修改版时请保留许可和版权声明，并按许可提供对应的源码及构建脚本。请仅访问、保存和分发你有权使用的内容。
