# Layer & kiểu kết quả

> Áp dụng cho `:business:*` và `:feature:*`. Không áp dụng cho `:core:*` (hạ tầng: là data source hoặc tiện ích) và `:debugtool` (công cụ debug, đọc thẳng data source). Kiểu dữ liệu ở [contracts.md §1](contracts.md).

## 1. Các layer

```
Screen ──UiAction──▶ ViewModel ──▶ UseCase ──▶ Repository ──▶ Data source
       ◀──UiState───           ◀AppResult◀            ◀DataResult◀          ◀ giá trị / exception
```

| Layer | Đặt ở | Được inject | Trả về | Exception |
|---|---|---|---|---|
| **Data source** | Retrofit `XxxApi`, Room `XxxDao`, `KeyValueStore`, `SecureStorage` (core) | — | DTO / entity / giá trị thô | **được ném** |
| **Repository** | với Pokémon: interface và cài đặt đều `internal` ở `:business:pokemon:impl` (`domain/repository/`, `data/repository/`); với dữ liệu của một feature (favourite, auth, credit, quiz, heartbeat, onboarding, push...): interface `internal` ở `feature:*:impl/domain/repository/`, cài đặt `internal` ở `feature:*:impl/data/repository/` | data source, `NetworkMonitor`, `@IoDispatcher` | `DataResult<T>` / `Flow<DataResult<T>>` | không ném: mọi lời gọi data source bọc `dataResultOf` / `asDataResult` |
| **UseCase** | `:business:pokemon:api` (interface) + `:impl/domain/usecase/` (`Impl` internal); `feature:*:api` (public) hoặc `feature:*:impl/domain/usecase/` (internal, chỉ ghép use case cho riêng màn hình / dữ liệu riêng của feature) | Repository, UseCase khác, `NetworkMonitor`, `AppInfo`, wrapper platform không ném lỗi (vd. `AppLocaleController`), tiện ích thuần (`Clock`) | `AppResult<T>` / `Flow<AppResult<T>>` | không ném, không `try` |
| **ViewModel** | `feature:*:impl/presentation/` (nhiều màn: `presentation/<screen>/`) | **chỉ** UseCase, `Navigator`, tham số `@Assisted` — **không** `Context` / `Resources` / `Application` | `StateFlow<UiState>`; text trong UiState là `UiText` / `UiMessage` (designsystem.md §2), resolve ở Compose | không ném, không `try` |
| **Navigation glue** (interceptor, `DeepLinkHandler`, `EntryProviderInstaller`) | `feature:*:impl/navigation/` | UseCase, `Navigator` | theo contract core | không `try` |

- `CancellationException` luôn được ném lại — chỉ helper trong `core:common-kotlin` (`dataResultOf`, `asDataResult`) bắt exception, nên luật này tự đúng.
- **Cấm `runCatching`** trong toàn bộ `domain` / `data` / `feature` (nó nuốt `CancellationException`).
- Repository là chỗ **duy nhất** dịch exception → `DataError`. UseCase là chỗ **duy nhất** dịch `DataError` → `AppError` (mặc định `toAppError()`, use case được map riêng khi có ngữ cảnh, vd. offline + `NotFound` → `NoConnection`).
- ViewModel chỉ `when (result) { is Success -> …; is Failure -> … }` (hoặc `onSuccess` / `onFailure`), map sang `UiState`.

### 1.1. Domain, data, feature: ai làm gì

Sơ đồ và bảng dưới vẽ cho `:business:*` (Pokémon); feature có dữ liệu riêng chia `domain` / `data` y như vậy ngay trong `:impl`.

```
feature:*:impl ──▶ :business:pokemon:api  ◀── :business:pokemon:impl   (chỉ :app phụ thuộc :impl để Hilt gom binding)
 UI, ViewModel      model, use case interface,   domain/ (repository interface, Impl), data/
                    PokemonFormat                (Retrofit, DTO, Room, mapper): mọi thứ internal
```

