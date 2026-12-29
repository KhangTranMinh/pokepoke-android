# Contracts giữa các module

> **Nguồn chuẩn** cho mọi type public trong module `:api` và module không tách (`core:common-kotlin`, `ui:state`...). Implement đúng tên, package, chữ ký. Được phép thêm member `internal`/`private`; **không** đổi chữ ký public mà không ghi vào [`docs/decisions.md`](../decisions.md).
>
> Quy ước package = namespace module: `com.khangtm.pokepoke.<nhóm>.<tên>[.api|.impl]` (nhóm: `core`, `domain`, `data`, `feature`). Ví dụ `:core:storage:api` → `com.khangtm.pokepoke.core.storage.api`; module không tách như `:core:navigation` → `com.khangtm.pokepoke.core.navigation`.

---

## 1. `:core:common-kotlin` và `:core:common-android`

- `:core:common-kotlin` (Kotlin/JVM thuần, package `com.khangtm.pokepoke.core.common`): mọi type bên dưới trừ phần Hilt. Mọi module khác chỉ phụ thuộc module này.
- `:core:common-android` (Android library, package `com.khangtm.pokepoke.core.common.android`): bản cài đặt **cần Android** của type ở `common-kotlin`: `AppInfo(context)` (đọc `PackageManager`). `Clock` (`fun interface Clock { fun nowMillis(): Long }`) ở `:core:common-kotlin` (T29, dùng chung auth + heartbeat). Chỉ `:app` phụ thuộc.

**`:core:*` không biết DI (T66):** không Dagger / Hilt; cài đặt để `internal`, mỗi module mở một hàm tạo cùng tên type (`AppInfo(context)`, `KeyValueStoreFactory(context, dispatcher)`, `SecureStorageFactory(context, dispatcher)`, `NetworkMonitor(context)`, `createJson()`, `createOkHttpClient(...)`, `ApiServiceFactory(baseUrl, client, json)`, `Navigator(interceptors, scope)`, `DeepLinkDispatcher(config, handlers, navigator)`, `DeepLinkIntentFactory(context)`). Qualifier `javax.inject` (`@IoDispatcher`, `@ApplicationScope`, `@BaseUrl`, `@AppInterceptors`...) chỉ là nhãn nên ở core. `:app` nối tất cả trong `di/core/` (một file một module core) và giữ scope: singleton cho client, `Json`, storage, connectivity; `Navigator` và `DeepLinkDispatcher` theo activity-retained component.
- `:core:storage:api`, `:core:securestorage:api` cũng là Kotlin/JVM thuần (không có `@Inject` class, không có Hilt module).

Kiểu kết quả của từng layer (luật dùng: [layers.md](layers.md)).

```kotlin
package com.khangtm.pokepoke.core.common

// ======== Layer data: Repository trả DataResult ========
sealed interface DataError {
    sealed interface Network : DataError {
        data object NoConnection : Network                    // IOException (không phải timeout), NetworkMonitor offline
        data object Timeout : Network                         // SocketTimeoutException
        data class Http(val code: Int, val errorCode: String? = null) : Network  // HTTP khác 2xx, khác 404; errorCode = `error.code` trong body lỗi của server (vd. "rate_limited"), null nếu không đọc được. Không giữ `error.message` của server (api.md §8: client dùng text đã dịch của mình) (T25a)
        data class Parse(val cause: Throwable) : Network      // SerializationException, lỗi map DTO → model
    }
    sealed interface Local : DataError {
        data class Read(val cause: Throwable) : Local         // Room / DataStore / Tink lỗi khi đọc
        data class Write(val cause: Throwable) : Local        // ... khi ghi
    }
    data object NotFound : DataError                          // HTTP 404, hoặc không có bản ghi trong storage
    data class Unexpected(val cause: Throwable) : DataError
}

sealed interface DataResult<out T> {
    data class Success<T>(val value: T) : DataResult<T>
    data class Failure(val error: DataError) : DataResult<Nothing>
}

/** Cách DUY NHẤT để Repository gọi data source: bắt mọi Throwable (trừ CancellationException — ném lại) → Failure(mapError(e)). */
suspend inline fun <T> dataResultOf(mapError: (Throwable) -> DataError, block: () -> T): DataResult<T>
/**
 * map mỗi giá trị → Success. Upstream ném lỗi → emit Failure(mapError(e)) rồi TỰ SUBSCRIBE LẠI upstream
 * (retryWhen, chờ backoff 1s, 2s, 4s… tối đa 30s; về lại 1s sau khi có Success). Flow trả về KHÔNG BAO GIỜ kết thúc vì lỗi.
 * CancellationException ném lại. Bản cài đặt: map { Success(it) }.retryWhen { e, _ -> emit(Failure(mapError(e))); delay(backoff); true }.
 */
fun <T> Flow<T>.asDataResult(mapError: (Throwable) -> DataError): Flow<DataResult<T>>
inline fun <T, R> DataResult<T>.map(transform: (T) -> R): DataResult<R>
inline fun <T, R> DataResult<T>.flatMap(transform: (T) -> DataResult<R>): DataResult<R>   // inline → gọi suspend được trong lambda

// ======== Layer domain: UseCase trả AppResult ========
sealed interface AppError {
    data object NoConnection : AppError          // không có mạng / timeout
    data object NotFound : AppError              // HTTP 404 hoặc không có dữ liệu
    data class Server(val code: Int, val errorCode: String? = null) : AppError  // HTTP khác 2xx/404; errorCode từ DataError.Network.Http; `:ui:state` map errorCode → text đã dịch (T25a)
    data class Unknown(val cause: Throwable? = null) : AppError  // parse lỗi, lỗi storage, lỗi khác
}

sealed interface AppResult<out T> {
    data class Success<T>(val value: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

/** Network.NoConnection, Network.Timeout → NoConnection; NotFound → NotFound; Network.Http(c, e) → Server(c, e);
 *  Network.Parse(e), Local.Read(e), Local.Write(e), Unexpected(e) → Unknown(e). */
fun DataError.toAppError(): AppError
inline fun <T> DataResult<T>.toAppResult(mapError: (DataError) -> AppError = { it.toAppError() }): AppResult<T>
fun <T> Flow<DataResult<T>>.toAppResult(mapError: (DataError) -> AppError = { it.toAppError() }): Flow<AppResult<T>>
inline fun <T, R> AppResult<T>.map(transform: (T) -> R): AppResult<R>
inline fun <T> AppResult<T>.onSuccess(action: (T) -> Unit): AppResult<T>
inline fun <T> AppResult<T>.onFailure(action: (AppError) -> Unit): AppResult<T>

// ======== Network-first (plan.md §5.2) — dùng trong UseCase ========
sealed interface FetchOutcome {
    data object Fetched : FetchOutcome                      // fetch + save thành công
    data object Offline : FetchOutcome                      // xác nhận không có mạng → dùng cache
    data class Failed(val error: DataError) : FetchOutcome  // lỗi khác → báo lỗi
}

/**
 * isOnline() == false → Offline (không gọi fetch).
 * fetch() → Success → Fetched; Failure(Network.NoConnection | Network.Timeout) → Offline; Failure(khác) → Failed(error).
 */
suspend fun runNetworkFirst(isOnline: () -> Boolean, fetch: suspend () -> DataResult<Unit>): FetchOutcome

/** Dữ liệu kèm nguồn: isOffline = true khi lấy từ cache vì không có mạng. */
data class DataSnapshot<out T>(val value: T, val isOffline: Boolean)

/**
 * runNetworkFirst → CHỈ SAU ĐÓ mới collect observe() (UI nhận đúng 1 lần emit đầu tiên cho mỗi lần tải):
 *  - Fetched: Success(v) → Success(DataSnapshot(v, false)); Failure(e) → Failure(e.toAppError())
 *  - Offline: Success(v) → Success(DataSnapshot(v, true)); Failure(NotFound) → Failure(AppError.NoConnection); Failure(e) khác → Failure(e.toAppError())
 *  - Failed(e): emit Failure(e.toAppError()), không đọc cache, không phát gì thêm (fetch là việc một lần, không phải luồng);
 *    tải lại = ViewModel gọi lại use case (Retry)
 * Sau lần emit đầu vẫn tiếp tục phát theo observe() (giữ nguyên cờ isOffline).
 */
fun <T> networkFirst(
    isOnline: () -> Boolean,
    fetch: suspend () -> DataResult<Unit>,
    observe: () -> Flow<DataResult<T>>,
): Flow<AppResult<DataSnapshot<T>>>

// ======== Dispatchers ========
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class IoDispatcher
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class ApplicationScope   // CoroutineScope sống theo app
// :app (di/core/CommonModule) cung cấp: @IoDispatcher Dispatchers.IO,
// @ApplicationScope CoroutineScope(SupervisorJob() + Dispatchers.Default)

// ======== Thông tin app ========
data class AppVersion(val name: String, val code: Long)
interface AppInfo { val version: AppVersion }   // impl đọc PackageManager: AppInfo(context) ở core:common-android
```

### 1.1. `CrashReporter` (T28)

```kotlin
package com.khangtm.pokepoke.core.common
interface CrashReporter {
    fun setKey(key: String, value: String)      // gắn vào mọi báo cáo sau; cùng key thì thay giá trị
    fun log(message: String)                    // breadcrumb, hiện cùng báo cáo crash kế tiếp
    fun recordNonFatal(throwable: Throwable)    // lỗi đã xử lý; chưa nơi nào gọi (T28)
}
// testFixtures: FakeCrashReporter (keys, logs, nonFatals). Không có Firebase trong :core:*, feature, business.
```

- `:app` (package `com.khangtm.pokepoke.crash`, `di/crash/CrashModule`) cung cấp `@Singleton CrashReporter`: `FirebaseCrashReporter` khi `crashCollectionEnabled(BuildConfig.CRASHLYTICS_ENABLED, BuildConfig.DEBUG)` (cờ flavor bật **và** không phải debug), còn lại `NoOpCrashReporter`. `FirebaseCrashReporter` bật thu thập trong code (manifest để tắt) và bỏ qua mọi lời gọi khi `FirebaseApp` chưa khởi tạo (Robolectric).
- Key: `flavor`, `versionName`, `versionCode` (đặt ở `PokePokeApplication.onCreate()`), `language` (`en` / `vi`, đặt ở `onCreate()` và mỗi lần `MainActivity` tạo lại). Breadcrumb: `logBackStackBreadcrumbs` ghi `screen: <tên class của NavKey trên cùng>` mỗi khi đổi, **không** kèm tham số (có thể chứa id). Không gửi dữ liệu cá nhân (username, token, nội dung request).

`LoadState` (trạng thái hiển thị Loading / Content / Error) là kiểu của UI → nằm ở `ui:state` (designsystem.md §2).

## 2. `:core:network` và `:core:connectivity`

Hai module Android library **không tách `api`/`impl`**: phần public là interface / helper, phần cài đặt là `internal` (feature không với tới), Hilt module `internal`. Chỉ `:app` cần phụ thuộc để Hilt gom binding. Nếu sau này có nhiều implementation hoặc cần contract trung lập thì mới tách `:api` (giữ nguyên package, feature chỉ đổi dòng dependency).

### 2.1. `:core:network`

`api(retrofit)` + `api(okhttp)` để module `:business:pokemon:impl` gọi API viết `interface XxxApi` (`@GET`...) và `:debugtool` viết OkHttp `Interceptor`; converter kotlinx-serialization là `implementation`.

```kotlin
package com.khangtm.pokepoke.core.network

/** Base URL do :app cung cấp theo flavor: @Provides @BaseUrl fun provideBaseUrl(): String = BuildConfig.BASE_URL (từ configs/env/config.toml, build.md §4b) */
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class BaseUrl

/** Interceptor bổ sung được phép sửa request / response (header chung, auth). Thứ tự giữa chúng không xác định nên không được phụ thuộc nhau.
 *  :app khai báo @Multibinds Set<Interceptor> với qualifier này. */
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class AppInterceptors

/** Interceptor chỉ quan sát traffic, không sửa (vd. network log của debugtool). Luôn thêm sau mọi @AppInterceptors (nằm trong cùng),
 *  nên thấy từng request đúng như lúc gửi, kể cả lần gửi lại. Cũng có @Multibinds riêng. */
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class NetworkObservers

/** Interceptor tự trả lời thay server (mock của debugtool, T36a). Thêm sau mọi @NetworkObservers (trong cùng nhất), nên header, Bearer và
 *  network log vẫn chạy như thật; request không trả lời thì phải `proceed`. Cũng có @Multibinds riêng; prod: set rỗng. */
@Qualifier @Retention(AnnotationRetention.BINARY) annotation class NetworkMocks

interface ApiServiceFactory {
    fun <T : Any> create(service: Class<T>): T
}
inline fun <reified T : Any> ApiServiceFactory.create(): T = create(T::class.java)

/** Dùng trong Repository gọi Retrofit: dataResultOf({ it.toNetworkDataError(errorCodeParser) }) { api.xxx() }.
 *  SocketTimeoutException → Network.Timeout; IOException khác → Network.NoConnection; HttpException 404 → NotFound;
 *  HttpException khác → Network.Http(code, errorCode): errorCode do `parser` đọc từ tối đa 16 KB đầu của body lỗi (không có body / đọc lỗi / parser ném lỗi → null);
 *  SerializationException, IllegalArgumentException → Network.Parse(e); còn lại → Unexpected(e). */
fun Throwable.toNetworkDataError(parser: HttpErrorCodeParser = HttpErrorCodeParser.None): DataError

/** Hook trung lập: `:core:network` (dùng chung, sẽ publish) không biết format lỗi của backend nào. Repository inject parser của app và gọi
 *  dataResultOf({ it.toNetworkDataError(parser) }) { api.xxx() }. Bản của backend Pokepoke: `BackendErrorCodeParser` (`internal`, `:app`, `...network`,
 *  đọc `{"error":{"code":...}}`, `@Binds HttpErrorCodeParser` trong `BackendNetworkModule` ở `...di.backend`; không đọc `message`). */
fun interface HttpErrorCodeParser {
    fun parse(body: String): String?   // trả null nếu body không có code
    companion object { val None: HttpErrorCodeParser }   // luôn null
}
```

Cài đặt: OkHttpClient (connect 10s, read 15s, các interceptor từ `@AppInterceptors Set<Interceptor>`, rồi `@NetworkObservers Set<Interceptor>`, rồi `@NetworkMocks Set<Interceptor>`, đều là application interceptor), `Json { ignoreUnknownKeys = true; explicitNulls = false; coerceInputValues = true }`, Retrofit (`internal`, sau `ApiServiceFactory(baseUrl, client, json)`) với `asConverterFactory("application/json".toMediaType())`; `:app` (`di/core/NetworkModule`) khai báo `@Multibinds @AppInterceptors abstract fun interceptors(): Set<Interceptor>`, `@Multibinds @NetworkObservers abstract fun observers(): Set<Interceptor>`, `@Multibinds @NetworkMocks abstract fun mocks(): Set<Interceptor>`. Manifest khai báo `INTERNET`.

