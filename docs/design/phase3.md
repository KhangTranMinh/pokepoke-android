# Phase 3: quiz, credit, chatbot, kho quà, thanh toán, tin in-app

> Hợp đồng API: `../pokepoke-backend/docs/api.md` §13–§22 (**nguồn chuẩn**, file này không chép lại JSON). Kế hoạch chung: `../pokepoke-backend/docs/plan.md` §13. File này là thiết kế phía Android, ngang hàng `contracts.md` cho các module mới; mẫu file, layer, test vẫn theo `screens.md` §0 và `layers.md`.
>
> Khi làm xong một module, chép chữ ký cuối cùng vào `contracts.md` (và route vào `deeplinks.md`), sửa mục tương ứng ở đây thành một dòng trỏ sang.

## 1. Mock trước, ghép sau

Feature **luôn** gọi Retrofit thật. Mock nằm dưới cùng của OkHttp nên khi ghép không phải sửa feature.

| Phần | Ở đâu | Nội dung |
|---|---|---|
| `@NetworkMocks Set<Interceptor>` | `:core:network` | Qualifier mới + `@Multibinds`. Thêm **sau** `@NetworkObservers`, nên header, Bearer và network log vẫn chạy như thật. Prod: set rỗng |
| `MockBackendInterceptor` | `:debugtool` (`@IntoSet @NetworkMocks`) | Khớp method + mẫu đường dẫn → trả JSON trong `debugtool/src/main/assets/mock/`, trễ 400 ms. Không khớp hoặc mock tắt → `proceed` |
| Màn "Mock API" | `:debugtool` | Công tắc chung (**mặc định tắt**, lưu store `debug_mock`) và kịch bản cho từng route: vd. checkout `ok` / `reward_out_of_stock` / `insufficient_credit` |

- Route khai báo trong một danh sách `MockRoute(method, pathPattern, scenarios)`. Mock không có trạng thái; muốn thấy số dư đổi thì chọn kịch bản khác.
- Bật công tắc thì `GET v1/features` cũng là mock, mọi cờ bật.
- JSON trong unit test (`src/test/resources/backend_*.json`) và trong `assets/mock/` chép từ api.md.
- Request có mock được đánh dấu `MOCK` ở network log (header response `X-Mock: 1`).
- **Task ghép** xóa route + asset của đợt đó, kiểm trên dev với API thật. Không để lại mock của đợt đã ghép.
- Đã làm ở T36a; chữ ký: contracts.md §2.1, route và kịch bản hiện có: screens.md §8. Thêm route ở `MockRoutes.kt` (`:debugtool`).

## 2. Module mới

| Module | Đợt | `api` | `impl` |
|---|---|---|---|
| `:feature:featureflag` | 0 | `AppFeature`, `ObserveFeatureEnabledUseCase`, `RefreshFeaturesUseCase`, `FeatureGated` | API, bản lưu, trigger, interceptor `403`, interceptor điều hướng |
| `:feature:credit` | 0 | `CreditHistoryNavKey`, `CreditBalance`, `ObserveCreditBalanceUseCase`, `RefreshCreditUseCase`, `UpdateCreditBalanceUseCase` | API, bản lưu, màn lịch sử |
| `:feature:analytics` | 0 | `TrackEventUseCase`, `ObserveTrackingEnabledUseCase`, `SetTrackingEnabledUseCase`, `ScreenNameMapper`, `AnalyticsStarter`, `UsageSessionIdProvider` | Room `analytics.db`, phiên, gửi |
| `:feature:crossplatform` | 0 | `RewardsNavKey(startPath)`, `CollectionNavKey` (từ đợt 3) | Cầu nối `HostApi`, màn thử, sau là trang kho quà và bộ sưu tập |
| `:feature:explore` | 1 | `ExploreNavKey` | Tab Explore: giới thiệu + lối vào |
| `:feature:quiz` | 1 | `QuizNavKey` | |
| `:feature:chat` | 2 | `ChatNavKey` | Màn chat, nút nổi |
| `:feature:store` | 4 | `StoreNavKey(tab)`, `TransactionsNavKey` | Nạp credit, gói, thanh toán |
| `:feature:appearance` | 4 | `AppearanceNavKey`, `ObserveAppearanceUseCase` | |
| `:feature:inapp` | 5 | – | Tin in-app, tùy chọn nhận tin |

