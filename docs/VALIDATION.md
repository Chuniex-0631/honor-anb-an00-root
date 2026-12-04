# 公开验证摘要

## 当前正式版：2.4.1（2026-12-04）

2.4.1 在 2.4.0 的执行核心上只改设备核对：完整固件号从只认 `R2P5` 扩为 `R2P5`、`R2P5FE55`、`R4P5`、`R4P5FE55` 四种写法，型号、SDK 与精确内核仍逐字匹配。载荷、AIDL、恢复流程、保护读回与界面均未改动，`app/assets/payload/` 与 AIDL 仍与 2.1.0 字节一致。

自动化：9 组 JVM／引擎与 Service 替身测试通过，新增四固件放行与未知修订（`R3P5`、`R4P6`）拒绝的回归；`tools/check_public_release.py` 与 `tools/check_release_apk.py` 通过，后者逐条比对签名 APK 与未签名构建、全部源资源，并确认没有测试类进入生产包。

设备证据：R4P5 的成功记录来自测试者在 `2.4.0-i6t1` 上取得的临时 Root——`uid=0(root)`、`u:r:ksu:s0`、`Enforcing`、0 个模块，且 vbmeta 摘要、系统指纹与内核版本与该 R2P5 对照机完全一致。2.4.1 与那次测试共用同一执行核心和同一处门禁改动，但 **2.4.1 的签名 APK 本身没有装机运行**；本轮没有重新执行原生利用，也没有做完整重启后的再次恢复。

