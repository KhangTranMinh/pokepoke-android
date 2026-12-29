# Screens

> Mọi screen theo pattern ở [plan.md](../plan.md) mục 7. Contract ở [contracts.md](contracts.md), layer ở [layers.md](layers.md), component ở [designsystem.md](designsystem.md), deeplink ở [deeplinks.md](deeplinks.md).

## 0. Quy ước file cho mỗi screen

```
feature/<x>/impl/src/main/kotlin/com/khangtm/pokepoke/feature/<x>/impl/
  data/{remote,local,repository}/   ← CHỈ feature có dữ liệu riêng: API + DTO, cache / Room / DataStore, XxxRepositoryImpl
  domain/{model,usecase,repository}/ ← model, UseCase nội bộ (fun interface + Impl: dữ liệu riêng của feature, hoặc ghép
                     use case của :business:pokemon:api cho màn hình), repository interface của dữ liệu riêng (layers.md §1.3)
                     (Pokémon: model + use case ở :business:pokemon:api, API / Room ở :business:pokemon:impl — contracts.md §8)
  presentation/            ← từ hai màn trở lên: presentation/<screen>/ (layers.md §1.3)
    <Screen>UiState.kt
    <Screen>UiAction.kt
    <Screen>ViewModel.kt
    <Screen>Route.kt       ← chỉ chứa @Composable <Screen>Route(...) (excluded khỏi coverage)
    <Screen>Screen.kt      ← @Composable <Screen>Screen(state, onAction, modifier)
    components/            ← composable con của màn, mỗi file một composable chính
    <Screen>Previews.kt    ← PreviewParameterProvider + @Preview
  navigation/      ← EntryProviderInstaller, TopLevelDestination, DeepLinkHandler, interceptor
  di/              ← Hilt module
```

- ViewModel nhận tham số từ key qua **assisted injection**: `@HiltViewModel(assistedFactory = X.Factory::class)` + `hiltViewModel<X, X.Factory>(creationCallback = { it.create(key.pokemonId) })`.
- Layer, kiểu kết quả, luật lỗi: [layers.md](layers.md). ViewModel chỉ inject UseCase + `Navigator` + tham số `@Assisted`.
- `Failure(e)` hiển thị dạng snackbar dùng `e.toUiMessage()` (ui:state), trừ khi screen nói khác.
- Route nhận `modifier` và ViewModel mặc định `hiltViewModel()`.
- Screen nhận thêm `snackbarHostState` nếu cần hiển thị `UiMessage`.
- Test mỗi screen: `<Screen>ViewModelTest` (unit, fake use case), `<UseCase>Test` cho mỗi use case nội bộ của feature (fake repository / fake use case), `<Repository>Test` cho mỗi repository của feature (data source thật trong môi trường test, phủ bảng lỗi layers.md §2) + `<Screen>ScreenTest` (Compose UI test Robolectric: hiển thị đúng theo state, click phát đúng action) + `<Screen>ScreenshotTest` (Roborazzi trên các state mẫu của Previews).

---

## 1. `:app` và `:feature:main` (shell)

### 1.1. `:app`

- `PokePokeApplication` (`@HiltAndroidApp`, implements `SingletonImageLoader.Factory`): Coil `ImageLoader` với `OkHttpNetworkFetcherFactory` dùng **OkHttpClient riêng** (không có interceptor debug), `crossfade(true)`.
- Hilt module của app: `@BaseUrl` = `BuildConfig.BASE_URL` (theo flavor, sinh từ `configs/env/config.toml`, build.md §4b; mỗi flavor một backend Pokepoke: `dev` = `https://dev.pokepoke-khang.duckdns.org/`, `qa` và `stg` = `https://qa.pokepoke-khang.duckdns.org/`, `prod` = `https://pokepoke-khang.duckdns.org/`; path API có tiền tố `v1/`), `DeepLinkConfig(setOf(BuildConfig.DEEPLINK_SCHEME), setOf(BuildConfig.DEEPLINK_HOST))` (theo flavor, deeplinks.md §1).
- `MainActivity : AppCompatActivity` (`@AndroidEntryPoint`; AppCompat cần để đổi ngôn ngữ trên Android 11–12):
  - `installSplashScreen().setKeepOnScreenCondition { navigator.backStack.isEmpty() }`, `enableEdgeToEdge()`.
  - `savedInstanceState == null && navigator.backStack.isEmpty()`: nếu `intent.data != null` → `deepLinkDispatcher.dispatch(uri)`; nếu không có hoặc dispatch trả `false` → `navigator.execute(ResetTo(listOf(HomeNavKey)))`.
  - `onNewIntent`: `intent.data?.let { deepLinkDispatcher.dispatch(it.toString()) }`.
  - `push_opened` (T38): ở `onCreate` (chỉ khi `savedInstanceState == null` và không mở lại từ Recents) và `onNewIntent`, nếu extra `EXTRA_PUSH_TOPIC` = topic của bản build → `TrackEventUseCase`, **trước** khi dispatch deeplink.
  - `setContent { PokeTheme { MainShell(navigator, destinations) { NavDisplay(...) } } }` (kèm `shellEffects` và `overlays`: contracts.md §12).
- `NavDisplay`:
  - `backStack = navigator.backStack`, `onBack = { if (!navigator.goBack()) finish() }`.
  - `entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator())`.
  - `sceneStrategies = listOf(rememberListDetailSceneStrategy())` (Navigation 3 1.2.2: overload `sceneStrategy` số ít đã `DeprecationLevel.HIDDEN`, decisions.md T14).
  - `entryProvider = entryProvider { installers.forEach { it.install(this) } }`.
- Manifest: `MainActivity` `launchMode="singleTask"`, `configChanges="orientation|screenSize|screenLayout|smallestScreenSize"`, theme `Theme.PokePoke.Starting`, intent-filter theo deeplinks.md; `android:enableOnBackInvokedCallback="true"`; service `androidx.appcompat.app.AppLocalesMetadataHolderService` (`enabled=false`, `exported=false`, meta-data `autoStoreLocales=true`).
- Locale: `res/resources.properties` chứa `unqualifiedResLocale=en`; `androidResources.generateLocaleConfig = true`.
- `app_name` = "PokePoke" trong `ui/translation/src/main/res/values/non-translation.xml` (không dịch; hiện là "Poke Poke" chuyển từ project gốc ở T07a — T14 đổi). Flavor `dev` / `qa` / `stg` override thành "PokePoke Dev" / "PokePoke QA" / "PokePoke STG" bằng `app/src/<flavor>/res/values/non-translation.xml` (build.md §4a, làm ở T13c).
- Theme XML: `Theme.PokePoke.Starting` (parent `Theme.SplashScreen`, `windowSplashScreenBackground` = primary light `#BE1E37` / dark `#7F1420` trong `values-night`, `windowSplashScreenAnimatedIcon` = `@drawable/ic_splash_pokeball` (Pokéball không nhãn, T32), `postSplashScreenTheme` = `@style/Theme.PokePoke`).

### 1.2. `MainShell` (`:feature:main:impl`)

```kotlin
@Composable
fun MainShell(
    navigator: Navigator,
    destinations: Set<TopLevelDestination>,
    effects: Set<ShellEffect> = emptySet(),
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
)
```

- Tab hiện có (T40a): Home (0), Explore (1), Favourite (2), Me (3). Chỉ hiện destination có `isVisible = true`; chưa destination nào trả lời xong thì chưa vẽ tab nào (lúc đó splash còn giữ), nên tab không xê dịch khi mở app. Đang **đứng ở gốc** một tab bị ẩn (back stack một key) → `ResetTo` tab hiện đầu tiên (Home); có màn đè lên trên thì đợi tới khi Back về.
- `NavigationSuiteScaffold`: item từ `destinations.sortedBy { it.order }`; label `stringResource(label)`; icon `selectedIcon` khi chọn.
- Tab được chọn = destination có `key == navigator.backStack.firstOrNull()`.
- Click tab: `navigator.execute(ResetTo(listOf(dest.key)))` (click lại tab đang chọn cũng reset về gốc tab).
- **Ẩn** thanh điều hướng khi `backStack.lastOrNull() is FullScreen` hoặc `backStack.firstOrNull()` không phải key của destination nào (vd. đang ở Onboarding).
- Kiểu thanh (bottom bar / rail) do `NavigationSuiteScaffold` tự chọn theo window size.
- **`effects`** (T26, `ShellEffect` ở `:feature:main:api`, contracts.md §12): mỗi effect được gọi `Content(isNavigationBarVisible)` một lần cạnh thanh điều hướng, không vẽ gì. Hiện có hai effect. `:feature:featureflag` (T36): rời màn `FeatureGated` khi cờ tắt và hiện toast `featureflag_paused` (contracts.md §12d). Push: xin quyền `POST_NOTIFICATIONS` (chỉ Android 13+; minSdk 30 nên dưới 13 không hỏi) **một lần**, khi thanh điều hướng đang hiện (gốc back stack là tab và đỉnh không phải `FullScreen`, tức đã xong Onboarding / Login), chưa có quyền và chưa từng hỏi. Có kết quả (đồng ý hay từ chối) thì ghi cờ đã hỏi (`push` / `permission_asked`); không màn giải thích, không hỏi lại (từ chối rồi thì bật trong Cài đặt hệ thống).

### 1.2a. Notification Pokémon ngẫu nhiên (`:feature:pushnotification:impl`, T26)

Không phải màn hình; không có screenshot. Dựng từ tin FCM chỉ có `data` (backend api.md §10.3).

