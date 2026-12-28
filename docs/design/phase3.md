# Phase 3: quiz, credit, chatbot, kho quà, thanh toán, tin in-app

> Hợp đồng API: `../pokepoke-backend/docs/api.md` §13–§22 (**nguồn chuẩn**, file này không chép lại JSON). Kế hoạch chung: `../pokepoke-backend/docs/plan.md` §13. File này là thiết kế phía Android, ngang hàng `contracts.md` cho các module mới; mẫu file, layer, test vẫn theo `screens.md` §0 và `layers.md`.
>
> Khi làm xong một module, chép chữ ký cuối cùng vào `contracts.md` (và route vào `deeplinks.md`), sửa mục tương ứng ở đây thành một dòng trỏ sang.

## 1. Viết thẳng theo hợp đồng; mock chỉ khi API chưa có trên dev

Feature **luôn** gọi Retrofit thật. Từ T40 backend đi trước app (quiz, chatbot, kho quà đã chạy trên dev), nên:

- **T41, T43, T44, T46 viết thẳng theo api.md**, test bằng `MockWebServer`, **không** thêm route mock vào debug tool. Task ghép T42, T45, T47 chỉ còn kiểm với API thật.
- Ví dụ JSON của api.md chép vào `src/test/resources/backend_*.json` của **module có DTO** (đã làm cho §13–§15), không để trong debug tool; api.md đổi thì chép lại.
- **Mock của debug tool chỉ dùng cho API chưa có trên dev.** Khi đó task thêm route vào `MOCK_ROUTES` (`MockRoutes.kt`, `:debugtool`) cùng JSON trong `debugtool/src/main/assets/mock/`, và task ghép xóa cả route lẫn asset. Không để lại mock của đợt đã ghép.

Khung mock (T36a; chữ ký: contracts.md §2.1, màn: screens.md §8) giữ nguyên, hiện **không có route nào** (mock đợt 0 xóa ở T40):

| Phần | Ở đâu | Nội dung |
|---|---|---|
| `@NetworkMocks Set<Interceptor>` | `:core:network` | Qualifier (`@Multibinds` ở `:app`). Thêm **sau** `@NetworkObservers`, nên header, Bearer và network log vẫn chạy như thật. Prod: set rỗng |
| `MockBackendInterceptor` | `:debugtool` (`@IntoSet @NetworkMocks`) | Khớp method + mẫu đường dẫn → trả JSON trong `assets/mock/`, trễ 400 ms, header `X-Mock: 1` (network log hiện `MOCK`). Không khớp hoặc mock tắt → `proceed` |
| Màn "Mock API" | `:debugtool` | Công tắc chung (**mặc định tắt**, lưu store `debug_mock`) và kịch bản cho từng route |

Route là `MockRoute(method, pathPattern, scenarios)`, mock không có trạng thái. Lựa chọn đã lưu của route không còn thì bỏ qua: máy từng bật mock không còn câu trả lời giả nào.

## 2. Module mới

| Module | Đợt | `api` | `impl` |
|---|---|---|---|
| `:feature:featureflag` | 0 | `AppFeature`, `ObserveFeatureEnabledUseCase`, `RefreshFeaturesUseCase`, `FeatureGated` | API, bản lưu, trigger, interceptor `403`, interceptor điều hướng |
| `:feature:credit` | 0 | `CreditNavKey`, `CreditHistoryNavKey`, `CreditTopUp`, `CreditBalance`, `ObserveCreditBalanceUseCase`, `RefreshCreditUseCase`, `UpdateCreditBalanceUseCase` | API, bản lưu, trang Credit |
| `:feature:analytics` | 0 | `AnalyticsEvent`, `TrackEventUseCase`, `ObserveTrackingEnabledUseCase`, `SetTrackingEnabledUseCase`, `ScreenNameMapper`, `AnalyticsStarter`, `UsageSessionIdProvider` | Room `analytics.db`, phiên, gửi |
| `:feature:crossplatform` | 0 | từ đợt 3: `RewardsNavKey(startPath)`, `CollectionNavKey` | Cầu nối `HostApi`, trang kho quà và bộ sưu tập (màn thử của đợt 0 đã bỏ ở T58) |
| `:feature:explore` | 1 | `ExploreNavKey`, `ExploreCard` | Tab Explore: giới thiệu + lối vào |
| `:feature:quiz` | 1 | `QuizNavKey` | |
| `:feature:chatbot` | 2 | `ChatbotNavKey` | Màn chat, nút nổi |
| `:feature:payment` | 4 | `SubscriptionNavKey`, `TransactionsNavKey` (T51) | Phần nạp của trang Credit (T60), gói, thanh toán |
| `:feature:appearance` | 4 | `AppearanceNavKey`, `ObserveAppearanceUseCase` | |
| `:feature:inappmessage` | 5 | – | Tin in-app, tùy chọn nhận tin |

