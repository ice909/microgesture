# 发布 Android 版本

修改 `build.gradle.kts` 中的 versionCode 和 versionName，提交到 main。确认构建成功后，在该提交上推送对应的版本标签，例如 `v1.2.1`。

GitHub Actions 会检出该标签，执行单元测试和 assembleRelease，核对包名和版本，签名并验证签名证书。独立发布任务从构建任务下载 APK 和 SHA-256 文件并创建正式 Release。main 和 PR 上的构建只运行测试和打包。

仓库 Actions Secrets 配置 ANDROID_RELEASE_KEYSTORE（Base64 编码的密钥库）和 ANDROID_RELEASE_PASSWORD。仓库变量 ANDROID_RELEASE_ALIAS 指定签名别名，ANDROID_RELEASE_SHA256 指定签名证书的 SHA-256 小写十六进制摘要。