| Thành phần | Giá trị |
|---|---|
| Channel | id `random_pokemon`, tên `pushnotification_channel_name` (en "Random Pokémon" / vi "Pokémon ngẫu nhiên"), mô tả `pushnotification_channel_description`, importance mặc định; tạo khi cần |
| Tiêu đề | `pushnotification_random_pokemon_title` (en "Pokémon of the moment" / vi "Pokémon của lúc này") |
| Nội dung | `pushnotification_random_pokemon_text` (en "Meet %1$s! Tap to see its details." / vi "Gặp %1$s nào! Bấm để xem chi tiết."), `%1$s` = `PokemonFormat.displayName(pokemonName)` như Home; thiếu tên thì `PokemonFormat.displayId(id)` (`#0025`) |
| Ngôn ngữ | Theo ngôn ngữ của app (service không có activity nên áp `AppCompatDelegate.getApplicationLocales()` thủ công; Android 13+ hệ thống tự áp) |
| Icon nhỏ | `pushnotification_ic_notification` (vector đơn sắc, Pokéball: nửa trên đặc, nửa dưới viền, khe ngang, nút tròn; T32) |
| Màu nhấn | `setColor(pushnotification_accent)`: prod `#BE1E37`, dev / qa / stg màu riêng (build.md §4a) |
| Ảnh | `imageUrl` qua Coil, giới hạn ~5 s; lỗi / quá hạn hoặc placeholder thì không có ảnh. Có ảnh: large icon + `BigPictureStyle` |
| Hành vi | `autoCancel`, một notification id cố định (tin mới thay tin cũ), hiện cả khi app đang mở; bấm → deeplink `pokemon/{id}` (deeplinks.md §1, §3) |

### 1.3. List-detail (điện thoại gập / tablet)

- Entry `HomeNavKey`, `FavouriteNavKey`: `metadata = ListDetailSceneStrategy.listPane(detailPlaceholder = { DetailPlaceholder() })`.
- Entry `DetailsNavKey`: `metadata = ListDetailSceneStrategy.detailPane()`.
- `DetailPlaceholder` (trong home và favourite impl, dùng `EmptyState` + icon Pokeball): `home_detail_placeholder` "Select a Pokémon to see details" / "Chọn một Pokémon để xem chi tiết".
- Mở Details từ list: nếu `backStack.last() is DetailsNavKey` → `ReplaceTop(DetailsNavKey(id))`, ngược lại `Push(DetailsNavKey(id))`.

### 1.4. Cập nhật app (`:feature:appupdate:impl`, T35)

`MainActivity`: `AppUpdateRoute { PokePokeApp(...) }`. `AppUpdateViewModel` (sống theo activity) gọi `GET v1/app-config` một lần khi khởi động, không chặn UI, lỗi thì bỏ qua.

| State (`AppUpdateUiState`) | Hiển thị |
|---|---|
| mặc định | chỉ app |
| `availableVersion` | banner `secondaryContainer` ở trên cùng (dưới status bar): "Đã có phiên bản mới", nút "Cập nhật" (khi có URL), nút đóng (nhớ theo version). Màn bên dưới không pad status bar lần nữa |
| `isRequired` | **thay toàn bộ app** (không compose nội dung nào, kể cả dialog): icon + tiêu đề + thông báo, nút "Cập nhật" mở store (ẩn khi không có URL). Không đóng được; Back thoát app. Không đăng xuất, không xóa dữ liệu |

Screenshot: `app_update_banner`, `app_update_required`, `app_update_required_no_url` (light / dark).

---

## 2. Onboarding (`:feature:onboarding:impl`)

Key: `OnboardingNavKey(pending)` (FullScreen). Không có tab.

```kotlin
data class OnboardingUiState(val page: Int = 0, val pageCount: Int = 3, val isFinishing: Boolean = false) {
    val isLastPage get() = page == pageCount - 1
}
sealed interface OnboardingUiAction {
    data class PageChanged(val page: Int) : OnboardingUiAction
    data object Next : OnboardingUiAction      // trang cuối → Finish
    data object Skip : OnboardingUiAction      // = Finish
    data object Finish : OnboardingUiAction
}
```

- Layout: `HorizontalPager` 3 trang. Mỗi trang: icon minh họa 120.dp màu primary trong vòng tròn `primaryContainer` 200.dp, tiêu đề `headlineMedium`, mô tả `bodyLarge` căn giữa. Dưới: page indicator (3 chấm, chấm hiện tại dài 24.dp màu primary), nút chính "Next"/"Get started". Góc trên phải: "Skip" (ẩn ở trang cuối).
- Use case (internal): `CompleteOnboardingUseCase`, `IsOnboardingCompletedUseCase` (contracts.md §9).
- `Finish`: `isFinishing = true` → `completeOnboarding()` → (Success hoặc Failure, đều đi tiếp) `navigator.execute(key.pending)`.
- Back hệ thống ở onboarding: thoát app (stack chỉ có 1 key).

| Trang | Icon | Title (en / vi) | Body (en / vi) |
|---|---|---|---|
| 1 | Pokeball | Discover Pokémon / Khám phá Pokémon | Browse more than a thousand Pokémon with artwork and details. / Duyệt hơn một nghìn Pokémon kèm hình ảnh và thông tin chi tiết. |
| 2 | Search | Find them fast / Tìm kiếm nhanh | Search any Pokémon by its exact name or number. / Tìm Pokémon theo đúng tên hoặc số thứ tự. |
| 3 | FavouriteSelected | Keep your favourites / Lưu Pokémon yêu thích | Sign in to save Pokémon and come back to them anytime. / Đăng nhập để lưu Pokémon và xem lại bất cứ lúc nào. |

Nút: `onboarding_next` Next/Tiếp, `onboarding_skip` Skip/Bỏ qua, `onboarding_get_started` Get started/Bắt đầu.

---

## 3. Login (`:feature:auth:impl`)

Key: `LoginNavKey(pending)` (FullScreen).

```kotlin
data class LoginUiState(
    val isSubmitting: Boolean = false,        // từ lúc bấm nút Google tới khi backend trả lời: nút hiện `loading`
    val message: UiMessage? = null,
)

sealed interface LoginUiAction {
    data object GoogleClicked : LoginUiAction                        // isSubmitting = true; LoginRoute đi lấy Google ID token
    data class GoogleTokenReceived(val idToken: String) : LoginUiAction   // gọi LoginUseCase(idToken)
    data object GoogleCancelled : LoginUiAction                      // isSubmitting = false, không có message
    data object GoogleNoAccount : LoginUiAction                      // message auth_no_google_account
    data object GoogleFailed : LoginUiAction                         // message auth_google_failed
    data object Close : LoginUiAction                                // navigator.goBack()
    data object MessageShown : LoginUiAction
}
```

- Layout: `PokeTopAppBar(title = "", onBack = Close, icon Close)`. Nội dung căn giữa, rộng tối đa `maxContentWidth`: icon Pokeball 72.dp, `auth_title` "Sign in"/"Đăng nhập" (headlineMedium), `auth_subtitle` "Sign in to save your favourite Pokémon." / "Đăng nhập để lưu Pokémon yêu thích.", `PokePrimaryButton(auth_continue_with_google "Continue with Google" / "Tiếp tục với Google", loading = isSubmitting)`. Không còn ô nhập (T25c).
- Lấy Google ID token: ViewModel không biết `Context` / `Activity` (layers.md §5 luật 11) nên `LoginRoute` làm: nhận `GoogleClicked` (sau khi chuyển cho ViewModel) → `GoogleIdTokenSource.request(LocalActivity.current)` (lấy qua Hilt EntryPoint, contracts.md §10) → đưa `GoogleIdTokenResult` vào ViewModel bằng action tương ứng. Không có Activity → `GoogleFailed`.
- Đăng nhập: `GoogleTokenReceived(idToken)` → `isSubmitting = true` → `login(idToken)` (`LoginUseCase`, contracts.md §10):
  - `Success(LoginOutcome.LoggedIn)` → `navigator.goBack()` rồi `pending?.let(navigator::execute)`.
  - `Success(LoginOutcome.InvalidGoogleToken)` → `message = error_invalid_google_token_message`, `isSubmitting = false`.
  - `Failure(e)` → `message = e.toUiMessage()` (vd. `429 rate_limited`, `409 account_conflict`, mất mạng), `isSubmitting = false`.
- Màn có `SnackbarHost`.
- Back hệ thống = Close.

---

## 4. Home (`:feature:home:impl`)

Key: `HomeNavKey` (tab order 0, label `home_tab` Home/Trang chủ, icon Home).

### 4.1. Dữ liệu

Không có `data/`, `domain/`. Dùng `ObservePokemonListUseCase`, `LoadPokemonPageUseCase`, `SearchPokemonUseCase`, `PageResult`, `SearchOutcome`, `POKEMON_PAGE_SIZE` của `:business:pokemon:api` (contracts.md §8.1; API / DTO / mapper ở `:business:pokemon:impl`, §8.2; dữ liệu từ backend Pokepoke). Test ViewModel: fake use case bằng lambda.

### 4.2. State / action

```kotlin
data class HomeUiState(
    val items: List<PokemonSummary> = emptyList(),
    val initialLoad: InitialLoad = InitialLoad.Loading,
    val loadMore: LoadMoreState = LoadMoreState.Idle,
    val isOffline: Boolean = false,
    val isRefreshing: Boolean = false,
    val search: SearchUiState = SearchUiState(),
    val message: UiMessage? = null,
)
sealed interface InitialLoad { data object Loading; data object Done; data class Error(val error: AppError) }
data class SearchUiState(val query: String = "", val isActive: Boolean = false, val result: SearchResult = SearchResult.Idle)
sealed interface SearchResult {
    data object Idle; data object Loading
    data class Found(val pokemon: PokemonSummary, val isOffline: Boolean)
    data object NotFound
    data class Error(val error: AppError)
}

sealed interface HomeUiAction {
    data object Retry : HomeUiAction            // retry initial load
    data object Refresh : HomeUiAction          // pull-to-refresh
    data object ReachEnd : HomeUiAction
    data object RetryLoadMore : HomeUiAction
    data class QueryChanged(val query: String) : HomeUiAction
    data object SubmitSearch : HomeUiAction
    data object ClearSearch : HomeUiAction
    data class OpenDetails(val pokemonId: Int) : HomeUiAction
    data object MessageShown : HomeUiAction
}
```

### 4.3. Logic (ViewModel)

ViewModel inject: `ObservePokemonListUseCase`, `LoadPokemonPageUseCase`, `SearchPokemonUseCase`, `Navigator`.