- Dữ liệu các feature này nằm trong `:impl` của chính nó (như auth, heartbeat). `:business:*` chỉ giữ Pokémon / Favourite.
- `PokemonItem` trong quiz / chat map về model của `:business:domain`.
- `:debugtool` **không được phụ thuộc `:feature:*`** (`structure.toml`). Chỗ cần nối thì đi qua `KeyValueStore` hoặc deeplink (§3, §5, §6).
- Module có `:impl` thêm vào `settings.gradle.kts` và `:app`; Kover áp dụng sẵn cho `:feature:*:impl`.

## 3. Cờ tính năng (T36)

```kotlin
package com.khangtm.pokepoke.feature.featureflag.api
enum class AppFeature(val key: String) { CREDIT_BALANCE("credit_balance"), EVENT_TRACKING("event_tracking"), CROSS_PLATFORM_DEMO("cross_platform_demo"),
    QUIZ("quiz"), CHATBOT("chatbot"), REWARDS("rewards"), COLLECTION("collection"), TOPUP("topup"), SUBSCRIPTION("subscription"),
    APPEARANCE("appearance"), INAPP("inapp") }
/** Phát giá trị đã lưu ngay, rồi mỗi thay đổi. Chưa có bản nào / lỗi đọc → Success(false). */
fun interface ObserveFeatureEnabledUseCase { operator fun invoke(feature: AppFeature): Flow<AppResult<Boolean>> }
fun interface RefreshFeaturesUseCase { suspend operator fun invoke(): AppResult<Unit> }
/** NavKey của màn nằm sau cờ. */
interface FeatureGated { val feature: AppFeature }
```

- **Installation ID:** tách khỏi `HeartbeatRepositoryImpl` thành `InstallationIdProvider` (`:feature:heartbeat:api`), **giữ nguyên** store `heartbeat` / key `installation_id` để ID cũ không đổi. `ClientHeadersInterceptor` (`:app`) thêm `X-Installation-Id`; đọc từ bộ nhớ, lần đầu chờ đọc đĩa; đọc lỗi thì bỏ header.
- **Trigger** (api.md §13.3): khởi động, `userId` đổi, `ON_START` khi lần thành công cách ≥ 5 phút. Mẫu: `HeartbeatStarterImpl`.
- **`FeatureDisabledInterceptor`** (`@AppInterceptors`, mẫu `UpdateRequiredInterceptor`): `403` + `feature_disabled` → tắt cờ đó trong bản lưu và tải lại.
- **`FeatureNavigationInterceptor`** (priority **150**, sau auth): key `FeatureGated` có cờ tắt → `ResetTo([HomeNavKey])` + thông báo. Vừa đăng nhập xong thì chờ lần tải cờ đang chạy, tối đa 3 giây, vì cờ xét theo user.
- **Rời màn khi cờ tắt:** một `ShellEffect` theo dõi key trên cùng; `FeatureGated` có cờ chuyển sang tắt → `goBack()` + `featureflag_paused` "This feature is paused." / "Tính năng tạm dừng.".
- **Ép cờ trên máy:** debug tool ghi store `feature_flag_overrides` (key = tên cờ, Boolean); impl đọc store này đè lên giá trị server. Danh sách cờ để hiện lấy từ store `feature_flags`. Prod không có debug tool nên store luôn trống; server vẫn tự kiểm.

## 4. Credit (T37)

`CreditBalance(balance: Int, isStale: Boolean)`. `UpdateCreditBalanceUseCase(balance)` để quiz / chat / kho quà / nạp ghi số mới từ response. Store `credit`, xóa bằng `SessionCleaner`.

**Tab Me** (`screens.md` §7), dưới phần tài khoản, chỉ khi đăng nhập. Mỗi hàng một `PokeListItem`, ẩn khi cờ tắt:

| Hàng | Mở | Cờ |
|---|---|---|
| Credit, supporting = số dư (kèm "chưa cập nhật" khi `isStale`) | `CreditHistoryNavKey` | `credit_balance` |
| Nạp credit và gói | `StoreNavKey` | `topup` hoặc `subscription` |
| Avatar và giao diện | `AppearanceNavKey` | `appearance` |

