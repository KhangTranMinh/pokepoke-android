# Design system & UI dùng chung

> Phong cách: **Material 3**, tông chủ đạo đỏ san hô ấm + navy, sáng sủa, bo góc mềm. Không dùng dynamic color (giữ nhận diện thống nhất). Hỗ trợ light/dark theo hệ thống. Không dùng logo / font / asset thương hiệu Pokémon.

## 1. `:ui:designsystem`

Package `com.khangtm.pokepoke.ui.designsystem`. Mọi thứ **vẽ** nằm ở đây (T64), một kiểu chính hoặc một họ component mỗi file; preview, sample, test và ảnh screenshot theo cùng thư mục:

| Thư mục | Có gì |
|---|---|
| `theme/` | `Color`, `PokeColorScheme`, `PokeTypeTheme`, `Theme`, `Type`, `Shape`, `Dimens`, `CreditGold`, `CreditGain` |
| `icon/` | `PokeIcons`, `CreditIcon` |
| `component/` | nút, card, dialog, list item, ô nhập, thanh trên, section header, split row, `LocalShellOverlayPadding` |
| `component/state/` | `LoadingState`, `ErrorState`, `EmptyState`, `OfflineBanner`, `LoadMoreFooter` |
| `component/image/` | `RemoteImage`, `Avatar`, `MediaCard` |
| `component/pokemon/` | `PokemonTypes`, `PokemonMeasures`, `StatsCard`, `EvolutionTree` |

Phụ thuộc: `designsystem` → `:ui:state` → `:ui:translation` / `:core:*`; không có chiều ngược lại.

### 1.1. Màu (`Color.kt`, `PokeColorScheme.kt`)

Vai nền ghi dạng `màu trung tính × phần màu nhấn pha vào` (`lerp(trung tính, primary, phần)`): mặc định và sáu giao diện hệ dùng chung một công thức.

| Role | Light | Dark |
|---|---|---|
| primary | `#BE1E37` | `#FF8A80` |
| onPrimary | `#FFFFFF` | `#4A0808` |
| primaryContainer | `#FFDADC` | `#7F1420` |
| onPrimaryContainer | `#400010` | `#FFDADC` |
| secondary | `#3D5A80` | `#A9C7F0` |
| onSecondary | `#FFFFFF` | `#0F3152` |
| secondaryContainer | `#D3E3FF` | `#2A4869` |
| onSecondaryContainer | `#0B1C33` | `#D3E3FF` |
| tertiary | `#7A5900` | `#F2BF48` |
| onTertiary | `#FFFFFF` | `#402D00` |
| tertiaryContainer | `#FFDEA6` | `#5C4200` |
| onTertiaryContainer | `#261900` | `#FFDEA6` |
| error | `#BA1A1A` | `#FFB4AB` |
| onError | `#FFFFFF` | `#690005` |
| errorContainer | `#FFDAD6` | `#93000A` |
| onErrorContainer | `#410002` | `#FFDAD6` |
| background / surface | `#FFFFFF` × 0.035 | `#111113` × 0.035 |
| onBackground / onSurface | `#1C1B1F` × 0.12 | `#E4E2E6` × 0.12 |
| surfaceVariant | `#FFFFFF` × 0.15 | `#111113` × 0.27 |
| onSurfaceVariant | `#46464A` × 0.18 | `#C8C6CA` × 0.2 |
| outline | `#77767A` × 0.2 | `#919094` × 0.2 |
| outlineVariant | `#FFFFFF` × 0.28 | `#111113` × 0.27 |
| surfaceContainerLowest | `#FFFFFF` × 0 | `#0B0B0D` × 0.02 |
| surfaceContainerLow | `#FFFFFF` × 0.06 | `#111113` × 0.065 |
| surfaceContainer | `#FFFFFF` × 0.085 | `#111113` × 0.085 |
| surfaceContainerHigh | `#FFFFFF` × 0.11 | `#111113` × 0.125 |
| surfaceContainerHighest | `#FFFFFF` × 0.13 | `#111113` × 0.17 |

### 1.1a. Giao diện theo hệ (`PokeTypeTheme.kt`, T53)