- `visibleCount: MutableStateFlow(0)`. `items` = `visibleCount.flatMapLatest { observePokemonList(it) }`: `Success(list)` → `items = list`; `Failure(e)` → `message = e.toUiMessage()`.
- Áp `PageResult p`: `visibleCount = p.visibleCount`, `isOffline = p.isOffline`, `loadMore = if (p.endReached) EndReached else Idle`.
- **Init / Retry**: `initialLoad = Loading` → `loadPokemonPage(0)`: `Success(p)` → áp `p`, `initialLoad = Done`; `Failure(e)` → `initialLoad = Error(e)`.
- **Refresh**: `isRefreshing = true` → `loadPokemonPage(0)`: `Success(p)` → áp `p` (nếu `p.isOffline` thêm `message = UiMessage(R.string.ui_offline_banner)`); `Failure(e)` → `message = e.toUiMessage()`. Cuối cùng `isRefreshing = false`.
- **ReachEnd** (bỏ qua nếu `loadMore` là Loading/EndReached hoặc `initialLoad != Done`) / **RetryLoadMore**: `loadMore = Loading` → `loadPokemonPage(visibleCount)`: `Success(p)` → áp `p`; `Failure(e)` → `loadMore = Error(e)`.
- **QueryChanged**: cập nhật query; query rỗng (sau trim) → như ClearSearch.
- **SubmitSearch** (query sau trim không rỗng): `isActive = true`, `result = Loading` → `searchPokemon(query)`: `Success(SearchOutcome.Found(items, offline))` → `Found(items, offline)` (`items`: danh sách kết quả tìm gần đúng, theo thứ tự xếp hạng của server; offline theo id); `Success(SearchOutcome.NotFound)` → `NotFound`; `Failure(e)` → `Error(e)`.
- **ClearSearch**: `search = SearchUiState()` (về list hiện tại, giữ nguyên vị trí scroll).
- **OpenDetails**: theo screens §1.3.

### 4.4. Layout

- `Scaffold` + `SnackbarHost`. Phía trên: `PokeSearchField` (placeholder `home_search_hint` "Search by name or number" / "Tìm theo tên hoặc số"), padding `lg`. Có `isOffline` (list) hoặc kết quả search đọc từ cache (`Found.isOffline`) → `OfflineBanner` dưới search.
- Search active: thay list bằng kết quả — `Loading` → `LoadingState`; `Found` → `LazyVerticalGrid` y hệt list (cùng `GridCells.Adaptive`, cùng `MediaCard`; không phân trang, không pull-to-refresh); `NotFound` → `EmptyState(home_search_not_found "No Pokémon named \"%1$s\"" / "Không có Pokémon nào tên \"%1$s\"")`; `Error` → `ErrorState(onRetry = SubmitSearch)`. Back hệ thống khi search active → ClearSearch (`BackHandler`).
- List: `PullToRefreshBox` + `LazyVerticalGrid(GridCells.Adaptive(gridMinCellWidth))`, mỗi item `MediaCard(title = displayName, overline = displayId, imageUrl = thumbnailUrl)`, footer full span `LoadMoreFooter`. Gửi `ReachEnd` khi item cuối cùng hiển thị có index ≥ `items.size - 6`.
- `initialLoad`: Loading → `LoadingState`; Error → `ErrorState(onRetry = Retry)`.

### 4.5. Deeplink

`HomeDeepLinkHandler`: `[]` hoặc `["home"]` → `ResetTo(listOf(HomeNavKey))`.

---

## 5. Details (`:feature:details:impl`)

Key: `DetailsNavKey(pokemonId)` (`RequiresAuth`).

### 5.1. Dữ liệu

Không có `data/`, `domain/`. Dùng `ObservePokemonDetailUseCase` (`:business:pokemon:api`, contracts.md §8.1; một request detail gộp + mapper ở `:business:pokemon:impl`, §8.2) và `ObserveIsFavouriteUseCase`, `ToggleFavouriteUseCase` (`:feature:favourite:api`, §8b).

### 5.2. State / action

```kotlin
data class DetailsUiState(
    val content: LoadState<PokemonDetail> = LoadState.Loading,
    val isFavourite: Boolean = false,
    val message: UiMessage? = null,
)
sealed interface DetailsUiAction {
    data object Retry : DetailsUiAction
    data object Back : DetailsUiAction                         // navigator.goBack()
    data object ToggleFavourite : DetailsUiAction
    data class OpenEvolution(val pokemonId: Int) : DetailsUiAction   // id hiện tại → bỏ qua; khác → Push(DetailsNavKey(id))
    data object MessageShown : DetailsUiAction
}
```

ViewModel inject: `ObservePokemonDetailUseCase` (`:business:pokemon:api`), `ObserveIsFavouriteUseCase`, `ToggleFavouriteUseCase` (`:feature:favourite:api`), `Navigator`, `@Assisted pokemonId`.

- `content` = `retryTrigger.flatMapLatest { observePokemonDetail(id).map { it.toLoadState() }.onStart { emit(LoadState.Loading) } }` (`toLoadState()` ở ui:state); Retry → phát `retryTrigger`.
- `isFavourite` = `observeIsFavourite(id)`: `Success(b)` → `b`; `Failure` → `false` (không báo lỗi).
- ToggleFavourite → `toggleFavourite(id)` (`ToggleFavouriteUseCase`). `Failure(e)` → `message = e.toUiMessage()` (T25d: toggle đi qua server — `409 favourite_limit_reached` hiện text riêng của T25a, offline hiện text mất mạng, không đổi gì; không còn string `details_favourite_error`). `Success(true)` / `Success(false)` → `message` = `details_added_favourite` "Added to favourites" / "Đã thêm vào yêu thích" hoặc `details_removed_favourite` "Removed from favourites" / "Đã xóa khỏi yêu thích".

### 5.3. Layout

- `PokeTopAppBar(title = displayName (khi có data), onBack = Back, actions = IconButton favourite (FavouriteSelected màu primary / Favourite), contentDescription details_add_favourite / details_remove_favourite)`.
- Loading → `LoadingState`; Error → `ErrorState(onRetry = Retry)`; Content → `LazyColumn` (có `OfflineBanner` đầu nếu isOffline):
  1. **Header**: nền màu type đầu tiên alpha 0.2, bo góc dưới `extraLarge`; `RemoteImage` `detailImage`; `displayId` (titleMedium onSurfaceVariant); tên (headlineMedium); hàng `PokeChip` cho từng type (màu bảng dưới, chữ trắng nếu luminance < 0.5, ngược lại đen; text từ string `details_type_<key>`).
  2. **About** (`details_section_about` About/Thông tin): 3 cột — Height `%.1f m` (dm / 10), Weight `%.1f kg` (hg / 10), Base exp (hoặc "—").
  3. **Abilities** (`details_section_abilities` Abilities/Kỹ năng): mỗi dòng `PokemonFormat.displayName(name)`, ability ẩn có `PokeChip(details_hidden_ability "Hidden"/"Ẩn")`.
  4. **Base stats** (`details_section_stats` Base stats/Chỉ số cơ bản): mỗi stat: nhãn (`details_stat_<key>`: HP, Attack/Tấn công, Defense/Phòng thủ, Sp. Atk/Tấn công đặc biệt, Sp. Def/Phòng thủ đặc biệt, Speed/Tốc độ), giá trị, `LinearProgressIndicator(value / 255f)` màu primary.
  5. **Evolution** (`details_section_evolution` Evolution/Tiến hóa): cây đệ quy — mỗi stage là thẻ nhỏ (ảnh 64.dp + tên), stage hiện tại viền primary 2.dp; con nối bằng hàng gồm icon mũi tên + text điều kiện. Nhiều nhánh → các nhánh xếp dọc. Click stage → `OpenEvolution`. Chuỗi chỉ có 1 stage → text `details_no_evolution` "This Pokémon does not evolve." / "Pokémon này không tiến hóa.".
- Điều kiện tiến hóa: LEVEL_UP + minLevel → `details_evo_level` "Lv. %1$d"; USE_ITEM + item → `details_evo_item` "Use %1$s" / "Dùng %1$s" (item qua `displayName`); TRADE → `details_evo_trade` Trade/Trao đổi; còn lại → `details_evo_other` Special/Đặc biệt.
- Màn rộng (≥ 600.dp): About / Abilities / Stats chia 2 cột dưới header.

Bảng màu type (`presentation/components/TypeColors.kt` trong details:impl): normal `#A8A77A`, fire `#EE8130`, water `#6390F0`, electric `#F7D02C`, grass `#7AC74C`, ice `#96D9D6`, fighting `#C22E28`, poison `#A33EA1`, ground `#E2BF65`, flying `#A98FF3`, psychic `#F95587`, bug `#A6B91A`, rock `#B6A136`, ghost `#735797`, dragon `#6F35FC`, dark `#705746`, steel `#B7B7CE`, fairy `#D685AD`, unknown `#68A090`.

### 5.4. Deeplink

`DetailsDeepLinkHandler`: `["pokemon", "{id}"]` với id là số nguyên dương → `ResetTo(listOf(HomeNavKey, DetailsNavKey(id)))` (details:impl phụ thuộc `home:api`).

---

## 6. Favourite (`:feature:favourite:impl`)

Key: `FavouriteNavKey` (tab order 1, label `favourite_tab` Favourites/Yêu thích, icon Favourite). Danh sách hiển thị đọc từ cache local; server là nguồn sự thật nên màn **refresh từ server** (T25d, contracts.md §8b).