Header chung (T25a, T35): `:app` đóng góp `ClientHeadersInterceptor` (`@IntoSet @AppInterceptors`, `NetworkHeadersModule`) thêm `Accept-Language` (`en` / `vi`: ngôn ngữ app đang chọn qua `AppCompatDelegate`, theo hệ thống → ngôn ngữ máy, không phải `vi` thì `en`; đọc mỗi request) và `X-Device-Name` (`Build.MANUFACTURER` + `Build.MODEL`, chỉ ASCII in được, ≤ 64 ký tự, rỗng → `Android`), cùng `X-App-Platform: android` và `X-App-Version` = `BuildConfig.VERSION_NAME` (backend api.md §12.2, mọi request kể cả refresh và heartbeat; `426` xử lý ở §12c). `X-Installation-Id` (T36, backend api.md §13) = `InstallationIdProvider` (§12b), `runBlocking` trên thread OkHttp, chỉ request đầu đọc đĩa; đọc lỗi → không có header. `X-Session-Id` (T38, api.md §15) = `UsageSessionIdProvider` (§12f); user tắt chia sẻ dữ liệu → không có header. Mọi request, kể cả `POST v1/auth/google`. `Authorization: Bearer` do `auth:impl` thêm (`BearerInterceptor`, §10, T25c).

testFixtures: `createTestApiServiceFactory(baseUrl: String, interceptors: Set<Interceptor> = emptySet()): ApiServiceFactory` — `ApiServiceFactory` thật, cùng cấu hình Json / OkHttp / Retrofit với production, dùng trong test Repository của `:business:pokemon:impl` với `MockWebServer`: `testImplementation(testFixtures(projects.core.network))`.

### 2.2. `:core:connectivity`

```kotlin
package com.khangtm.pokepoke.core.connectivity

interface NetworkMonitor {
    val isOnline: Flow<Boolean>   // phát trạng thái hiện tại khi collect, rồi mỗi thay đổi
    fun isOnlineNow(): Boolean    // NetworkCapabilities: INTERNET && VALIDATED
}
```

Cài đặt (`internal`): `NetworkMonitorImpl` (`callbackFlow` + `registerDefaultNetworkCallback`), Hilt `@Binds`. Manifest khai báo `ACCESS_NETWORK_STATE`. testFixtures: `FakeNetworkMonitor(var online: Boolean = true)`.

Tách khỏi `:core:network` để module chỉ cần biết trạng thái mạng (vd. sync, banner offline) không kéo theo Retrofit / OkHttp.

## 3. `:core:storage:api`

```kotlin
package com.khangtm.pokepoke.core.storage.api

interface KeyValueStoreFactory {
    /** Mỗi name là một file DataStore riêng ("<name>.preferences_pb"); cùng name trả cùng instance. */
    fun create(name: String): KeyValueStore
    /** Tên các store đang tồn tại trên disk (cho debugtool). */
    fun storeNames(): List<String>
}

interface KeyValueStore {
    val name: String
    fun observeString(key: String): Flow<String?>
    fun observeBoolean(key: String): Flow<Boolean?>
    fun observeLong(key: String): Flow<Long?>
    fun observeInt(key: String): Flow<Int?>
    suspend fun putString(key: String, value: String)
    suspend fun putBoolean(key: String, value: Boolean)
    suspend fun putLong(key: String, value: Long)
    suspend fun putInt(key: String, value: Int)
    suspend fun remove(key: String)
    suspend fun clear()
    fun observeAll(): Flow<Map<String, Any>>
}
```

Core storage / securestorage / Retrofit service / Room DAO là **data source**: được phép ném exception. Chỉ Repository gọi chúng, qua `dataResultOf` / `asDataResult` (layers.md).

Luật cài đặt (impl): mỗi key chỉ giữ một giá trị một kiểu (put kiểu khác thay giá trị cũ); `observeXxx` đọc theo tên key rồi ép kiểu (khác kiểu → `null`); tên store khớp `[A-Za-z0-9_.-]+` và không bắt đầu bằng `secure_`; file ở `filesDir/datastore/<name>.preferences_pb`.

testFixtures: `FakeKeyValueStoreFactory`, `FakeKeyValueStore` (in-memory `MutableStateFlow<Map<String, Any>>`, `hasBeenWritten` — `storeNames()` chỉ trả store đã ghi, `var failWith: Throwable?` → mọi thao tác ném lỗi để test nhánh `Local.*`), `KeyValueStoreContract` (bộ test chung chạy cho fake và impl).

## 4. `:core:securestorage:api`

```kotlin
package com.khangtm.pokepoke.core.securestorage.api

interface SecureStorageFactory {
    fun create(name: String): SecureStorage
    fun storeNames(): List<String>
}

interface SecureStorage {
    val name: String
    suspend fun get(key: String): String?
    fun observe(key: String): Flow<String?>
    suspend fun put(key: String, value: String)
    suspend fun remove(key: String)
    suspend fun clear()
    fun observeKeys(): Flow<Set<String>>
}
```

**impl**: DataStore Preferences file `secure_<name>.preferences_pb`; value lưu = Base64(`aead.encrypt(value.utf8, associatedData = key.utf8)`). `interface AeadProvider { fun aead(): Aead }` (internal trong impl) — bản thật: Tink `AeadConfig.register()`, `AndroidKeysetManager.Builder().withSharedPref(context, "pokepoke_tink_keyset", "pokepoke_tink_prefs").withKeyTemplate(KeyTemplates.get("AES256_GCM")).withMasterKeyUri("android-keystore://pokepoke_master_key").build().keysetHandle`. Unit test (Robolectric không có Android Keystore): `AeadProvider` test tạo keyset cleartext bằng `KeysetHandle.generateNew(KeyTemplates.get("AES256_GCM"))`. `KeyValueStoreFactory.storeNames()` phải **loại** file có tiền tố `secure_`.

testFixtures: `FakeSecureStorageFactory`, `FakeSecureStorage` (`hasBeenWritten`, `var failWith: Throwable?` → mọi thao tác ném lỗi), `SecureStorageContract` (bộ test chung chạy cho fake và impl).

## 5. `:core:navigation`

Một module Android library **không tách `api`/`impl`** (cùng lý do `:core:network`, plan.md §4.3): cài đặt không kéo thêm thư viện nào ngoài Hilt và chỉ có một cài đặt. Contract bên dưới là public; `NavigatorImpl` và Hilt module là `internal`. Feature và `:app` đều `implementation(projects.core.navigation)`.

```kotlin
package com.khangtm.pokepoke.core.navigation

import androidx.navigation3.runtime.NavKey     // api(navigation3-runtime)

/** Key cần đăng nhập. Auth interceptor (feature:auth) xử lý. */
interface RequiresAuth
/** Key hiển thị toàn màn hình: shell ẩn bottom bar / navigation rail. */
interface FullScreen

/** Marker: người dùng đang dở việc, không chen gì lên màn này (tin in-app, T55). */
interface NoInterruption

sealed interface NavRequest {
    data class Push(val key: NavKey) : NavRequest
    data class ReplaceTop(val key: NavKey) : NavRequest   // thay key trên cùng; stack rỗng → như Push
    data class ResetTo(val keys: List<NavKey>) : NavRequest
}

interface Navigator {
    /** Back stack hiện tại (Compose state – đọc trong composition sẽ tự recompose). */
    val backStack: List<NavKey>
    /** Chạy interceptor rồi áp dụng. Không suspend; xử lý tuần tự trong scope nội bộ. */
    fun execute(request: NavRequest)
    /** Pop key trên cùng, không qua interceptor. Trả false nếu chỉ còn ≤ 1 key (activity tự finish). */
    fun goBack(): Boolean
}

sealed interface InterceptResult {
    data object Proceed : InterceptResult
    data class Redirect(val request: NavRequest) : InterceptResult
}

interface NavigationInterceptor {
    /** Nhỏ chạy trước. Onboarding = 0, Auth = 100. */
    val priority: Int
    /** currentStack: stack trước khi áp dụng request. */
    suspend fun intercept(request: NavRequest, currentStack: List<NavKey>): InterceptResult
}

/** Feature đăng ký màn hình của mình (Hilt @IntoSet). */
fun interface EntryProviderInstaller {
    fun install(scope: EntryProviderScope<NavKey>)    // androidx.navigation3.runtime.EntryProviderScope
}

/** Tab cấp cao nhất (Hilt @IntoSet). */
interface TopLevelDestination {
    val key: NavKey
    val order: Int
    @get:StringRes val label: Int
    val icon: ImageVector
    val selectedIcon: ImageVector
    /** T40a. false thì ẩn tab. Phải phát ngay: shell chưa vẽ tab nào khi còn destination chưa trả lời. */
    val isVisible: Flow<Boolean> get() = flowOf(true)
}
```

Luật của `Navigator` (`internal class NavigatorImpl`, `@ActivityRetainedScoped`, package `com.khangtm.pokepoke.core.navigation`, Hilt module ở `...core.navigation.di`):
- Interceptor sắp theo `priority`; chạy lần lượt; **Redirect đầu tiên thắng** và request redirect **không** bị intercept lại (tránh vòng lặp). Request được tiếp tục sau này (vd. sau login) đi qua `execute` lại nên vẫn bị intercept bình thường.
- `execute` xử lý tuần tự bằng `Mutex` trong `CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)` của retained component; `backStack` là `SnapshotStateList`.
- Stack chỉ giữ trong bộ nhớ (sống qua config change / đổi ngôn ngữ). Process death → mở lại từ đầu (chấp nhận).

testFixtures: `FakeNavigator` (ghi lại `requests: List<NavRequest>`, `backCount`, áp dụng request trực tiếp không interceptor), `NavigatorContract` (bộ test chung, chạy cho `FakeNavigator` và `NavigatorImpl`), `TestNavKey(id)`. Module khác dùng `testImplementation(testFixtures(projects.core.navigation))`.

## 6. `:core:deeplink`

Một module Android library **không tách `api`/`impl`** (tiêu chí plan.md §4.3): cài đặt chỉ dùng `java.net.URI` và Android framework (`PackageManager`, `PendingIntent` — vốn đã có trong chữ ký contract) + Hilt, chỉ có một cài đặt. Contract bên dưới là public; `DeepLinkDispatcherImpl`, `DeepLinkIntentFactoryImpl` và Hilt module (`...core.deeplink.di`) là `internal`. Phụ thuộc `api(projects.core.navigation)` (vì `NavRequest` nằm trong chữ ký). Feature, `:app` (và `:debugtool` nếu cần) `implementation(projects.core.deeplink)`.

```kotlin
package com.khangtm.pokepoke.core.deeplink

/** Link đã chuẩn hóa: pokepoke://pokemon/25 và https://pokepoke.com/pokemon/25 → segments ["pokemon","25"]. */
data class DeepLink(val segments: List<String>, val query: Map<String, String>)

/** :app cung cấp theo flavor: DeepLinkConfig(setOf(BuildConfig.DEEPLINK_SCHEME), setOf(BuildConfig.DEEPLINK_HOST)) — build.md §4b, deeplinks.md §1 */
data class DeepLinkConfig(val schemes: Set<String>, val hosts: Set<String>)

/** Feature đăng ký (Hilt @IntoSet). Trả null nếu không khớp. */
fun interface DeepLinkHandler {
    fun handle(link: DeepLink): NavRequest?
}

interface DeepLinkDispatcher {
    /** Parse → handler đầu tiên khớp → navigator.execute(request). Trả false nếu URI không hợp lệ / không handler nào khớp. */
    fun dispatch(uri: String): Boolean
}

/** Pattern dạng "pokemon/{id}". match trả map tham số, hoặc null nếu không khớp (số segment phải bằng nhau). */
class DeepLinkPattern(pattern: String) {
    fun match(link: DeepLink): Map<String, String>?
}

/** PendingIntent mở app với URI (dùng cho push notification / debugtool). */
interface DeepLinkIntentFactory {
    // extras (T38): thêm vào intent, vd. EXTRA_PUSH_TOPIC; cùng requestCode thì thay PendingIntent cũ
    fun pendingIntent(uri: String, requestCode: Int, extras: Map<String, String> = emptyMap()): PendingIntent
}
```

- Parse bằng `java.net.URI` (test được trên JVM). Scheme custom: segments = `[host] + path segments`. Scheme `https`/`http`: host phải thuộc `hosts`, segments = path segments. Segment rỗng bị bỏ; `/` → `[]`.
- `DeepLinkIntentFactory` impl: `packageManager.getLaunchIntentForPackage(packageName)` + `action = VIEW`, `data = uri`, `FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TOP`, `PendingIntent.FLAG_IMMUTABLE or FLAG_UPDATE_CURRENT`.

## 7. `:ui:state` và `:ui:designsystem`

Xem [designsystem.md](designsystem.md) (chữ ký composable dùng chung).

## 8. Core business: `:business:pokemon` — Pokémon

Business nhiều feature cùng dùng — hiện chỉ Pokémon (từ T41c favourite thuộc `:feature:favourite`, §8b). Luật chung: [layers.md](layers.md) §1.1. Cùng hình dạng với một feature (T67): feature chỉ phụ thuộc `:business:pokemon:api`; chỉ `:app` phụ thuộc `:business:pokemon:impl` (để Hilt gom binding). Không tạo thêm module business khác; dữ liệu của một feature nằm trong feature đó.

### 8.1. `:business:pokemon:api` và phần domain của `:impl`

`:api` là **Kotlin/JVM thuần** (build.md §3), không Hilt, package `com.khangtm.pokepoke.business.pokemon.api` (phẳng): model, `PokemonFormat`, use case interface cùng kiểu kết quả. `PokemonRepository` ở `...business.pokemon.impl.domain.repository`, `Impl` của use case ở `impl/domain/usecase/`, Hilt ở `impl/di/`; mọi thứ trong `:impl` là `internal`. Các khối code dưới gộp cho gọn.