**Chưa đăng nhập: không thấy hàng nào trong bảng**, kể cả nạp và mua gói. Hàng nào chưa có màn thì chưa thêm. Quiz và kho quà không nằm ở Me mà ở tab Explore (§6a). ViewModel của Profile chỉ thêm use case từ các `api`.

**Màn lịch sử** (`CreditHistoryNavKey`, `RequiresAuth`, `FeatureGated`): số dư ở đầu, danh sách phân trang theo cursor, mỗi dòng: lý do, giờ, `+10` / `-1`, số dư sau. Trạng thái tải / trống / lỗi / lỗi trang sau (Retry). Lý do lạ → "Khác". Cursor-paging đơn giản như Home (`plan.md` §5.4), không thư viện Paging.

## 5. Sự kiện (T38)

```kotlin
package com.khangtm.pokepoke.feature.analytics.api
data class AnalyticsEvent(val name: String, val properties: Map<String, String> = emptyMap())
data class ScreenView(val screen: String, val pokemonId: Int? = null)
/** Mỗi feature:impl đóng góp (@IntoSet) tên màn của NavKey mình. Không key nào khớp → không ghi. */
fun interface ScreenNameMapper { fun map(key: NavKey): ScreenView? }
```

- Hàng chờ: bảng `queued_event` (id, name, session_id, seq, occurred_at, properties, user_id). Tối đa 500, bỏ cái cũ nhất.
- `screen_viewed`: một `ShellEffect` theo dõi key trên cùng của back stack. Xoay màn hình / quay lại từ nền không ghi lại; Back về màn trước có ghi.
- Phiên: `UsageSession` (id + seq) trong RAM; mới khi mở app, sau 30 phút ở nền, sau đăng xuất. Header `X-Session-Id` thêm ở `ClientHeadersInterceptor` qua `UsageSessionIdProvider`; tắt theo dõi → không có header.
- Gửi: đủ 20, mỗi 30 giây khi ở foreground, `ON_STOP`. Một `Mutex`. Chia nhóm theo user (api.md §15.5); nhóm không thuộc user hiện tại gửi kèm header `X-Skip-Auth` (hằng số chuyển từ `BearerInterceptor` sang `:feature:auth:api`).
- **Tab Me:** công tắc "Chia sẻ dữ liệu sử dụng" + một dòng giải thích, luôn hiện kể cả chưa đăng nhập, mặc định bật.
- `push_opened`: `RandomPokemonNotifier` thêm extra vào intent, `MainActivity` đọc và ghi.
- Xem hàng chờ: màn Database có sẵn của debug tool.

## 6. Cầu nối CMP / Flutter (T39, T46, T48)

- `HostApi`, `HostConfig`, `HostCallbacks`: `../pokepoke-backend/docs/ideas-261225/crossplatform-tasks.md` (chuyển sang repo `pokepoke-crossplatform` khi có).
- `:feature:crossplatform:impl` cài đặt `HostApi` bằng một Retrofit service nhận đường dẫn động, chỉ cho các đường dẫn trong danh sách. Vì đi qua OkHttp chung nên có đủ Bearer, refresh, `426`, `403`, mock.
- Hủy coroutine thì request bị hủy. Mất phiên → đóng trang, `Push(LoginNavKey(pending))`.
- Màn thử mở bằng deeplink `debug/cross-platform` (chip trong debug tool), cờ `cross_platform_demo`.

## 6a. Tab Explore và bản đồ điều hướng (T40a)

Bốn tab: **Home (0) · Explore (1) · Favourite (2) · Me (3)**. Explore là chỗ chơi và tiêu credit; Me là chỗ quản lý tài khoản và tiền.

```
Home       → Details*
Explore    → Quiz*  → (Details*, Store*)
           → Kho quà* (danh sách → giỏ → checkout) → (Store*)
           → Bộ sưu tập*
Favourite  → Details*
Me         → Lịch sử credit* · Nạp credit và gói* → Lịch sử giao dịch* · Avatar và giao diện* · Thiết bị*
Nút nổi    → Chatbot* → (Details*, Quiz*, Store*)          * = cần đăng nhập
```