```kotlin
// message tách khỏi nội dung (T18a): xóa item cuối → Empty vẫn hiện snackbar "Đã xóa X".
data class FavouriteUiState(
    val content: FavouriteContent = FavouriteContent.Loading,
    val isRefreshing: Boolean = false,                          // đang refresh từ server (indicator pull-to-refresh)
    val isOffline: Boolean = false,                             // refresh cuối thất bại vì mất mạng, đang hiện list cache (OfflineBanner)
    val message: UiMessage? = null,
)
sealed interface FavouriteContent {
    data object Loading : FavouriteContent
    data object LoggedOut : FavouriteContent
    data object Empty : FavouriteContent
    data class Items(val items: List<PokemonSummary>) : FavouriteContent
    data class Error(val error: AppError) : FavouriteContent
}
sealed interface FavouriteUiAction {
    data object Login : FavouriteUiAction                       // Push(LoginNavKey(pending = null))
    data object Retry : FavouriteUiAction                       // subscribe lại observeFavouriteState() + refresh
    data object Refresh : FavouriteUiAction                     // pull-to-refresh
    data class OpenDetails(val pokemonId: Int) : FavouriteUiAction
    data class Remove(val pokemonId: Int) : FavouriteUiAction   // Success → message favourite_removed "Removed %1$s" / "Đã xóa %1$s" (tên lấy từ items); Failure(e) → e.toUiMessage() (server từ chối / mất mạng: không đổi gì, T25d)
    data object MessageShown : FavouriteUiAction
}
```

- ViewModel inject: `ObserveFavouriteStateUseCase` (internal, contracts.md §11), `RefreshFavouritesUseCase`, `RemoveFavouriteUseCase` (internal), `Navigator`.
- **Refresh (T25d)**: `refreshFavourites()` chạy mỗi lần tab chuyển sang `LoggedIn` (mở tab, hoặc vừa login; list đổi khi đang LoggedIn không refresh lại), khi `Refresh` (pull-to-refresh) và khi `Retry`; bỏ qua nếu đang refresh (`isRefreshing`). Sau login thành công `FavouriteSessionInitializer` tải danh sách ở nền (T25f: màn Login đóng ngay, không chờ); nếu refresh đó còn chạy lúc tab mở thì refresh của tab chờ và dùng chung kết quả (không gọi API hai lần).
  - Cache rỗng và refresh đầu tiên chưa xong → `Loading` (không nháy "Chưa có yêu thích"); cache có dữ liệu → hiện cache ngay, refresh chạy ngầm và list tự cập nhật khi xong; refresh xong mà rỗng → `Empty`.
  - `Success` → cache đã được thay bằng danh sách server, `observeFavouriteState()` tự phát lại.
  - `Failure` khi **có** item trong cache: giữ list; `NoConnection` → `isOffline = true` (hiện `OfflineBanner` trên list, mất đi sau lần refresh thành công); lỗi khác → `message = favourite_sync_error` "Couldn't sync your favourites." / "Không đồng bộ được danh sách yêu thích.".
  - `Failure` khi cache **rỗng**: `content = Error(e)` → `ErrorState(onRetry = Retry)` (giữ qua các lần cache phát lại cho tới lần refresh sau).
- `content` = `observeFavouriteState()`: `Success(LoggedOut)` → `LoggedOut`; `Success(Items(empty))` → `Empty`; `Success(Items(list))` → `Items(list.map { it.pokemon })`; `Failure(e)` → `Error(e)` → `ErrorState(onRetry = Retry)`. Đổi `content` **không** đụng `message`.
- `message` (snackbar, `MessageEffect` ở mọi `content`): `Remove` → `Success` → `favourite_removed` (tên lấy từ `content` hiện tại **trước khi** gọi xóa, vì list có thể cập nhật trước khi lệnh xóa trả về); `Failure(e)` → `e.toUiMessage()`. `MessageShown` → `message = null`. `Scaffold` + `SnackbarHost` bọc mọi `content` để snackbar hiện cả khi `Empty`.
- Layout: `PokeTopAppBar(favourite_title "Favourites"/"Yêu thích")`; `OfflineBanner` (khi `isOffline`) rồi nội dung; `Items` và `Empty` bọc `PullToRefreshBox(isRefreshing, onRefresh = Refresh)` (Empty dùng một `LazyColumn` một item để kéo được). LoggedOut → `EmptyState(icon Lock, title favourite_login_title "Sign in to see your favourites" / "Đăng nhập để xem Pokémon yêu thích", actionText auth chung `favourite_login_action` "Sign in"/"Đăng nhập")`. Empty → `EmptyState(icon Favourite, favourite_empty_title "No favourites yet" / "Chưa có Pokémon yêu thích", favourite_empty_message "Tap the heart on a Pokémon to save it here." / "Bấm vào trái tim ở trang chi tiết để lưu Pokémon vào đây.")`. Items → grid giống Home, `MediaCard.action` = `IconButton(Delete, contentDescription favourite_remove "Remove from favourites"/"Xóa khỏi yêu thích")`.
- Mở Details: theo screens §1.3.
- Deeplink: `["favourite"]` → `ResetTo(listOf(FavouriteNavKey))`.

---

## 7. Me — tab Me (`:feature:me:impl`)

Key: `MeNavKey` (tab order 2, label `me_tab` Me/Tôi, icon Me).

```kotlin
enum class AppLanguage { SYSTEM, ENGLISH, VIETNAMESE }   // trong me:impl
data class MeUiState(
    val auth: AuthState? = null,          // null = đang tải
    val credit: CreditRow? = null,        // null = không có hàng; CreditRow(balance: CreditBalance?) (T37)
    val subscription: SubscriptionRow? = null,   // hàng "Gói thành viên"; SubscriptionRow(plan: PlanTier?), null = không có (T60)
    val showsPaymentHistory: Boolean = false,    // hàng "Lịch sử thanh toán" (T60)
    val shareUsage: Boolean = true,       // công tắc chia sẻ dữ liệu (T38)
    val language: AppLanguage = AppLanguage.SYSTEM,
    val appVersion: String = "",          // "1.0.0 (1)"
    val showLanguagePicker: Boolean = false,
    val showLogoutConfirm: Boolean = false,
    val message: UiMessage? = null,
)
sealed interface MeUiAction {
    data object Login : MeUiAction                 // Push(LoginNavKey(null))
    data object OpenSessions : MeUiAction          // Push(SessionsNavKey) (T25e)
    data object Shown : MeUiAction                 // tab ra trước (ON_RESUME): tải lại số dư (T37)
    data object OpenCredit : MeUiAction            // Push(CreditNavKey) (T37, T60)
    data object OpenSubscription : MeUiAction      // Push(SubscriptionNavKey) (T60)
    data object OpenPaymentHistory : MeUiAction    // Push(TransactionsNavKey) (T60)
    data class SetPromotions(val enabled: Boolean) : MeUiAction   // T56
    data class SetShareUsage(val enabled: Boolean) : MeUiAction   // SetTrackingEnabledUseCase; lỗi → message (T38)
    data object OpenLanguagePicker : MeUiAction
    data class SelectLanguage(val language: AppLanguage) : MeUiAction
    data object DismissLanguagePicker : MeUiAction
    data object Logout : MeUiAction                // showLogoutConfirm = true
    data object ConfirmLogout : MeUiAction         // đóng dialog → logout() (LogoutUseCase) → luôn ResetTo(listOf(MeNavKey)); Failure → message me_logout_error "Signed out, but some data couldn't be cleared." / "Đã đăng xuất nhưng chưa xóa hết dữ liệu."
    data object DismissLogout : MeUiAction
    data object MessageShown : MeUiAction
}
```

- ViewModel inject: `ObserveAuthStateUseCase`, `LogoutUseCase`, `RefreshAccountUseCase` (từ `auth:api`), `GetAppLanguageUseCase`, `SetAppLanguageUseCase`, `GetAppVersionUseCase` (internal), `Navigator`, `ObserveFeatureEnabledUseCase` (`featureflag:api`), `ObserveCreditBalanceUseCase`, `RefreshCreditUseCase` (`credit:api`), `ObserveKnownPlanTierUseCase` (`payment:api`), `ObserveTrackingEnabledUseCase`, `SetTrackingEnabledUseCase` (`analytics:api`, T38).
- Hàng credit (T37, T60): khi `LoggedIn` **và** cờ `credit_balance` hoặc `topup` bật; chỉ `topup` thì không có số. Số dư chỉ tải khi `credit_balance` bật: mỗi `Shown` và khi vừa đủ điều kiện sau đó (vd. vừa đăng nhập). Lỗi tải không có thông báo, chỉ có dấu "chưa cập nhật".
- Domain (internal): `GetAppLanguageUseCase(): AppResult<AppLanguage>`, `SetAppLanguageUseCase(language): AppResult<Unit>`, `GetAppVersionUseCase(): AppResult<AppVersion>` (từ `AppInfo`). Các use case này dùng thẳng `AppLocaleController` / `AppInfo` (không ném lỗi, layers.md §1) và trả `Success`.
- Mỗi lần `auth` chuyển sang `LoggedIn` (cờ `accountRefreshed`, đặt lại khi `LoggedOut`; session đổi vì chính lần refresh không gọi lại) ViewModel gọi `refreshAccount()` ở nền, bỏ qua kết quả: lỗi thì vẫn hiện tên / email đã lưu (T25e).
- `auth` = `observeAuthState()`: `Success(s)` → `s`; `Failure` → `LoggedOut`. `language` = `getAppLanguage()` (Failure → SYSTEM). `appVersion` = `"${name} (${code})"` (Failure → "").
- SelectLanguage → `setAppLanguage(l)`: `Success` → `language = l`, đóng picker; `Failure(e)` → `message = UiMessage(R.string.me_language_error)` "Couldn't change language." / "Không đổi được ngôn ngữ.".
- `auth == null` → nội dung phần tài khoản hiện `LoadingState` nhỏ (cao 72.dp).
- `interface AppLocaleController { fun current(): AppLanguage; fun set(language: AppLanguage) }` (internal trong impl) — bản thật: `AppCompatDelegate.getApplicationLocales()` rỗng → SYSTEM, tag `en` → ENGLISH, `vi` → VIETNAMESE; `set` gọi `AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("" | "en" | "vi"))` trên main thread. Test dùng fake.
- Layout: `PokeTopAppBar(me_title "Me"/"Tôi")`, nội dung `LazyColumn` rộng tối đa `maxContentWidth`:
  - LoggedIn: avatar tròn 72.dp nền `primaryContainer` chữ cái đầu `displayName` in hoa (T52, cờ `appearance` bật: ảnh và khung theo §7l); `displayName` (titleLarge); `email` (bodyLarge, onSurfaceVariant); `me_logged_in_at` "Signed in %1$s" / "Đăng nhập lúc %1$s" (format `DateFormat.getDateTimeInstance(MEDIUM, SHORT, locale hiện tại)`).
  - LoggedOut: `EmptyState(icon Person, me_login_title "You're not signed in" / "Bạn chưa đăng nhập", actionText me_login_action Sign in/Đăng nhập)` (không chiếm hết màn).
  - Hàng credit, ngay dưới phần tài khoản: `PokeListItem(leadingIcon Credit, headline credit_title, supporting = số dư, hoặc credit_balance_stale "%1$d · Not updated" / "%1$d · Chưa cập nhật", hoặc không có khi chưa lưu số nào, trailing Forward, onClick OpenCredit)`.
  - LoggedIn, cờ `subscription` bật: hàng `payment_subscription_title` (icon Subscription), dòng phụ là tên gói khi app **đã biết** (không gọi server cho riêng hàng này), mở §7j.
  - LoggedIn, cờ `topup` hoặc `subscription` bật: hàng `payment_transactions_title` "Payment history" / "Lịch sử thanh toán" (icon Transactions), mở §7k.
  - LoggedIn: `PokeListItem(leadingIcon Lock, headline me_sessions_title "Signed-in devices" / "Thiết bị đã đăng nhập", trailing mũi tên Forward, onClick OpenSessions)`.
  - `PokeListItem(leadingIcon Language, headline me_language Language/Ngôn ngữ, supporting = tên ngôn ngữ hiện tại, onClick OpenLanguagePicker)`. Tên: `me_language_system` "System default"/"Theo hệ thống", `me_language_en` "English" (cả 2 ngôn ngữ), `me_language_vi` "Tiếng Việt" (cả 2 ngôn ngữ).
  - Công tắc "tin khuyến khích" (T56), ngay trên công tắc chia sẻ, chỉ khi đăng nhập và cờ `inapp_message` bật: `me_promotions` "Promotional messages" / "Tin khuyến khích". Chưa biết giá trị → công tắc bị khóa; hỏi lại mỗi lần tab ra trước. Bấm → đổi ngay; lỗi → trả về và báo `me_promotions_error`.
  - Công tắc (T38), luôn hiện kể cả chưa đăng nhập: `PokeListItem(leadingIcon Analytics, headline me_share_usage "Share usage data" / "Chia sẻ dữ liệu sử dụng", supporting me_share_usage_description "Which screens you open, to help improve the app." / "Các màn bạn mở, để giúp cải thiện app.", trailing `Switch`)`; cả hàng `toggleable` (`Role.Switch`). Không đọc được lựa chọn → tắt. Lỗi lưu → `me_share_usage_error`.
  - `PokeListItem(leadingIcon Info, headline me_version Version/Phiên bản, supporting = appVersion)`.
  - LoggedIn: `PokeSecondaryButton(me_logout "Sign out"/"Đăng xuất")` màu error.
  - Dialog: `PokeRadioDialog` chọn ngôn ngữ; `PokeDialog(me_logout_confirm_title "Sign out?"/"Đăng xuất?", me_logout_confirm_message "Your favourites will be removed from this device." / "Danh sách yêu thích sẽ bị xóa khỏi thiết bị.")`.