```kotlin
package com.khangtm.pokepoke.business.pokemon.api

/** thumbnailUrl: list / grid / favourite / cây tiến hóa; imageUrl (artwork lớn): header Details. Cả hai là URL tuyệt đối do backend trả. */
data class PokemonSummary(val id: Int, val name: String, val imageUrl: String, val thumbnailUrl: String)

data class PokemonDetail(
    val summary: PokemonSummary,
    val heightDecimeters: Int,
    val weightHectograms: Int,
    val baseExperience: Int?,
    val types: List<PokemonType>,           // theo slot
    val abilities: List<PokemonAbility>,    // theo slot
    val stats: List<PokemonStat>,
    val evolutionChain: EvolutionStage,     // gốc của chuỗi
)

data class PokemonAbility(val name: String, val isHidden: Boolean)    // name: key API, vd "overgrow"
data class PokemonStat(val type: StatType, val baseValue: Int)

data class EvolutionStage(
    val pokemon: PokemonSummary,
    val condition: EvolutionCondition?,      // null ở gốc
    val evolvesTo: List<EvolutionStage>,
)
data class EvolutionCondition(val trigger: EvolutionTrigger, val minLevel: Int?, val item: String?)

enum class EvolutionTrigger { LEVEL_UP, USE_ITEM, TRADE, OTHER;
    companion object { fun fromKey(key: String): EvolutionTrigger }   // "level-up","use-item","trade", còn lại OTHER
}

enum class PokemonType(val key: String) {
    NORMAL("normal"), FIRE("fire"), WATER("water"), ELECTRIC("electric"), GRASS("grass"), ICE("ice"),
    FIGHTING("fighting"), POISON("poison"), GROUND("ground"), FLYING("flying"), PSYCHIC("psychic"),
    BUG("bug"), ROCK("rock"), GHOST("ghost"), DRAGON("dragon"), DARK("dark"), STEEL("steel"),
    FAIRY("fairy"), UNKNOWN("unknown");
    companion object { fun fromKey(key: String): PokemonType }        // không khớp → UNKNOWN
}

enum class StatType(val key: String) {
    HP("hp"), ATTACK("attack"), DEFENSE("defense"), SPECIAL_ATTACK("special-attack"),
    SPECIAL_DEFENSE("special-defense"), SPEED("speed"), UNKNOWN("unknown");
    companion object { fun fromKey(key: String): StatType }
}

// PokemonFormat.kt — format hiển thị dữ liệu (không phải text UI)
object PokemonFormat {
    fun displayId(id: Int): String = "#" + id.toString().padStart(4, '0')     // #0025, #1025, #10001
    fun displayName(apiName: String): String   // "mr-mime" → "Mr Mime", "pikachu" → "Pikachu"
}

/**
 * Repository (SSOT): observe* chỉ đọc local, refresh* gọi network rồi lưu (one-shot, layers.md §1.2).
 * Mọi hàm trả DataResult, không ném exception. "Không có dữ liệu" của observe một bản ghi → Failure(DataError.NotFound).
 * Interface ở impl/domain/repository, cài đặt ở impl/data/repository. Không có hàm save* public: cách lưu (luật merge) là việc của data.
 */
interface PokemonRepository {
    /** Các Pokémon có vị trí trong list, sắp theo vị trí, tối đa `limit` (rỗng nếu chưa có). */
    fun observeList(limit: Int): Flow<DataResult<List<PokemonSummary>>>
    /** null = chưa từng lưu trang nào. */
    fun observeTotalCount(): Flow<DataResult<Int?>>
    fun observeDetail(id: Int): Flow<DataResult<PokemonDetail>>
    /** Tìm offline trong storage: query đã chuẩn hóa (trim, lowercase) là một phần của name, hoặc toàn số và bằng id. Sắp theo id, tối đa `limit`, rỗng nếu không có. */
    fun observeSearchLocal(query: String, limit: Int): Flow<DataResult<List<PokemonSummary>>>
    /** Giữ thứ tự của `ids`, bỏ id không có trong storage. */
    fun observeSummaries(ids: List<Int>): Flow<DataResult<List<PokemonSummary>>>

    /** Tải trang [offset, offset + limit) từ API rồi lưu (gán vị trí offset + index, cập nhật totalCount; không đụng detail). */
    suspend fun refreshPage(offset: Int, limit: Int): DataResult<Unit>
    /** query đã chuẩn hóa. Tìm gần đúng trên server: lưu summary của từng kết quả (không đổi vị trí list, không đụng detail), trả id theo thứ tự xếp hạng của server (rỗng = không có). Đọc lại bằng observeSummaries. */
    suspend fun refreshSearch(query: String): DataResult<List<Int>>
    /** Tải detail gộp (một request) rồi lưu summary + detail trong một transaction (không đổi vị trí list). */
    suspend fun refreshDetail(id: Int): DataResult<Unit>
    /** Giữ summary mà nguồn khác đã có (vd. danh sách server của favourite, §8b): không đổi vị trí list, không đụng detail. */
    suspend fun rememberSummaries(summaries: List<PokemonSummary>): DataResult<Unit>
}

const val POKEMON_PAGE_SIZE = 20
const val POKEMON_SEARCH_LIMIT = 20   // backend cho 1..50
data class PageResult(val visibleCount: Int, val isOffline: Boolean, val endReached: Boolean)
sealed interface SearchOutcome {
    data class Found(val items: List<PokemonSummary>, val isOffline: Boolean) : SearchOutcome   // items không rỗng
    data object NotFound : SearchOutcome
}

fun interface ObservePokemonListUseCase { operator fun invoke(limit: Int): Flow<AppResult<List<PokemonSummary>>> }
fun interface LoadPokemonPageUseCase { suspend operator fun invoke(offset: Int): AppResult<PageResult> }
fun interface SearchPokemonUseCase { suspend operator fun invoke(query: String): AppResult<SearchOutcome> }
fun interface ObservePokemonDetailUseCase { operator fun invoke(id: Int): Flow<AppResult<DataSnapshot<PokemonDetail>>> }
/** Summary đã lưu theo `ids`, giữ thứ tự, bỏ id không có (favourite dùng). */
fun interface ObservePokemonSummariesUseCase { operator fun invoke(ids: List<Int>): Flow<AppResult<List<PokemonSummary>>> }
/** Giữ summary mà feature đã có từ server của nó (favourite refresh): không đổi vị trí list, không đụng detail. */
fun interface RememberPokemonSummariesUseCase { suspend operator fun invoke(summaries: List<PokemonSummary>): AppResult<Unit> }
```

Use case (`Impl` chỉ inject `PokemonRepository`). Kiểm tra offline nằm trong `refresh*` của data (trả `Network.NoConnection` ngay) nên use case gọi helper với `isOnline = { true }`:

- `ObservePokemonList(limit)` = `repository.observeList(limit).toAppResult()`.
- `LoadPokemonPage(offset)`: `runNetworkFirst({ true }) { repository.refreshPage(offset, POKEMON_PAGE_SIZE) }`; `target = offset + POKEMON_PAGE_SIZE`; `total` = `repository.observeTotalCount().first()` (Failure → trả Failure); `endReached = total != null && target >= total`:
  - `Fetched` → `Success(PageResult(target, isOffline = false, endReached))`.
  - `Offline` → `repository.observeList(target).first()`: `Success(list)` và `list.size > offset` → `Success(PageResult(target, isOffline = true, endReached))`; `Success` nhưng không có thêm item → `Failure(AppError.NoConnection)`; `Failure(e)` → `Failure(e.toAppError())`.
  - `Failed(e)` → `Failure(e.toAppError())`.
- `SearchPokemon(query)`: `q = query.trim().lowercase()` (rỗng → `Success(NotFound)`); `repository.refreshSearch(q)` (không dùng `runNetworkFirst` vì cần danh sách id):
  - `Success(ids)`: rỗng → `Success(NotFound)`; còn lại `observeSummaries(ids).first()` → `Success(Found(items, isOffline = false))` (đọc ra rỗng → `NotFound`; `Failure(e)` → `Failure(e.toAppError())`).
  - `Failure(Network.NoConnection | Network.Timeout)` (cùng luật `runNetworkFirst`) → `observeSearchLocal(q, POKEMON_SEARCH_LIMIT).first()`: có kết quả → `Success(Found(items, isOffline = true))`; rỗng → `Failure(NoConnection)` (không biết server có hay không); `Failure(e)` → `Failure(e.toAppError())`.
  - `Failure(NotFound)` → `Success(NotFound)`; `Failure(Http(400, "invalid_parameter"))` (query backend không nhận, vd. có dấu cách / ký tự lạ) → `Success(NotFound)`; lỗi khác → `Failure(e.toAppError())`.
- `ObservePokemonDetail(id)` = `networkFirst({ true }, fetch = { repository.refreshDetail(id) }, observe = { repository.observeDetail(id) })`.

testFixtures của `:api`:
- `FakePokemonSummaries` — bản in-memory của hai use case summary (`seed(...)`, `var failWith: AppError?`).
- `PokemonFixtures` (bulbasaur/ivysaur/venusaur, eevee với 8 nhánh, pikachu; URL ảnh giống JSON mẫu thật, host dev).
- Use case là `fun interface` → ViewModel test fake bằng lambda.

`src/test` của `:impl`:
- `FakePokemonRepository` — in-memory, cùng luật merge với data. Có "server" giả do test cấu hình: `serverList: List<PokemonSummary>`, `serverDetails: Map<Int, PokemonDetail>`; `refreshPage` / `refreshDetail` chép từ server giả vào storage giả (detail không có trên server → `Failure(NotFound)`); `refreshSearch` trả `serverSearch[q]` (`Map<String, List<PokemonSummary>>`, có thứ tự xếp hạng) nếu có, không thì các Pokémon đã biết có name chứa `q` / id bằng `q`, và lưu summary; `var refreshError: DataError?` (khác null → mọi `refresh*` trả Failure đó, storage không đổi); `var failWith: DataError?` (khác null → mọi hàm trả Failure); seed storage trực tiếp: `seedList(items, offset, totalCount)`, `seedSummary(summary)`, `seedDetail(detail)`; đếm lời gọi `refreshCalls`.

### 8.2. Phần data của `:business:pokemon:impl` — API, DTO, Room, cài đặt repository

Android library (`pokepoke.android.library` + `pokepoke.hilt` + `pokepoke.room` + `pokepoke.kotlin.serialization`), namespace `com.khangtm.pokepoke.business.pokemon.impl`, ở package `data` (chia tiếp `remote` / `local` / `repository`, layers.md §1.3). **Mọi thứ `internal`**; Hilt module (`impl/di/`) bind `PokemonRepository`, cung cấp `PokemonApi` (`apiServiceFactory.create()`) và `PokemonDatabase` (`@Singleton`). Phụ thuộc: `api(projects.business.pokemon.api)`, `implementation(projects.core.network)`, `implementation(projects.core.connectivity)`; test: `testFixtures(projects.core.network)` (`createTestApiServiceFactory`), `testFixtures(projects.core.connectivity)` (`FakeNetworkMonitor`), MockWebServer, JSON mẫu **thật** lấy từ backend dev (`curl` list / detail 1, 25, 133 / search `pikahcu`, không sửa) trong `src/test/resources/backend_*.json`.


```kotlin
// toàn bộ DTO là internal; hợp đồng: pokepoke-backend docs/api.md §2–§3. Json của :core:network: ignoreUnknownKeys.
internal interface PokemonApi {
    @GET("v1/pokemon") suspend fun list(@Query("offset") offset: Int, @Query("limit") limit: Int): PokemonListDto
    @GET("v1/pokemon/{id}") suspend fun detail(@Path("id") id: Int): PokemonDetailDto
    @GET("v1/pokemon/search") suspend fun search(@Query("q") query: String, @Query("limit") limit: Int): PokemonSearchDto
}
@Serializable data class PokemonItemDto(val id: Int, val name: String, val imageUrl: String, val thumbnailUrl: String)  // `types` bỏ qua
@Serializable data class PokemonListDto(val total: Int, val items: List<PokemonItemDto>)
@Serializable data class PokemonSearchDto(val items: List<PokemonItemDto>)
@Serializable data class PokemonDetailDto(
    val id: Int, val name: String, val imageUrl: String, val thumbnailUrl: String,
    val heightDecimeters: Int, val weightHectograms: Int, val baseExperience: Int? = null,
    val types: List<String>, val abilities: List<AbilityDto>, val stats: List<StatDto>, val evolutionChain: EvolutionNodeDto,
)
@Serializable data class AbilityDto(val name: String, val isHidden: Boolean)
@Serializable data class StatDto(val name: String, val baseValue: Int)
@Serializable data class EvolutionNodeDto(val pokemon: PokemonItemDto, val condition: EvolutionConditionDto? = null, val evolvesTo: List<EvolutionNodeDto> = emptyList())
@Serializable data class EvolutionConditionDto(val trigger: String, val minLevel: Int? = null, val item: String? = null)
```

Mapper:
- `PokemonItemDto` → `PokemonSummary(id, name, imageUrl, thumbnailUrl)` (không còn dựng URL ảnh hay tách id từ URL: `PokemonImageUrls` đã bỏ).
- Detail = **một** request (`api.detail(id)`) trong `refresh(...)`. `types` / `stats[].name` / `abilities[].name` / `condition.trigger` là key PokeAPI: map qua `PokemonType.fromKey` / `StatType.fromKey` / `EvolutionTrigger.fromKey` như cũ (key lạ → `UNKNOWN` / `OTHER`). Cây tiến hóa map đệ quy; `condition` của gốc luôn `null`.
- `refreshSearch(q)`: `api.search(q, POKEMON_SEARCH_LIMIT)` → `dao.saveSummaries(...)` (một transaction, không đổi vị trí list, không đụng detail) → trả id theo thứ tự server. Offline → `Network.NoConnection` ngay.

`internal class PokemonRepositoryImpl(api, dao, networkMonitor, @IoDispatcher)`:
- `refresh*`: `networkMonitor.isOnlineNow() == false` → `Failure(Network.NoConnection)` ngay, không gọi API (không chờ timeout); còn lại = `dataResultOf({ it.toNetworkDataError(errorCodeParser) }) { api… → map }.flatMap { dataResultOf({ DataError.Local.Write(it) }) { dao.save…(it) } }`: lỗi network / map → `Network.*` / `NotFound`, storage không đổi; lỗi ghi → `Local.Write`.
- `observe*` = Flow của DAO bọc `asDataResult { DataError.Local.Read(it) }` (Flow tạo lười trong `flow { emitAll(...) }`, decisions.md T13); `observeDetail` map `null` → `Failure(NotFound)`.
- DAO (`abstract class`) có `saveList(items, offset, totalCount)`, `saveSummary(...)`, `saveSummaries(items)`, `saveDetail(detail)` (đều `@Transaction`), `observeSearch(query, id, limit)` (`instr(name, :query) > 0 OR id = :id ORDER BY id`, dùng `instr` thay `LIKE` để `%` / `_` là ký tự thường) — luật merge bên dưới.

Room `PokemonDatabase` (`pokemon.db`, version 2 — T25b thêm `thumbnail_url`; schema xuất ở `business/pokemon/impl/schemas/`, `fallbackToDestructiveMigration(dropAllTables = true)` vì là cache):

| Bảng | Cột |
|---|---|
| `pokemon` | `id` INT PK, `name` TEXT, `image_url` TEXT, `thumbnail_url` TEXT, `list_position` INT NULL (index), index `name` |
| `pokemon_detail` | `pokemon_id` INT PK, `height` INT, `weight` INT, `base_experience` INT NULL, `types_json`, `abilities_json`, `stats_json`, `evolution_json` TEXT, `updated_at` INT |
| `list_meta` | `id` INT PK (luôn 0), `total_count` INT |

- JSON column dùng `@Serializable` record **internal** (không gắn `@Serializable` lên business model).
- `saveList` trong transaction: với mỗi item → `INSERT OR IGNORE` + `UPDATE name, image_url, thumbnail_url`; `UPDATE pokemon SET list_position = NULL WHERE list_position = :pos AND id != :id`; `UPDATE pokemon SET list_position = :pos WHERE id = :id`; upsert `list_meta`.
- `saveSummary` không đổi `list_position`, không đụng detail; `saveDetail` = `saveSummary(detail.summary)` + upsert detail, không đổi vị trí.

## 8b. Favourite (`:feature:favourite:api` / `:impl`, từ T41c)

Favourite là dữ liệu của `:feature:favourite`, dùng `PokemonSummary` của §8. Chặn khi chưa login, tải lại sau login và xóa khi logout cũng do feature này lo (§11). **Nguồn sự thật = server** (backend `docs/api.md` §6), Room `FavouriteDatabase` chỉ là cache của nó (T25d). Module khác chỉ thấy `:feature:favourite:api`.

### 8b.1. `:api` và `impl/domain`

`:api` chỉ có `FavouriteNavKey` và hai use case Details cần: `ObserveIsFavouriteUseCase`, `ToggleFavouriteUseCase`. Còn lại `internal` trong `:impl` (`domain/{model,usecase,repository}/`); use case `Impl` + binding Hilt ở `impl/di/`.