| Loại logic | Đặt ở | Ví dụ |
|---|---|---|
| Hạ tầng dùng chung | `core:*` | gắn token qua `@AppInterceptors`, timeout, `toNetworkDataError`, `NetworkMonitor` |
| **Làm thế nào** lấy / lưu dữ liệu | `data/` (của `:business:pokemon:impl` hoặc `feature:*:impl`) | kiểm tra offline trước khi gọi API (`NetworkMonitor` → `Network.NoConnection`), endpoint, DTO, mapper, Room, luật merge, chuỗi gọi API chỉ để lấy được dữ liệu (nếu có) |
| **Khi nào / có được không** — quyết định nghiệp vụ | `domain/usecase/` | network-first (thứ tự fetch → đọc cache), offline + `NotFound` → `NoConnection`, 404 khi search là kết quả "không tìm thấy" |
| Ghép riêng cho một màn hình | `feature:*:impl/domain/usecase/` | favourite chỉ hiện khi đã đăng nhập (ghép `auth:api` + use case favourite của chính module) |
| Hiển thị | `feature:*:impl/presentation/` | UiState, ViewModel, UI |

- **Data chỉ trả sự thật** (lấy được hay không, lỗi gì) qua `DataResult`; không biết đăng nhập, ngữ cảnh màn hình, không inject use case. Mọi quyết định dựa trên kết quả đó thuộc về use case.
- **Repository interface nói ngôn ngữ nghiệp vụ**: `observe*` (đọc local), `refresh*` (network → lưu), lệnh ghi nghiệp vụ (`toggle`, `remove`, `clear`). Không lộ hàm kỹ thuật như `save*` / `upsert*`.
- **Phải gọi A trước mới lấy được B** — hỏi: use case có cần biết A không?
  - A chỉ phục vụ việc gọi B, nơi khác không dùng (config, id trung gian, session key...) → repository trong `data` tự gọi tuần tự, có thể cache A.
  - A áp dụng cho mọi request (token, handshake, refresh token) → interceptor / authenticator đóng góp vào `core:network`.
  - A có nghĩa nghiệp vụ, UI hiển thị, hoặc domain khác cũng dùng (vùng, gói subscription, điều khoản) → use case gọi repository A rồi truyền kết quả làm tham số cho repository B (`refreshPage(offset, limit, region)`).
- Tên module tin nhắn (T65): `:feature:inappmessage` (tin in-app và công tắc "tin khuyến khích", công tắc này áp cho cả tin in-app lẫn push) và `:feature:pushnotification` (token, quyền thông báo, hiện thông báo).
- **Chỉ model nhiều feature cùng dùng vào `:business:*`** — hiện chỉ Pokémon (`:konsist` luật 14 báo nếu có thư mục model khác). Không thêm module business khác; dữ liệu của một feature (favourite, token, credit, quiz, flag onboarding / push, heartbeat, ngôn ngữ) nằm trong `feature:<x>:impl` theo cùng luật layer: `domain/repository/` chứa repository interface (`XxxRepository.kt`), `domain/usecase/` chứa use case, `data/repository/` chứa cài đặt (`XxxRepositoryImpl.kt`), `data/remote/` chứa API, DTO, `data/local/` chứa Room / DataStore. Chiều phụ thuộc luôn là `data` → `domain` (§5 luật 13). Feature khác chỉ dùng dữ liệu đó qua use case interface ở `:feature:<x>:api` (vd. Details dùng `ObserveIsFavouriteUseCase`, `ToggleFavouriteUseCase` của `:feature:favourite:api`), không qua `:impl`.
- Repository không gọi repository khác; ghép nhiều nguồn chỉ diễn ra ở use case (vd. `ObserveFavouritePokemonUseCase` của favourite ghép favourite + `PokemonRepository`). Ngoại lệ có chủ đích (T25d, T41c): `FavouriteRepositoryImpl.refresh()` đưa summary Pokémon của favourite cho `PokemonRepository.rememberSummaries` để danh sách favourite hiện được ngay.

### 1.2. Hai dạng hàm: observe (Flow) và one-shot (suspend)