- Deeplink: `["me"]` → `ResetTo(listOf(MeNavKey))`; `["me","sessions"]` → `ResetTo(listOf(MeNavKey, SessionsNavKey))` (§7a).

### 7a. Sessions — thiết bị đã đăng nhập (`:feature:me:impl`, T25e)

Key: `SessionsNavKey` (`me:api`, `RequiresAuth`, **không** `FullScreen`: push trên tab Me nên thanh tab còn, Back về Me). Package `presentation/sessions`.

```kotlin
sealed interface SessionsContent { Loading; Error(error: AppError); Empty; Items(sessions: List<DeviceSession>) }
data class SessionsUiState(
    val content: SessionsContent = SessionsContent.Loading,
    val confirmRevoke: DeviceSession? = null,   // dialog xác nhận
    val revokingId: String? = null,             // DELETE đang chạy: hàng đó hiện spinner
    val message: UiMessage? = null,
)
sealed interface SessionsUiAction {
    data object Back; data object Retry
    data class Revoke(val session: DeviceSession)   // phiên hiện tại bị bỏ qua; mở dialog
    data object ConfirmRevoke; data object DismissRevoke; data object MessageShown
}
```

- ViewModel inject: `GetSessionsUseCase`, `RevokeSessionUseCase`, `ObserveAuthStateUseCase` (từ `auth:api`), `Navigator`. Tải khi tạo; `Retry` → `Loading` rồi tải lại. Rỗng → `Empty`; `Failure` → `Error`.
- `ConfirmRevoke`: đóng dialog, `revokingId = id` → `revokeSession(id)`. `Success` (kể cả `404 not_found`) → bỏ phiên đó khỏi list ngay rồi tải lại list từ server (im lặng: lỗi tải lại bỏ qua, list đã đúng); `Failure(e)` → `message = e.toUiMessage()`, list giữ nguyên.
- `Back` → `navigator.goBack()`. Khi `observeAuthState` thành `LoggedOut` (vd. backend trả 401, interceptor đã đăng xuất cục bộ, T25c) → `ResetTo(listOf(MeNavKey))`.
- Layout: `PokeTopAppBar(me_sessions_title, onBack)`; `LazyColumn` rộng tối đa `maxContentWidth`, mỗi phiên một `PokeListItem`: headline `deviceName` (rỗng → `me_sessions_unknown_device` "Unknown device" / "Thiết bị không rõ"), supporting `me_sessions_last_active` "Last active %1$s" / "Hoạt động lần cuối %1$s" (`DateFormat.getDateTimeInstance(MEDIUM, SHORT, locale hiện tại)` của `lastUsedAt`, như "Signed in …"); trailing: phiên hiện tại = chữ `me_sessions_this_device` "This device" / "Thiết bị này" (primary, không có nút); phiên khác = `PokeTextButton(me_logout "Sign out" / "Đăng xuất")`, hoặc spinner khi `revokingId`. `Loading` = `LoadingState`; `Error` = `ErrorState` + Retry; `Empty` = `EmptyState(me_sessions_empty "No signed-in devices" / "Chưa có thiết bị nào đăng nhập")`.
- Dialog `PokeDialog`: title `me_sessions_revoke_title` "Sign out %1$s?" / "Đăng xuất %1$s?", message `me_sessions_revoke_message` "%1$s will need to sign in again." / "%1$s sẽ cần đăng nhập lại." (`%1$s` = tên thiết bị), confirm `me_logout`, cancel `designsystem_cancel`.
- Deeplink: `["me","sessions"]` (deeplinks.md §2).

### 7b. Trang Credit và Lịch sử credit (`:feature:credit:impl`, T37, T60, T68)

Hai màn: `presentation/credit/` và `presentation/history/`.

**Credit** — `CreditNavKey` (`credit:api`; `RequiresAuth`, `FeatureGated(CREDIT_BALANCE, hoặc TOPUP)`, `FullScreen`, `NoInterruption`). Vào từ hàng Credit ở Me, nút nạp của chatbot / kho quà, deeplink `me/credit`. Tên màn `credit`.

```kotlin
data class CreditUiState(val balance: CreditBalance? = null, val showsHistory: Boolean = false)
sealed interface CreditUiAction { Back; OpenHistory }
```

1. **Thẻ số dư** (cờ `credit_balance`, khi có bản lưu): nền `primaryContainer`; `CreditIcon` 40 dp ở đầu, cạnh đó số lớn, dưới số là `credit_your_balance`, rồi `credit_not_updated` khi stale.
2. **Phần nạp** (`CreditTopUp`, do `:feature:payment` đóng góp, §7i): thẻ đang xử lý (nếu có), rồi tiêu đề "Nạp credit" và các gói. Chỉ khi phần này hiện, thanh trên mới có phụ đề `payment_simulated_subtitle`.
3. **Hàng "Lịch sử credit"** có mũi tên (cờ `credit_balance`) → `Push(CreditHistoryNavKey)`. Trang này không tải lịch sử.

**Lịch sử credit** — `CreditHistoryNavKey` (`credit:api`; `RequiresAuth`, `FeatureGated(CREDIT_BALANCE)`, `FullScreen`). Không deeplink. Tên màn `credit_history`.

```kotlin
sealed interface CreditHistoryContent { Loading; Error(error: AppError); Empty; Items(entries: List<CreditEntry>, loadMore: LoadMoreState) }
data class CreditHistoryUiState(val content: CreditHistoryContent = Loading, val isRefreshing: Boolean = false, val message: UiMessage? = null)
sealed interface CreditHistoryUiAction { Back; Retry; Refresh; ReachEnd; RetryLoadMore; MessageShown }
```

- Phân trang: `ReachEnd` (còn 5 hàng tới cuối) tải trang sau với `nextCursor` nguyên văn; mỗi lúc một trang; `nextCursor = null` → hết; lỗi → footer Retry. Hàng trùng `id` bị bỏ.
- Kéo để làm mới: thay cả danh sách; lỗi thì giữ danh sách và báo snackbar.
- Mỗi dòng hai hàng (`PokeSplitRow`): lý do (`credit_reason_*`, lạ → "Other" / "Khác") và `+10` (`creditGain`, xanh lá) / `-1` (trung tính; màu lỗi chỉ dành cho thất bại); giờ (`DateFormat` MEDIUM / SHORT) và `credit_balance_after`. `Empty` = `EmptyState(credit_empty)`; `Error` = `ErrorState` + Retry.
- `LoggedOut` → `ResetTo(listOf(MeNavKey))` (cả hai màn).
- Deeplink: `["me","credit"]` → `ResetTo(listOf(MeNavKey, CreditNavKey))`.

---

## 7d. Explore (`:feature:explore:impl`, T40a)

Tab thứ hai. Xem được khi chưa đăng nhập, không gọi API nào. Thẻ do feature khác đóng góp (contracts.md §12h); hiện có thẻ quiz (§7e), kho quà (§7g) và bộ sưu tập (§7h), nên tab hiện khi cờ `quiz`, `rewards` hoặc `collection` bật.