2.4.1 更换发布签名，2.4.0 及以前须按[使用指南](USER_GUIDE.md#从旧版迁移到-241)迁移。

## 2.4.0（2026-11-11，历史）

全App控制层、界面、文案及发布工具审计完成。9组JVM/引擎与Service替身回归、16,848种界面状态组合、3个Python发布工具测试、完整生产构建通过。最终签名APK实机五种显示配置共1,623项Activity断言通过，涵盖任务结束竞态、真实导出I/O与界面重建；原显示配置已恢复。

App自身对现有模块取得UID 0，保护读回为ANB_PROTECTION=1，Enforcing及管理器刷新正常。新签名迁移安装、同新签名覆盖和设备APK与发布文件哈希一致性已验证。没有在本轮重新运行原生利用或完整重启；不将旧版重启成功自动算作新版全部恢复场景实测。8个载荷与AIDL保持原字节。详见[全流程审计](AUDIT_2.4.0.md)及[验证清单](../release/v2.4.0-verification.json)。

2.3.5及以前须按[使用指南](USER_GUIDE.md)迁移至新签名。

## R4P5

2026-12-03，Athena0000000 在一台荣耀 80 Pro 直屏版（ANB-AN00，Android 15，SDK 35）上验证了测试版 `2.4.0-i6t1`。记录页显示「恢复成功、Root 已验证」，终端返回 `uid=0(root)`，上下文为 `u:r:ksu:s0`。SELinux 为 `Enforcing`，当时加载了 0 个模块。[实机结果](https://github.com/Chuniex-0631/honor-anb-an00-root/issues/6#issuecomment-7376362786)

同一台设备的应用读数以 `CHNC00E230R4P5` 结尾，「关于手机」显示 `CHNC00E230R4P5FE55`。测试者未能查看独立的 LightUpdate 版本号。[两处版本读数](https://github.com/Chuniex-0631/honor-anb-an00-root/issues/6#issuecomment-7371724215) · [只读构建摘要](https://github.com/Chuniex-0631/honor-anb-an00-root/issues/6#issuecomment-7376190418)

| 两台设备一致的构建信息 | R2P5 与 R4P5 的公开读数 |
|---|---|
| 内核版本串 | `5.10.236-android12-9-gd671cf8c2b02` |
| vbmeta 摘要 | `646355d690f9568751d3058f4f07b3237f9ec4b4237e66a082ec920edf0d29c6` |
| 系统指纹 | `HONOR/ANB-AN00/HNANB:15/HONORANB-AN00/9DLDLD230CHNC00E230:user/release-keys` |
| 增量版本 | `9DLDLD230CHNC00E230` |
| 系统 / vendor 安全补丁 | 均为 `2026-08-01` |
| 系统编译时间（UTC） | `2026-08-11 03:20:55` |
| 启动校验 / 锁定状态 | `green` / `1` |

维护者另记录了 **R2P5 `boot_a` 分区**的 SHA-256 `9ee8cf1175b6f5a050d0ff1d2b816799e13db115bb8215dd4893c91339f5a35b`。本次没有 R4P5 `boot.img` 可作直接比对。实测覆盖测试者报告的这次开机，尚无完整重启后再次恢复或加载模块后的结果。[维护者的 R2P5 对照](https://github.com/Chuniex-0631/honor-anb-an00-root/issues/6#issuecomment-7373351094) · [测试者的 R4P5 结果](https://github.com/Chuniex-0631/honor-anb-an00-root/issues/6#issuecomment-7376362786)

## 2.3.5（2026-11-02，历史）

2.3.5 修正左右贯通的列表按压反馈，保留原配色；恢复链沿用 2.3.4。实机 UI 检查覆盖五种显示配置，1,467 项 Activity 断言通过；9 组 JVM／替身测试、完整构建和原签名分别检查。详见 [按压反馈修复](AUDIT_2.3.5.md)。

用户已报告 2.3.3 本机验证完成，但没有提供新的具体步骤与日志。2.3.4／2.3.5 本轮为 UI 与执行环境检查，没有重新运行提权或重启。新增 allow_shell 选项的所有组合未因此被视为已实测。当前版本与校验信息见 [发布入口](../release/current.json)。

以下保留各阶段记录；历史段落中的版本号、测试范围与“尚未验证”按当时语境阅读。2.3.0 关于整个核心不变的旧表述已在 [2.3.3 勘误](AUDIT_2.3.3.md) 中纠正。

日期：2026-10-31。公开摘要保留兼容条件、结果与哈希，不公开设备标识、运行时地址和原始私人日志。

- 在 [支持组合](COMPATIBILITY.md) 验证 Shizuku 无线调试 UserService：UID 2000、u:r:shell:s0、Seccomp 0。
- 恢复后 KernelSU 模块 Live，App 实际返回 uid=0(root)、u:r:ksu:s0，SELinux Enforcing。
- 完整重启后，由手机 App 经 Shizuku 独立恢复；机主随后再次重启并复验成功。
- 2.0 的旧管理器进程可能显示未安装；2.0.1 补回加载前停止／完成后重新启动，实测显示工作中、越狱模式、LKM。
- 2.1.0 为界面包装更新，17 项核心输入、18 个核心编译类与执行声明一致。公开摘要见 [2.1.0 核心快照](../release/v2.1.0-core-files.json)。
- 准备条件、执行身份、同次／跨次开机、路径、成功条件、UTF-8、退出码、超时、输出上限测试通过。

不是大样本成功率或所有固件保证。实际 APK 哈希和签名证书指纹见 [发布清单](../release/v2.1.0.json)。构建成功与实机利用成功是不同证据。

## 2.2.0（2026-11-01）

新增用户可选调试工具 Root，默认关闭。已验证原模板两分支只在 allow_shell 条件值上不同，boot_id 修复、用户空间初始化与 SELinux 收尾保持一致。8 个原载荷与其余原核心文件不变；RecoveryEngine 增加设置读取与参数传递，原始哈希与当前哈希分别保留。已有运行不重新加载的分支保留。

本地单元测试、完整 APK 构建与原签名校验通过。新增开启模式尚未进行支持设备上的实机复验；前述旧版实机成功不等同于新增选项已实机验证。当前发行元数据见 [v2.2.0.json](../release/v2.2.0.json)。

## 2.3.0（历史候选阶段）

界面与可访问性更新。执行核心、AIDL 与 8 个载荷文件与 2.2.0 逐字节一致；新增的三个纯 Java 类有 3 组单元测试（状态机、错误归类、导出头）。本地以 SDK 35 完整构建未签名 APK 通过，发布与证据校验脚本通过。尚未在 ANB-AN00 上运行，因此不发布签名 APK，也不更新 `release/SHA256SUMS.txt`。审计与验证矩阵见 [AUDIT_2.3.0](AUDIT_2.3.0.md)，版本入口见 [current.json](../release/current.json)。

## 2.3.3（2026-11-02）

App 控制层、错误处理、任务与界面生命周期已更新。8 组 JVM／替身测试、公开源码与隐私检查、历史证据检查、完整构建及包完整性检查按 [审计闭环](AUDIT_2.3.3.md) 验证。当前版本以 [current.json](../release/current.json) 为准。

本轮没有连接设备，没有实际运行手机提权或重启恢复。元数据的 `device_verified=false`、`requires_device_reverification=true` 如实保留；旧版或其他会话的结果不自动转移到新控制代码。只有载荷与 AIDL 保持原字节，旧版“整个核心不变”的描述不适用于 2.3.3。