Áp dụng giống nhau ở Repository (`DataResult`) và UseCase (`AppResult`):

| | **Observe** | **One-shot** |
|---|---|---|
| Chữ ký | `fun observeX(...): Flow<DataResult<T>>` (không `suspend`), tên bắt đầu `observe` | `suspend fun x(...): DataResult<T>`, tên là động từ (`save`, `toggle`, `fetch`, `clear`...) |
| Dùng cho | **Chỉ đọc local** (Room, DataStore, SecureStorage) — dữ liệu có thể đổi theo thời gian | **Mọi lệnh ghi**, **mọi lời gọi network**, đọc một lần |
| Helper ở Repository | `asDataResult` | `dataResultOf` |
| Khi lỗi | Phát `Failure` rồi **tự subscribe lại** nguồn (backoff), luồng **không bao giờ kết thúc vì lỗi**; phần tử sau có thể lại là `Success` | Trả **đúng một** `Failure`, **không tự retry** |
| Ai quyết định thử lại | Repository (tự động) | Người gọi: user bấm Retry, hoặc use case quyết định |

- **Không có Flow cho lệnh ghi hoặc network**: network không phải luồng dữ liệu, ghi là hành động.
- **One-shot không tự retry** vì lệnh ghi có thể không idempotent (`toggle` chạy 2 lần = về trạng thái cũ) và việc gọi lại network nên do user / nghiệp vụ quyết định.
- **Đọc một lần từ luồng**: `observeX().first()` lấy phần tử đầu tiên, có thể là `Failure`, và không chờ lần subscribe lại. Dùng trong interceptor và use case one-shot (vd. `IsOnboardingCompletedUseCase`, `SearchPokemonUseCase` đọc lại kết quả).
- **Kết hợp**: `networkFirst` = fetch one-shot rồi observe. Nhánh `Failed` là lỗi của phần one-shot → phát `Failure` và không phát thêm; tải lại bằng cách gọi lại use case (Retry). Khi đã vào phần observe thì theo luật observe.
- ViewModel xử lý từng phần tử của Flow như nhau (`Success` / `Failure`), không cần subscribe lại.

### 1.3. Cấu trúc package (từ T41a)

Giống nhau ở mọi `:feature:*:impl` (gốc `com.khangtm.pokepoke.feature.<x>.impl`). Chỉ tạo thư mục khi có file; thư mục = package.

```
presentation/                      feature có MỘT màn: XxxScreen, XxxRoute, XxxViewModel, XxxUiState, XxxUiAction, XxxPreviews
presentation/components/           composable con của màn: mỗi file một composable chính, helper private đi kèm
presentation/<screen>/[components/]  feature có TỪ HAI màn (vd. me: `me/`, `sessions/`): mỗi màn một thư mục như trên,
                                   không file nào nằm trực tiếp trong presentation/; composable dùng chung ở presentation/components/
domain/                            phần domain không phải ba loại dưới: SessionCleaner, SessionInitializer, UsageRecorder,
                                   extension dùng chung, port platform (AppLocaleController)
domain/model/                      data class / enum / sealed của domain
domain/usecase/                    use case (interface + Impl) và kiểu là tham số / kết quả của riêng nó
domain/repository/                 interface repository
data/remote/                       Retrofit Api, DTO, data source mạng (SessionRefresher)
data/local/                        Room, DataStore, cache trong RAM, mapper entity
data/repository/                   cài đặt repository
di/  navigation/                   như cũ
google/ network/ trigger/ notification/ message/ topic/ platform/ locale/   package platform, như cũ
```

Một model business (hiện chỉ `pokemon`) là `:business:<model>:api` + `:impl`, cùng hình dạng với feature (T67):

```
business/pokemon/api/    model, use case interface + kiểu kết quả, PokemonFormat (phẳng, như feature api)
business/pokemon/impl/   domain/{repository,usecase}/  data/{remote,local,repository}/  di/
```

