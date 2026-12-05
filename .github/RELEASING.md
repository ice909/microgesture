# 发布 Android 版本

1. 更新 `build.gradle.kts` 的 `versionCode` 和 `versionName`。推送提交，并在该提交上创建和推送 `vX.Y.Z` 标签。
2. 在标签对应的工作树运行 `./gradlew testDebugUnitTest assembleRelease`，用既有安装包的签名密钥签署 release APK，命名为 `MicroGesture-X.Y.Z.apk`。
3. 创建该标签的 GitHub Release 草稿并上传 APK。在仓库 Actions 页面运行 **Publish Android release**，分支选择 main，输入该标签。也可以运行 `gh workflow run release.yml -f tag=vX.Y.Z`。
4. 工作流验证 APK 签名、包名、版本名和非调试标记后发布为 Latest。应用通过 GitHub 的 latest release API 检查版本并打开对应 APK 下载链接。