Bảng trên là giao diện **mặc định**, dùng khi `themeId` là `null` hoặc lạ. Sáu giao diện `fire`, `water`, `grass`, `electric`, `psychic`, `dragon` lấy màu nhấn của app iOS; `onPrimary` là `#FFFFFF` (sáng) / `#101216` (tối):

| themeId | primary L / D | primaryContainer L / D | onPrimaryContainer L / D |
|---|---|---|---|
| fire | `#B24700` / `#FFA552` | `#FFE4C7` / `#5A2C00` | `#331400` / `#FFE4C7` |
| water | `#0B6B9E` / `#6CC7F5` | `#D3ECFA` / `#003A59` | `#001E30` / `#D3ECFA` |
| grass | `#2E7031` / `#86D489` | `#D6F0D6` / `#17421A` | `#06210A` / `#D6F0D6` |
| electric | `#7A5900` / `#F6C945` | `#FFEDB3` / `#473500` | `#251A00` / `#FFEDB3` |
| psychic | `#A8326E` / `#F590C1` | `#FFE0ED` / `#5E1A3D` | `#3B0520` / `#FFE0ED` |
| dragon | `#4B46A8` / `#B0ABFF` | `#E6E4FF` / `#2C2870` | `#100C4A` / `#E6E4FF` |

- Vai trò suy ra: `surfaceTint` = `primary`; `inversePrimary` = `primary` của chế độ kia (bản tối: sẫm thêm 10%).
- Nền (`background`, `surface*`, `outline*`, chữ trên nền) pha màu nhấn vào trắng / đen trung tính, cùng tỉ lệ cho mọi giao diện, mặc định cũng vậy (`PokeColorScheme.kt`), để không còn nền hồng san hô dưới màu nhấn xanh.
- `secondary`, `tertiary`, `error` và container của chúng giữ nguyên ở mọi giao diện.
- Test tương phản ≥ 4,5:1: mọi cặp `on*`, chữ trên mọi mức surface, `primary` làm chữ trên mọi mức kể cả `surfaceContainerHighest` (giá trên thẻ đặc).
- Hai trang đa nền tảng nhận màu từ app (§ "Màu" của `docs/host-api.md` bên repo cross-platform): **đổi màu không cần phát hành lại thư viện cross**.

### 1.2. Typography (`Type.kt`)

Type scale mặc định của Material 3, font hệ thống. Ghi đè: `headlineMedium` và `titleLarge` dùng `FontWeight.Bold`; `labelLarge` `FontWeight.SemiBold`.

### 1.3. Spacing, shape, kích thước (`Dimens.kt`, `Shape.kt`)

```kotlin
object PokeSpacing { val xxs = 2.dp; val xs = 4.dp; val sm = 8.dp; val md = 12.dp; val lg = 16.dp; val xl = 24.dp; val xxl = 32.dp }
object PokeSizes { val minTouchTarget = 48.dp; val buttonHeight = 52.dp; val cardImage = 96.dp; val detailImage = 220.dp; val gridMinCellWidth = 160.dp; val maxContentWidth = 600.dp }
// Shapes: extraSmall 4, small 8, medium 12, large 16, extraLarge 28 (RoundedCornerShape)
```

### 1.4. Theme

```kotlin
@Composable fun PokeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeId: String? = LocalPokeThemeId.current, // theme lồng bên trong tự kế thừa
    content: @Composable () -> Unit,
)
fun pokeColorScheme(themeId: String?, darkTheme: Boolean): ColorScheme
```

`MainActivity` bọc `PokeTheme(themeId)` ngoài cùng (cả màn bắt buộc cập nhật). Splash hệ thống, nền cửa sổ XML, màu thông báo đẩy và debugtool **giữ mặc định** (vẽ ngoài Compose của app, hoặc công cụ dev).

XML theme (đặt trong `:app`, xem screens.md §1): `Theme.PokePoke` (parent `Theme.AppCompat.DayNight.NoActionBar`, `android:windowBackground` = background) và `Theme.PokePoke.Starting` (parent `Theme.SplashScreen`).

