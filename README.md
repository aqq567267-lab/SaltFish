<div align="center">
  <img src="desktop/src/main/resources/icon.png" width="84" alt="浅草绿纸飞机">
  <h1>咸鱼快传 · SaltFish</h1>
  <p>Windows 桌面端的分享链接解析、网盘管理与分卷下载工具</p>
  <p><a href="#构建与测试">构建与测试</a> · <a href="#支持开发">支持开发</a> · <a href="#来源与许可">来源与许可</a></p>
  <img src="desktop/src/main/resources/meadow.png" width="900" alt="纸飞机飞过草坡">
</div>

## 功能

- **链接解析**　粘贴网盘分享文字、视频或 GitHub 链接，自动识别内容，也可以从最近记录再次打开。
- **网盘管理**　在同一个窗口管理账号、浏览文件、切换列表和网格视图。
- **下载管理**　查看实时速度、任务状态和文件夹进度，支持暂停、续传和批量操作。
- **浅草绿界面**　宽窗口显示文字侧栏，窄窗口收起标签。顶栏可切换明暗模式。

## 分卷下载

夸克同一分享中的文件使用内置缓存分片下载器、默认 32 线程且允许至少两个任务并行时，一个文件传完后，另一个文件最多可用 64 路连接。连接逐步增加，用户设置的单任务线程数、全局限速和内存限制仍然生效。直写模式及外部 Gopeed 引擎不参与这项调配。

额外连接遇到分片失败时停止领取新片。续传使用原有分片计划，旧进度不计入本次慢连接判断。实际速度取决于网络、服务端限制、磁盘速度和剩余分片数量。

## 构建与测试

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

收款卡片随源码提供。派生版本如无需此功能，可移除 `desktop/src/main/resources/saltfish-support.png` 后重新构建，设置入口和首次提示会同时隐藏。请勿把现有卡片当作自己的收款码。

## 来源与许可

本项目是 [tidain/YunX-Desktop v1.3.5](https://github.com/tidain/YunX-Desktop/tree/v1.3.5) 的独立修改版，上游 Android 项目为 [CYQawa/YunX](https://github.com/CYQawa/YunX)。修改日期为 2026 年 12 月 26 日至 27 日，改动包括桌面界面、下载并发调配和自愿支持入口。详见 [修改与版权声明](NOTICE.md) 和 [上游免责声明](docs/DISCLAIMER.md)。

本项目采用 [GNU AGPL-3.0](LICENSE)。在适用法律允许范围内不附带担保。分发修改版时请保留许可和版权声明，并按许可提供对应的源码及构建脚本。请仅访问、保存和分发你有权使用的内容。
