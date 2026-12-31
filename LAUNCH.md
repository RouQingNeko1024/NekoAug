# 启动说明（1.8.9 版本）

## 结论

`openaugustus` 现在可以在原版 1.8.9 启动配置（PCL2 的 `openaugustus` 版本）里正常启动，
不再需要额外往启动配置里塞库——客户端 jar 已经把所有运行期依赖打进自身。

## 安装

1. 构建（或直接用已构建好的产物）：
   ```
   cd D:\mc\ide\openaugustus-main
   powershell -NoProfile -ExecutionPolicy Bypass -File .\build.ps1
   ```
   产物：`target\openaugustus-1.0.0.jar`（约 145 MB）
2. 装配到 PCL2 版本：
   ```
   powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\fix_profile.ps1
   ```
   该脚本做两件事：
   - 把 `D:\pcl2\.minecraft\versions\openaugustus\openaugustus.json` 里的
     `com.google.guava:guava:17.0` 改成 `21.0`（客户端用到 guava 21 才有的 `MoreObjects` 等）；
   - 把新构建的 jar 复制成 `D:\pcl2\.minecraft\versions\openaugustus\openaugustus.jar`。
3. 若之后 PCL2 重置/重新下载了版本 json，再把 `gson` 升一次（2.2.4 → 2.10.1）：
   ```
   powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\upgrade_libs.ps1
   ```
   客户端用到 `Gson.newBuilder()`（gson 2.8+）。

## 自测

```
powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\launch_test.ps1 -Seconds 55
```
脚本会按 `openaugustus.json` 拼出与启动器一致的 classpath 启动一次、跑 55 秒后关闭，
日志写到 `D:\pcl2\.minecraft\versions\openaugustus\port_test.log`。

成功标志（日志里应出现且 `port_test.log` / `.err` 里没有 `Exception`）：
`Setting user` → `Sound engine started` → `Created: 1024x512 textures-atlas` →
`[Baritone] Baritone settings file not found, resetting.` → `[RoundRectShader] Shader loaded successfully!`

## 三个已知的"崩溃"及修复

| 崩溃 | 原因 | 修复 |
| --- | --- | --- |
| `NoClassDefFoundError: it/unimi/dsi/fastutil/...` | 原版配置不含 fastutil，源码有 36 处引用 | jar 内置 fastutil |
| `NoClassDefFoundError: com/google/common/base/MoreObjects` | 启动配置里 guava 是 17.0 | 配置升级到 guava 21.0 |
| `NoSuchMethodError: Gson.newBuilder()` | 启动配置里 gson 是 2.2.4 | 配置升级到 gson 2.10.1 |
| `ClassNotFoundException: org/yaml/snakeyaml/...` | 原版配置没有客户端自带的依赖包 | jar 内置 `augustus-runtime-deps` 全量（除 lwjgl/netty/mojang/apache/google） |
| `NoSuchMethodError: AttributeKey.newInstance` | netty 4.0.23 没有该方法 | `ViaAugustus` 改用 `AttributeKey.valueOf` |

## 注意

- `launch_test.ps1` 会提示 3 个 `org.lwjgl.lwjgl:2.9.2-nightly` / `lwjgl-platform` 路径缺失，
  这是 PCL2 目录里本就没有的重复条目，原版 2.9.4-nightly 三个库在，不影响启动。
- jar 变大了（19k 类 → 30.7k 类，103 MB → 145 MB），因为内置了 fastutil、guava、commons-lang3
  和客户端自带依赖包；这是"单 jar 即可启动"的代价，可接受。
