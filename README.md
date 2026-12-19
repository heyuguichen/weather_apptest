# 天气 Weather App

一款简洁美观的 Android 天气应用，基于 Jetpack Compose 构建，数据来源 [wttr.in](https://wttr.in/) + [Open-Meteo](https://open-meteo.com/) 免费天气 API。

## ✨ 功能特性

- 🌤 **实时天气**：温度、体感温度、湿度、风速、风向一目了然
- 📅 **未来预报**：未来 7 天预报 + 今天逐小时预报，可左右滑动查看
- 🏙 **多城市管理**：添加、切换、删除多个城市，列表式选择
- 📍 **自动定位**：一键定位当前城市并加载天气
- 🎨 **天气图标**：图标随天气状况自动切换（晴 / 多云 / 阴 / 雾 / 雨 / 雪 / 雷等）
- 🖼 **动态背景**：背景渐变随天气变化，支持 6 套主题 + 自定义背景图片
- 🧩 **桌面小组件**：在手机桌面直接显示天气，点击快速打开 App
- 👤 **个人主页**：头像、昵称自定义，图片欣赏功能
- 📌 **生活提示**：根据天气智能推送出行 / 生活注意事项

## 🛠 技术栈

- **语言**：Kotlin
- **UI**：Jetpack Compose + Material 3
- **架构**：MVVM（ViewModel + StateFlow 单向数据流）
- **网络**：Retrofit + OkHttp + Gson
- **数据源**：[wttr.in](https://wttr.in/)（实时天气、逐小时）+ [Open-Meteo](https://open-meteo.com/)（未来 7 天预报）

## 🚀 快速开始

1. 用 Android Studio 打开项目
2. 等待 Gradle 同步完成
3. 连接设备或启动模拟器，点击运行

> 需要网络权限，模拟器请确保网络正常。

## 📄 开源协议

MIT License
