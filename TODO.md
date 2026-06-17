# Weather Forecast App — 進度與待辦

> ON Android homework：天氣預報 App（當日 + 一週 + 城市清單），用最新技術 + Clean Architecture + 模組化。
> 最後更新：2026-06-17
>
> 現況：PRD 三個必要功能（當日/一週/城市清單）+ 技術硬性要求（Kotlin/Coroutines/Compose/Clean Architecture/≥1 feature module）全部完成。設定（主題 + 自填 API key）已做。交付文件（README + short.md）已寫。白牌 / Room / geocoding 已決定不做（超出 PRD，無加分）。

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

### `:core:domain` — 第一刀完成（只含當日天氣），測試綠燈
- 範圍刻意縮到「顯示當日天氣」最小集合，一週/城市清單/API key 之後再加回來。
- 純 Kotlin 模組（`weather.jvm.library`），package `com.weather.core.domain`，模組路徑 `core/domain/`。
- `model/`：City（以 lat/lon 為身分）、WeatherCondition（enum 順序＝嚴重度）、CurrentWeather。
- `util/`：`DataResult<T>`（Success/Failure，取代 kotlin.Result 當對外回傳）+ `DataError`（通用 sealed：Network/Unauthorized/NotFound/Http/Unknown，**不含**業務語意；非 Exception，當值傳遞）。原 `WeatherError` 已刪。
- `repository/`：WeatherRepository（`getCurrentWeather` 回 `DataResult<CurrentWeather>`，介面、無實作）。
- `usecase/`：GetCurrentWeatherUseCase（回 `DataResult<CurrentWeather>`）。
- 測試：JUnit5 + MockK + coroutines-test，2 tests pass。
- catalog 新增並已驗證解析：`javax-inject:1`、`junit-platform-launcher:1.11.4`（Gradle 9 跑 JUnit5 必要）。
- 本次 sync 實際驗證過的推測版本：kotlin 2.2.10、coroutines 1.10.2、junitJupiter 5.11.4、mockk 1.13.13、turbine 1.2.0。Android 系（hilt/room/retrofit/compose）尚未驗證。
- 📝 已定案、待實作時取用的設計（一週預報）：HourlyForecast（3hr 切片）為領域概念；DailyForecastAggregator 聚合規則＝溫度 min/max、pop 取當日 max、代表天氣取白天 06–18 最多次、同票取較嚴重（WeatherCondition ordinal）。

### ⚠️ 建第一個 Android library 模組前要先補的洞
- `build-logic` 的 `KotlinAndroid.kt` 引用 `libs.findVersion("compileSdk")`/`minSdk`，但 catalog `[versions]` **沒有這兩個值**——`:core:designsystem` 一建就會炸，先補 `compileSdk`/`minSdk` 進 catalog。
- build-logic 實際把 Java 釘在 **17**（非文件寫的 11），CLAUDE.md/TODO 的「Java 11」需更新或把 build-logic 改回 11（建議：統一 17）。

## 🔒 已鎖定的決策
| 項目 | 決定 |
|---|---|
| 語言/UI | Kotlin + Jetpack Compose + Material3 |
| 架構 | Clean Architecture（presentation/domain/data），狀態用 **MVVM + StateFlow** |
| DI | Hilt |
| API | **OpenWeatherMap**，免費 key：Current + 5day/3hour（一週由 3 小時聚合）+ Geocoding |
| API key | 內建測試 key（BuildConfig）+ **App 右上角讓使用者自填 key**（DataStore），攔截器優先用使用者 key |
| 城市 | 預設分組清單（geocoding 搜尋 ~~決定不做~~） |
| 持久化 | DataStore（主題 + API key）；~~Room（已選城市）~~ 決定不做 |
| 白牌 | ~~品牌 library 模組 + flavor~~ **決定不做**（超出 PRD、無加分） |
| 命名 | root package `com.weather`；app 改為 `com.weather.app` |
| Java | Java 17（build-logic 已統一釘 17） |