```kotlin
// com.khangtm.pokepoke.feature.favourite.api (public)
fun interface ObserveIsFavouriteUseCase { operator fun invoke(pokemonId: Int): Flow<AppResult<Boolean>> }
/** Success(trạng thái SAU khi toggle: true = vừa thêm). Đi qua server: `409 favourite_limit_reached` → `Failure(Server(409, "favourite_limit_reached"))`, offline → `Failure(NoConnection)`. */
fun interface ToggleFavouriteUseCase { suspend operator fun invoke(pokemonId: Int): AppResult<Boolean> }

// com.khangtm.pokepoke.feature.favourite.impl.domain (internal)
data class FavouriteEntry(val pokemonId: Int, val addedAtEpochMillis: Long)
data class FavouritePokemon(val pokemon: PokemonSummary, val addedAtEpochMillis: Long)

/** Cài đặt ở impl/data/repository. Mọi hàm trả DataResult. observe* đọc cache; refresh / toggle / remove đi qua server. */
interface FavouriteRepository {
    fun observeFavourites(): Flow<DataResult<List<FavouriteEntry>>>     // mới thêm trước
    fun observeIsFavourite(pokemonId: Int): Flow<DataResult<Boolean>>
    suspend fun refresh(): DataResult<Unit>                              // GET v1/me/favourites → thay cả bảng cache (+ lưu summary vào cache Pokémon); offline → Failure(Network.NoConnection) ngay
    suspend fun toggle(pokemonId: Int): DataResult<Boolean>              // lạc quan: offline → Failure(NoConnection) không đổi gì; ghi cache → PUT / DELETE; lỗi → hoàn tác cache + Failure. Trả trạng thái mới (true = vừa thêm)
    suspend fun remove(pokemonId: Int): DataResult<Unit>                 // cùng luật toggle (DELETE)
    suspend fun clear(): DataResult<Unit>                                // chỉ cache (logout / 401), server giữ nguyên
}

/** observeFavourites() flatMapLatest PokemonRepository.observeSummaries(ids) → ghép addedAt, giữ thứ tự mới nhất trước, bỏ id không có summary. Failure ở bất kỳ bước nào → Failure. */
fun interface ObserveFavouritePokemonUseCase { operator fun invoke(): Flow<AppResult<List<FavouritePokemon>>> }
/** Kéo danh sách favourite của user từ server về cache (`FavouriteRepository.refresh`). */
fun interface RefreshFavouritesUseCase { suspend operator fun invoke(): AppResult<Unit> }
fun interface RemoveFavouriteUseCase { suspend operator fun invoke(pokemonId: Int): AppResult<Unit> }
fun interface ClearFavouritesUseCase { suspend operator fun invoke(): AppResult<Unit> }
```

Fake: `:feature:favourite:api` testFixtures `FakeFavourites` (một trạng thái chung `ids`, `failWith: AppError?`, lộ hai use case public dạng property `observeIsFavourite`, `toggle` — một class không implement được hai `fun interface` vì `invoke` trùng chữ ký trên JVM; test truyền `fake.toggle`). Trong `src/test` của impl: `FakeFavouriteUseCases` (thêm `observeFavouritePokemon`, `refresh` + `refreshCount`, `remove`, `clear`, `summaries`) và `FakeFavouriteRepository` (in-memory, cùng luật, `var failWith: DataError?`, `var serverFavourites` mà `refresh()` chép vào kho, `refreshCount`).

### 8b.2. `impl/data`

Mọi thứ `internal` (`impl/data/{remote,local,repository}/`); Hilt (`impl/di/`) bind `FavouriteRepository` (`@Singleton`: khoá đồng bộ, refresh dùng chung và bộ đếm phiên chỉ đúng khi mọi nơi dùng cùng một instance), cung cấp `FavouriteApi` và `FavouriteDatabase` (`@Singleton`). DTO Pokémon của API favourite là `FavouritePokemonDto` riêng (không dùng DTO của `:business:pokemon:impl`); parser mã lỗi là binding `HttpErrorCodeParser` chung.

- `FavouriteApi` (Retrofit): `GET v1/me/favourites` → `FavouriteListDto(items: [{ pokemon: FavouritePokemonDto, addedAt: ISO-8601 }])`, `PUT` / `DELETE v1/me/favourites/{pokemonId}` → `204` (idempotent). Cần Bearer (interceptor của auth, §10); lỗi qua `toNetworkDataError(HttpErrorCodeParser)`; `addedAt` không đọc được → `Network.Parse`.
- Room `FavouriteDatabase` (`favourite.db`, bảng `favourite(pokemon_id INT PK, added_at INT)`, `exportSchema = true`, **không** destructive migration) = **cache** của server nhưng vẫn giữ luật không destructive (offline sau khi cập nhật app vẫn thấy favourite; T27). Schema giữ version 1.
- **Luật tăng `version` của `FavouriteDatabase`** (T27; test `RoomMigrationTest`): cùng một commit phải có (1) file schema mới ở `feature/favourite/impl/schemas/<DB>/<version>.json`, (2) `Migration` thêm vào `FAVOURITE_MIGRATIONS` (hoặc `AutoMigration`), (3) nhánh seed dữ liệu cho version cũ trong `seedFavourite` của test. Test lặp mọi version từ 1 tới `FavouriteDatabase.VERSION`: tạo DB cũ bằng `MigrationTestHelper` (Robolectric, schema nằm trong assets của test), `runMigrationsAndValidate` rồi mở bằng `buildFavouriteDatabase` (cùng `FAVOURITE_MIGRATIONS` với app) và đọc lại dữ liệu; `seedFavourite` ném lỗi nếu thiếu nhánh nên quên (3) thì test đỏ. Test bảo vệ (mỗi DB một `RoomMigrationTest` cạnh nó): có schema cho version hiện tại; mở file mới hơn app không bị xoá dữ liệu (không `fallbackToDestructiveMigration`). `PokemonDatabase` là cache nên không cần test mỗi lần đổi schema (test chỉ kiểm tra DB version cũ mở được và bị xoá).
- `refresh()` (T25f): lời gọi đến khi một refresh đang chạy **chờ và dùng chung kết quả** của nó (không gọi `GET` lần nữa; chạy `NonCancellable` để người gọi rời đi không làm hỏng người chờ); xong rồi lời gọi sau mới gọi lại. Mỗi lần chạy: offline (`NetworkMonitor`) → `Network.NoConnection` ngay; `GET` → `PokemonRepository.rememberSummaries` (summary của từng favourite vào cache Pokémon: không đổi vị trí list, không đụng detail) rồi `FavouriteDao.replaceAll` (bảng thay bằng danh sách server, `added_at` của server). Hai DB nên hai transaction, summary trước.
- `toggle` / `remove`: offline → `NoConnection` ngay, không đổi gì. Online: ghi cache (UI đổi ngay) → `PUT` / `DELETE` → lỗi thì hoàn tác cache (khôi phục `added_at` cũ khi bỏ favourite) và trả `Failure`; riêng `401` không hoàn tác (đăng xuất cục bộ của §10 sẽ xóa cache). Chạy `NonCancellable` (đã ghi cache thì phải gửi hoặc hoàn tác) và tuần tự với `refresh` bằng một `Mutex` (refresh không ghi đè thay đổi đang trên đường tới server). `clear()` cũng lấy `Mutex` này để một refresh đang bay không ghi lại dữ liệu sau khi logout đã xóa; ngoài ra `clear()` tăng một bộ đếm phiên và refresh bắt đầu trước đó không ghi gì nếu bộ đếm đã đổi. Không có hàng đợi offline.
- `added_at` tạm = `System.currentTimeMillis()` lúc thêm (lạc quan); lần `refresh` sau thay bằng giá trị server. Đọc bọc `asDataResult { Local.Read }`, ghi bọc `dataResultOf({ Local.Write })`.
- Mọi lệnh ghi của DAO (cả DAO Pokémon của `:business:pokemon:impl`) là `@Transaction`: trên DB đã đóng, query suspend thường của Room ném `CancellationException` (bị `dataResultOf` ném lại, không thành `Local.Write`), còn transaction ném `IllegalStateException` → `Local.Write` (decisions.md T13b).

## Quy tắc `:feature:*:api`

`:api` của feature chỉ được chứa:

1. `NavKey` (để module khác navigate tới).
2. **Use case interface** — chỉ khi có module khác thực sự cần.
3. Model / enum mà chữ ký use case cần (vd. `AuthState`, `Session`).
4. Extension point để module khác đóng góp vào (vd. `SessionCleaner`).

Repository, DAO, DTO, use case nội bộ, ViewModel luôn `internal` trong `:impl`. Thêm use case vào api = thay đổi contract → ghi `docs/decisions.md`.

Model, repository interface và use case của Pokémon **không** đặt ở `:feature:*:api` mà ở `:business:pokemon` (§8). Feature có dữ liệu riêng (favourite, auth, credit, quiz, heartbeat, onboarding, push...) tự giữ trong `:impl`: repository interface ở `impl/domain/repository/`, cài đặt ở `impl/data/repository/`; feature khác chỉ dùng qua use case interface ở `:api`. Thư mục con của `data/`, `domain/`, `presentation/` trong các mục dưới theo layers.md §1.3.

Use case luôn trả `AppResult<T>` (suspend) hoặc `Flow<AppResult<T>>` (observe) — luật đầy đủ ở [layers.md](layers.md).

## 9. `:feature:onboarding:api`

```kotlin
package com.khangtm.pokepoke.feature.onboarding.api

data class OnboardingNavKey(val pending: NavRequest) : NavKey, FullScreen
```

Không module nào khác cần đọc trạng thái onboarding → api **chỉ có key**.

impl (`internal`; `OnboardingRepository` ở `domain/repository/`, `OnboardingRepositoryImpl` ở `data/repository/`):

```kotlin
internal interface OnboardingRepository {            // KeyValueStoreFactory.create("onboarding"), key "completed"
    fun observeCompleted(): Flow<DataResult<Boolean>>   // chưa có key → false
    suspend fun markCompleted(): DataResult<Unit>
}
internal fun interface IsOnboardingCompletedUseCase { suspend operator fun invoke(): AppResult<Boolean> }  // observeCompleted().first()
internal fun interface CompleteOnboardingUseCase { suspend operator fun invoke(): AppResult<Unit> }
```

Interceptor priority 0: request không chứa `OnboardingNavKey` → `isOnboardingCompleted()`: `Success(false)` → `Redirect(ResetTo(listOf(OnboardingNavKey(pending = request))))`; `Success(true)` hoặc `Failure` → `Proceed` (lỗi storage không được chặn app). Xong onboarding → `completeOnboarding()` → `navigator.execute(pending)` (kể cả khi Failure; lần mở sau sẽ thấy onboarding lại).

## 10. `:feature:auth:api`

```kotlin
package com.khangtm.pokepoke.feature.auth.api

/** pending: request tiếp tục sau khi đăng nhập thành công; null → chỉ đóng màn login. */
data class LoginNavKey(val pending: NavRequest? = null) : NavKey, FullScreen

/** Tài khoản đang đăng nhập (`User` của backend) và thời điểm máy này đăng nhập. Không chứa token. */
data class Session(val userId: String, val email: String, val displayName: String, val loggedInAtEpochMillis: Long)

sealed interface AuthState {
    data object LoggedOut : AuthState
    data class LoggedIn(val session: Session) : AuthState
}

/** Dùng bởi favourite, me (và interceptor của auth). Phát lại mỗi khi login / logout. */
fun interface ObserveAuthStateUseCase { operator fun invoke(): Flow<AppResult<AuthState>> }

/**
 * Dùng bởi me. Gọi `POST v1/auth/logout` (lỗi / offline bỏ qua), rồi xóa session + gọi mọi SessionCleaner.
 * Xóa session trước; dù bước nào lỗi vẫn chạy hết các bước còn lại; trả Failure(lỗi đầu tiên) nếu có (lỗi của API logout không tính).
 */
fun interface LogoutUseCase { suspend operator fun invoke(): AppResult<Unit> }

/** Một thiết bị đang đăng nhập (`GET v1/me/sessions`, T25e). Thời gian là epoch ms. `isCurrent` = phiên của máy này (không có nút "Sign out"). */
data class DeviceSession(val id: String, val deviceName: String, val createdAtEpochMillis: Long, val lastUsedAtEpochMillis: Long, val isCurrent: Boolean)

/** Dùng bởi tab Me khi tab Me chuyển sang "đã đăng nhập": `GET v1/me` rồi thay `displayName` / `email` đã lưu. Failure (offline, lỗi server) giữ dữ liệu đã lưu; người gọi bỏ qua. */
fun interface RefreshAccountUseCase { suspend operator fun invoke(): AppResult<Unit> }

/** Dùng bởi màn Sessions (me). `GET v1/me/sessions`; phiên của máy này đứng đầu, rồi phiên dùng gần nhất. */
fun interface GetSessionsUseCase { suspend operator fun invoke(): AppResult<List<DeviceSession>> }

/** Dùng bởi màn Sessions. `DELETE v1/me/sessions/{id}`; `404 not_found` (phiên đã mất) cũng là `Success`. */
fun interface RevokeSessionUseCase { suspend operator fun invoke(sessionId: String): AppResult<Unit> }

/** Extension point: module khác đăng ký (Hilt @IntoSet) để dọn dữ liệu của user khi logout (và khi backend trả 401). */
fun interface SessionCleaner { suspend fun clear(): AppResult<Unit> }

/**
 * Extension point (T56): việc cần phiên đăng nhập và phải xong TRƯỚC khi gọi API logout (push gỡ token). `LogoutUseCaseImpl` chạy
 * mọi action cùng lúc, tối đa 2 giây cho cả nhóm, bỏ qua lỗi. Phiên mất do 401 / bị thu hồi không chạy qua đây (chỉ SessionCleaner).
 */
fun interface BeforeLogoutAction { suspend fun beforeLogout(): AppResult<Unit> }

/**
 * Extension point (T25d), ngược của SessionCleaner: module khác đăng ký (Hilt @IntoSet) để tải dữ liệu của user ngay sau khi
 * đăng nhập thành công (favourite đóng góp một cái gọi `RefreshFavouritesUseCase`). Login **không chờ** (T25f): `LoginUseCaseImpl` chạy từng
 * initializer trên `@ApplicationScope` rồi trả `LoggedIn` ngay; `Failure` / ngoại lệ bị bỏ qua, dữ liệu được tải lại khi cần.
 */
fun interface SessionInitializer { suspend fun onLoggedIn(): AppResult<Unit> }

/**
 * T30: `:app` gọi một lần trong `Application.onCreate`. Xóa phiên của bản app cũ (chỉ có `token`) mà backend không còn nhận.
 * Trả về ngay, việc chạy nền trên `@ApplicationScope` + `@IoDispatcher`.
 */
fun interface SessionStartup { fun start() }
```

impl (`internal`, trừ phần Google ghi rõ bên dưới; `AuthRepository` ở `domain/repository/`, `AuthRepositoryImpl` ở `data/repository/`):