- Thêm màn thứ hai vào một feature: chuyển màn đang có vào thư mục riêng trong cùng PR (luật 14 báo nếu quên).
- Một file một kiểu chính. DTO của một API gom trong `XxxDtos.kt` (hoặc `XxxDto.kt` nếu chỉ có một).
- `:feature:*:api` và `:core:*` không theo cấu trúc này (package giữ nguyên).
- Test nằm cùng package với code nó kiểm; fake / fixture dùng chung nằm ở package của thứ nó giả.
- **Đổi tên / chuyển class có tên bị lưu trên máy** (Room database / bảng, key DataStore, service trong manifest, `NavKey`) phải giữ dữ liệu của bản đã cài. Tên class của `@Database` chỉ quyết định thư mục `schemas/` (chuyển bằng `git mv`), không ảnh hưởng file database.

## 2. Bảng dịch lỗi

| Nguồn | Exception / tình huống | `DataError` (Repository) | `AppError` mặc định (UseCase) |
|---|---|---|---|
| Network | `SocketTimeoutException` | `Network.Timeout` | `NoConnection` |
| | `IOException` khác | `Network.NoConnection` | `NoConnection` |
| | `HttpException` 404 | `NotFound` | `NotFound` |
| | `HttpException` khác | `Network.Http(code, errorCode)` — `errorCode` = `error.code` trong body lỗi (parser `HttpErrorCodeParser` của app), null nếu không đọc được | `Server(code, errorCode)` — UI hiện text đã dịch theo `errorCode` (`error_*` trong `:ui:translation`), code lạ / null → text `Server` chung; không hiện `error.message` của server |
| | `SerializationException`, lỗi map DTO (`IllegalArgumentException`) | `Network.Parse(e)` | `Unknown(e)` |
| Local | lỗi khi đọc Room / DataStore / Tink | `Local.Read(e)` | `Unknown(e)` |
| | lỗi khi ghi | `Local.Write(e)` | `Unknown(e)` |
| | observe một bản ghi không tồn tại | `NotFound` | `NotFound` |
| Khác | mọi thứ còn lại | `Unexpected(e)` | `Unknown(e)` |

Network dùng `Throwable.toNetworkDataError(parser)` (`core:network`; `parser` = `HttpErrorCodeParser` inject vào repository, đọc `errorCode` từ body lỗi). Repository gọi network thì map DTO → model **bên trong** `dataResultOf`, để lỗi map cũng thành `Network.Parse`.

## 3. Kết quả nghiệp vụ ≠ lỗi

Định nghĩa:

- **`Success`** = lời gọi **có câu trả lời** — kể cả khi câu trả lời là "Google token bị từ chối" hay "không tìm thấy".
- **`Failure`** = **không có câu trả lời** vì sự cố kỹ thuật (mạng, storage, server, dữ liệu được yêu cầu không tồn tại).

Kết quả nghiệp vụ mà UI hiển thị như một trạng thái bình thường là **giá trị trong `Success`**, có kiểu riêng:

- Tên kiểu `XxxOutcome`, dạng `sealed interface`, mỗi trường hợp là một `data class` / `data object` mang đủ dữ liệu của nó.
- **Cấm** dùng các từ `Success`, `Failure`, `Error`, `Ok` trong tên trường hợp (tránh `Success(LoginOutcome.SUCCESS)`). Đặt theo nghĩa nghiệp vụ: `LoggedIn`, `InvalidGoogleToken`, `Found`, `NotFound`.

| Tình huống | Trả về |
|---|---|
| Backend từ chối Google ID token (`401 invalid_google_token`) | `Success(LoginOutcome.InvalidGoogleToken)` |
| Đăng nhập đúng | `Success(LoginOutcome.LoggedIn(session))` |
| Search không có kết quả (API trả `items` rỗng, 404, hoặc `400 invalid_parameter` vì query backend không nhận) | `Success(SearchOutcome.NotFound)` |
| Search offline và cache không có | `Failure(NoConnection)` — không biết Pokémon có tồn tại hay không |
| Mở Details (vd. deeplink) với id không tồn tại | `Failure(NotFound)` — user đi theo link sai, không phải đang tìm kiếm → màn lỗi |
| Chưa đăng nhập | `Success(AuthState.LoggedOut)` |
| Đọc cache do offline | `Success(DataSnapshot(value, isOffline = true))` |

