# RandomJump

一个简单的 Android 随机应用启动器。首次打开时选择允许参与随机抽取的应用，保存后再次启动 RandomJump 会从已选应用中随机打开一个。

## 功能

- 列出设备上可启动的应用
- 支持全选、清空和手动勾选
- 保存选择结果
- 启动时从仍然可用的已选应用中随机选择一个
- 如果已选应用都不可用，会重置选择并返回设置界面

## 构建

- Android Gradle Plugin：8.6.1
- Gradle：8.7
- JDK：17
- compileSdk：35
- minSdk：24

本仓库未包含 Gradle Wrapper。安装对应版本的 Gradle 后，在项目根目录执行：

```bash
gradle assembleDebug
```

Debug APK：`app/build/outputs/apk/debug/app-debug.apk`

GitHub Actions 会在推送到 `main` 或提交 Pull Request 时构建，并上传 APK Artifact。

## 项目结构

```text
.
├── app/
│   └── src/main/
│       ├── java/com/randomjump/app/
│       ├── res/
│       └── AndroidManifest.xml
├── .github/workflows/android.yml
├── build.gradle
├── settings.gradle
└── gradle.properties
```