```kotlin
internal interface AuthRepository {                  // SecureStorageFactory.create("auth"): access_token(+_expires_at), refresh_token(+_expires_at), user_id, email, display_name, logged_in_at
    fun observeSession(): Flow<DataResult<Session?>>  // null = chưa login (thiếu refresh_token hoặc khóa user nào → null)
    suspend fun loginWithGoogle(idToken: String): DataResult<Session>   // POST v1/auth/google → lưu → Session (loggedInAt = core Clock)
    suspend fun logout(): DataResult<Unit>            // POST v1/auth/logout {refreshToken} (204); không có refresh token thì không gọi; không đụng session cục bộ
    suspend fun clearSession(): DataResult<Unit>      // xóa storage + cache token trong bộ nhớ
    suspend fun clearExpiredSession(): DataResult<Boolean>  // như trên nhưng false (không xóa gì) nếu đã có phiên mới đăng nhập
    suspend fun clearLegacySession(): DataResult<Boolean>   // còn khóa `token` cũ và không có refresh_token → xóa, true
    suspend fun refreshAccount(): DataResult<Unit>    // GET v1/me → ghi email / display_name nếu user_id đang lưu vẫn là user của câu trả lời (đã logout / đổi tài khoản giữa chừng thì không ghi gì)
    suspend fun getSessions(): DataResult<List<DeviceSession>>   // GET v1/me/sessions; thời gian ISO-8601 sai → Network.Parse
    suspend fun revokeSession(sessionId: String): DataResult<Unit>   // DELETE v1/me/sessions/{id}; 404 → DataError.NotFound
}

/** Kết quả nghiệp vụ (layers.md §3): nằm trong Success. Failure chỉ khi lỗi kỹ thuật (mạng, server, storage). */
internal sealed interface LoginOutcome {
    data class LoggedIn(val session: Session) : LoginOutcome
    data object InvalidGoogleToken : LoginOutcome       // 401 invalid_google_token
}
internal fun interface LoginUseCase { suspend operator fun invoke(idToken: String): AppResult<LoginOutcome> }
/** Xóa session trên máy (không gọi API): session → từng SessionCleaner; dùng bởi logout. */
internal fun interface ClearSessionLocallyUseCase { suspend operator fun invoke(): AppResult<Unit> }
/** Phiên bị server kết thúc (401 / refresh 401): như trên nhưng không làm gì nếu user đã đăng nhập lại. */
internal fun interface ClearExpiredSessionUseCase { suspend operator fun invoke(): AppResult<Unit> }
/** Nâng cấp app: `clearLegacySession()` true → chạy mọi cleaner một lần; không gọi API. */
internal fun interface DiscardLegacySessionUseCase { suspend operator fun invoke(): AppResult<Unit> }
```

- `AuthApi` (Retrofit, `internal`): `POST v1/auth/google {idToken}` → `LoginResult`, `POST v1/auth/refresh {refreshToken}` → `{session}` (`Call`, chạy đồng bộ), `POST v1/auth/logout {refreshToken}` → `204`, `GET v1/me` → `User`, `GET v1/me/sessions` → `{items}`, `DELETE v1/me/sessions/{id}` → `204` (T25e). DTO theo api.md §2 (`LoginResultDto(status, session?, user?)`, `SessionDto(accessToken, accessTokenExpiresAt, refreshToken, refreshTokenExpiresAt)`).
- `loginWithGoogle`: lỗi đi qua `toNetworkDataError(HttpErrorCodeParser)` (parser do `:app` bind, `auth:impl` chỉ inject interface của `:core:network`). `status != "authenticated"` (hoặc thiếu `session` / `user`) → `Network.Parse` → `AppError.Unknown` (api.md §8: Phase 2 có thể trả `mfa_required`). Thứ tự ghi: xóa khóa cũ `token` / `expires_at`, rồi `refresh_token`, `refresh_token_expires_at`, `access_token`, `access_token_expires_at`, `email`, `display_name`, `logged_in_at`, `user_id` (cuối cùng, để observer không thấy session nửa vời), rồi cập nhật cache token. Mọi lệnh ghi token (login, refresh, xóa phiên) giữ chung `SessionTokenCache.writeLock`.
- `LoginUseCaseImpl(repository, initializers: Set<@JvmSuppressWildcards SessionInitializer>)`: `Failure(Network.Http(401, "invalid_google_token"))` → `Success(InvalidGoogleToken)`; Failure khác → `Failure(e.toAppError())`; Success(session) → `launch` từng `SessionInitializer.onLoggedIn()` trên `@ApplicationScope` (session đã lưu nên request của chúng mang Bearer mới; kết quả bỏ qua; **không chờ**, initializer treo không làm treo login) rồi trả ngay `Success(LoggedIn(session))`. Initializer không chạy khi login lỗi.
- `ObserveAuthStateUseCaseImpl`: `observeSession().toAppResult().map { r -> r.map { it?.let(AuthState::LoggedIn) ?: AuthState.LoggedOut } }`.
- `ClearSessionLocallyUseCaseImpl(repository, cleaners: Set<@JvmSuppressWildcards SessionCleaner>)`: `clearSession()` trước, rồi từng cleaner; trả lỗi đầu tiên. `LogoutUseCaseImpl(repository, clearSessionLocally, beforeLogout: Set<BeforeLogoutAction>)`: các `BeforeLogoutAction` (≤ 2 giây), rồi `repository.logout()` (đọc refresh token trước khi xóa cục bộ; kết quả bỏ qua) rồi `clearSessionLocally()`.
- **Bearer, refresh và 401** (`BearerInterceptor`, OkHttp, đóng góp `@IntoSet @AppInterceptors`): đọc cặp token từ `SessionTokenCache` (singleton, bộ nhớ; nạp từ secure storage lần đầu cần; login / refresh / xóa phiên cập nhật) và thêm `Authorization: Bearer <accessToken>`. Request đánh dấu `X-Skip-Auth` (hằng `SKIP_AUTH_HEADER` của `auth:api` từ T38; `POST v1/auth/google`, `refresh`, `logout`, và sự kiện không được gắn user, §12f) không mang token, không qua luật 401; header bị bỏ trước khi gửi. Request không có token và `401` của `v1/heartbeat`: không làm gì (không refresh, không đăng xuất). Với `401` của request có token, đọc `error.code` bằng `peekBody` + `HttpErrorCodeParser`:
  - `token_expired` → `SessionRefresher.refresh` (một luồng một lúc; `Call.execute()` trên thread của request đang giữ lock, không chiếm slot dispatcher và không bị hủy theo request gốc). Access token trong cache đã khác (cùng phiên) → chỉ gửi lại. Phiên đã đổi (logout / đăng nhập khác) → trả `401` gốc, không ghi gì. Refresh `200` → cập nhật cache rồi storage (ghi storage lỗi vẫn dùng cặp mới trong bộ nhớ) → gửi lại đúng một lần. Refresh `401` và refresh token đã dùng vẫn là hiện tại → xóa phiên + mọi cleaner một lần, trả `401` gốc. Refresh lỗi mạng / `5xx` / `429` / `400` / body không đọc được → giữ phiên, request gốc ném `IOException` (repository thấy `NoConnection`); các request đang chờ lượt refresh đó thất bại cùng, không tự refresh lại; request sau thử lại.
  - code khác / không đọc được → nếu access token đó vẫn là hiện tại thì xóa phiên + cleaner một lần (`@ApplicationScope.launch { ClearExpiredSessionUseCase() }`), trả `401`.
  - Request gửi lại: `401 token_expired` → trả về, không refresh lần hai, không đăng xuất; `401` khác → xóa phiên như trên.
  Màn đang mở giữ nguyên; thao tác cần login sau đó đi qua `AuthInterceptor` và hỏi login lại. Không refresh chủ động, không giải mã JWT.
- Interceptor điều hướng priority 100: chỉ xét khi request có key `RequiresAuth`; `observeAuthState().first()`: `Success(LoggedIn)` → `Proceed`; `Success(LoggedOut)` hoặc `Failure` → redirect:
  - `Push(k)`/`ReplaceTop(k)` → `Redirect(Push(LoginNavKey(pending = request)))`.
  - `ResetTo(keys)` có key `RequiresAuth` đầu tiên tại vị trí `i` → `Redirect(ResetTo(keys.take(i) + LoginNavKey(pending = request)))`.
- Login thành công: `navigator.goBack()` (bỏ LoginNavKey) rồi `pending?.let(navigator::execute)`.
- **Lấy Google ID token** (Credential Manager cần `Activity`, ViewModel không được biết `Context`): trong `auth:impl`, package `google`, **public** (phần còn lại của module `internal`) để e2e của `:app` thay bằng fake:

```kotlin
package com.khangtm.pokepoke.feature.auth.impl.google

@Qualifier annotation class GoogleWebClientId          // :app cung cấp = BuildConfig.GOOGLE_WEB_CLIENT_ID (configs/env, build.md §4b)

sealed interface GoogleIdTokenResult {
    data class Token(val idToken: String) : GoogleIdTokenResult
    data object Cancelled : GoogleIdTokenResult        // GetCredentialCancellationException
    data object NoAccount : GoogleIdTokenResult        // NoCredentialException
    data object Failed : GoogleIdTokenResult           // GetCredentialException khác, GoogleIdTokenParsingException, credential lạ
}
interface GoogleIdTokenSource { suspend fun request(activity: Activity): GoogleIdTokenResult }   // không ném lỗi
```

  Bản thật `CredentialManagerGoogleIdTokenSource(webClientId)`: `GetGoogleIdOption(serverClientId = webClientId, filterByAuthorizedAccounts = false)` → `CredentialManager.create(activity).getCredential(activity, request)` (mọi tài khoản Google trên máy được đề nghị, kể cả tài khoản chưa từng vào app). Hilt module công khai `GoogleIdTokenModule` (`@Provides @Singleton GoogleIdTokenSource`). `LoginRoute` lấy source bằng Hilt EntryPoint (`LoginEntryPoint`), gọi `request(LocalActivity.current)` khi nhận action `GoogleClicked` rồi đưa kết quả vào ViewModel bằng `GoogleTokenReceived(idToken)` / `GoogleCancelled` / `GoogleNoAccount` / `GoogleFailed` (screens.md §3). Test e2e thay `GoogleIdTokenModule` bằng module fake (`@TestInstallIn`).
- testFixtures (`auth:api`): `FakeAuthSession` implement `ObserveAuthStateUseCase` + `LogoutUseCase`: `val state = MutableStateFlow<AppResult<AuthState>>(Success(LoggedOut))`, `var logoutResult: AppResult<Unit> = Success(Unit)`, `var logoutCount = 0`; logout thành công → `state = Success(LoggedOut)`.

## 11. `:feature:home:api`, `:feature:favourite:api`, `:feature:me:api`, `:feature:details:api`

```kotlin
package com.khangtm.pokepoke.feature.home.api
data object HomeNavKey : NavKey

package com.khangtm.pokepoke.feature.favourite.api
data object FavouriteNavKey : NavKey

package com.khangtm.pokepoke.feature.me.api
data object MeNavKey : NavKey
/** T25e: thiết bị đã đăng nhập, push trên tab Me (không FullScreen, thanh tab còn). */
data object SessionsNavKey : NavKey, RequiresAuth

package com.khangtm.pokepoke.feature.details.api
data class DetailsNavKey(val pokemonId: Int) : NavKey, RequiresAuth
```

`:feature:favourite:api` còn có `ObserveIsFavouriteUseCase`, `ToggleFavouriteUseCase` (§8b.1). favourite impl (`internal`) — dữ liệu ở §8b; phần ghép với đăng nhập:

```kotlin
internal sealed interface FavouriteState {
    data object LoggedOut : FavouriteState
    data class Items(val items: List<FavouritePokemon>) : FavouriteState
}
/** ObserveAuthStateUseCase() flatMapLatest: LoggedOut → Success(LoggedOut); LoggedIn → ObserveFavouritePokemonUseCase() → Items. Failure ở bất kỳ bước nào → Failure. */
internal fun interface ObserveFavouriteStateUseCase { operator fun invoke(): Flow<AppResult<FavouriteState>> }
```

- ViewModel dùng `ObserveFavouriteStateUseCase` + `RefreshFavouritesUseCase`, `RemoveFavouriteUseCase` (đều `internal`).
- `FavouriteSessionCleaner : SessionCleaner` (internal) = `ClearFavouritesUseCase()`; `FavouriteSessionInitializer : SessionInitializer` (internal) = `RefreshFavouritesUseCase()` (favourite của server về máy ngay sau login).
- Details dùng `ObserveIsFavouriteUseCase` / `ToggleFavouriteUseCase` của `:feature:favourite:api` (không phụ thuộc `:impl`); test bằng `FakeFavourites` (testFixtures của `:api`).

## 12. `:feature:main:api`

Extension point của khung app (T26); `main:impl` cung cấp `MainShell` cho `:app` (xem screens.md §1.2) và `@Multibinds Set<ShellEffect>`:

```kotlin
package com.khangtm.pokepoke.feature.main.api
/** Hành vi gắn vào khung app (Hilt @IntoSet), không vẽ gì riêng. `MainShell` gọi mọi effect. */
interface ShellEffect {
    @Composable fun Content(isNavigationBarVisible: Boolean)   // true khi thanh tab / rail đang hiện
}
```

`ShellEffect` là `interface` thường, không `fun interface`: SAM-lambda của hàm `@Composable` không được trình biên dịch Compose hỗ trợ. Module api áp plugin compiler `kotlin-compose` (không có màn hình nên không dùng convention plugin Compose).

`ShellOverlay` (T43): thứ nổi trên màn hình của app; `MainShell` vẽ ở góc dưới phải của content (trên thanh tab, cạnh rail, tránh system bar), `@Multibinds Set<ShellOverlay>`.

```kotlin
interface ShellOverlay {
    @Composable fun Content(isNavigationBarVisible: Boolean)
}
```

Shell đo chiều cao các overlay chiếm và phát qua `LocalShellOverlayPadding` (`:ui:designsystem`, mặc định 0): danh sách của tab gốc cộng vào khoảng cuối, snackbar nằm trên nó. Vì vậy overlay **giữ nguyên chỗ** khi chỉ ẩn tạm (màn khác ở trên, bàn phím mở) và **không vẽ gì** khi không dùng (cờ tắt).

`ShellCover` (`:feature:main:api`, T55) là phần phủ **cả khung app, gồm thanh điều hướng**: `interface ShellCover { @Composable fun Content() }`, `@IntoSet`; được cho trọn màn, không dùng thì không vẽ gì.

## 12a. `:feature:pushnotification:api` (T26)

```kotlin
package com.khangtm.pokepoke.feature.pushnotification.api
/** `:app` cung cấp từ `BuildConfig.PUSH_TOPIC` (configs/env/config.toml): `random-pokemon-dev` / `-qa` / `-stg` / `-prod`. */
data class PushNotificationConfig(val topic: String)
/** Đăng ký topic của PushNotificationConfig. `:app` gọi trong `PokePokeApplication.onCreate()` mỗi lần mở app (FCM tự xếp hàng / thử lại). */
fun interface PushNotificationTopicSubscriber { fun subscribe() }
/** T38. Extra của intent khi bấm notification: topic FCM của push đó. */
const val EXTRA_PUSH_TOPIC = "com.khangtm.pokepoke.extra.PUSH_TOPIC"
/** T56. Token FCM của bản cài; null = chưa có. Không bao giờ log / hiện. */
fun interface PushTokenSource { suspend fun current(): String? }
/** T56. Extra của intent khi bấm push CRM: messageId và user đang đăng nhập lúc push tới. */
const val EXTRA_CRM_MESSAGE_ID = "com.khangtm.pokepoke.extra.CRM_MESSAGE_ID"
const val EXTRA_CRM_USER_ID = "com.khangtm.pokepoke.extra.CRM_USER_ID"
/** T56. Ghi `push_opened {messageId}` một lần, chỉ khi user đó vẫn đang đăng nhập. `MainActivity` gọi. */
fun interface RecordCrmPushOpenedUseCase { suspend operator fun invoke(messageId: String, recipientUserId: String): AppResult<Unit> }
```