| State (`ExploreUiState`) | Hiển thị |
|---|---|
| `cards = null` | `LoadingState` (đang đọc cờ) |
| `cards` rỗng | `EmptyState` `explore_empty` (chỉ thoáng qua: shell ẩn tab và về Home) |
| có thẻ | `LazyVerticalGrid` (cột tối thiểu 320 dp: điện thoại một cột, máy gập / tablet hai cột; rộng tối đa 900 dp) |

- Thanh trên: `explore_title`.
- Thẻ (T70): một hàng gồm ô 64 dp `primaryContainer` bo góc với icon 32 dp (vector tô theo theme, không có mô tả), cột tên (`titleLarge`), giới thiệu và `explore_login_required` (chữ nhỏ, khi chưa đăng nhập), rồi mũi tên ở cuối. Cao tối thiểu 120 dp; điện thoại cỡ thường vẫn thấy đủ ba thẻ. Một cột, từ cửa sổ rộng hai cột; các thẻ cùng hàng cao bằng nhau. **Cả thẻ là nút**, không có nút riêng.
- Bấm thẻ → `Push(target)`; đăng nhập do auth interceptor lo.

Screenshot: `explore_cards` (+ `_vi_narrow`, `_wide`, `_large_font`), `explore_loading`, `explore_empty`, `main_shell_four_tabs_{narrow,narrow_vi,wide_vi}` (light / dark), bằng thẻ giả.

## 7e. Quiz (`:feature:quiz:impl`, T41)

`QuizNavKey` (`RequiresAuth`, `FeatureGated`, `FullScreen`): mở từ thẻ ở Explore hoặc deeplink `quiz`. Thanh trên `quiz_title`, có Back. Tải 10 câu một lần; hết đợt tải tiếp.

| State (`QuizContent`) | Hiển thị |
|---|---|
| `Loading` | `LoadingState` |
| `Error` | `ErrorState`, Thử lại tải lại |
| `Question` + `Choosing` | `quiz_today` (số của server), `quiz_balance` (ẩn khi cờ `credit_balance` tắt), câu hỏi, bóng đen, 4 tên theo thứ tự server (2 cột; 1 cột khi cỡ chữ ≥ 1,5). Lựa chọn đã sai: khóa, gạch ngang, icon X; còn lượt thì `quiz_attempts_left` |
| `Sending` | Khóa cả 4, spinner ở nút đã bấm |
| `SendFailed` | Khóa cả 4, thông báo lỗi, **Thử lại** gửi cùng lựa chọn |
| `Revealed` | Ảnh màu mờ dần lên khi tải xong, `quiz_correct` / `quiz_wrong`, `quiz_answer_is`, `quiz_earned` nếu > 0, tên đúng tô xanh, **Câu tiếp**, **Xem Pokémon** (`Push(DetailsNavKey)`, Back về đúng trạng thái) |
| `DailyLimit` | "Mai quay lại nhé", đếm ngược `HH:mm:ss` tới `resetsAt`; về 0 tự tải lại **một lần** cho mỗi `resetsAt`, vẫn hết lượt thì có nút **Tải lại** |
| `NoQuiz` | "Chưa có quiz mới" |

- Ảnh: nền luôn sáng (bóng đen thấy được ở dark mode). TalkBack đọc "Bóng đen của một Pokémon" cho tới khi ảnh màu hiện. Bóng đen hoặc ảnh màu tải lỗi → nút Thử lại trên ảnh (vẫn giữ bóng đen). Bóng đen của câu sau được tải trước; ảnh màu chỉ biết sau khi trả lời.
- TalkBack: nút tên có `stateDescription` (đúng / sai / đang gửi); kết quả, "còn N lượt" và lỗi gửi là live region.
- Mất phiên (hoặc đổi user) → `ReplaceTop(LoginNavKey(pending = Push(QuizNavKey)))`, ngay nếu quiz đang ở trên cùng; đang ở Details thì làm khi quay lại (đã đăng nhập lại đúng user thì giữ nguyên).

Screenshot: `quiz_{playing,wrong_retry,send_failed,correct,daily_limit,no_quiz,playing_large_text,correct_wide,playing_foldable}`, `quiz_{playing,wrong}_vi_narrow` (light / dark).

## 7f. Chatbot (`:feature:chatbot:impl`, T43)

**Nút nổi** (`ShellOverlay`): góc dưới phải, trên thanh tab / cạnh rail. Hiện khi cờ `chatbot` bật, đang ở chính 4 tab gốc (back stack một key, thanh tab hiện) và bàn phím đóng. Chưa đăng nhập vẫn hiện: bấm → `Push(ChatbotNavKey)`, auth interceptor mở Login rồi vào thẳng chat. Cờ bật thì danh sách Home, Explore, Favourite, Me chừa khoảng cuối và snackbar nằm trên nút.

**Màn chat:** `ChatbotNavKey` (`RequiresAuth`, `FeatureGated`, `FullScreen`), deeplink `chatbot`. Thanh trên `chatbot_title`, Back, số dư `chatbot_balance` (ẩn khi cờ `credit_balance` tắt).

| Trạng thái (`ChatbotUiState.intro`) | Hiển thị |
|---|---|
| `Loading` / `Error` | `LoadingState` / `ErrorState` (Thử lại tải lại intro) |
| `Ready` | Dòng giá `chatbot_cost`, hội thoại, hàng gợi ý (của câu trả lời mới nhất), ô nhập + nút Gửi |

- Tin của user bên phải, của bot bên trái (rộng tối đa 600 dp). Đang chờ: "Đang nhập…", gợi ý và nút Gửi khóa (mỗi lúc một câu).
- Ô nhập: 1–200 **code point** sau trim; bộ đếm hiện khi quá 150, đỏ khi quá 200 (không gửi được). Phím Send của bàn phím = nút Gửi. Bấm gợi ý gửi nguyên văn, không xóa chữ đang gõ.
- Lỗi một câu: "Chưa gửi được" + lỗi + **Thử lại** (cùng `messageId`). Hỏi câu mới thì câu lỗi bị bỏ khỏi hội thoại.
- Câu trả lời mới nhất có `actions` (hết credit): nút theo action (`open_quiz` khi cờ `quiz` bật; `open_topup` khi cờ `topup` bật, mở trang Credit §7i) và **Hỏi lại** (cùng `messageId`).
- Câu trả lời mới được cuộn tới từ câu hỏi; bàn phím mở thì phần đang ở dưới cùng vẫn ở dưới cùng.
- Hội thoại nằm trong ViewModel: giữ qua xoay màn và qua màn mở chồng lên, đóng màn là mất. Mất phiên / đổi user → Login rồi vào lại chat (như quiz §7e).
- **Bubble** (T44, api.md §17.3): `image` (ảnh 220 dp), `pokemon_card`, `pokemon_list` (cuộn ngang), `stats` (thẻ chỉ số như Details + tổng), `evolution_chain` (như Details, không đánh dấu con nào), `compare` (hai bên, không tô con nào hơn; cỡ chữ ≥ 1,5 thì hai thẻ xếp dọc). Chữ và nút chừa lề phải, bubble còn lại rộng hết. Ảnh có placeholder và trạng thái lỗi (`RemoteImage`).
- Bấm một Pokémon → `Push(DetailsNavKey)`, chỉ mở một lần; Back về đúng hội thoại và chỗ cuộn.
- **Cảm giác gõ:** "Đang nhập…" ít nhất 1 giây, bubble hiện lần lượt (cách 250 ms), chữ chạy khoảng 100 chữ/giây theo grapheme. Bubble chiếm đủ chỗ ngay từ đầu nên danh sách không nhảy; TalkBack đọc cả câu một lần (bubble không phải chữ đọc bằng `fallbackText`; hàng so sánh đọc kèm hai tên). Nút theo action hiện khi xong. Hỏi câu mới hoặc mở màn khác thì hiện hết ngay; xoay màn không chạy lại. Hệ thống tắt animation (`ANIMATOR_DURATION_SCALE = 0`) thì không có hiệu ứng, không chờ.
- Danh sách chỉ giữ đáy khi **bàn phím** lấy chỗ (thanh tab của màn mở chồng lên cũng làm chat thấp đi).

Screenshot: `chatbot_{conversation,sending,failed,out_of_credit,failed_large_text,conversation_wide,error,button}`, `chatbot_{out_of_credit,too_long}_vi_narrow`, `chatbot_bubble_<loại>{,_foldable}`, `chatbot_bubble_{compare,pokemon_card,evolution_chain}_vi_narrow`, `chatbot_bubble_{compare,stats,evolution_chain}_large_text`, `chatbot_bubble_text_typing`, `main_shell_overlay{,_wide}` (light / dark).

## 7g. Kho quà (`:feature:crossplatform`, T46)

Giao diện của hai trang này (§7g, §7h) do thư viện vẽ: `docs/design.md` của repo `pokepoke-crossplatform` (từ `rewards` 0.4.0, `collection` 0.2.0), cùng bảng màu với app. Cờ `PAGE_BADGE_ENABLED` (build.md §4b; dev / qa / stg bật, prod tắt): trang tự vẽ nhãn công nghệ cho người test (`docs/host-api.md`, "Nhãn công nghệ"; T73), app không vẽ gì thêm.

`RewardsNavKey` (`FullScreen`, cờ `rewards`, cần đăng nhập). Vào từ thẻ Explore (`rewards_card_*`, minh họa hộp quà) hoặc deeplink `rewards`, `rewards/cart`. Cả màn là `RewardsPage` của thư viện: chữ, theme, danh sách, giỏ, đổi quà là của trang (repo `pokepoke-crossplatform`); app truyền ngôn ngữ app, sáng / tối theo hệ thống.

| Thao tác | Kết quả |
|---|---|
| ✕ / back hệ thống ở kho | Về màn dưới (Explore) |
| Back ở giỏ hoặc bước đổi quà | Trang tự lùi |
| Nạp credit | Cờ `topup` bật: mở trang Credit (§7b); tắt: snackbar `rewards_topup_unavailable` |
| Mất phiên | Login, đăng nhập xong quay lại màn đã mở |
| Cờ tắt khi đang mở | Về màn dưới + "Tính năng tạm dừng" (contracts.md §12d) |