Icon launcher / splash (T32, resource của `:app`, build.md §4a): Pokéball nửa trên `#7A1020`, nửa dưới `#FFFFFF`, viền `#2A1410` (viền = 0,11 bán kính, nút = 0,30 bán kính, giống app iOS), nền launcher `#BE1E37`; bóng luôn ở giữa; dev / qa / stg có thêm dải đáy `#1B2A41` chữ trắng đè lên phần dưới của bóng.

### 1.5. Icon (`PokeIcons.kt`)

Dùng `material-icons-core` (`Icons.Filled` / `Icons.Outlined` / `Icons.AutoMirrored.Filled`): Home, Favorite, FavoriteBorder, Person, Search, Clear, Close, ArrowBack, ArrowForward, Delete, Lock, Info, Star. Chỉ khai báo icon đang dùng; cần icon mới thì thêm vào `PokeIcons` (không dùng `Icons.*` trực tiếp ở feature).
Icon không có trong core → **vector drawable** copy từ Material Symbols (Apache 2.0) trong `res/drawable` của designsystem: `ic_language`, `ic_cloud_off`, `ic_visibility`, `ic_visibility_off`, `ic_catching_pokemon` (icon minh họa onboarding / placeholder). `ic_bug_report` đặt trong `:debugtool`.

```kotlin
object PokeIcons {
    val Home = Icons.Outlined.Home; val HomeSelected = Icons.Filled.Home
    val Favourite = Icons.Outlined.FavoriteBorder; val FavouriteSelected = Icons.Filled.Favorite
    val Me = Icons.Outlined.Person; val MeSelected = Icons.Filled.Person
    val Search = Icons.Filled.Search; val Clear = Icons.Filled.Clear; val Close = Icons.Filled.Close
    val Back = Icons.AutoMirrored.Filled.ArrowBack; val Forward = Icons.AutoMirrored.Filled.ArrowForward  // Forward: mũi tên cây tiến hóa (T19)
    val Delete = Icons.Outlined.Delete; val Lock = Icons.Outlined.Lock; val Info = Icons.Outlined.Info
    val Language: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_language)
    val Credit; val Subscription; val Transactions; val ChatBot; val Promotions; val Appearance  // path data, bảng dưới (T59)
    val CloudOff: ImageVector @Composable get() = ImageVector.vectorResource(R.drawable.ic_cloud_off)
    val Visibility / VisibilityOff / Pokeball  // tương tự
}
```

**Mỗi khái niệm một icon** (T59). Icon trang trí có `contentDescription = null`.

| Khái niệm | `PokeIcons` | Hình | Chỗ dùng |
|---|---|---|---|
| Credit | `Credit`, luôn vẽ bằng `CreditIcon` | Poké Ball (`ic_catching_pokemon`) **vàng**: sáng `#A87200`, tối `#FFC72C`, không theo màu theme, ≥ 3:1 trên mọi nền; số bên cạnh giữ màu chữ thường | hàng credit ở Me, lịch sử credit |
| Chatbot | `ChatBot` | robot (Material `smart_toy`, iOS dùng cùng path; even-odd) | nút nổi |
| Gói thành viên | `Subscription` | ngôi sao viền (Material `star_outline`; iOS SF Symbol `star`) | Me, màn gói |
| Giao dịch | `Transactions` | hóa đơn (Material `receipt`) | hàng lịch sử giao dịch, trạng thái trống |
| Nhận khuyến mãi | `Promotions` | loa (Material `campaign`) | công tắc ở Me |
| Avatar & giao diện | `Appearance` | bảng màu (Material `palette`) | hàng ở Me |

Poké Ball không phải vàng (đăng nhập, placeholder, onboarding, trạng thái trống) là hình trang trí: **vàng nghĩa là credit**.

`Info` chỉ còn cho hàng Phiên bản và thông tin thật sự.

### 1.6. Component (prefix `Poke`)