**Token theo user và push CRM (T56, `:impl`):**
- `PUT v1/me/devices/{installationId}/push-token`: sau mỗi lần đăng nhập (`SessionInitializer`, luôn gửi), khi `onNewToken` và khi app ra trước (`PushTokenShellEffect` → `PushTokenViewModel`) nếu user hoặc token khác lần gửi thành công cuối. `PushTokenRepository` (singleton) giữ `userId:sha256(token)` trong KeyValueStore `push_token`; xóa trước khi gửi, ghi lại khi thành công.
- `DELETE`: `BeforeLogoutAction`; đợi `PUT` đang bay tối đa 1 giây rồi hủy, từ đó không `PUT` nữa. Mất phiên kiểu khác: `SessionCleaner` chỉ xóa ghi chú.
- `CrmPushParser` (đủ 7 khóa, `messageId` là UUID, `title` không rỗng; `imageUrl` / `link` rỗng = không có). Chưa đăng nhập hoặc trùng `messageId` (100 id gần nhất, KeyValueStore `crm_push`) → bỏ.
- `CrmNotifier`: channel `crm_promotion` / `crm_service` theo `category` (lạ → `crm_promotion`), notification tag = `messageId` (id `5601`), ảnh ≤ 5 giây; tap = `DeepLinkIntentFactory.pendingIntent("<scheme>://<link>" hoặc "", messageId.hashCode(), extras)`, `link` lọc bằng `ServerLinks` (`:feature:main:api`, dùng chung với tin in-app).

`:feature:pushnotification:impl` (không feature / business nào khác import Firebase; chỉ `:app` phụ thuộc impl):
- `RandomPokemonMessagingService : FirebaseMessagingService` (`@AndroidEntryPoint`, manifest `exported=false`; class public chỉ để test `:app` khởi tạo được): `onNewToken` → `subscriber.subscribe()`; `onMessageReceived` → `RandomPokemonPushParser.parse(data)` (bỏ qua `type` lạ / `pokemonId` không phải số nguyên dương) → `RandomPokemonNotifier.show(push)` (`runBlocking`: FCM gọi ở thread nền và cần xong trước khi return).
- `RandomPokemonNotifier` (internal): channel `random_pokemon`, notification id cố định `2601`, ảnh qua `NotificationImageLoader` (Coil `SingletonImageLoader`, giới hạn 5 s, lỗi / quá hạn thì không ảnh), `contentIntent` = `DeepLinkIntentFactory.pendingIntent("<scheme>://pokemon/<id>", id, extras = EXTRA_PUSH_TOPIC → PushNotificationConfig.topic)` (T38: `MainActivity` đọc extra và ghi `push_opened`); icon nhỏ `pushnotification_ic_notification`, `setColor` = `R.color.pushnotification_accent` (module khai báo mặc định `#BE1E37`; `:app` override theo flavor, build.md §4a). Không có quyền `POST_NOTIFICATIONS` (Android 13+) thì không đăng.
- Quyền: `PushNotificationPermissionShellEffect : ShellEffect` → `PushNotificationPermissionEffect` (Composable biết quyền hệ thống + launcher) → `PushNotificationPermissionViewModel` (chỉ inject `ShouldRequestNotificationPermissionUseCase`, `MarkNotificationPermissionAskedUseCase`) → `PushNotificationPermissionRepository` (interface ở `domain/`, `PushNotificationPermissionRepositoryImpl` ở `data/`; `KeyValueStoreFactory.create("push")`, key `permission_asked`, đều internal).
- Hilt: `PushNotificationBindingsModule` (internal), `PushNotificationEffectModule` (`@IntoSet ShellEffect`), `PushNotificationTopicModule` (**public**, `@Provides PushNotificationTopicSubscriber` = `FirebasePushNotificationTopicSubscriber(config)`; public để test `:app` `@TestInstallIn(replaces = [PushNotificationTopicModule::class])` thay riêng cuộc gọi Firebase).

## 12b. `:feature:heartbeat:api` (T29)

Báo "thiết bị đang hoạt động" cho dashboard backend (backend `docs/api.md` §11, `POST v1/heartbeat`, không bắt buộc đăng nhập).

```kotlin
package com.khangtm.pokepoke.feature.heartbeat.api
data class HeartbeatDeviceInfo(flavor: String, appVersion: String, buildNumber: Long, osVersion: String,
                               deviceModel: String, locale: String, pushEnabled: Boolean)
/** `:app` cung cấp, đọc mỗi lần gửi: BuildConfig.FLAVOR / VERSION_NAME / VERSION_CODE, Build.VERSION.RELEASE,
 *  deviceNameOf(MANUFACTURER, MODEL) (= X-Device-Name), currentAppLanguage(), NotificationManagerCompat.areNotificationsEnabled(). */
fun interface HeartbeatDeviceInfoProvider { fun read(): HeartbeatDeviceInfo }
/** `:app` gọi một lần trong `PokePokeApplication.onCreate()` (main thread). */
fun interface HeartbeatStarter { fun start() }
/** T36. Id của bản cài (UUID v4 sinh một lần), dùng cho heartbeat và header `X-Installation-Id`. Lần đầu đọc đĩa,
 *  sau đó trả từ bộ nhớ; lỗi storage → Failure, lần sau đọc lại. Cài đặt `InstallationIdProviderImpl` (@Singleton, impl/data/local). */
fun interface InstallationIdProvider { suspend fun get(): DataResult<String> }
```

`:feature:heartbeat:impl` (không có UI; phụ thuộc `auth:api`, `core:network`, `core:storage:api`, `lifecycle-process`; chỉ `:app` phụ thuộc impl):
- `HeartbeatApi` (`POST v1/heartbeat`, `204` không body) + `HeartbeatRequestDto` (đúng tên field api.md §11.1; `platform` luôn `android`) — internal.
- `HeartbeatRepository` (internal; interface ở `domain/repository/`, `HeartbeatRecord` ở `domain/model/`, `HeartbeatRepositoryImpl` ở `data/repository/`; `DataResult`, `dataResultOf`): `getLastSent()`, `send(info)`, `saveLastSent(record)`. Store `KeyValueStoreFactory.create("heartbeat")`: `installation_id` (do `InstallationIdProviderImpl` giữ từ T36, cùng store và key như T29 nên ID cũ không đổi: UUID v4 `UUID.randomUUID()`, sinh lần đầu cần, một `Mutex`; không dùng ANDROID_ID), `last_sent_at` (Long, epoch ms), `last_sent_signature` (String). Lỗi mạng / 4xx / 5xx / lưu trữ đều thành `Failure`, không ném.
- `SendHeartbeatUseCase` (internal, `AppResult<Unit>`): tính `signature = "<userId|null>|<locale>|<pushEnabled>"` từ `ObserveAuthStateUseCase` + `HeartbeatDeviceInfoProvider`; **không gửi** (trả `Success`) khi bản ghi gần nhất có cùng signature và cách `Clock` hiện tại `[0, 15 phút)`; ngược lại gửi, thành công mới ghi `last_sent_*`. Đổi signature (đăng nhập / đăng xuất / đổi tài khoản / đổi ngôn ngữ / đổi quyền notification) = gửi ngay, nên mọi trigger chỉ cần gọi use case. `Clock` là `fun interface` của `:core:common-kotlin` (dùng chung với auth; `CommonModule` của `:core:common-android` cung cấp bản `System.currentTimeMillis()`, test dùng lambda). Không đọc được bản ghi = coi như chưa gửi.
- `HeartbeatStarterImpl`: gom trigger thành một luồng rồi `debounce(500 ms)` và gọi use case tuần tự trên `@ApplicationScope` + `@IoDispatcher` (UI không chờ; kết quả bỏ qua; không retry, lần trigger sau tự thử lại). Trigger: `ProcessLifecycleOwner` `ON_START` và `ON_RESUME` (resume bắt cả việc quay lại sau hộp thoại quyền / màn cài đặt notification), `ComponentCallbacks.onConfigurationChanged` của Application (đổi ngôn ngữ app trên Android 13+), và `userId` của `ObserveAuthStateUseCase` đổi (đăng nhập / đăng xuất).
- Bearer gắn bởi `BearerInterceptor` có sẵn (đăng nhập thì server gắn user). `401` từ `v1/heartbeat` không xóa phiên: `BearerInterceptor` bỏ qua 401 của path này (test ở auth:impl); backend cũng không trả 401 ở đây (api.md §11.1).
- Hilt: `HeartbeatBindingsModule` (internal; repository, clock, use case) và `HeartbeatProvidesModule` (internal; `HeartbeatApi`, `HeartbeatStarter` với `ProcessLifecycleOwner.get().lifecycle`). `:app` cung cấp `HeartbeatDeviceInfoProvider` ở `HeartbeatInfoModule` (tách khỏi `AppModule` để test e2e vẫn có).

## 12c. `:feature:appupdate:impl` — phiên bản app tối thiểu (T35)

Backend `docs/api.md` §12. Không có module `api`: không module nào khác dùng; chỉ `:app` phụ thuộc impl và gọi `AppUpdateRoute(content)` (public, `presentation/`) bọc ngoài `PokePokeApp` trong `MainActivity`.

| Phần | Nội dung |
|---|---|
| `data/` | `AppConfigApi` (`GET v1/app-config?platform=android`, `AppConfigDto`), `AppUpdateMemory` (`@Singleton`, config + lần `426`, chỉ trong RAM), `AppUpdateRepositoryImpl` (store `app_update`, key `dismissed_version`) |
| `domain/` | `AppVersionNumber` / `parseAppVersion` (`X.Y.Z`, bỏ qua hậu tố `-…` / `+…`, sai định dạng → null), `AppUpdateRepository`, `ObserveAppUpdateStatusUseCase` (`UpToDate` / `Available` / `Required`), `RefreshAppConfigUseCase`, `DismissAppUpdateUseCase` |
| `network/` | `UpdateRequiredInterceptor` (`@IntoSet @AppInterceptors`): response `426` có `error.code = update_required` → ghi vào `AppUpdateMemory`; trả nguyên response, không retry, không đụng session |
| `platform/` | `openUpdateUrl` (`ACTION_VIEW`; không app nào mở được → không làm gì) |

Luật: `Required` = đã nhận `426`, hoặc phiên bản đang chạy (`AppInfo`) < `minVersion`; `Available` = < `latestVersion` và version đó chưa bị bỏ qua. Không đọc được gì (lỗi mạng, version sai, lỗi storage) → không chặn. `updateUrl`: của `426`, không có thì của config; chỉ nhận `https://`.

## 12d. `:feature:featureflag` — tính năng bật/tắt (T36)

Backend `docs/api.md` §13.

```kotlin
package com.khangtm.pokepoke.feature.featureflag.api
enum class AppFeature(val key: String) { CREDIT_BALANCE("credit_balance"), EVENT_TRACKING("event_tracking"),
    QUIZ("quiz"), CHATBOT("chatbot"), REWARDS("rewards"), COLLECTION("collection"), TOPUP("topup"), SUBSCRIPTION("subscription"),
    APPEARANCE("appearance"), IN_APP_MESSAGE("inapp_message") }
/** Phát giá trị đã lưu ngay, rồi mỗi thay đổi. Chưa có bản nào / lỗi đọc → Success(false). */
fun interface ObserveFeatureEnabledUseCase { operator fun invoke(feature: AppFeature): Flow<AppResult<Boolean>> }
/** Tải cờ của user hiện tại và lưu; lỗi thì giữ bản đã lưu. */
fun interface RefreshFeaturesUseCase { suspend operator fun invoke(): AppResult<Unit> }
/** T38. Như trên nhưng phân biệt "tắt" (false) với "chưa tải được bao giờ" (null; đọc lỗi cũng là null). */
fun interface ObserveFeatureStateUseCase { operator fun invoke(feature: AppFeature): Flow<AppResult<Boolean?>> }
/** T40a. Xin hiện "Tính năng tạm dừng" cho màn không có cờ riêng mà vẫn không mở được (tab Explore không còn thẻ). */
fun interface ReportFeaturePausedUseCase { suspend operator fun invoke(): AppResult<Unit> }
/** NavKey của màn nằm sau cờ. */
interface FeatureGated { val feature: AppFeature }
/** `:app` gọi một lần trong `PokePokeApplication.onCreate()` (main thread). */
fun interface FeatureFlagStarter { fun start() }
```

Màn sau cờ chỉ cần key implement `FeatureGated`; phần còn lại tự chạy. `:feature:featureflag:impl` (chỉ `:app` phụ thuộc):

| Phần | Nội dung |
|---|---|
| `data/` | `FeatureApi` (`GET v1/features`), `FeatureFlagRepositoryImpl` (`@Singleton`): store `feature_flags` (mỗi key của `AppFeature` một Boolean; thiếu key = `false`, key lạ bỏ qua; response không có `features` = lỗi, giữ bản cũ), store `feature_flag_overrides` (debug tool ghi). Người gọi cùng user dùng chung một lần tải (chạy trên `@ApplicationScope`); câu trả lời về sau khi đã có lần tải mới hơn hoặc sau `403` thì bỏ. "Lần thành công gần nhất" (user + giờ) và thông báo chờ hiện chỉ ở RAM |
| `domain/` | Cờ = giá trị ép, không có thì giá trị server, không có nữa thì tắt. `RefreshStaleFeaturesUseCase`: bỏ qua khi đã tải thành công cho đúng user này dưới 5 phút. `CheckFeatureAccessUseCase`: đã đăng nhập mà chưa có lần tải nào của user này **kết thúc** (thành công hay lỗi) thì chờ lần tải đang chạy (chưa có thì bắt đầu) tối đa 3 giây, rồi quyết bằng bản đã lưu; đã có lần kết thúc thì quyết ngay. "Lần đã kết thúc" ghi riêng, không tính lần tải bị bỏ; không đổi nghĩa "lần thành công gần nhất" của mốc 5 phút |
| `trigger/` | Trạng thái auth đầu tiên (khởi động) và mỗi lần `userId` đổi → tải ngay; `ProcessLifecycleOwner` `ON_START` → tải nếu cũ |
| `network/` | `FeatureDisabledInterceptor` (`@IntoSet @AppInterceptors`): `403` + `error.code = feature_disabled` → lưu cờ `error.feature` là tắt **trước khi** trả response, rồi tải lại ở nền. Trả nguyên response |
| `navigation/` | `FeatureNavigationInterceptor` (priority 150): request có key `FeatureGated` mà cờ tắt → `ResetTo([HomeNavKey])` + thông báo |
| `presentation/` | `FeatureGateShellEffect` + `FeatureGateViewModel`: key trên cùng `FeatureGated` có cờ tắt → `goBack()` (không lùi được → Home) + toast `featureflag_paused` |

## 12e. `:feature:credit` — số dư và lịch sử credit (T37)

Backend `docs/api.md` §14.

```kotlin
package com.khangtm.pokepoke.feature.credit.api
/** Trang Credit (T60): mở khi cờ CREDIT_BALANCE **hoặc** TOPUP bật (`alternativeFeatures`). */
data object CreditNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen, NoInterruption
/** Lịch sử credit, mở từ trang Credit; cờ CREDIT_BALANCE (T68). */
data object CreditHistoryNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen
/** Phần nạp của trang, do feature thu tiền cài (bind đúng một lần); null = không có gì để hiện. */
interface CreditTopUp { @Composable fun content(): (@Composable () -> Unit)? }
/** Số của server, app không tự cộng trừ. [isStale]: lần tải gần nhất lỗi, đây là số đã lưu. */
data class CreditBalance(val balance: Int, val isStale: Boolean)
/** Bản lưu của user đang đăng nhập rồi mỗi thay đổi; `null` khi chưa đăng nhập hoặc chưa có bản của user này. */
fun interface ObserveCreditBalanceUseCase { operator fun invoke(): Flow<AppResult<CreditBalance?>> }
/** Tải `GET v1/me/credit` và lưu; lỗi thì giữ số cũ và đánh dấu stale. Chưa đăng nhập: không làm gì. */
fun interface RefreshCreditUseCase { suspend operator fun invoke(): AppResult<Unit> }
/**
 * Lưu `creditBalance` trong response của API khác (quiz, chat, kho quà, nạp) cho user đang đăng nhập **lúc gọi**;
 * gọi từ scope của màn đã gửi request (hết cùng màn), không gọi từ application scope.
 */
fun interface UpdateCreditBalanceUseCase { suspend operator fun invoke(balance: Int): AppResult<Unit> }
```