- **Explore xem được khi chưa đăng nhập và không gọi API nào** ngoài cờ tính năng. Mỗi tính năng một thẻ: hình minh họa, tên, một hai câu giới thiệu, nút mở. Quiz: "Nhìn bóng đen, đoán tên, nhận credit". Kho quà: "Dùng credit đổi thẻ bài". Bộ sưu tập: "Xem thẻ bạn đã đổi".
- Bấm thẻ → `Push` **màn mới**. Các key đều `RequiresAuth`, nên chưa đăng nhập thì auth interceptor có sẵn tự mở Login; đăng nhập xong **vào thẳng màn đã bấm**, bỏ qua thì về Explore. Explore không tự kiểm đăng nhập. Dưới nút có dòng nhỏ "Cần đăng nhập" khi chưa đăng nhập.
- Màn mở từ Explore và Me là `FullScreen` (ẩn thanh tab), có nút Back; Back luôn về nơi đã bấm. Mở nạp credit từ quiz, chat, kho quà cũng là `Push`, nên nạp xong Back về đúng chỗ. Riêng Thiết bị giữ như hiện nay.
- Thẻ có cờ tắt thì ẩn. **Mọi thẻ đều tắt thì ẩn cả tab**: `TopLevelDestination` thêm `val isVisible: Flow<Boolean>` (mặc định `flowOf(true)`), `MainShell` lọc theo đó; đang đứng ở Explore mà tab bị ẩn → về Home.
- Chưa đăng nhập thì cờ xét theo bản cài: cờ chỉ bật riêng cho tài khoản test sẽ chưa hiện thẻ cho tới khi đăng nhập.
- Deeplink dựng đủ stack để Back hợp lý: `quiz` → `[Explore, Quiz]`; `rewards`, `rewards/cart` → `[Explore, Rewards]`; `collection` → `[Explore, Collection]`; `store` → `[Me, Store]`; `me/credit` → `[Me, CreditHistory]`; `chat` → `[Home, Chat]`.

## 7. Quiz (T41)

`QuizNavKey` (`RequiresAuth`, `FeatureGated`, `FullScreen`). Tải 10 quiz một lần, làm lần lượt.

| Trạng thái | Hiển thị |
|---|---|
| Đang chơi | Lượt hôm nay `4/10`, số dư, bóng đen, 4 nút tên. Lựa chọn sai bị khóa; "Còn 1 lượt thử" |
| Đang gửi | Khóa cả 4 nút, spinner ở nút đã bấm |
| `correct` / `wrong` | Lộ ảnh màu (chuyển mờ dần), tên đúng tô xanh, `+10` khi đúng, nút "Câu tiếp" và "Xem Pokémon" |
| `daily_limit` | "Mai quay lại nhé", đếm ngược tới `resetsAt` |
| `no_quiz` | "Chưa có quiz mới" |

- Lỗi mạng khi gửi: giữ nguyên lựa chọn, nút Thử lại gửi **cùng** `optionId`.
- `409 quiz_already_answered`, `404` → bỏ câu đó, sang câu sau.
- Mô tả ảnh cho TalkBack là "Bóng đen của một Pokémon", không lộ tên.

## 8. Chatbot (T43, T44)

- **Nút nổi:** extension point mới `ShellOverlay` ở `:feature:main:api` (`@Composable fun Content(isNavigationBarVisible: Boolean)`, vẽ góc dưới phải, trên thanh tab). Hiện ở 4 tab gốc khi cờ bật và bàn phím đóng. `LocalShellOverlayPadding` (`:ui:common`) để danh sách chừa khoảng cuối.
- `ChatNavKey` (`RequiresAuth`, `FeatureGated`, `FullScreen`): chưa đăng nhập thì auth interceptor tự mở Login rồi vào thẳng chat.
- Danh sách tin trong ViewModel: `ChatItem.User(text, status)` / `ChatItem.Bot(bubbles, suggestions, actions)`. Không lưu: đóng màn là mất.
- `messageId` sinh khi bấm gửi và **giữ nguyên khi thử lại**. `context` lấy từ response gần nhất.
- Bubble là `sealed interface` với `Unknown(fallbackText)`: serializer đa hình theo `type`, loại lạ hoặc thiếu field → `Unknown`.
- Cảm giác gõ: "đang nhập…" tối thiểu 1 giây, bubble hiện lần lượt, chữ chạy dần. Tắt hiệu ứng khi hệ thống bật giảm chuyển động và trong test.
- Thanh trên: số credit. Nút `open_quiz` / `open_topup` chỉ hiện khi cờ tương ứng bật.
- Bong bóng `evolution_chain` và `stats` dùng lại composable của Details: chuyển phần dùng chung sang `:ui:common`.

