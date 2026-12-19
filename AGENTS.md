# AGENTS.md

本文件是本项目（teest —— Android 移动应用开发实验项目）的 AI 操作规范。
任何 AI 编程工具（Cursor、OpenCode、Trae、Qwen Code 等）在本项目中工作时，
都必须严格遵守以下约定。

---

## 1. 项目概览

- **项目类型**：Android 原生应用（课程实验项目）
- **包名**：`com.example.teest`
- **语言**：Java + Kotlin 混合。新 UI 页面优先使用 Kotlin + Jetpack Compose；既有页面沿用 XML 布局 + Activity。
- **构建工具**：Gradle（Kotlin DSL，`build.gradle.kts`）
- **最低 SDK**：见 `app/build.gradle.kts` 中的 `minSdk`，不要擅自修改。
- **数据存储**：SQLite，通过 `SQLiteOpenHelper` 子类（如 `MyDBHelper`、`WeatherDBHelper`）访问，不使用 ORM。

## 2. 代码风格

- **命名规范**
  - 类名：大驼峰（`PascalCase`），如 `WeatherActivity`。
  - 方法名、变量名：小驼峰（`camelCase`），如 `getWeatherData`、`userList`。
  - 常量：全大写 + 下划线，如 `MAX_RETRY_COUNT`。
  - 布局文件：`activity_` + 小写蛇形，如 `activity_weather.xml`。
- **缩进与格式**
  - 使用 4 个空格缩进，禁止 Tab。
  - 每个函数体之间保留一个空行。
- **Compose 约定**
  - 组合函数（`@Composable`）首字母大写，如 `HomePage()`。
  - 花括号风格保持与项目现有代码一致（`fun HomePage(){` 使用紧凑风格）。
- **字符串资源**
  - 用户可见的文本一律抽取到 `res/values/strings.xml`，禁止在代码中硬编码中文或英文文案。
  - 例外：仅用于调试的 `Log` 日志标签可直接写字符串字面量。

## 3. 技术栈约束

- **UI**：新增页面优先 Jetpack Compose；如需复杂列表或适配老代码，可沿用 `RecyclerView` / `ListView` + XML。
- **数据库**：只用 `SQLiteOpenHelper`，禁止引入 Room、GreenDAO 等 ORM 框架。
- **网络**：天气查询等功能通过 `HttpURLConnection` 或 OkHttp 访问接口，禁止引入 Retrofit（本项目规模小，避免过度设计）。
- **依赖**：新增依赖前必须确认版本与现有 `build.gradle.kts` 兼容，禁止无脑引入未使用的库。

## 4. 交互习惯

- 修改代码前，先阅读相关类与布局文件，理解现有结构，避免破坏既有功能。
- 新增 Activity 时，必须同时在 `AndroidManifest.xml` 中注册，否则视为未完成。
- 每次改完代码，主动说明：
  1. 改动了哪些文件；
  2. 为什么改；
  3. 可能的影响面。
- 不要删除或改写与当前任务无关的既有代码。

## 5. 禁止事项

- ❌ 禁止修改包名 `com.example.teest`。
- ❌ 禁止在未确认的情况下修改 `minSdk` / `targetSdk`。
- ❌ 禁止引入 ORM、依赖注入框架等本项目不需要的重量级技术。
- ❌ 禁止硬编码用户可见文案（必须走 `strings.xml`）。
- ❌ 禁止提交包含密钥、Token、真实密码的代码（日志、注释中也不得出现）。
- ❌ 禁止删除 `WeatherDBHelper`、`MyDBHelper` 等已有数据库封装类。

## 6. 输出格式

- 生成代码片段时，用 Markdown 代码块标注语言（```java 或 ```kotlin）。
- 回答问题时，先给结论，再给代码，最后给注意事项。
- 若需求不明确，先追问澄清，不要擅自假设业务逻辑。