`:feature:credit:impl` (chỉ `:app` phụ thuộc):

| Phần | Nội dung |
|---|---|
| `data/` | `CreditApi` (`GET v1/me/credit`, `GET v1/me/credit/entries?cursor&limit=20`), `CreditRepositoryImpl` (`@Singleton`): store `credit`, một key `balance` = `<số>\|<userId>` nên user khác không đọc được. Mỗi lần ghi / xóa tăng một số thứ tự; câu trả lời về sau một lần ghi / xóa mới hơn thì bỏ. User được đọc trong cùng khóa với số thứ tự. Dấu stale chỉ ở RAM. Lý do lạ → `OTHER`; cursor gửi lại nguyên văn |
| `domain/` | `CreditRepository`, ba use case ở trên, `GetCreditEntriesUseCase(cursor)`, `CreditSessionCleaner` (`@IntoSet SessionCleaner`: xóa bản lưu) |
| `navigation/` | `CreditEntryInstaller`, `CreditDeepLinkHandler` (`me/credit`) |
| `presentation/` | Màn lịch sử (screens.md §7b) |

## 12f. `:feature:analytics` — sự kiện sử dụng (T38)

Backend `docs/api.md` §15.

```kotlin
package com.khangtm.pokepoke.feature.analytics.api
/** Chỉ giá trị cố định của app và id số, không bao giờ nội dung user nhập. `pokemonId` gửi đi là số. */
data class AnalyticsEvent(val name: String, val properties: Map<String, String> = emptyMap())
data class ScreenView(val screen: String, val pokemonId: Int? = null)
/** Mỗi feature:impl có màn đóng góp (@IntoSet) tên màn cho key của mình; `:konsist` bắt mọi `XxxNavKey` phải có nhánh. */
fun interface ScreenNameMapper { fun map(key: NavKey): ScreenView? }
fun interface TrackEventUseCase { suspend operator fun invoke(event: AnalyticsEvent): AppResult<Unit> }   // giữ thứ tự gọi
fun interface ObserveTrackingEnabledUseCase { operator fun invoke(): Flow<AppResult<Boolean>> }           // công tắc ở tab Me
fun interface SetTrackingEnabledUseCase { suspend operator fun invoke(enabled: Boolean): AppResult<Unit> }
/** `:app` gọi một lần trong `PokePokeApplication.onCreate()` (main thread). */
fun interface AnalyticsStarter { fun start() }
/** Giá trị header `X-Session-Id`; null khi user tắt chia sẻ. Không chờ mạng. */
fun interface UsageSessionIdProvider { suspend fun get(): DataResult<String?> }
```

`:feature:analytics:impl` (chỉ `:app` phụ thuộc):

| Phần | Nội dung |
|---|---|
| `domain/` | `UsageSession` (`@Singleton`, id phiên trong RAM); `UsageRecorder` (`@Singleton`, một `Mutex`: `seq`, `app_opened` mở phiên, phiên mới sau 30 phút ở nền / đăng xuất / bật lại công tắc, hàng tối đa 500, mỗi sự kiện nhớ `userId`); `SendEventsUseCase(trigger)` (`@Singleton`, mỗi lúc một lần gửi); `TrackScreenUseCase(key)`; `AnalyticsSessionCleaner` (`@IntoSet SessionCleaner`: phiên mới, **không** xóa hàng chờ); repository interface `EventRepository`, `SharingRepository` |
| `data/` | `AnalyticsDatabase` (`analytics.db`, bảng `queued_event`, schema ở `feature/analytics/impl/schemas`, không destructive), `EventApi` (`POST v1/events`, `@Header(SKIP_AUTH_HEADER)`), `EventRepositoryImpl` (tối đa 30 sự kiện và 16 KB một request; không log nội dung), `SharingRepositoryImpl` (store `analytics`, key `sharing_disabled`), `UsageSessionIdProviderImpl` |
| `presentation/` | `ScreenTrackingShellEffect` + `ScreenTrackingViewModel`: **chỗ duy nhất** ghi `screen_viewed`, theo key trên cùng của back stack |
| `trigger/` | `AnalyticsStarterImpl`: mở phiên; mỗi 30 giây ở foreground; `ON_STOP` gửi ngay; cờ tắt → xóa hàng chờ |

Luật:
- Cờ `event_tracking`: chưa tải được bao giờ → ghi vào hàng, **không gửi**; tắt → xóa, không ghi. Công tắc ở tab Me tắt → xóa, không ghi, bỏ header.
- Gửi: đủ 20 (bỏ qua nếu đang gửi hoặc lần trước lỗi), 30 giây, `ON_STOP`. Kèm Bearer chỉ cho sự kiện của user đang đăng nhập và sự kiện chưa có user của phiên hiện tại; còn lại gửi với `X-Skip-Auth`. Mỗi request một loại.
- `200`, `400`, `413` → xóa các sự kiện đã gửi; `403 feature_disabled` → xóa cả hàng; lỗi khác (mạng, `401`, `429`, `5xx`, …) → giữ.

## 12g. `:feature:crossplatform` — trang Compose Multiplatform và Flutter (T39, T46, T48)

Thư viện `com.khangtm.pokepoke:rewards` (`libs-repo/`), hợp đồng `HostApi` ở `docs/host-api.md` của repo `pokepoke-crossplatform`; đường dẫn: backend `docs/api.md` §18. Bộ sưu tập là thư viện Flutter `com.khangtm.pokepoke.collection:flutter_release` (cùng repo, mục "Trang Flutter" của `docs/host-api.md`).

```kotlin
package com.khangtm.pokepoke.feature.crossplatform.api
/** Bộ sưu tập (cờ COLLECTION). */
data object CollectionNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen
/** Kho quà (cờ REWARDS). [startPath] = "rewards" | "rewards/cart": màn trang mở đầu; đi lại trong trang không đổi key. */
data class RewardsNavKey(val startPath: String = "rewards") : NavKey, RequiresAuth, FeatureGated, FullScreen
```

`:feature:crossplatform:impl` (chỉ `:app` phụ thuộc):

| Phần | Nội dung |
|---|---|
| `data/` | `HostRequestApi` (Retrofit, `@Url`; `GET` / `POST` / `PUT` / `DELETE`, trả `Response` nên mã lỗi là câu trả lời thường), `HostRequestRepositoryImpl`: đi qua OkHttp chung (Bearer, refresh, `426`, `403`, mock); body gửi đi và body trả về (kể cả field phụ trong `error`) giữ nguyên; `POST` / `PUT` không có body thì gửi body rỗng |
| `domain/` | `HostRequestRepository`; `SendHostRequestUseCase(page, method, path, body): AppResult<HostRequestOutcome>` (`Answered(status, body)` / `Refused`). Mỗi trang (`HostPage`) một danh sách riêng, chỉ đúng cặp trang đó gọi. `REWARDS`: `GET v1/rewards`, `GET v1/me/cart`, `PUT` / `DELETE v1/me/cart/items/{id}` (`id` là số nguyên dương, chữ số ASCII, tối đa 18), `POST v1/me/checkout`; `COLLECTION`: chỉ `GET v1/me/rewards`. Khớp cả chuỗi nên query, `..`, `%xx`, `/` đầu, URL tuyệt đối đều bị từ chối, không có gì gửi đi. |
| `presentation/components/` | `PageHostApi(SendHostRequestUseCase) : HostApi` đổi kết quả về đúng thứ trang chờ: `Refused` → `IllegalArgumentException`, `NoConnection` (kể cả timeout và không refresh được) → `HostNetworkException`, lỗi khác → `IllegalStateException`; hủy coroutine giữ là `CancellationException` và hủy call. `EmbeddedRewardsPage`: `RewardsPage` với ngôn ngữ app (`en` / `vi`), sáng / tối theo hệ thống và bốn callback. `PageCollectionHostApi : CollectionHostApi` như `PageHostApi` (`NoConnection` → `CollectionNetworkException`). Dùng chung cho hai trang: `PageSession` (mất phiên), `PageScreenViews` (`screen_viewed`), `pageLanguage()` |
| `presentation/collection/` | `CollectionViewModel`, `CollectionScreen`; `CollectionPageHandle` / `CollectionPageFactory` là chỗ nối duy nhất với `CollectionPage` của thư viện (engine Flutter không chạy trong unit test) |
| `di/CollectionPageModule` | Public: `:app` test thay bằng trang giả (`@TestInstallIn`) |
| `presentation/rewards/` | `RewardsViewModel` (assisted: `RewardsNavKey`), `RewardsScreen` (trang phủ cả màn, snackbar của app ở trên) |
| `navigation/` | `CrossPlatformEntryInstaller`; `RewardsDeepLinkHandler` (`rewards`, `rewards/cart`); `RewardsExploreCard` (order 200); `CollectionDeepLinkHandler` (`collection`), `CollectionExploreCard` (order 300); tên màn: `RewardsNavKey` và `CollectionNavKey` không có tên (trang tự báo) |

Back: ở giỏ (và bước đổi quà) trang tự bắt back; ở kho back là của `NavDisplay`. Trang giữ state và request qua xoay máy (`retain`); bị màn khác đè rồi quay lại thì tải lại, vẫn ở màn đang xem. Back stack của app chỉ ở RAM nên tiến trình bị hủy là mở lại từ Home.

`RewardsViewModel`:

- `onClose` → `goBack()` (chỉ khi đang ở trên cùng).
- `onCreditChanged` → `UpdateCreditBalanceUseCase`, chỉ khi người đăng nhập vẫn là người đã mở trang.
- Key rời back stack (nút đóng, back hệ thống, deeplink) → `RefreshCreditUseCase` (`NonCancellable`): request đổi quà bị hủy giữa chừng có thể đã trừ credit mà trang không báo. Bị đè bởi màn khác thì chưa tải.
- `onScreenViewed` → ghi `screen_viewed` chỉ khi tên là `rewards` / `cart` và khác lần trước; màn khác đè lên rồi quay lại thì ghi lại.
- `onOpenTopup`: cờ `topup` bật → `Push(CreditNavKey)` (§12k; quay lại thì trang tải lại, thấy số dư mới); tắt → snackbar `rewards_topup_unavailable`. Nút do trang vẽ, `HostConfig` chưa có cách ẩn.
- Mất phiên (đăng xuất hoặc đổi user) → `ReplaceTop(LoginNavKey(pending = Push(key)))` khi màn ở trên cùng; đang bị đè thì làm khi quay lại.

`CollectionViewModel`: `onClose` → `goBack()` (chỉ khi đang ở trên cùng); `onScreenViewed` và mất phiên như `RewardsViewModel`. Trang không tiêu credit nên không có callback số dư.

Vòng đời trang Flutter (`CollectionScreen`): `retain` giữ một `CollectionPage` (một `FlutterEngine`) qua việc Activity tạo lại, và `close()` khi màn thật sự rời composition (Back, đóng, mất phiên, màn khác đè lên); quay lại thì mở engine mới. `BackHandler(canGoBack)` đóng thẻ đang xem, còn lại back là của `NavDisplay`. `AndroidView` phủ cả màn, không thêm inset (trang tự chừa). Thanh trạng thái theo `enableEdgeToEdge()` của `MainActivity`: cùng nguồn sáng / tối với trang.

## 12h. `:feature:explore` — tab Explore (T40a)

```kotlin
package com.khangtm.pokepoke.feature.explore.api
data object ExploreNavKey : NavKey                 // tab thứ hai; xem được khi chưa đăng nhập
/** Extension point: feature đóng góp thẻ của mình bằng Hilt `@IntoSet`. */
data class ExploreCard(
    val id: String,                                // duy nhất; phá hòa khi `order` trùng
    val order: Int,                                // nhỏ đứng trước: quiz 100, kho quà 200, bộ sưu tập 300
    @param:StringRes val title: Int,
    @param:StringRes val description: Int,
    @param:DrawableRes val illustration: Int,      // vector một màu, tab tô theo theme
    val target: NavKey,                            // `FeatureGated` → ẩn thẻ khi cờ tắt; `RequiresAuth` → đăng nhập trước
)
```

**Thêm một thẻ** (vd. quiz, T41; không sửa `:feature:explore`):
1. `:feature:quiz:api`: `QuizNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen`.
2. `:feature:quiz:impl` thêm `implementation(projects.feature.explore.api)`; string `quiz_*` (en + vi) ở `:ui:translation`; một vector một màu trong `res/drawable`.
3. Trong Hilt module của nó: `@Provides @IntoSet fun quizCard(): ExploreCard = ExploreCard("quiz", 100, …, target = QuizNavKey)`, cùng `EntryProviderInstaller` và `ScreenNameMapper` như mọi màn.
4. Deeplink dựng `ResetTo([ExploreNavKey, QuizNavKey])`; test e2e theo `ExploreE2eTest`.

`:feature:explore:impl` (chỉ `:app` phụ thuộc):

| Phần | Nội dung |
|---|---|
| `di/` | `@Multibinds Set<ExploreCard>` (rỗng khi chưa feature nào đóng góp) |
| `domain/` | `ObserveExploreCardsUseCase`: thẻ theo (`order`, `id`), bỏ thẻ có đích `FeatureGated` đang tắt (đọc lỗi = tắt) |
| `navigation/` | `ExploreTopLevelDestination` (order 1, `isVisible` = còn thẻ); `ExploreNavigationInterceptor` (priority 160): request có key **cuối** là `ExploreNavKey` mà không còn thẻ → `ResetTo([HomeNavKey])` + thông báo tạm dừng; deeplink `explore`; tên màn `explore` |
| `presentation/` | Màn Explore (screens.md §7d). Không gọi API. Bấm thẻ → `Push(target)`; đang mở thì bỏ qua lần bấm sau |

## 12i. `:feature:quiz` — màn quiz (T41)

Backend `docs/api.md` §16.

```kotlin
package com.khangtm.pokepoke.feature.quiz.api
data object QuizNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen   // cờ QUIZ
```

`:feature:quiz:impl` (chỉ `:app` phụ thuộc):

| Phần | Nội dung |
|---|---|
| `data/` | `QuizApi` (`GET v1/quizzes/random?limit=10`, `POST v1/quizzes/{id}/answer` trả `Response` để đọc `resetsAt`), `QuizRepositoryImpl`: `pokemon` → `PokemonSummary`; `404`, `409 quiz_already_answered`, `400 invalid_body` / `invalid_parameter` và `result` lạ → `Unavailable`; `409 quiz_daily_limit` → `DailyLimit(resetsAt?)`; lỗi khác là `Failure` (gửi lại cùng lựa chọn được) |
| `domain/` | `QuizRepository`; `GetQuizBatchUseCase`; `AnswerQuizUseCase` (lưu `creditBalance` bằng `UpdateCreditBalanceUseCase` nếu vẫn là user đã gửi); `ObserveSecondsUntilUseCase(epochMillis)`: số giây còn lại, mỗi giây một lần, hết ở 0 |
| `presentation/` | Màn quiz (screens.md §7e) |
| `navigation/` | `QuizEntryInstaller`, `QuizDeepLinkHandler` (`quiz` → `[ExploreNavKey, QuizNavKey]`), tên màn `quiz`, `QuizExploreCard` (`id = "quiz"`, `order = 100`) |