ViewModel xử lý hai tầng, đọc tự nhiên:

```kotlin
when (result) {
    is AppResult.Success -> when (val outcome = result.value) {
        is LoginOutcome.LoggedIn -> navigateNext()
        LoginOutcome.InvalidGoogleToken -> showInvalidGoogleToken()
    }
    is AppResult.Failure -> showError(result.error)
}
```

## 4. Quy ước viết

```kotlin
// Use case: fun interface + Impl, mỗi use case một việc. Tên: động từ + danh từ + UseCase.
internal fun interface SearchPokemonUseCase { suspend operator fun invoke(query: String): AppResult<SearchOutcome> }
internal class SearchPokemonUseCaseImpl @Inject constructor(...) : SearchPokemonUseCase { ... }
// Hilt: @Binds trong di/ của module.

// Repository: interface ở <impl>/domain/repository/ + Impl (internal) ở <impl>/data/repository/; <impl> là :business:pokemon:impl hoặc feature:*:impl.
// Mọi hàm không private trả DataResult; không có property public.
interface PokemonRepository {                                    // business/pokemon/impl/domain/repository
    suspend fun refreshPage(offset: Int, limit: Int): DataResult<Unit>
    // ...
}
internal class PokemonRepositoryImpl @Inject constructor(        // business/pokemon/impl/data/repository
    private val api: PokemonApi,
    private val dao: PokemonDao,
) : PokemonRepository {
    override suspend fun refreshPage(offset: Int, limit: Int) =
        dataResultOf({ it.toNetworkDataError(errorCodeParser) }) { api.list(offset, limit).toPage() }
            .flatMap { page -> dataResultOf({ DataError.Local.Write(it) }) { dao.saveList(page.items, offset, page.totalCount) } }
}
```

- **Mỗi use case một file**, tên file theo use case: interface + `Impl` cùng module thì ở chung `XxxUseCase.kt` (interface trước); interface ở `:feature:*:api` mà `Impl` ở `:impl` thì `XxxUseCase.kt` (api) + `XxxUseCaseImpl.kt` (impl). Kiểu / hằng số là kết quả hoặc tham số của riêng một use case nằm cùng file đó. Test: `XxxUseCaseTest.kt`, fake / fixture dùng chung nằm ở file hỗ trợ của package.
- Use case chỉ đọc lại dữ liệu (pass-through) **vẫn phải có** — ViewModel không bao giờ gọi Repository.
- Use case đọc một lần từ Flow: `repository.observeX().first().toAppResult()`.
- Fake để test:
  - ViewModel: use case là `fun interface` → fake bằng lambda (`ToggleFavouriteUseCase { AppResult.Success(true) }`) hoặc fake trong `testFixtures` của module chứa contract (`:api`, vd. `FakeFavourites` của `:feature:favourite:api`).
  - UseCase: fake Repository trong `src/test` của chính module (`FakePokemonRepository`, `FakeFavouriteRepository`); module khác fake use case của `:api` (lambda, hoặc testFixtures như `FakePokemonSummaries`).
  - Repository: test với data source thật trong môi trường test (Room in-memory, `MockWebServer`, `FakeKeyValueStore`) và kiểm tra **từng dòng** bảng §2 mà repository đó gặp.

## 5. Checklist review (quy ước bắt buộc)

Không áp dụng cho `:core:*` và `:debugtool` (trừ luật 11, 12). Trước khi commit mỗi task, tự rà. Luật đánh dấu 🤖 được test kiến trúc trong module `:konsist` kiểm tra tự động (`./gradlew check`, từ T15e):

