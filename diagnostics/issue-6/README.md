# ANB 版本核对 · Issue #6

[下载只读测试 APK](download/ANB-Issue6-VersionCheck-0.1.apk?raw=1) · [APK 的 SHA-256](download/SHA256SUMS.txt)

在手机上打开「ANB 版本核对 #6」即可查看结果。此工具独立安装，使用专用测试签名。安装可保留 ANB Root 2.4.0，无需启用调试或安装 Shizuku、KernelSU。

四项都与下表逐字匹配时，工具显示「已匹配 #6 测试固件」。如有差异，可在手机上查看每项的实测值与预期值。

| 项目 | 本次测试预期值 |
| --- | --- |
| 型号 | `ANB-AN00` |
| Android SDK | `35` |
| 完整固件 | `ANB-AN00 9.0.0.230(CHNC00E230R4P5FE55)` |
| 内核版本 | `5.10.236-android12-9-gd671cf8c2b02` |

匹配仅说明 Android 报告了上述四项。此工具在普通应用权限下运行，未包含 Root 功能。R4P5FE55 的 Root 兼容性仍待确认。请从维护者在 #6 提供的链接下载。在未验证固件上强行运行内核级工具有死机、重启和丢失未保存数据的风险。

点「复制公开摘要」可在 #6 回贴结果。摘要仅包含各项状态和已匹配的固定值，其他实测值仅在本机显示。无需上传设备标识、整机日志或镜像。

## 构建与核验

在有 JDK 17、Android SDK platform 35 和 build-tools 35.0.0 的 Linux 环境中运行 `bash diagnostics/issue-6/build.sh`。脚本先检查匹配规则，再构建独立 APK，验证签名、包内容和权限，输出 SHA-256。每次本地重建使用新的临时测试证书。

## v0.2 构建核对

[ANB 构建核对 #6 v0.2](buildcheck-0.2/README.md) 在 v0.1 的四项之外增加 vbmeta 摘要等构建标识，用于判断 R4P5 与 R2P5 是否为同一份受校验镜像。