## 9. Nạp credit, gói, thanh toán (T49–T51)

- Thư viện mới `androidx.browser` (thêm vào catalog, ghi `decisions.md`). **Không WebView.**
- `StartPaymentUseCase(productId)` → tạo `requestId`, gọi API, **lưu `payment.id` đang chờ** (store `store`), mở `checkoutUrl` bằng Custom Tab (không có trình duyệt hỗ trợ → `ACTION_VIEW`).
- Trang thanh toán không gọi lại app. Đóng Custom Tab (nút X hoặc Back) thì activity của app nhận `ON_RESUME`; sự kiện này **không cho biết kết quả**, nên `PendingPaymentViewModel` hỏi `GET v1/payments/{id}` ở `ON_RESUME` và khi mở lại app còn thanh toán chờ. `processing` → hỏi lại mỗi 3 giây, tối đa 60 giây. Trạng thái cuối → xóa bản chờ, làm mới credit / gói.
- Vẫn `pending` sau khi quay lại: "Chưa thanh toán xong", nút **Tiếp tục** (mở lại `checkoutUrl`) và **Kiểm tra lại**.
- `StoreNavKey(tab)`: tab Nạp credit và tab Gói. Bảng quyền lợi vẽ từ `benefits`; `platforms` không có `android` → làm mờ, "Not available" / "Không hỗ trợ trên Android".
- Gói hiện tại: trạng thái, ngày gia hạn (chế độ test: đủ giây + nhãn), hủy / nối lại / đổi gói có hộp thoại xác nhận.
- Mọi màn ghi rõ thanh toán là mô phỏng.

## 10. Avatar, khung, giao diện (T52, T53)

- `ObserveAppearanceUseCase` phát bản đã lưu (vẽ ngay khi mở app), làm mới sau đăng nhập và sau mua gói. Vẽ theo `effective`.
- `PokeTheme(themeId: String?)`: `null` hoặc id lạ → màu hiện tại. 6 bộ màu sáng + tối trong `:ui:designsystem`; test kiểm tương phản chữ / nền ≥ 4,5:1 cho mọi cặp `on*`.
- Khung avatar vẽ bằng Compose, không ảnh. Chọn avatar: dùng lại lưới + tìm kiếm của Home.
- Mục cần gói cao hơn: hiện khóa, bấm mở tab Gói. Đổi icon app: không có trên Android.

## 11. Tin in-app và push CRM (T55, T56)

- `InAppMessageInterceptor` (`@AppInterceptors`): response có `X-InApp-Pending: 1` → tải tin (gộp 1 lần / 10 giây).
- Hiện bằng `ShellOverlay`; popup là dialog, `banner` ở đầu màn. Tối đa 1 tin mỗi lần mở app. Key trên cùng là Onboarding, Login, Quiz, Store hoặc kho quà → chờ.
- `shown` / `clicked` / `dismissed` gửi qua §21.2 **kể cả khi tắt theo dõi**; id đã hiện và hành động chưa gửi được lưu lại, gửi bù.
- FCM token: `PUT` sau đăng nhập và khi `onNewToken`; `DELETE` trong `LogoutUseCase` **trước** khi gọi API logout, tối đa 2 giây, lỗi bỏ qua.
- `CrmPushParser` cạnh `RandomPokemonPushParser`; channel `crm_promotion`, `crm_service`; chưa đăng nhập thì bỏ qua.
- Tab Me: công tắc "Nhận tin khuyến khích".

## 12. Deeplink

Đúng bảng api.md §22, thêm `debug/cross-platform` (chỉ có tác dụng khi cờ bật). Trang thanh toán không dùng deeplink.