## 📋 待辦（依序）
1.5 一週預報（PRD #2）✅ — 跟當日天氣併在 :feature:forecast（同一個 LazyColumn dashboard）：
   - domain：`HourlyForecast`/`DailyForecast` model + `DailyForecastAggregator`（3hr→每日：min/max 溫度、pop 取 max、代表天氣取白天 06–18 最多次、同票取較嚴重）+ `GetWeeklyForecastUseCase`；`WeatherRepository.getHourlyForecast`；`DataResult.map` extension。
   - network：`ForecastResponseDto`（**重用** MainDto/WeatherDto）+ `WeatherApi.getForecast`（data/2.5/forecast）。
   - data：`ForecastMapper`（city.timezone 套到每個 slice）、`toWeatherCondition` 改 internal 共用。
   - feature：UiState.Success 帶 weather + dailyForecasts；ViewModel `async` 並行抓當日+一週；Screen LazyColumn（當日卡片 + 7 天列 DailyForecastRow）。
   - :core:ui 加 `WeatherCondition.label()`（共用天氣狀態文案，zh/en）。
   - 測試：aggregator 6、weekly usecase 2、forecast mapper 2、viewmodel 4。
2. `:core:network` — OWM ApiService + DTO + 自動帶 key Interceptor
3. `:core:domain` 第一刀 ✅（當日天氣）→ 之後依需要擴充：一週預報（HourlyForecast/DailyForecast/聚合）、城市清單（CityRepository + use cases）、自填 key（UserSettingsRepository）
4. `:core:data` ✅ 當日天氣串完（16 tests pass；之後再加 Room / DataStore / 其他端點）
   - `safeApiCall { api...().toDomain() }`：try/catch + HTTP 分類**只寫一次**，每端點一行（產 `DataResult`、catch→`DataError`：401/403→Unauthorized、404→NotFound、IOException→Network、其餘→Http/Unknown）。
   - `CurrentWeatherMapper`（Dto→Bo：condition 字串轉 enum、dt+timezone 合成當地時間、weather 空陣列退 UNKNOWN）、`WeatherRepositoryImpl`、Hilt `@Binds WeatherRepository`。
   - network 維持只回 Dto + throw（選項 A）；端點變多再升級成 ApiResponse+CallAdapter（選項 B），對外 `DataResult` 不變。
4.5 `:core:designsystem` ✅ — theme 已參數化吃白牌：`BrandTheme`（合約 data class：lightColors/darkColors/typography）+ `DefaultBrandTheme`（色票/字體 inline 在內，給 preview/未接品牌的 fallback）+ `AppTheme(brandTheme = DefaultBrandTheme, …)`（theming 邏輯只一份，dynamicColor 預設 false 以免蓋掉品牌色）。白牌之後由 `:brand:*` 提供各自 BrandTheme、Hilt 注入 Activity 餵給 AppTheme。**注意**：`weather.android.library.compose` 要疊在 `weather.android.library` 之上,兩個 plugin 都要套（單套 compose 會找不到 LibraryExtension）。共用元件先不做。
   - app 樣板的 `com.example.weather_exam.ui.theme`（Weather_examTheme）仍在,等接 :app 時一併刪除/改用 AppTheme。
5. `:feature:forecast` ✅ 當日天氣（MVVM）重建完成（2 tests pass、Compose 編過、preview 用 AppTheme）。設計：
   - `ForecastUiState`（sealed：Loading/Success(weather)/Error(DataError)）、`ForecastViewModel`（@HiltViewModel，StateFlow，init 載入，`load()` 兼 retry）、`ForecastScreen`/`ForecastContent`（collectAsStateWithLifecycle + Material3 + @Preview 用 AppTheme）。
   - `DataError → 中文文案` 的解讀放在 screen（NotFound→「找不到城市」等）。
   - ~~暫用 hardcoded Taipei~~ → 改用 **GPS 目前位置**（超出 PRD 的加分功能）：
     - domain：`Coordinates` model + `LocationProvider` 介面 + `GetCurrentLocationUseCase`；`WeatherRepository`/`GetCurrentWeatherUseCase` 改吃 `Coordinates`（天氣本來就只用 lat/lon，City 之後給城市清單用）。
     - **`:core:location`**（獨立模組）：`FusedLocationProvider`（Play Services，`play-services-location 21.3.0`，吞 SecurityException→null）+ Hilt `@Binds LocationProvider` + companion `@Provides FusedLocationProviderClient`。Play Services/coroutines 隔離在此，:core:data 不再背它們。app 依賴 :core:location 拿綁定。
     - feature：UiState 加 `LocationUnavailable`；ViewModel 不再 init 自動載入，改由 screen 呼叫 `load()`；定位權限請求抽成 **`:core:ui` 的 `rememberLocationRequest(onResolved)`**（remember 過、callback 穩定、可重用；feature 因此不用自帶 activity-compose/core-ktx），拒絕/無 fix → null → LocationUnavailable + 重試。
     - app manifest 加 `ACCESS_FINE/COARSE_LOCATION`。**尚未真機驗證**。
   - 套 `weather.android.feature` convention plugin（compose+hilt+lifecycle+nav 一次到位），額外依賴 :core:domain + :core:designsystem。
   - 測試：MockK + Turbine + JUnit5 `MainDispatcherExtension`（init 載入用 UnconfinedTestDispatcher 同步跑完再斷言）。
