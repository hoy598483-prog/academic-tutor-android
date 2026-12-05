# 学业助手 Android

面向个人学习整理的 Android 本地优先应用。当前版本为 0.5.0，处于开发测试阶段；不提供 APK、云账号或服务器。

## 构建与运行

- 使用 Android Studio 打开本目录，安装 Android SDK Platform 35、JDK 17，并使用 Gradle 8.13 同步工程。
- 此源码目录包含 Gradle wrapper 配置，但不含 wrapper 启动脚本和 JAR。若 Android Studio 无法同步，请先安装 Gradle 8.13，在项目根目录运行 `gradle wrapper --gradle-version 8.13`，再同步。
- 选择已连接的 Android 设备后点击 Run，或构建 Debug APK。应用最低支持 Android 8.0（API 26），目标 SDK 35。
- Windows 也可在已安装 Gradle 8.13 的情况下运行 `powershell -File .\build_android.ps1`。

## 功能

- 创建本地学生档案，识别已批改作业中的错题。
- 一次最多选择 100 张图片，但逐张请求视觉模型；先识别题目，再使用本地知识库检索候选标签并请求分类。
- 可按课程查看错题、知识点和错误类型。课程知识库可在设置中导入或删减。
- API Key 和其他 API 设置保存在应用本机 WebView 的 localStorage 中；应用数据清除或卸载会清除这些设置。调用第三方模型前需确认授权，图片内容可能由服务商处理或保留并产生费用。
- 学生档案、错题和上传记录保存在本机；原始试卷图片不写入错题数据库。相机临时文件可能留在应用缓存中。

## 知识库和许可

`app/src/main/assets/knowledge/` 包含不同来源的数据。第三方知识库及其许可说明保存在该目录；其中部分数据仅允许非商业使用。发布者和使用者应先阅读各自的 `LICENSE`、`K12-NOTICE.txt` 与 `manifest.json`。不要将受限数据用于商业用途，除非已另获授权。

应用源代码未附通用开源许可；公开仓库不代表授予代码再使用、修改或分发许可。

## 安全与使用边界

仅配置可信的 HTTPS OpenAI-compatible API 地址。试卷可能包含学生个人信息，上传前应遮盖姓名、学校等信息。此项目是个人开发测试版，尚未完成正式发布所需的安全、隐私和实机兼容性审查。