| Component | Chữ ký | Ghi chú |
|---|---|---|
| `PokeTopAppBar` | `(title: String, modifier, onBack: (() -> Unit)? = null, navigationIcon: ImageVector = PokeIcons.Back, navigationContentDescription: String = designsystem_back, actions: @Composable RowScope.() -> Unit = {}, subtitle: String? = null)` | `TopAppBar`; `subtitle` (T59): `bodySmall`, `onSurfaceVariant`, dưới title, được xuống dòng, thanh cao thêm để không cắt chữ khi cỡ chữ lớn; title **một dòng**, quá dài thì cắt `…` (`maxLines = 1`, `TextOverflow.Ellipsis`; vd. path dài trong debugtool, Fix T21); có `onBack` → icon (mặc định back, contentDescription `R.string.designsystem_back`; màn modal truyền icon Close + contentDescription riêng, T16) |
| `PokePrimaryButton` | `(text: String, onClick, modifier, enabled = true, loading = false)` | `Button` full width, cao 52.dp; `loading` → `CircularProgressIndicator` 20.dp thay text, disable click |
| `PokeSecondaryButton` | như trên | `OutlinedButton` |
| `PokeTextButton` | `(text, onClick, modifier)` | `TextButton` |

Ghi chú cài đặt (T06): `loading` không disable nút mà bỏ qua click (giữ màu nền), spinner có contentDescription `designsystem_loading`; `PokeSecondaryButton` cũng có `loading`; `PokeRadioDialog` có nút Cancel (`designsystem_cancel`); strings `designsystem_back`, `designsystem_clear`, `designsystem_cancel`, `designsystem_loading`, `designsystem_show_password`, `designsystem_hide_password`.
| `PokeTextField` | `(value, onValueChange, label: String, modifier, isPassword = false, isPasswordVisible: Boolean? = null, onTogglePasswordVisibility: () -> Unit = {}, isError = false, supportingText: String? = null, imeAction = ImeAction.Next, onImeAction: () -> Unit = {})` | `OutlinedTextField`, single line; `isPassword` → nút show/hide (icon visibility) và `PasswordVisualTransformation`; `isPasswordVisible` != null → caller giữ state (T16), null → field tự giữ |
| `PokeSearchField` | `(query, onQueryChange, onSearch: () -> Unit, onClear: () -> Unit, placeholder: String, modifier)` | `OutlinedTextField` bo `extraLarge`, leading Search, trailing Clear khi query không rỗng, `ImeAction.Search` |
| `PokeCard` | `(onClick: (() -> Unit)?, modifier, content: @Composable ColumnScope.() -> Unit)` | `ElevatedCard`, shape `large` |
| `PokeChip` | `(text: String, containerColor: Color, contentColor: Color, modifier)` | nhãn tĩnh bo `small`, padding ngang `md` |
| `PokeDialog` | `(title: String, text: String, confirmText: String, onConfirm, dismissText: String? = null, onDismiss = onConfirm, dismissOnClickOutside = true)` | `AlertDialog` |
| `PokeRadioDialog<T>` | `(title: String, options: List<T>, selected: T, label: @Composable (T) -> String, onSelect: (T) -> Unit, onDismiss)` | chọn ngôn ngữ |
| `PokeListItem` | `(headline: String, modifier, supporting: String? = null, leadingIcon: ImageVector? = null, trailing: @Composable (() -> Unit)? = null, onClick: (() -> Unit)? = null, leading: @Composable (() -> Unit)? = null)` | `ListItem` |
| `PokeSectionHeader` | `(text: String, modifier)` | Tiêu đề một phần của màn, TalkBack đọc là heading (T60) |
| `PokeSplitRow` | `(start: @Composable () -> Unit, end: @Composable () -> Unit, modifier)` | Một hàng hai đầu; không vừa (chữ lớn) thì phần cuối xuống dòng, không bóp hay cắt (T68) |
| `creditGain` | `Color` (sáng `#1B6B2F`, tối `#7ED992`) | Số credit được cộng; đọc được trên mọi surface của mọi theme (T69) |

Mọi component có `@Preview` light + dark và screenshot test Roborazzi.

## 2. Component dùng chung và `:ui:state`

Composable dùng chung **không biết nghiệp vụ** ở `:ui:designsystem` (`component/…`). `:ui:state` (package `com.khangtm.pokepoke.ui.state`) giữ những gì ViewModel dùng để nói với màn hình: `UiText`, `UiMessage` + `MessageEffect`, `LoadState`, `LoadMoreState`, `AppErrorUi`; ViewModel không import gì của design system (`:konsist` kiểm tra). `:ui:common` không còn (T64).