6. `:feature:cities` ✅（PRD #3，依使用者定案：預設分組清單,不做 Room/搜尋）：
   - domain：`Region`(ASIA/EUROPE/AMERICAS) + `CityGroup` + `CityRepository.getCatalog()` + `GetCityCatalogUseCase`。
   - data：`CityRepositoryImpl`(硬編預設城市目錄,3 區各 3~4 城)+ Hilt `@Binds`。
   - feature：`CitiesViewModel`(靜態 catalog,直接 expose)+ `CitiesScreen`(LazyColumn 分組顯示)。
   - **Navigation**(第一次):app `WeatherApp` = Scaffold + NavigationBar 兩 tab（目前/城市）+ NavHost，兩個目的地 `ForecastScreen`/`CitiesScreen`。
   - **目前範圍刻意縮到最小**：城市列**只顯示、點擊無反應**（先不接導航）。點城市跳轉、帶座標到 forecast → 併入第 6.5 項一起做。
   - 測試：CityRepositoryImpl 1、CitiesViewModel 1。
   - 📝 曾試作 type-safe navigation（`@Serializable` route 物件）+ forecast 讀 `SavedStateHandle` nav 座標 + `city_forecast/{lat}/{lon}` 路由，後依使用者要求**還原**回最小狀態（避免一次塞太多）；做 6.5 時再正式接回。
6.5 城市清單進階：
   - **點城市 → 全頁 Forecast 詳情 ✅**：新增 `:core:navigation` 模組 + Navigator 事件模式串完。
     - `:core:navigation`（android library + hilt + serialization，`api(navigation-compose)`）：`sealed interface Destination`（`Home` / `Forecast(lat?, lon?)`，type-safe `@Serializable`）+ `ForecastArgs` 座標 key 常數 + `sealed interface NavigationAction`（`Navigate(destination, navOptions)` / `NavigateUp`）+ `Navigator` 介面 + `DefaultNavigator`（`@Singleton`，`Channel(BUFFERED)` + `receiveAsFlow`）+ Hilt `@Binds`。
     - app：外層 `NavHost`（`Home` = Scaffold+底部 tab bar+`HorizontalPager`；`Forecast` = 全螢幕詳情、無 tab bar）；`MainActivity` field-inject `Navigator`;`ObserveAsEvents` 把 action 套到 NavController。
     - cities：`CitiesViewModel` 注入 `Navigator`，點城市 `navigate(Destination.Forecast(lat, lon))`——**cities 不依賴 forecast**。
     - forecast：`ForecastViewModel` 接回 `SavedStateHandle`，用 `ForecastArgs` const key 讀 optional 座標（有→該城市、無→GPS）。
     - 測試：CitiesViewModel「點城市有送出 navigate」、ForecastViewModel「帶 nav 座標跳過 GPS」。
   - ~~**城市搜尋（geocoding）**~~ **決定不做**（超出 PRD，無加分；預設分組清單已滿足「選城市看天氣」）。
   - ~~**Room 持久化已選城市**~~ **決定不做**（同上；專案目前只用 DataStore，未引入 Room）。

