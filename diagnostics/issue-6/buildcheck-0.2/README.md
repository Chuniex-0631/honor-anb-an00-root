# ANB 构建核对 #6 · v0.2

[下载 APK](download/ANB-Issue6-BuildCheck-0.2.apk?raw=1) · [SHA-256](download/SHA256SUMS.txt) · [源码](app/java/com/chuniex/anb/issue6/buildcheck/MainActivity.java)

v0.1 只比对四项版本字符串，能确认「显示的版本号不同」，但看不出两台机器的系统镜像是不是同一份。v0.2 改为读 12 项构建标识，用来回答这个问题。

## 读什么

| 项目 | 来源 | 说明 |
| --- | --- | --- |
| 型号 / Android 版本 / SDK | `Build` | 机型与系统代际 |
| 完整固件 | `ro.build.display.id` | 首页拦截比对的那一项 |
| 内核 | `os.version` | 载荷所依赖的内核标识 |
| **vbmeta 摘要** | `ro.boot.vbmeta.digest` | 启动校验链的摘要，覆盖 vbmeta 及其描述的受校验分区 |
| 系统指纹 | `ro.build.fingerprint` | 系统镜像的构建标识 |
| 增量版本号 | `ro.build.version.incremental` | 同一套构建的版本标签 |
| 系统 / vendor 安全补丁 | `ro.build.version.security_patch`、`ro.vendor.build.security_patch` | 补丁级别 |
| 系统编译时间 | `ro.build.date.utc` | 镜像编译时刻 |
| 构建号 | `Build.ID` | 系统构建标识 |
| 启动校验 | `ro.boot.verifiedbootstate`、`ro.boot.flash.locked` | 校验状态与解锁状态 |

## 怎么读结果

重点是 **vbmeta 摘要**。它是启动校验链的摘要，覆盖 vbmeta 及其描述的 boot、dtbo、vendor_boot 等分区：两台机器这一项相同，基本可以认为受校验的镜像内容一致；不同，则说明至少有一个受校验分区不同，此时不应把载荷直接套到未验证的固件上。

需要说清楚：摘要相同不等于 Root 一定成功，只说明环境和已验证的那台机器一致；载荷、KernelSU 版本和操作步骤仍然要对。

## 安装与隐私

- 独立包名 `com.chuniex.anb.issue6.buildcheck`，可以和 ANB Root 2.4.0、v0.1 同时安装，不需要卸载任何东西。
- 不需要 Root，不需要开 USB 调试，不申请网络与存储权限，不读取 IMEI、序列号或账户信息。
- 只通过 `getprop` 读取公开构建属性，以及 `Build` 里的公开字段；没有后台服务，卸载即清除。
- 摘要用「复制公开摘要」按钮复制，内容就是上面 12 行，可以直接贴到公开 Issue。

## 参考值（R2P5，维护者实机）

```text
型号：ANB-AN00
Android 版本：15
Android SDK：35
完整固件：ANB-AN00 9.0.0.230(CHNC00E230R2P5)
内核：5.10.236-android12-9-gd671cf8c2b02
vbmeta 摘要：646355d690f9568751d3058f4f07b3237f9ec4b4237e66a082ec920edf0d29c6
系统指纹：HONOR/ANB-AN00/HNANB:15/HONORANB-AN00/9DLDLD230CHNC00E230:user/release-keys
增量版本号：9DLDLD230CHNC00E230
系统安全补丁：2026-08-01
vendor 安全补丁：2026-08-01
系统编译时间 (UTC)：2026-08-11 03:20:55
构建号：HONORANB-AN00
启动校验：green / 锁定 1
```

## 构建

需要 JDK 17、Android SDK platform 35、build-tools 35.0.0：

```powershell
powershell -File build.ps1 -SdkRoot <SDK 路径> -Keystore <测试密钥库> -StorePass <口令> -KeyAlias <别名>
```

APK 使用独立测试证书签名，证书 SHA-256 为 `d7fd78067799034faeba1c6a4f22430ecee3731d79f5ed128186e3a5c67a9558`。自行重建会得到不同字节，属正常现象。
