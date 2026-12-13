# COUI fork 发布与在线更新

> 已同步上游 [OOIUa/hongguo-android](https://github.com/OOIUa/hongguo-android) 至 `da69d7b`（v0.9.3-beta.4 + #94 观看热力图）：逻辑与新功能取上游，界面保留本 fork 的 COUI。

发布仓库是 [NHXXHNWAN/hongguo-android-COUI](https://github.com/NHXXHNWAN/hongguo-android-COUI)。客户端从该仓库正式 Release 的 `latest/download/update.json` 获取清单。上游的 Release、更新清单和签名记录属于原项目。

## 构建前

- 应用 ID 为 `com.hongguo.android`，最低 API 33，构建需要 JDK 21 和 Android SDK 37。
- 分配高于此前已发布 fork 版本的 `versionCode`，并为 `versionName` 与 Git tag 使用同一个版本（例如 `0.8.7-COUI` 对应 `v0.8.7-COUI`）。构建时可用 `-PappVersionCode=…`、`-PappVersionName=…` 传入。
- 正式签名由 GitHub Actions 的 Release 工作流完成（见下文「自动发布」），密钥只存放在仓库 secrets 中，并由维护者在仓库之外另行备份 keystore 和密码。每次升级沿用同一签名；不同签名的同包名 APK 无法覆盖安装。`release-signing-coui.sha256` 记录本 fork 当前的公开证书指纹（自 0.9.3-beta.4-COUI 起换用新签名，0.8.8-COUI 及以前的旧签名已无法找回，旧版用户需卸载重装一次）；`release-signing.sha256` 是上游的历史指纹。
- 钥匙库 / 钥匙密码与别名是写在 `app/build.gradle.kts` 里的固定公开值，真正需要保管的只有 keystore 文件本身。本地构建 release 时设置 `HONGGUO_KEYSTORE_FILE` 指向 keystore 即用正式签名；未设置则回落到本机 debug 签名，只能用于测试，不能发布。
- 在实机检查手势导航与三键导航、页面转场、账号栏滚动、播放页横竖屏与画中画，并确认 APK 与对应源码一致。

## 自动构建

[Android build](https://github.com/NHXXHNWAN/hongguo-android-COUI/actions/workflows/android-build.yml) 在推送到 `main`、向 `main` 提交 PR 或手动运行时，构建调试 APK 和设备测试包，并运行 JVM 单测。调试 APK 可以在该次运行的 Artifacts 下载。该工作流不接触发布签名，也不会创建 Release。

## 自动发布

[Release](https://github.com/NHXXHNWAN/hongguo-android-COUI/actions/workflows/release.yml) 在推送 `v*` tag（例如 `v0.9.3-beta.4-COUI`，须与 `versionName` 一致）或手动运行时：

1. 检查唯一的 secret `HONGGUO_KEYSTORE_BASE64`（keystore 文件的 base64），缺失就失败，不会发出 debug 签名的包；
2. 解码 keystore 到临时目录（`HONGGUO_KEYSTORE_FILE`），构建签名的 release APK 并运行 JVM 单测；
3. 用 `apksigner` 校验证书 SHA-256 必须等于 `release-signing-coui.sha256` 中的指纹；
4. 以 `docs/releases/<tag>.md` 为说明生成 `update.json` 与 `SHA256SUMS`，创建 Release 并上传 `hongguo-android-<versionName>.apk`、`update.json`、`SHA256SUMS`；
5. 无论成功与否都删除临时 keystore。

默认发布为正式版（`latest`），正式通道与测试版通道都能收到；手动运行时可勾选「预发布」，只推给开启了测试版更新的用户。

## 打包

提交匹配的源码，将 `ANDROID_HOME` 指向安装了 Build Tools 36.0.0 的 SDK。向脚本提供最终签名 APK、fork 签名证书的 SHA-256 文件，以及实际的版本说明文件：

```powershell
pwsh -File scripts/prepare-release.ps1 `
  -Apk 'path/to/signed.apk' `
  -SigningFingerprintFile 'release-signing-coui.sha256' `
  -ReleaseNotesFile 'docs/releases/v0.8.7-COUI.md'
```

脚本会验证签名和 Git 工作区，导出 APK、该提交的源码 ZIP、`update.json` 和 SHA-256 校验文件。清单的 APK 地址固定到对应 tag 下的真实文件，且记录该文件的字节数、哈希、最低 API 与版本。签名或 APK 内容改动后须重新生成资产。调试包用于测试，不用于正式更新。

## 验证发布

先创建指向源码提交的 tag，并将 APK、源码 ZIP、`update.json` 和校验文件上传到同一个 Release 草稿。核对文件和清单后再正式发布。草稿和预发布不会成为客户端的正式更新入口。正式发布后匿名请求清单，检查重定向、文件名、大小和 SHA-256，并从同签名旧版实机验证更新、系统安装和数据保留。应用只接受更高的 `versionCode`；下载和系统安装需用户确认，应用不会静默安装。