- Dữ liệu các feature này nằm trong `:impl` của chính nó (như auth, heartbeat). `:business:*` chỉ giữ Pokémon (favourite từ T41c nằm ở `:feature:favourite`).
- `PokemonItem` trong quiz / chat map về model của `:business:pokemon:api`.
- `:debugtool` **không được phụ thuộc `:feature:*`** (`structure.toml`). Chỗ cần nối thì đi qua `KeyValueStore` hoặc deeplink (§3, §5, §6).
- Module có `:impl` thêm vào `settings.gradle.kts` và `:app`; Kover áp dụng sẵn cho `:feature:*:impl`.

## 3. Cờ tính năng (T36)

Đã làm; chữ ký và hành vi: contracts.md §12d, `InstallationIdProvider` ở §12b, màn ép cờ ở screens.md §8.

## 4. Credit (T37)

Đã làm; chữ ký và hành vi: contracts.md §12e, hàng trong tab Me và màn lịch sử: screens.md §7, §7b.

**Tab Me**, dưới phần tài khoản, chỉ khi đăng nhập. Mỗi hàng một `PokeListItem`, ẩn khi cờ tắt. Các hàng còn lại của phase này:

| Hàng | Mở | Cờ |
|---|---|---|
| Nạp credit | `CreditNavKey` | `topup` |
| Gói subscription (T50) | `SubscriptionNavKey` | `subscription` |
| Avatar và giao diện | `AppearanceNavKey` | `appearance` |

**Chưa đăng nhập: không thấy hàng nào** (credit và hai hàng trên), kể cả nạp và mua gói. Hàng nào chưa có màn thì chưa thêm. Quiz và kho quà không nằm ở Me mà ở tab Explore (§6a). ViewModel của tab Me chỉ thêm use case từ các `api`.

## 5. Sự kiện (T38)

Đã làm; chữ ký và hành vi: contracts.md §12f, công tắc ở tab Me: screens.md §7. Xem hàng chờ: màn Database có sẵn của debug tool (`analytics.db`).

## 6. Cầu nối CMP / Flutter (T39, T46, T48)

Phần CMP đã làm ở T39; chữ ký và hành vi: contracts.md §12g, hợp đồng với trang: `docs/host-api.md` của repo `pokepoke-crossplatform`, cách lấy thư viện: `libs-repo/README.md`.

Kho quà đã làm ở T46: contracts.md §12g, màn: screens.md §7g. `RewardsNavKey` không có tên màn, `screen_viewed` chỉ ghi từ callback của trang. Nút nạp do trang vẽ và `HostConfig` chưa có cách ẩn: T49 cho nó mở trang nạp (từ T60: `CreditNavKey`) khi cờ `topup` bật; muốn ẩn khi cờ tắt thì phải thêm field vào `HostConfig` (repo cross-platform).

Bộ sưu tập (Flutter) đã làm ở T48: contracts.md §12g, màn: screens.md §7h.

## 6a. Tab Explore và bản đồ điều hướng (T40a)

Phần tab Explore đã làm; chữ ký, hành vi và cách thêm thẻ: contracts.md §12h, màn: screens.md §7d.

Bốn tab: **Home (0) · Explore (1) · Favourite (2) · Me (3)**. Explore là chỗ chơi và tiêu credit; Me là chỗ quản lý tài khoản và tiền.