## 12j. `:feature:chatbot` — chatbot (T43)

Backend `docs/api.md` §17.

```kotlin
package com.khangtm.pokepoke.feature.chatbot.api
data object ChatbotNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen   // cờ CHATBOT
```

`:feature:chatbot:impl` (chỉ `:app` phụ thuộc):

| Phần | Nội dung |
|---|---|
| `data/` | `ChatbotApi` (`GET v1/chatbot/intro`, `POST v1/chatbot`), `ChatbotRepositoryImpl`; `ChatbotBubbleMapper`: mỗi bubble giải mã riêng, loại lạ / thiếu field / sai kiểu / rỗng (`pokemon_list`, `stats`) → `Unknown(fallbackText)`, không có `fallbackText` → bỏ. Action lạ → bỏ. `context` đầu tiên là `""` |
| `domain/` | `ChatbotRepository`; `ChatbotBubble` (`Text`, `Image`, `PokemonCard`, `PokemonList`, `Stats`, `EvolutionChain`, `Compare`, `Unknown`; `description` = `fallbackText`), `ChatbotPokemon` (`PokemonSummary` + `types`), `ChatbotCompareSide`, `ChatbotAction`; `GetChatbotIntroUseCase`, `SendChatbotMessageUseCase(messageId, text, context)`; `SenderBalanceSaver` lưu `creditBalance` nếu vẫn là user đã gửi |
| `presentation/` | Màn chat và nút nổi (screens.md §7f) |
| `navigation/` | `ChatbotEntryInstaller`, `ChatbotDeepLinkHandler` (`chatbot` → `[HomeNavKey, ChatbotNavKey]`), tên màn `chatbot` |

**Thêm loại bubble:** một class trong `ChatbotBubble`, DTO trong `data/remote/ChatbotBubbleDtos.kt`, một nhánh trong `decode` của `ChatbotBubbleMapper`, một composable và một nhánh trong `BubbleContent` (`BotMessage.kt`). **Nạp credit (T49, T60):** `ChatbotAction.target()` trong `ChatbotViewModel.kt` trả `CreditNavKey` cho `OPEN_TOPUP`.

## 12k. `:feature:payment` — nạp credit, gói, lịch sử giao dịch (T49–T51)

Hợp đồng server: backend `docs/api.md` §19.1–§19.4 (thanh toán mô phỏng). Hành vi theo bản iOS.

```kotlin
package com.khangtm.pokepoke.feature.payment.api
/** Gói subscription (cờ SUBSCRIPTION). */
data object SubscriptionNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen
/** Lịch sử thanh toán; không cờ nào chặn, mở từ tab Me. Tên màn `transactions`, không deeplink. */
data object TransactionsNavKey : NavKey, RequiresAuth, FullScreen
/** Gói đã biết sẵn trong app (không gọi server); null = chưa biết. */
fun interface ObserveKnownPlanTierUseCase { operator fun invoke(): Flow<AppResult<PlanTier?>> }
```

| Trong `:impl` | Việc |
|---|---|
| `data/` | `PaymentApi` (`GET v1/payments/products`, `POST v1/payments/orders`, `GET v1/payments/orders/{id}`), `SubscriptionApi` (`GET v1/payments/subscription`, `cancel`, `resume`, `plan-change`); `PaymentRepositoryImpl` (`@Singleton`): thanh toán đang chờ lưu ở `KeyValueStore` `payment`, key `pending_payment` (JSON `userId` + `paymentId`, chỉ chủ của nó đọc được; thêm `credits` của gói đã bấm, chỉ để thanh toán xong lúc app đã tắt vẫn được biết, người dùng không bị nhắc), thành công chưa báo ở key `payment_successes` (xóa khi người dùng đóng dialog, hoặc đăng xuất); câu trả lời gần nhất ở RAM. `SubscriptionRepositoryImpl` (`@Singleton`): gói chỉ ở RAM, theo user; câu trả lời của user đã đổi hoặc cũ hơn câu đang giữ bị bỏ; gói / quyền lợi lạ hoặc lạ dạng bị bỏ |
| `domain/usecase/` | `GetCreditPacksUseCase`; `StartPaymentUseCase(requestId, productId)`: tạo, **lưu trước khi mở trang**, trả URL; `CheckPaymentUseCase`: hỏi server về thanh toán đang chờ, kết quả cuối thì xóa bản chờ (không thành công thì không báo), thành công thì `RefreshCreditUseCase`, `404` thì quên; `ObservePaymentProgressUseCase` (theo user đang đăng nhập); `DismissPaymentResultUseCase(paymentId)` |
| `domain/usecase/` (gói) | `GetPlansUseCase`, `ObserveSubscriptionUseCase`, `RefreshSubscriptionUseCase`, `Cancel` / `Resume` / `ChangePlan...UseCase` (`409` thì tải lại), `FollowPlanDeadlineUseCase` (hỏi lại 2 giây sau mốc hết kỳ / hết hạn chờ, ít nhất 10 giây một lần, không tự coi là hết). `CheckPaymentUseCase` / `StartPaymentUseCase` tải lại gói khi thanh toán gói xong hoặc bị `subscription_exists` |
| Lịch sử (T51) | `TransactionApi` (`GET v1/payments/transactions?type&cursor&limit=20`, `type` = `topup` / `subscription`), `TransactionRepository` (không lưu gì), `GetTransactionsUseCase`; model `PaymentTransaction` (`creditChange` chỉ có khi `succeeded`), `kind` lạ → `OTHER`, `status` lạ → `UNKNOWN`; `presentation/transactions/` |
| `domain/model/PlanOffer` | Bấm một gói làm gì (bảng api.md §19.2) |
| `domain/PaymentSessionCleaner` | Đăng xuất / mất phiên: xóa bản chờ và RAM |
| `presentation/payment/` | `PaymentFlow` (mua, mở trang, hỏi kết quả; mỗi ViewModel giữ một cái, bản chờ / kết quả chung qua repository), thẻ đang xử lý và dialog lỗi dùng chung |
| `presentation/result/` | `PaymentResultShellCover` + `PaymentResultViewModel`: dialog thành công trên mọi màn; mở lại app / đăng nhập mà còn bản chờ thì hỏi một lần |
| `presentation/topup/`, `presentation/subscription/` | Phần nạp của trang Credit (`TopUpRoute : CreditTopUp`, ViewModel riêng) và màn gói |
| `presentation/components/` | `openCheckout` (Custom Tab, `false` khi không có app nào mở được), định dạng tiền / ngày |
| `navigation/` | deeplink `me/subscription` → `ResetTo([MeNavKey, SubscriptionNavKey])`; tên màn `subscription`, `transactions` |

Hỏi kết quả: chỉ `succeeded` / `canceled` / `expired` là xong (`status` lạ = `pending`). Trang đang mở: mỗi 3 giây. Trang đóng (`ON_RESUME`): một lần; `processing` thì hỏi tiếp. `processing` hỏi tối đa 20 lần (60 giây), sau đó chỉ khi bấm "Kiểm tra lại". Một lần bấm mua = một `requestId`, "Thử lại" gửi lại đúng nó; đang tạo / trang đang mở / đang `processing` thì không mua được.

Lối vào (T60): tab Me có hàng Credit (cờ `credit_balance` / `topup` → `CreditNavKey`), "Gói thành viên" (cờ `subscription`) và "Lịch sử thanh toán" (cờ `topup` hoặc `subscription`); `ChatbotAction.OPEN_TOPUP` và nút nạp của trang kho quà → `CreditNavKey` (cờ `topup`). `:feature:chatbot|crossplatform:impl` chỉ cần `:feature:credit:api`.

## 12l. `:feature:appearance` — avatar, khung, giao diện (T52, T53)

`:api` (phụ thuộc `:feature:featureflag:api`):

```kotlin
data object AppearanceNavKey : NavKey, RequiresAuth, FeatureGated, FullScreen // cờ appearance; tên màn "appearance", không deeplink
data class AppearanceSelection(val avatarPokemonId: Int?, val frameId: String?, val themeId: String?, val iconId: String?)
data class Appearance(val selected: AppearanceSelection, val effective: AppearanceSelection, val avatarImageUrl: String?)
fun interface ObserveAppearanceUseCase { operator fun invoke(): Flow<AppResult<Appearance?>> } // bản lưu của user đang đăng nhập
fun interface RefreshAppearanceUseCase { suspend operator fun invoke(): AppResult<Unit> } // lần gọi chồng nhau dùng chung 1 request
fun interface ObserveThemeIdUseCase { operator fun invoke(): Flow<AppResult<String?>> } // theme đang vẽ; null = mặc định
```

- Chỉ vẽ `effective`. `ObserveThemeIdUseCase` = `effective.themeId` của bản lưu, `null` khi đăng xuất hoặc cờ `appearance` tắt. `:app` (`theme/AppThemeViewModel`) dùng; trang đa nền tảng không cần `themeId`, chúng nhận màu (`:feature:crossplatform:impl` `presentation/components/PageColors.kt`: nền = `background`, thẻ = `surfaceContainerLowest` sáng / `surfaceContainer` tối, sau ảnh = `surfaceContainer` sáng / `surfaceContainerHigh` tối, chữ = `onSurface`, chữ phụ = `onSurfaceVariant`, viền = `outlineVariant`, `primary`, `onPrimary`, `primaryContainer`, `onPrimaryContainer`, vàng credit, `error`).
- Phụ thuộc thêm `:feature:main:api`: `AppearanceSyncShellEffect` + `AppearanceSyncViewModel` làm mới khi app ra trước / đăng nhập / bật cờ / gói đổi.
- `:feature:payment:api` thêm `ObservePlanChangesUseCase: () -> Flow<AppResult<Int>>` (đếm tăng khi `planId` / `status` đọc được khác lần trước của cùng user, hoặc một thanh toán gói kết thúc). Sau khi gói đổi, request phải được gửi **sau** lúc đổi, không dùng chung request cũ.
- `:ui:designsystem`: `Avatar(imageUrl, initial, frameId, size)` — tab Me và màn avatar dùng chung; id khung lạ → không vẽ khung.
- `:feature:payment:api` thêm `PlanTier { NONE, MONTHLY, YEARLY }` và `GetPlanTierUseCase: suspend () -> AppResult<PlanTier?>` (hỏi `GET v1/payments/subscription`; `null` = gói / trạng thái lạ). `canceled`, `past_due` vẫn tính là có gói.
- `:impl`: `AppearanceRepository` (singleton) giữ bản trả lời cuối kèm `userId` trong KeyValueStore `appearance`; câu trả lời của user trước hoặc cũ hơn bản đã lưu bị bỏ; `SessionCleaner` xóa.
- Lưu = `GET` rồi `PUT` **đủ bốn field** (`null` ghi rõ), chỉ đổi một field; field còn lại (`iconId`, id lạ) gửi lại nguyên. `403 plan_required` → đọc `error.requiredPlan`, trả `SaveOutcome.PlanRequired`.

## 12m. `:feature:inappmessage` — tin in-app (T55)

`:api`: `GetPromotionsEnabledUseCase` / `SetPromotionsEnabledUseCase` (T56, `GET`·`PUT v1/me/message-preferences`, không lưu trên máy; Tab Me dùng) và `fun interface InAppMessagePendingSignal { fun onPending() }` — gọi trên thread mạng, chỉ ghi nhận rồi trả về. `:app` `network/InAppMessagePendingInterceptor` đọc header `X-InApp-Pending: 1` (luật của backend), bind ở `di/NetworkHeadersModule`.

| `:impl` | Nội dung |
|---|---|
| `domain/repository/` | `InAppMessageRepository` (tải tin; id đã hiện, hàng chờ theo user), `InAppMessageImageRepository` (tải ảnh vào cache Coil), `InAppMessagePendingRepository` |
| `domain/usecase/` | `LoadInAppMessages` (gửi bù rồi tải, bỏ tin đã hiện / hết hạn), `PrepareInAppMessage` (ảnh ≤ 5 giây, lỗi → không ảnh), `RecordInAppMessageAction` (lưu rồi gửi), `SyncInAppMessageActions`, `ObserveInAppMessagePending`, `OpenInAppMessageLink` (`ServerLinks.uri` của `:feature:main:api` rồi `DeepLinkDispatcher`, chỉ đường dẫn api.md §22) |
| `data/` | `GET v1/me/inapp-messages`, `POST …/{id}/actions`; KeyValueStore `inappmessage`, key `history.<userId>` (≤ 100 id, ≤ 100 hành động), **giữ khi đăng xuất** (không `SessionCleaner`) |
| `presentation/` | `InAppMessageShellCover` → `InAppMessageViewModel` (sống theo activity) |

Hàng chờ gửi đúng thứ tự, một lượt một lúc, chỉ khi người đang đăng nhập là chủ của nó; `404` / `400` bỏ mục, lỗi khác dừng, lần sau gửi tiếp.

## 13. Hilt multibinding tổng hợp

| Set | Đóng góp bởi |
|---|---|
| `Set<EntryProviderInstaller>` | onboarding, auth, home, details, favourite, me, credit, crossplatform, explore, quiz, chatbot, payment (T49), appearance (T52) (impl) |
| `Set<ScreenNameMapper>` | onboarding, auth, home, details, favourite, me, credit (T38), crossplatform (T39), explore (T40a), quiz (T41), chatbot (T43), payment (T49), appearance (T52) |
| `Set<TopLevelDestination>` | home (order 0), explore (1, T40a), favourite (2), me (3) |
| `Set<ExploreCard>` | quiz (order 100, T41), crossplatform (kho quà order 200, T46; bộ sưu tập order 300, T48) |
| `Set<NavigationInterceptor>` | onboarding (0), auth (100), featureflag (150, T36), explore (160, T40a) |
| `Set<DeepLinkHandler>` | home, favourite, me, details, credit, crossplatform (T39), quiz (T41), chatbot (T43), crossplatform (kho quà T46, bộ sưu tập T48), payment (T49) |
| `Set<ShellEffect>` | push (xin quyền `POST_NOTIFICATIONS`, T26), featureflag (rời màn bị tắt, T36), analytics (ghi `screen_viewed`, T38), appearance (làm mới giao diện, T53), push (đăng ký token, T56) |
| `Set<ShellOverlay>` | chatbot (nút nổi, T43) |
| `Set<ShellCover>` | inappmessage (tin in-app, T55), payment (dialog thanh toán thành công, T75) |
| `Set<SessionCleaner>` | favourite, credit (T37), analytics (T38), payment (T49), appearance (T52), push (T56) |
| `Set<SessionInitializer>` | favourite (T25d), push (T56) |
| `Set<BeforeLogoutAction>` | push (T56) |
| `@AppInterceptors Set<Interceptor>` | `:app` (header chung, T25a), auth (`Authorization: Bearer`, T25c), appupdate (`426 update_required`, T35), featureflag (`403 feature_disabled`, T36) |
| `@NetworkObservers Set<Interceptor>` | debugtool (network log, chỉ dev / qa / stg) |
| `@NetworkMocks Set<Interceptor>` | debugtool (mock API, chỉ dev / qa / stg, T36a) |

Set của core đều có `@Multibinds` ở `:app` (`di/core/`) để set rỗng vẫn hợp lệ.
