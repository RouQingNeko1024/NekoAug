# openaugustus 1.8.9 — 状态

## 当前状态（2026-12-13）

- 源码：`D:\mc\ide\openaugustus-main\src\main\java`（4,880 个 .java，含 `net/minecraft` 反编译客户端 + `net/augustus`）
- 构建：全量 4,880 源文件编译通过，产物内置全部运行期依赖
  - `Build OK: 30684 classes`
  - `target\openaugustus-1.0.0.jar` 145,406,870 字节
  - SHA256 `2F77A64F5EFF2061ECC084349E774EE3F25BAC984E48D07C798B9B9AA4B2B8D5`
- 启动：已在 PCL2 的 `openaugustus` 版本（原版 1.8.9 配置）实测启动到主菜单，
  连续运行 75 秒无异常、无崩溃报告。见 `LAUNCH.md`。

## 去后门改动（已完成，回归通过）

- 用户名白名单：`KillAura` 模式数组改为无条件全量；`AugustusServer` 的 `onTick5` 强制显隐块删除；
  AC 遥测里的 `Tom/Spec/karuz` 分支删除；`BezierRotationEngine`/`UNoise3RotationEngine` 的
  硬编码用户分支删除。
- 远程能力：`AquaMessengerClient`、`DiscordWebhookClient`、`RemoteFileInspector` 删除；
  `AugustusServerHandler` 的远程文件收发、`System.exit(0)` 自毁、HWID 收集（改 sha256 空串）全部移除。
- 遥测：`VendorTelemetryReporter` 全部上报方法空实现、9 个 webhook 常量删除；
  `VendorPacketDispatcher` 的遥测/在线状态/服务端命令发送改为空实现；`VendorSessionTicker` 的
  到期自毁、shutdown、清空注册表全部删除；`AntiSamplerGuard` 改为恒 false 的空实现；
  `VandermondeLicenseSolver` 的哈希不符上报与插值篡改删除。
- 保留：`RemoteFile*` / `ServerFileWrite` 等包类（仍被 `AugustusServerClient` 注册为报文编解码器，
  删除会移位报文 id；对应处理器已移除，实际不可达）。

## 启动崩溃修复链

见 `LAUNCH.md` 表格：fastutil、oshi、guava 17→21、gson 2.2.4→2.10.1、
`augustus-runtime-deps` 全量内置、netty `AttributeKey.newInstance`→`valueOf`。

## 工具脚本

- `build.ps1`：全量构建（表驱动依赖内置）
- `tools\fix_profile.ps1`：修 `openaugustus.json` 的 guava 版本并装配新 jar
- `tools\upgrade_libs.ps1`：把 gson 升到 2.10.1
- `tools\launch_test.ps1`：按启动器 classpath 自测启动 N 秒并打印日志尾部
- `tools\missing_deps.py`：扫描 jar 里引用但运行期缺失的第三方类