7. `:app` 接線（分 A/B/C）
   - **A ✅ app 殼**：`com.example.weather_exam` → `com.weather.app`（package/applicationId/namespace），改套 convention plugin（`weather.android.application(.compose)` + `weather.hilt`，Java 統一 17）、`WeatherApplication(@HiltAndroidApp)`、`MainActivity(@AndroidEntryPoint)` 用 `AppTheme` + placeholder、manifest 加 `android:name=".WeatherApplication"`、刪 `com.example` 三棵（main/test/androidTest 樣板含舊 theme）。`:app:assembleDebug` 綠燈。app 依賴 :core:designsystem（+ activity-compose/core-ktx/lifecycle）。
   - B ✅ 重建 :feature:forecast（見第 5 項）。
   - C ✅：MainActivity 用 Scaffold host `ForecastScreen`（無 NavHost）、app 加 :core:data/:core:network/:feature:forecast 依賴、manifest 加 INTERNET 權限。`:app:assembleDebug` 綠燈、Hilt 圖閉合（hiltJavaCompileDebug 過）。**尚待在裝置/模擬器上實跑驗證**看到台北真天氣。
   - Navigation：等第二個畫面（cities/設定 key）再做，現在跳過。右上角自填 key 設定：之後做。
7.5 共用模組已抽離（避免跨 feature 重複）：
   - `:core:testing`（純 JVM）：`MainDispatcherExtension` + 把 junit5/mockk/turbine/coroutines-test/engine/launcher 用 `api` 打包；feature 只需 `testImplementation(project(":core:testing"))` + `useJUnitPlatform()`。
   - `:core:ui`（android+compose，依賴 :core:domain）：`@Composable DataError.toUserMessage()` + 共用錯誤字串（zh/en）。NotFound 文案改成通用「找不到資料」（原 forecast 專屬「找不到城市的天氣資料」太業務，feature 要客製可自行 branch）。
   - **原則**：跨 feature 重複的東西往「測試共用 / UI 共用」模組抽，**不往 domain 塞**（domain 維持純 Kotlin、不碰 Android/UI/測試）。
7.6 `:feature:settings` ✅ — 設定畫面（新 feature module，PRD 外的自填 key + 主題）：
   - domain：`ThemeMode` model + `UserPreferencesRepository`（`themeMode` / `apiKey` 兩組 Flow + setter）。
   - data：`UserPreferencesRepositoryImpl`（DataStore Preferences）+ `DataStoreModule` + Hilt `@Binds`。
   - feature：`SettingsViewModel` + `SettingsScreen`（主題單選 + API key 輸入框：草稿 + 儲存、Reset 還原本地 key）。
   - app：`MainViewModel` 讀 `themeMode` 餵 `AppTheme`（`SharingStarted.Eagerly` 減少亮/暗閃）；`WeatherApp` 加「設定」tab。
   - network：`ApiKeyInterceptor` 注入 `UserPreferencesRepository`，每請求優先用使用者 key、空白 fallback `BuildConfig.OWM_API_KEY`（network 因此依賴 :core:domain + coroutines）。
   - 測試：SettingsViewModel 5、MainViewModel 2、ApiKeyInterceptor 2（key 優先 / 本地 fallback）。
8. 測試（JUnit5/MockK/Turbine）持續中 + 交付文件 ✅：`README.md`（功能/技術/架構圖/模組表/setup/測試）+ `short.md`（AI 工具說明，PRD Delivery 要求）。**待辦**：建公開 GitHub repo、把連結填進 README。
9. ~~白牌層 — `:brand:taiwan`/`:brand:global` + flavor + 付費 Hilt 綁定~~ **決定不做**（超出 PRD，無加分）。

## 🗣️ 待確認 / 風險
- **版本釘選風險**：catalog 內多個版本是針對 2026 前緣工具鏈的推測（如 `hilt`、`room`、`retrofit`、`ksp`、`androidJunit5Plugin`）。Android Studio 可能對部分版本提示不相容，需逐一釘到相容版本。
- **真機/模擬器實跑驗證**：定位取當前位置看真天氣，尚未在裝置上驗證過。
- **交付**：建公開 GitHub repo、README 填入連結。