```
Home       → Details*
Explore    → Quiz*  → (Details*, Store*)
           → Kho quà* (danh sách → giỏ → checkout) → (Store*)
           → Bộ sưu tập*
Favourite  → Details*
Me         → Credit (nạp + lịch sử)* · Gói thành viên* → Lịch sử thanh toán* · Lịch sử thanh toán* · Avatar và giao diện* · Thiết bị*
Nút nổi    → Chatbot* → (Details*, Quiz*, Store*)          * = cần đăng nhập
```

- **Explore xem được khi chưa đăng nhập và không gọi API nào** ngoài cờ tính năng. Mỗi tính năng một thẻ: hình minh họa, tên, một hai câu giới thiệu, nút mở. Quiz: "Nhìn bóng đen, đoán tên, nhận credit". Kho quà: "Dùng credit đổi thẻ bài". Bộ sưu tập: "Xem thẻ bạn đã đổi".
- Bấm thẻ → `Push` **màn mới**. Các key đều `RequiresAuth`, nên chưa đăng nhập thì auth interceptor có sẵn tự mở Login; đăng nhập xong **vào thẳng màn đã bấm**, bỏ qua thì về Explore. Explore không tự kiểm đăng nhập. Dưới nút có dòng nhỏ "Cần đăng nhập" khi chưa đăng nhập.
- Màn mở từ Explore và Me là `FullScreen` (ẩn thanh tab), có nút Back; Back luôn về nơi đã bấm. Mở nạp credit từ quiz, chat, kho quà cũng là `Push`, nên nạp xong Back về đúng chỗ. Riêng Thiết bị giữ như hiện nay.
- Thẻ có cờ tắt thì ẩn. **Mọi thẻ đều tắt thì ẩn cả tab**: `TopLevelDestination` thêm `val isVisible: Flow<Boolean>` (mặc định `flowOf(true)`), `MainShell` lọc theo đó; đang đứng ở Explore mà tab bị ẩn → về Home.
- Chưa đăng nhập thì cờ xét theo bản cài: cờ chỉ bật riêng cho tài khoản test sẽ chưa hiện thẻ cho tới khi đăng nhập.
- Deeplink dựng đủ stack để Back hợp lý: `quiz` → `[Explore, Quiz]`; `rewards`, `rewards/cart` → `[Explore, Rewards]`; `collection` → `[Explore, Collection]`; `me/credit` → `[Me, Credit]`; `me/subscription` → `[Me, Subscription]`; `chatbot` → `[Home, Chat]`.

## 7. Quiz (T41)

Đã làm; chữ ký và hành vi: contracts.md §12i, màn: screens.md §7e. Còn lại: T42 kiểm với API thật.

## 8. Chatbot (T43, T44)

T43, T44 đã làm; chữ ký và hành vi: contracts.md §12j (`ShellOverlay`, `LocalShellOverlayPadding`: §12), màn, nút nổi, bubble và cảm giác gõ: screens.md §7f. Phần Details dùng chung (hệ, chỉ số, chuỗi tiến hóa) nằm ở `:ui:designsystem` (`component/pokemon/`, designsystem.md §2).

## 9. Nạp credit, gói, thanh toán (T49–T51)