| Composable / type | Chữ ký | Hành vi |
|---|---|---|
| `Avatar` (T52) | `(imageUrl: String?, initial: String, frameId: String?, size: Dp, modifier)` | Hình tròn: ảnh Pokémon hoặc chữ cái; khung `basic` (vành xanh), `gold` (vành vàng + ngôi sao) vẽ bằng Compose; id lạ không khung |
| `RemoteImage` | `(url: String?, contentDescription: String?, modifier, contentScale = ContentScale.Fit)` | Coil `AsyncImage`; nền `surfaceContainerHigh` chỉ khi đang tải / lỗi / url null hoặc rỗng (url rỗng không tạo request; T30f), **ảnh tải xong thì không có nền** (ảnh backend là PNG trong suốt; T25f); lỗi / url null hoặc rỗng: icon `PokeIcons.Pokeball` màu `outline` ở giữa |
| `LoadingState` | `(modifier)` | `CircularProgressIndicator` ở giữa, chiếm hết vùng |
| `ErrorState` | `(error: AppError, onRetry: () -> Unit, modifier)` | icon (`CloudOff` cho `NoConnection`, `Pokeball` cho lỗi khác) + tiêu đề + mô tả theo `error` (`titleText()` / `messageText()`, bảng dưới) + `PokeSecondaryButton(R.string.ui_retry)` |
| `EmptyState` | `(title: String, modifier, message: String? = null, icon: ImageVector? = null, actionText: String? = null, onAction: (() -> Unit)? = null)` | dùng cho rỗng, cần đăng nhập, placeholder pane detail |
| `OfflineBanner` | `(modifier)` | hàng full width nền `tertiaryContainer`, icon CloudOff + `R.string.ui_offline_banner` |
| `LoadMoreFooter` | `(state: LoadMoreState, onRetry: () -> Unit, modifier)` | `Loading` → progress nhỏ; `Error` → text lỗi + nút retry; `Idle`/`EndReached` → không hiển thị gì |
| `LoadMoreState` | `sealed interface { Idle; Loading; data class Error(val error: AppError); EndReached }` | |
| `PokemonTypeChip`, `pokemonTypeColor`, `pokemonTypeLabelRes` | `(typeKey: String)` | hệ Pokémon theo key PokeAPI: màu (screens.md §5.3), tên đã dịch; key lạ → "khác" (T44, chuyển từ Details) |
| `StatsCard`, `StatBar(key, value)`, `statLabelRes` | `(stats, modifier, header, footer)` | thẻ thanh chỉ số của Details và chat (T44) |
| `EvolutionTree`, `EvolutionNode`, `EvolutionStep` | `(root, currentId: Int?, onOpen, modifier)` | chuỗi tiến hóa của Details và chat; `currentId` có viền; tên, số, item đã format sẵn (T44) |
| `pokemonHeight` / `pokemonWeight` | `@Composable (Int): String` | từ dm / hg của API |
| `MediaCard` | `(title: String, overline: String, imageUrl: String?, onClick: () -> Unit, modifier, action: (@Composable () -> Unit)? = null)` | `PokeCard`: ảnh vuông `cardImage` ở giữa trên, `overline` (labelMedium, onSurfaceVariant), `title` (titleMedium); `action` ở góc trên phải |
| `UiText` | `sealed interface UiText { data class Raw(val value: String); data class Res(@StringRes val id: Int, val args: List<Any> = emptyList()) }` | Text **chưa resolve** — ViewModel / UiState dùng mà không cần `Context` (T15e). `Raw` = text có sẵn (server, dữ liệu); `Res` = string resource, phần tử `args` là `UiText` thì được resolve lồng nhau. View không phân biệt hai loại |
| `UiText.asString()` | `@Composable fun UiText.asString(): String` | Chỗ **duy nhất** resolve (`stringResource`); Screen gọi rồi truyền `String` cho component |
| `UiMessage` | `data class UiMessage(val text: UiText, val id: Long = System.nanoTime())` + constructor phụ `UiMessage(@StringRes textRes: Int, args: List<Any> = emptyList())` = `UiMessage(UiText.Res(textRes, args))` | sự kiện một lần trong UiState |
| `MessageEffect` | `(message: UiMessage?, snackbarHostState: SnackbarHostState, onShown: () -> Unit)` | `LaunchedEffect(message?.id)`: show snackbar (`message.text.asString()`) rồi gọi `onShown` |
| `AppError.titleText()` / `messageText()` | extension trả `UiText` | `titleText()` = `Res(title)`; `messageText()` = `Res(message, args)` (bảng dưới; `Server` không có `errorCode` biết trước truyền `code` làm arg). `Server` có `errorCode` đã biết (`rate_limited`, `upstream_unavailable`, `not_ready`, `internal_error`, `unauthorized`, `favourite_limit_reached`, `invalid_google_token`, `account_conflict`) dùng title / message riêng `error_<code>_title` / `error_<code>_message` (en + vi, không tham số); code lạ / null → text `Server` chung. Không bao giờ hiện `message` của server. Thay `titleRes()` / `messageRes()` (giữ hai hàm này `internal`) |
| `AppError.toUiMessage()` | `fun AppError.toUiMessage(): UiMessage` | `UiMessage(messageText())` |
| `LoadState<T>` | `sealed interface { data object Loading; data class Content<T>(val data: T, val isOffline: Boolean); data class Error(val error: AppError) }` | trạng thái hiển thị của dữ liệu tải theo network-first |
| `toLoadState()` | `fun <T> AppResult<DataSnapshot<T>>.toLoadState(): LoadState<T>` | `Success(s)` → `Content(s.value, s.isOffline)`; `Failure(e)` → `Error(e)` |