---

## 7h. Bộ sưu tập (`:feature:crossplatform`, T48)

`CollectionNavKey` (`FullScreen`, cờ `collection`, cần đăng nhập). Vào từ thẻ Explore (`collection_card_*`, minh họa ba lá bài, sau thẻ kho quà) hoặc deeplink `collection`. Cả màn là trang Flutter (repo `pokepoke-crossplatform`): lưới thẻ, xem lớn, tải lại; app truyền ngôn ngữ app, sáng / tối theo hệ thống.

| Thao tác | Kết quả |
|---|---|
| Back hệ thống khi đang xem một thẻ | Trang đóng thẻ |
| Back hệ thống / nút đóng ở lưới | Về màn dưới (Explore), engine bị hủy |
| Xoay máy, đổi ngôn ngữ / sáng tối | Giữ trang, trang nhận cấu hình mới |
| Mất phiên | Login, đăng nhập xong quay lại (trang mở mới) |
| Cờ tắt khi đang mở | Về màn dưới + "Tính năng tạm dừng" |

---

## 7i. Phần nạp credit của trang Credit (`:feature:payment`, T49, T60)

Không phải một màn: `payment:impl` cài `CreditTopUp` (`credit:api`) với ViewModel riêng (`presentation/topup/`), trang Credit (§7b) đặt nó giữa số dư và lịch sử. Effect (mở trang thanh toán, hỏi lại khi quay về) sống cùng trang.

Hiện khi cờ `topup` bật, **hoặc** có thanh toán đang xử lý (cờ tắt thì chỉ còn thẻ đó). Trong trang chỉ có thẻ đang xử lý; thành công và lỗi là dialog (bảng dưới). Từ trên xuống: thẻ đang xử lý; tiêu đề "Top up" / "Nạp credit"; một thẻ chứa các gói, mỗi gói một dòng (`CreditIcon`, "100 credits", giá ở cuối; chữ lớn thì giá xuống dòng), đang mua thì có vòng xoay.

| Tình huống | Hiện |
|---|---|
| Đóng trang khi chưa trả (`pending`, kể cả thẻ bị từ chối), `canceled`, `expired`, không hỏi được | Không gì cả: không thẻ, không thông báo, không snackbar. Thanh toán tự hết hạn ở server |
| `processing` | Một thẻ thường có vòng xoay + chữ xám "Đang xử lý thanh toán…" (không nút; ngay dưới thẻ số dư ở Credit, trên cùng ở §7j), chỉ ở màn của thanh toán đó (nạp → Credit, gói → §7j); **nút mua ở cả hai màn tắt**. Màn đang hiện thì hỏi 3 giây một lần trong 60 giây, sau đó 10 giây một lần; câu trả lời khác `processing` thì dòng mất, nút bật lại |
| `succeeded` | Dialog "Thanh toán thành công" trên **mọi màn** của app (không chỉ Credit / gói), một nút `payment_done`; back = nút, bấm ra ngoài không đóng. Gói credit: "Đã cộng 300 credit. Số dư mới: 420." (không biết số credit → chỉ số dư; không biết số dư → bỏ câu đó; không biết cả hai → chỉ title). Gói subscription: "Bạn đang dùng gói Năm." |
| Không có trình duyệt, bấm mua bị lỗi | Dialog trên màn đã bấm, title "Không tạo được thanh toán". Thử lại được → Thử lại (giữ `requestId`) + Hủy; không (`subscription_exists`, không có trình duyệt) → một nút. Đang có thành công chưa báo thì dialog thành công trước |
| Bấm mua | Luôn gửi yêu cầu mới (`requestId` mới) và mở `checkoutUrl` nhận được, kể cả khi đó là thanh toán đang `processing` hay của sản phẩm khác (trang tự nói). Thử lại sau lỗi mạng giữ `requestId` |
| Mất phiên | Trang về tab Me |

**Dialog thành công** (`presentation/result/`, `ShellCover`): chờ khi đang ở onboarding, khi màn bắt buộc cập nhật (khung app không được dựng), khi cửa sổ app không có focus (tin in-app `popup`, dialog khác, trang thanh toán đang che): không bao giờ chồng hai dialog, không mất. Mỗi thanh toán báo đúng một lần: lưu trên máy tới khi bấm nút (xoay màn, tắt app vẫn còn; đăng xuất / đổi user thì xóa); nhiều thành công thì báo lần lượt. Số dư, gói, quyền lợi làm mới ngay, không chờ đóng dialog.

---

## 7j. Gói subscription (`:feature:payment`, T50, T69)

`SubscriptionNavKey` (`FullScreen`, cần đăng nhập, cờ `subscription`). Vào từ hàng `payment_subscription_title` ở tab Me, deeplink `me/subscription`.

Từ trên xuống: thẻ đang xử lý (chỉ khi đang xử lý; dialog thành công / lỗi như §7i), "Gói hiện tại", "Các gói". Không có phần quyền lợi riêng, không có hàng lịch sử thanh toán. Thanh trên có phụ đề `payment_simulated_subtitle`.

**Gói hiện tại** (một thẻ gọn): hàng 1 "Gói tháng · •••• 0103" + nút chữ ở cuối; hàng 2 theo trạng thái. Ngày chỉ ghi ngày; `testMode` thì đủ giờ giây.

| Trạng thái gói | Hàng 2 | Nút |
|---|---|---|
| Chưa mua | (một hàng "Chưa có gói") | — |
| `active` | "Gia hạn …" | Hủy (màu lỗi; hộp thoại xác nhận) |
| `canceled` | "Đã hủy · dùng đến …" | Nối lại |
| `past_due` | "Gia hạn lỗi · trả trước …" (màu lỗi) | Hủy (hộp thoại nói gói hết ngay) |
| `expired` | "Đã hết hạn …" | — |
| lạ | "Chưa rõ trạng thái" | — |

Đang chờ đổi gói: vạch ngăn, "Kỳ sau chuyển sang …" + "Giữ gói hiện tại". `testMode`: thêm dòng giải thích.

**Các gói:** một thẻ chứa bảng: cột đầu tên quyền lợi, rồi "Tháng" | "Năm" (giá dưới tên), mỗi quyền lợi một hàng, vạch ngăn giữa hàng; cột gói đang dùng tô nhạt; không có cột Miễn phí; quyền lợi `platforms` không có `android` không hiện. Cuối mỗi cột: Đăng ký / Nâng cấp / Đổi khi hết kỳ / Trả tiền, hoặc chữ "Đang dùng" / "Từ kỳ sau". Dòng "không hoàn phần còn lại của kỳ" dưới bảng khi có nút Nâng cấp. Bề rộng bảng < 300 dp × cỡ chữ (vd. máy 320 dp): xếp chồng mỗi gói một thẻ. TalkBack đọc ô: quyền lợi, gói, giá trị. Bấm gói làm gì: api.md §19.2.

- `409 subscription_exists`: dialog chữ riêng, một nút (không Thử lại), tải lại. `no_active_subscription`, `payment_required`: snackbar chữ riêng, tải lại. Thanh toán gói không thành công (`canceled` / `expired`) không báo gì.

## 7k. Lịch sử thanh toán (`:feature:payment`, T51, T60)

`TransactionsNavKey` (`FullScreen`, cần đăng nhập, không cờ). Mọi giao dịch bằng tiền thật (nạp credit và gói). Vào từ hàng `payment_transactions_title` ở tab Me (§7). Cả hai cờ `topup`, `subscription` tắt thì không còn lối vào.

Hai tab `payment_tab_top_ups` "Nạp credit" và `payment_tab_plans` "Gói" (`PrimaryTabRow`). Mỗi tab một danh sách, cursor, loading, lỗi, rỗng và làm mới riêng; tải khi hiện lần đầu; gọi `GET v1/payments/transactions?type=topup|subscription` (backend B54; hoàn tiền nằm ở tab của thứ được hoàn). Đầu màn có dòng mô phỏng.

Mỗi dòng hai hàng (`PokeSplitRow`): sản phẩm ("Gói 300 credit", "Gói tháng", "Gói tháng · gia hạn", "… · hoàn tiền"; không nhận ra thì tên loại) và số tiền (âm khi hoàn); ngày · •••• 4 số cuối và "+300 credit" khi số credit đổi (cộng: `creditGain`; trừ: trung tính). Thất bại: số tiền mờ, thêm hàng ba ghi lý do màu lỗi. Không hiện kỳ gói.

| Trạng thái (từng tab) | Hiện |
|---|---|
| Tải trang đầu | spinner; lỗi: `ErrorState` + Thử lại |
| Rỗng | "Chưa có giao dịch nào"; kéo để làm mới được |
| Cuộn gần cuối | tải trang kế theo `nextCursor`; lỗi: giữ các dòng, chân danh sách có Thử lại; bỏ dòng trùng `id` |
| Kéo làm mới | thay cả danh sách; lỗi: giữ danh sách, snackbar |
| Đăng xuất / đổi user | xóa cả hai danh sách, về tab Me; câu trả lời của user cũ bị bỏ |

---

## 7l. Avatar và giao diện (`:feature:appearance`, T52, T53)

`AppearanceNavKey`: cần đăng nhập, cờ `appearance`, toàn màn; mở từ hàng "Avatar & giao diện" của tab Me. Không deeplink.