| # | Luật |
|---|---|
| 1 | Hàm `invoke` của mọi `*UseCase` trả `AppResult<…>` hoặc `Flow<AppResult<…>>`. `SessionCleaner.clear` cũng vậy. |
| 2 | Mọi hàm không `private` của `*Repository` / `*RepositoryImpl` trả `DataResult<…>` hoặc `Flow<DataResult<…>>`; không có property không `private`. |
| 3 🤖 | Tham số constructor của `*ViewModel` chỉ là `*UseCase`, `Navigator`, hoặc tham số `@Assisted`. |
| 4 | `*UseCaseImpl` không inject data source (`*Api`, `*Dao`, `*Database`, `KeyValueStore(Factory)`, `SecureStorage(Factory)`). |
| 5 | Package `presentation`, `domain`, `navigation` không có `catch`; không có `runCatching` ở bất kỳ đâu trong `domain` / `data` / `feature`; module `:business:*:api` không có `catch`. |
| 6 | Hàm trả `Flow` tên bắt đầu `observe` (use case: `Observe…UseCase`) và không `suspend`; hàm one-shot là `suspend`, không trả `Flow`. Lệnh ghi và network luôn one-shot (§1.2). |
| 7 | Package `presentation` không import `..impl.data..`, `retrofit2..`, `androidx.room..`. |
| 8 | Kết quả nghiệp vụ là `sealed interface XxxOutcome` nằm trong `Success`; tên trường hợp không chứa `Success` / `Failure` / `Error` / `Ok` (§3). |
| 9 | `data/` không inject use case, không chứa quyết định nghiệp vụ (§1.1); ngoại lệ: repository của feature đưa dữ liệu sang model business qua use case của `:business:*:api` (`RememberPokemonSummariesUseCase`). Repository interface không có hàm kỹ thuật `save*` / `upsert*`. |
| 10 | `:business:*:api` là Kotlin/JVM thuần, không Hilt; không phụ thuộc thêm thư viện ngoài coroutines, `core:common-kotlin`. |
| 11 🤖 | Mọi `*ViewModel` (kể cả `:debugtool`): file không import `android.content.Context`, `android.content.res.Resources`, `android.app.Application`; không kế thừa `AndroidViewModel`; không có tham số `@ApplicationContext`. Text cho UI là `UiText` / `UiMessage`. `*ViewModel` cũng không import `..ui.designsystem..`: kiểu nói với màn hình ở `:ui:state`. |
| 12 🤖 | Source production (`src/main`): mỗi file khai báo tối đa một use case (`XxxUseCase` và `XxxUseCaseImpl` tính là một); file tên `XxxUseCase.kt`, hoặc `XxxUseCaseImpl.kt` nếu chỉ chứa impl. Test / testFixtures ngoài phạm vi. |
| 13 🤖 | Source production (`src/main`): file trong package `domain` (`feature:*:impl`, `:business:*`) không import package `data` của project (`..impl.data..`). Repository interface ở `domain`, cài đặt ở `data`. |
| 14 🤖 | Source production (`src/main`) của `:feature:*:impl`, `:business:*:impl`: mỗi file ở đúng thư mục của loại (§1.3), thư mục khớp package, không có package lạ; `:business:*` chỉ có thư mục model `pokemon` (§1.1). `*UseCase(Impl)` → `domain/usecase`; interface `*Repository` → `domain/repository`; `*RepositoryImpl` → `data/repository`; interface `*Api`, `*Dto` → `data/remote`; `@Dao` / `@Database` / `@Entity`, `*Dao` / `*Database` / `*Entity` → `data/local`; `*ViewModel` / `*UiState` / `*UiAction` và file `*Screen` / `*Route` / `*Previews` → `presentation` (feature một màn) hoặc `presentation/<screen>` (từ hai màn; không lẫn hai cách); data class / enum / sealed của domain → `domain/model` (hoặc file use case của nó); trong `data/` không có file nằm trực tiếp. |
| 15 🤖 | `:core:*` không biết DI: không import `dagger.*`, `build.gradle.kts` không apply Hilt. Core mở hàm tạo, `:app` nối (`di/core/`); qualifier `javax.inject` được phép. |

Luật chưa có 🤖 có thể chuyển dần sang `:konsist` (thêm hàm test, không đổi thiết kế).