| AppError | title | message |
|---|---|---|
| NoConnection | `ui_error_no_connection_title` "No connection" / "Không có kết nối" | `ui_error_no_connection_message` "Check your internet connection and try again." / "Kiểm tra kết nối mạng và thử lại." |
| NotFound | `ui_error_not_found_title` "Not found" / "Không tìm thấy" | `ui_error_not_found_message` "The data you're looking for doesn't exist." / "Dữ liệu bạn tìm không tồn tại." |
| Server (không có `errorCode` biết trước) | `ui_error_server_title` "Server error" / "Lỗi máy chủ" | `ui_error_server_message` "Something went wrong on the server (%1$d)." / "Máy chủ gặp sự cố (%1$d)." |
| Unknown | `ui_error_unknown_title` "Something went wrong" / "Đã xảy ra lỗi" | `ui_error_unknown_message` "Please try again." / "Vui lòng thử lại." |

Strings chung khác: `ui_retry` Retry/Thử lại, `ui_loading` Loading/Đang tải (contentDescription của spinner), `ui_offline_banner` "You're offline. Showing saved data." / "Bạn đang offline. Đang hiển thị dữ liệu đã lưu.", `ui_load_more_error` "Couldn't load more." / "Không tải thêm được."

## 3. Quy tắc UI

- Mọi text hiển thị và `contentDescription` lấy từ `strings.xml` trong `:ui:translation` (`import com.khangtm.pokepoke.ui.translation.R`) (`values/` English và `values-vi/` Tiếng Việt, key có tiền tố module); chuỗi không cần dịch ở `non-translation.xml`. Ngoại lệ duy nhất: dữ liệu (tên Pokémon, tên ability, số id) — format qua `PokemonFormat`.
- Key string trong `:ui:translation` có tiền tố module: `designsystem_`, `ui_` (của các component trạng thái và `:ui:state`), `error_` (text theo `errorCode` của server), `home_`, `details_`, `favourite_`, `me_`, `auth_`, `onboarding_`, `main_`, `app_`, `featureflag_`, `chatbot_` (test của `:ui:translation` kiểm tra). `:debugtool` có strings riêng trong module của nó, tiền tố `debugtool_`.
- Mỗi screen có màu nền `surface`; nội dung dạng form (login, tab Me) giới hạn `maxContentWidth` và căn giữa trên màn rộng.
- Edge-to-edge: `Scaffold` xử lý insets; không hardcode padding status bar.
- Không dùng `Color(...)` trực tiếp trong feature, trừ bảng màu type ở `details:impl` (screens.md).