- **Tab Me:** cờ bật và đã đăng nhập → đầu trang vẽ `Avatar` theo `effective` (chưa chọn: chữ cái đầu) và có hàng "Avatar & giao diện". Cờ tắt → chữ cái đầu, không hàng, giao diện mặc định, không gọi server, bản lưu giữ nguyên. Ra trước → làm mới.
- **Màn:** `PokeTopAppBar("Avatar & giao diện", Back)`; avatar 96.dp, tên, "Chọn avatar"; mục "Khung": Không khung, Khung cơ bản, Khung vàng (thứ tự server, id lạ không liệt kê), mỗi dòng có avatar thu nhỏ, gói cần, ✓ cho mục đang dùng (`effective`), 🔒 cho mục gói hiện tại không đủ, "Dùng lại khi có gói" cho mục đã chọn nhưng không hiệu lực.
- Mục "Giao diện theo hệ" (T53) dưới "Khung": Mặc định + các theme server liệt kê mà app vẽ được, mỗi dòng có mẫu hai màu (chế độ sáng / tối đang dùng) **và tên hệ**, khóa / ✓ / "Dùng lại khi có gói" như khung. Chọn → cả app đổi ngay khi server nhận; avatar, khung, icon giữ nguyên.
- **Giao diện toàn app:** vẽ `effective.themeId` của bản lưu user đang đăng nhập; cờ tắt, đã đăng xuất, id lạ → mặc định. Mở app: splash giữ tới khi đọc xong bản lưu (tối đa 0,5 s), không chặn main thread. Trang kho quà và bộ sưu tập nhận 12 màu lấy từ `ColorScheme` đang vẽ (`PageColors`, một chỗ cho cả hai): đổi giao diện hay sáng / tối khi trang đang mở thì đổi màu ngay.
- **Làm mới toàn app:** khi app ra trước (`ON_START`), sau đăng nhập / bật cờ, và khi gói đổi (thanh toán gói xong hoặc đọc gói thấy khác). Lần gọi chồng nhau dùng chung một request. Gói hết hạn lúc app ở nền → thấy ở lần làm mới sau.
- Bấm mục khóa → màn gói (cờ `subscription` tắt: không bấm được). Không đọc được gói → không khóa gì, server quyết định.
- `plan_required` → hộp thoại "Cần gói tháng / năm" + "Chưa có gì thay đổi", nút **Xem gói** chỉ khi cờ `subscription` bật.
- **Chọn avatar** phủ lên màn (không có `NavKey`, không có tên màn riêng): lưới phân trang + tìm kiếm như Home, "Dùng chữ cái đầu" để bỏ avatar; Back đóng.
- Có bản lưu mà làm mới lỗi → vẫn vẽ, báo snackbar. Chưa có bản lưu → `ErrorState` + thử lại.

## 7m. Tin in-app (`:feature:inappmessage`, T55)

Cờ `inapp_message`, chỉ khi đăng nhập. Không có màn / `NavKey`: phủ lên app.

- **Tải:** app ra trước, sau đăng nhập, cờ bật, và header `X-InApp-Pending: 1` (tối đa 1 lần / 10 giây; đã hiện tin trong lần mở này thì bỏ qua).
- **Một tin mỗi lần mở app** (tính lại khi app xuống nền; xoay màn hình / đổi ngôn ngữ không tính).
- **Chờ** khi key trên cùng là `NoInterruption` (onboarding, đăng nhập, quiz, kho quà / giỏ, cửa hàng, gói), khi cửa sổ app mất focus (dialog, bottom sheet, menu, hộp thoại hệ thống), khi màn bắt buộc cập nhật. Bộ sưu tập, chat, lịch sử giao dịch **được chen** (như iOS). Đang hiện mà sang màn cấm → gỡ, không báo thêm.
- **`popup`:** `Dialog`; back và nút × đóng, chạm ngoài không đóng. **`banner`:** thẻ trên cùng, màn dưới vẫn dùng được, TalkBack đọc `polite`.
- Thẻ: tiêu đề (heading), nút × ("Đóng tin"), ảnh trang trí (popup 180.dp, banner 96.dp; chỉ khi tải được), nội dung, nút. Chữ lớn thì cuộn. Theo giao diện đang chọn.
- **Nút:** gửi `clicked`, đóng, mở link như deeplink (cùng luật đăng nhập, cờ); `null` / lạ → chỉ đóng.
- `shown` / `clicked` / `dismissed` gửi cả khi tắt chia sẻ dữ liệu và khi cờ tắt (phần còn chờ).

## 8. Debugtool (`:debugtool`)

Package `com.khangtm.pokepoke.debugtool`. Điều hướng nội bộ bằng back stack riêng (`mutableStateListOf<DebugScreen>()`), **không** dùng Navigator của app. Text vẫn qua `strings.xml` riêng của `:debugtool` (không dùng `:ui:translation`, để không lọt vào release; chỉ cần `values/` English).

| Screen | Nội dung |
|---|---|
| `DebugHome` | `PokeListItem` tới: Network log, Database, Storage, Secure storage, Deeplink tester, Mock API, Feature flags, Crash test; dòng thông tin app version. **Crash test** ném `RuntimeException("Crash test from the debug tool")` ngay (không phụ thuộc Firebase, T28): để kiểm bằng tay crash có lên Crashlytics không (chỉ có ở build `qa` / `stg` release gửi crash; `dev` và mọi bản debug tắt thu thập; `prodRelease` không có debugtool nên không có nút) |
| `NetworkLogList` | Mới nhất trước: method, status (màu theo 2xx/4xx/5xx/lỗi), path, thời gian (ms), giờ. Ô lọc theo URL; nút Clear |
| `NetworkLogDetail` | Tab Request / Response: URL, header, body (JSON pretty print, chọn được text, nút copy). Title top bar = `METHOD path` trên **một dòng**, quá dài thì cắt bằng `…` (`PokeTopAppBar`, designsystem.md); URL đầy đủ nằm ở thân màn hình |
| `DatabaseList` | `context.databaseList()` bỏ `-journal`, `-wal`, `-shm` |
| `TableList` | Bảng từ `sqlite_master WHERE type='table'`, bỏ `android_metadata`, `room_master_table`, `sqlite_sequence`; kèm số dòng |
| `TableRows` | Bảng cuộn 2 chiều, 100 dòng/trang (trước/sau), ô tìm kiếm (`WHERE` mọi cột `LIKE %q%`), ô nhập câu lệnh tùy ý — chỉ chấp nhận câu bắt đầu `SELECT` hoặc `PRAGMA` (không phân biệt hoa thường), còn lại báo lỗi |
| `StorageList` / `StorageEntries` | Store từ `KeyValueStoreFactory.storeNames()` → `observeAll()` (key, kiểu, giá trị) |
| `SecureStorageList` / `SecureEntries` | Store từ `SecureStorageFactory.storeNames()` → `observeKeys()`; giá trị hiện `••••••`, bấm từng dòng để hiện (`get`) |
| `MockApi` | Công tắc chung "Use mock API" (**mặc định tắt**); mỗi route một dòng `METHOD path` + chip kịch bản (mờ khi công tắc tắt); không có route nào thì hiện dòng "No mocked routes: every request goes to the server." Lưu store `debug_mock` (`enabled`, `scenario:<METHOD path>`), có tác dụng từ request kế tiếp |
| `DeeplinkTester` | Ô nhập URI + chip mẫu (deeplinks.md §3; scheme / host lấy từ `DeepLinkConfig` inject, không hardcode); nút "Open" (`Intent(ACTION_VIEW, uri).setPackage(packageName)`), nút "Send notification" (xin `POST_NOTIFICATIONS` nếu cần, channel `debugtool` , `DeepLinkIntentFactory.pendingIntent`) |

- Network log: `DebugNetworkInterceptor` (`@IntoSet @NetworkObservers`, nằm trong cùng nên thấy cả lần gửi bị `401` và lần gửi lại) ghi vào `NetworkLogStore` (singleton, ring buffer 500, `StateFlow<List<NetworkLogEntry>>`); body tối đa 250 KB (`peekBody`), chỉ body dạng text; header `Authorization`, `Cookie` hiện `••••`; trong body, giá trị chuỗi của key `accessToken`, `refreshToken`, `idToken` cũng thành `••••` (che trước khi vào store nên list, chi tiết và Copy đều không thấy; kể cả JSON bị cắt).
- Mock API (T36a, phase3.md §1): `MockBackendInterceptor` (`@IntoSet @NetworkMocks`) khớp method + **cả** đường dẫn (`{name}` khớp một đoạn bất kỳ, query bỏ qua) với `MOCK_ROUTES`; bật thì trả JSON trong `assets/mock/` sau 400 ms, header `X-Mock: 1` (network log hiện `MOCK`); tắt, không khớp hoặc đọc store lỗi → `proceed`. Kịch bản đầu là mặc định. `MOCK_ROUTES` hiện rỗng (mock đợt 0 xóa ở T40, phase3.md §1): không request nào được trả lời trên máy, kể cả khi công tắc còn bật từ trước.
- Feature flags (T36): mỗi cờ app đã lưu (store `feature_flags`) hoặc đang bị ép (store `feature_flag_overrides`) một hàng: giá trị server + chip `Server` / `On` / `Off` (`Server` = bỏ ép). Chưa tải cờ lần nào thì hiện dòng hướng dẫn.
- DB mở bằng `SQLiteDatabase.openDatabase(path, null, OPEN_READONLY)`, đóng sau mỗi truy vấn, chạy trên `Dispatchers.IO`.
- Nút con bọ: `DebugToolInitializer : Initializer<Unit>` (khai báo trong manifest của debugtool qua `InitializationProvider` `tools:node="merge"`) đăng ký `ActivityLifecycleCallbacks.onActivityPostCreated`: activity là `ComponentActivity` và **không** phải `DebugToolActivity` → thêm `ComposeView` vào `android.R.id.content` (đặt `setViewTreeLifecycleOwner/ViewModelStoreOwner/SavedStateRegistryOwner` từ activity nếu thiếu). Nút: tròn góc 48.dp, icon `ic_bug_report`, kéo thả, khi thả bám mép trái/phải gần nhất, tránh system bars; vị trí lưu `KeyValueStoreFactory.create("debugtool")`; long press → ẩn đến lần mở app sau (màn chính của debug tool có dòng nói cách ẩn). Bấm → mở `DebugToolActivity`. Nút là `Surface` + `combinedClickable` (T70: `FloatingActionButton` tự nhận cú bấm nên nhấn giữ không bao giờ tới). Lấy dependency bằng `EntryPointAccessors.fromApplication`.
- `DebugToolActivity` (`@AndroidEntryPoint`, `ComponentActivity`, theme `Theme.Material3.DayNight.NoActionBar` hoặc theme Compose thuần), `taskAffinity` mặc định.