- Thư viện mới `androidx.browser` (thêm vào catalog, ghi `decisions.md`). **Không WebView.**
- `StartPaymentUseCase(productId)` → tạo `requestId`, gọi API, **lưu thanh toán đang chờ** (`KeyValueStore` tên `payment`), mở `checkoutUrl` bằng Custom Tab (không có trình duyệt hỗ trợ → `ACTION_VIEW`).
- Trang thanh toán không gọi lại app. Đóng Custom Tab (nút X hoặc Back) thì activity của app nhận `ON_RESUME`; sự kiện này **không cho biết kết quả**, nên `PendingPaymentViewModel` hỏi `GET v1/payments/orders/{id}` ở `ON_RESUME` và khi mở lại app còn thanh toán chờ. `processing` → hỏi lại mỗi 3 giây, tối đa 60 giây. Trạng thái cuối → xóa bản chờ, làm mới credit / gói.
- Vẫn `pending` sau khi quay lại: "Chưa thanh toán xong", nút **Tiếp tục** (mở lại `checkoutUrl`) và **Kiểm tra lại**.
- T60: credit là số dư để tiêu, gói là quyền lợi và không cho credit, nên tách: trang Credit (`CreditNavKey`: số dư, nạp, hàng mở lịch sử credit; T68 đưa lịch sử ra màn riêng) và màn gói (`SubscriptionNavKey`); không còn màn "mua credit" riêng. contracts.md §12k, screens.md §7b, §7i, §7j. Bảng quyền lợi vẽ từ `benefits`; `platforms` không có `android` → làm mờ, "Not available" / "Không hỗ trợ trên Android".
- Gói hiện tại: trạng thái, ngày gia hạn (chế độ test: đủ giây + nhãn), hủy gia hạn có hộp thoại xác nhận (nối lại / đổi gói thì không, như iOS).
- Lịch sử giao dịch (T51): `TransactionsNavKey`, mở từ tab Me; contracts.md §12k, screens.md §7k.
- Mọi màn ghi rõ thanh toán là mô phỏng.

## 10. Avatar, khung, giao diện (T52, T53)

- `ObserveAppearanceUseCase` phát bản đã lưu (vẽ ngay khi mở app), làm mới sau đăng nhập và sau mua gói. Vẽ theo `effective`. T52: làm mới mỗi khi tab Me hoặc màn avatar ra trước (sau đăng nhập / mua gói đều đi qua đó); T53 thêm lần làm mới không phụ thuộc màn: khi app ra trước, sau đăng nhập, khi gói đổi (contracts.md §12l, screens.md §7l).
- `PokeTheme(themeId: String?)`: `null` hoặc id lạ → màu hiện tại. 6 bộ màu sáng + tối trong `:ui:designsystem`; test kiểm tương phản chữ / nền ≥ 4,5:1 cho mọi cặp `on*` và `primary` dùng làm chữ (designsystem.md §1.1a).
- Khung avatar vẽ bằng Compose, không ảnh. Chọn avatar: dùng lại lưới + tìm kiếm của Home.
- Mục cần gói cao hơn: hiện khóa, bấm mở màn Gói. Đổi icon app: không có trên Android.

## 11. Tin in-app và push CRM (T55, T56)

- `InAppMessagePendingInterceptor` (`:app`, `@AppInterceptors`): response có `X-InApp-Pending: 1` → `InAppMessagePendingSignal` → tải tin (gộp 1 lần / 10 giây).
- Hiện bằng `ShellCover` (trên cả thanh điều hướng); popup là dialog, `banner` ở đầu màn. Tối đa 1 tin mỗi lần mở app. Key trên cùng là `NoInterruption` (Onboarding, Login, Quiz, Credit, Subscription, kho quà) hoặc có dialog / sheet → chờ (contracts.md §12m, screens.md §7m).
- `shown` / `clicked` / `dismissed` gửi qua §21.2 **kể cả khi tắt theo dõi**; id đã hiện và hành động chưa gửi được lưu lại, gửi bù.
- FCM token: `PUT` sau đăng nhập và khi `onNewToken`; `DELETE` trong `LogoutUseCase` **trước** khi gọi API logout, tối đa 2 giây, lỗi bỏ qua. `PUT` cũng khi app ra trước mà user / token khác lần gửi thành công cuối; đăng nhập lại luôn gửi lại. Auth không biết gì về push: extension point `BeforeLogoutAction` (contracts.md §10, §12a).
- `CrmPushParser` cạnh `RandomPokemonPushParser`; channel `crm_promotion`, `crm_service`; chưa đăng nhập thì bỏ qua.
- Bấm push: mở `link` (cùng danh sách `ServerLinks` với tin in-app; rỗng / lạ → chỉ mở app), ghi `push_opened {messageId}` một lần khi vẫn là user đó.
- Tab Me: công tắc "Tin khuyến khích" (đăng nhập và cờ `inapp_message`), screens.md. Công tắc này thuộc `:feature:inappmessage` và áp cho cả tin in-app lẫn push khuyến mãi.

## 12. Deeplink

Đúng bảng api.md §22. Trang thanh toán không dùng deeplink.
