# ANB Root 2.4.0 · Issue #6 测试版（i6t1）

[下载测试版 APK](ANB-Root-2.4.0-i6t1.apk?raw=1) · [SHA-256](SHA256SUMS.txt) · [相对 2.4.0 的源码改动](source-delta.patch)

这是给 [#6](https://github.com/Chuniex-0631/honor-anb-an00-root/issues/6) 的定向测试包，**不是官方发布版**：不在支持范围内，不进 Releases，也不代表 R4P5 / R4P5FE55 已经适配。使用前请先读完风险一节。

## 与 2.4.0 的差别

只改设备核对，其余不动：

- 型号 `ANB-AN00`、Android SDK `35`、内核 `5.10.236-android12-9-gd671cf8c2b02` 仍然逐字匹配。
- 完整固件号从只认 `ANB-AN00 9.0.0.230(CHNC00E230R2P5)`，改为再接受 `R2P5FE55`、`R4P5`、`R4P5FE55` 三种写法。带不带 `FE55` 都能对上，避免判断依据是哪个属性造成偏差。
- 8 个载荷、AIDL、恢复流程、保护读回与诊断逻辑均未改动；`assets/payload/` 和 `assets/payload-hashes.properties` 与 2.4.0 正式包逐字节一致。
- 已知差异只有 `classes.dex`（设备核对）和 `AndroidManifest.xml`（版本名）。`resources.arsc`、资源与载荷完全相同。

| 项目 | ANB Root 2.4.0 | 本测试版 |
| --- | --- | --- |
| 版本名 | `2.4.0` | `2.4.0-i6t1` |
| versionCode | 13 | 13 |
| 签名 | 正式发布证书 | 独立测试证书 |
| 完整固件核对 | 仅 R2P5 | R2P5 / R2P5FE55 / R4P5 / R4P5FE55 |

## 安装与回退

签名与正式版不同，不能覆盖安装：

1. 先导出需要的诊断，确认没有正在进行的恢复任务。
2. 卸载 ANB Root 2.4.0。会清除 App 自己的设置、记录与运行锁；Shizuku、KernelSU 无需卸载。
3. 安装本测试版，打开后版本标签应显示 `2.4.0-i6t1`。
4. 按 [使用指南](../../../docs/USER_GUIDE.md) 重新授权并完成准备。

回退正式版一样要先卸载测试版，再安装 Releases 中的 2.4.0。如果测试时已经加载过模块，先完整重启再卸载。

## 风险

- 载荷只在这套 R2P5 固件的 `boot.img` / 内核上验证过。R4P5 的镜像没有做过字节比对，执行可能卡在开机、循环重启或进不去系统。
- 卡死、强刷或紧急恢复都可能丢失未保存的数据；卸载重装本身也会清掉 App 记录。
- 自救手段主要靠 eRecovery、电脑端 HISuite 或售后。这些也失败时只能送修。
- Root 会改变系统完整性状态，银行、支付和部分游戏的反作弊可能检测到，也可能影响保修判断。
- 这是临时 Root：完整重启后消失，每次开机都需要重新恢复。
- 未验证固件上的测试包不保证成功，失败属于预期内结果。

## 校验值

```text
APK SHA-256: be7f92674b616d0092d33cf35c56c7271d84b505dea99acfafee8d9532108b32
APK 大小: 8,324,984 字节
签名证书 SHA-256: d7fd78067799034faeba1c6a4f22430ecee3731d79f5ed128186e3a5c67a9558
```

运行 `apksigner verify --verbose --print-certs ANB-Root-2.4.0-i6t1.apk` 可核对 v2/v3 签名与证书指纹。测试证书私钥不随仓库公开，和发布密钥一样保留在仓库外。

## 如何重现

在 2.4.0 源码树上应用 [source-delta.patch](source-delta.patch)，然后：

```powershell
$env:ANDROID_SDK_ROOT = '<Android SDK，含 platform 35 与 build-tools 35.0.0>'
powershell -ExecutionPolicy Bypass -File build.ps1 -VersionName 2.4.0-i6t1 -VersionCode 13
apksigner sign --ks <测试密钥库> --ks-key-alias <别名> --out ANB-Root-2.4.0-i6t1.apk build/anb-root-unsigned.apk
apksigner verify --verbose --print-certs ANB-Root-2.4.0-i6t1.apk
zipalign -c -v 4 ANB-Root-2.4.0-i6t1.apk
```

构建与签名在两台机器上都会得到不同的 APK 字节，属正常现象；判断是否同一次构建请以本节校验值为准。

## 发布边界

本包的用途是收集 R4P5 系列的实机结果。测试通过也不会自动扩展正式支持范围，需要单独更新兼容表、验证记录与发布说明。
