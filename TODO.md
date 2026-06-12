# Weather Forecast App — 進度與待辦

> ON Android homework：天氣預報 App（當日 + 一週 + 城市清單），用最新技術 + Clean Architecture + 模組化 + 白牌。
> 最後更新：2026-06-11

## ✅ 已完成

### build-logic（convention plugins）— 已驗證編譯綠燈
- `build-logic/` 獨立 included build，抽離所有共用 build 設定。
- 8 個 convention plugins：
  | Plugin id | 用途 |
  |---|---|
  | `weather.android.application` | application 模組共用設定（SDK/Java/Kotlin） |
  | `weather.android.application.compose` | application + Compose |
  | `weather.android.library` | library 模組共用設定 |
  | `weather.android.library.compose` | library + Compose（BOM/UI/tooling） |
  | `weather.android.feature` | library+compose+hilt+nav+core 依賴一次到位 |
  | `weather.jvm.library` | 純 Kotlin 模組（給 :core:domain，無 Android） |
  | `weather.hilt` | Hilt + KSP 一鍵接好 |
  | `weather.android.room` | Room + KSP schema |
- `gradle/libs.versions.toml`：已擴充（Hilt/Retrofit/Room/DataStore/Nav/Coroutines/序列化/JUnit5/MockK/Turbine + 所有 plugin 座標）。
- `.gitignore`：已補齊（`local.properties` 含 API key 不進版控、各模組 `build/`、`.kotlin/`、簽章檔）。

### ⚠️ 過程踩到的 AGP 9 變更（重要，已解）
- `CommonExtension` 在 AGP 9 **改為非泛型**（舊版 `CommonExtension<*,*,*,*,*,*>`）。
- `buildFeatures{}` / `compileOptions{}` / `defaultConfig{}` 的 lambda 多載**從 `CommonExtension` 移到具體的 `ApplicationExtension`/`LibraryExtension`**；共用 helper 改用 property 存取（`commonExtension.buildFeatures.compose = true`）。

## 🔒 已鎖定的決策
| 項目 | 決定 |
|---|---|
| 語言/UI | Kotlin + Jetpack Compose + Material3 |
| 架構 | Clean Architecture（presentation/domain/data），狀態用 **MVVM + StateFlow** |
| DI | Hilt |
| API | **OpenWeatherMap**，免費 key：Current + 5day/3hour（一週由 3 小時聚合）+ Geocoding |
| API key | 內建測試 key（BuildConfig）+ **App 右上角讓使用者自填 key**（DataStore），攔截器優先用使用者 key |
| 城市 | 預設清單 + geocoding 搜尋 |
| 持久化 | Room（已選城市） + DataStore（key） |
| 白牌 | **品牌 library 模組 + flavor 選擇**（方案 A）：`:brand:taiwan`(付費,premium 開) / `:brand:global`(免費)，flavor 決定哪個進 build，BrandConfig 由 Hilt 注入 |
| 命名 | root package `com.weather`；app 改為 `com.weather.app` |
| Java | Java 11（沿用骨架） |

## 📋 待辦（依序）
2. `:core:network` — OWM ApiService + DTO + 自動帶 key Interceptor
3. `:core:domain` + `:core:data` — Model / Repository / 3小時→每日聚合 Mapper / Room / DataStore
4. `:feature:forecast` — 當日 + 一週（+ 付費逐時/警示依 flavor 顯示）
5. `:feature:cities` — 清單 + 搜尋 + 增刪
6. `:app` 接線 — Navigation + 右上角自填 key 設定
7. 測試（JUnit5/MockK/Turbine）+ 交付文件（README + AI_TOOLS.md）
8. 白牌層 — `:brand:taiwan`/`:brand:global` + flavor + 付費 Hilt 綁定
9. **下一步**：建立模組骨架 + app 接 convention plugins/flavor（gradle sync 綠燈）

## 🗣️ 明天要討論 / 確認的點
- **版本釘選風險**：catalog 內多個版本是針對 2026 前緣工具鏈的合理推測（如 `hilt 2.57.2`、`room 2.8.0`、`retrofit 3.0.0`、`ksp 2.2.10-2.0.2`、`androidJunit5Plugin`）。**真正建模組做 gradle sync 時要逐一驗證/釘到相容版本**，可能需要微調。
- **付費客製功能要做哪個**：建議「逐時細部預報 / 天氣警示」，free 顯示鎖頭、premium 顯示完整內容。請確認。
- **app 既有 `com.example.weather_exam` 樣板**（MainActivity/theme/測試）要在下一步一併改成 `com.weather.app` 並把 theme 移到 `:core:designsystem`。
- 是否要把 build-logic 的 Java 目標也釘成 17（目前讓 kotlin-dsl 自管，app/模組維持 Java 11）。
