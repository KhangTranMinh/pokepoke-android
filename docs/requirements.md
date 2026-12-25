# Poke Poke — Yêu cầu

## 1. Tổng quan

Ứng dụng Android hiển thị thông tin Pokémon (thông tin, hình ảnh, kỹ năng, các cấp độ tiến hóa), dữ liệu lấy từ RESTful API: <https://fallendeity.github.io/pokeapi.co/>. Từ giai đoạn 7 (T25a–T25e) app gọi backend riêng `pokepoke-backend` (hợp đồng: `docs/api.md` của repo đó); backend tự lấy dữ liệu từ PokeAPI.

Ứng dụng gồm các thành phần:

| Thành phần | Mô tả |
|---|---|
| Onboarding | Giới thiệu ngắn gọn về ứng dụng |
| Authentication | Đăng nhập bằng Google |
| Home | Gồm 3 tab: **Home**, **Favourite**, **Me** |

## 2. Yêu cầu chức năng

### 2.1. Onboarding

- Chỉ hiển thị **lần đầu** sau khi cài app.

### 2.2. Authentication

- Chỉ đăng nhập bằng **Google** (Credential Manager): app lấy ID token Google trên máy, gửi cho backend (`POST v1/auth/google`), nhận session token và lưu vào **secure storage** cùng thông tin tài khoản (`displayName`, `email`). Lần đầu đăng nhập, backend tự tạo tài khoản.
- Mọi request tới backend mang `Authorization: Bearer <session token>` khi đã đăng nhập. Backend trả `401` (phiên hết hạn hoặc đã bị thu hồi) → app xóa phiên trên máy như khi đăng xuất, không gọi API logout.
- Đăng xuất: gọi `POST v1/auth/logout` (lỗi hoặc offline được bỏ qua) rồi xóa phiên và dữ liệu của user trên máy.

### 2.3. Tab Home

- **Danh sách Pokémon** theo thứ tự:
  - Tải trước 20 item.
  - Cuộn tới cuối danh sách thì tải tiếp 20 item (phân trang).
- **Tìm kiếm**:
  - Có thanh search để tìm Pokémon.
  - Tìm kiếm gần đúng (fuzzy): kết quả là danh sách các Pokémon gần giống từ khóa.
  - Tắt kết quả search thì quay lại danh sách hiện tại.
- Bấm vào một Pokémon sẽ mở màn hình **Details**.

### 2.4. Màn hình Details

- Hiển thị thông tin, hình ảnh, kỹ năng và các cấp độ tiến hóa của Pokémon.
- Có nút **add/remove favourite**.

### 2.5. Tab Favourite

- Danh sách Pokémon đã favourite.
- Mỗi item có nút **remove**.
- Từ T25d: favourite lưu trên server theo tài khoản (đăng nhập máy khác vẫn thấy), có cache trong máy để xem khi offline.

### 2.6. Tab Me

- Hiển thị thông tin đăng nhập (tên, email của tài khoản Google).
- Danh sách thiết bị đang đăng nhập, đăng xuất từ xa thiết bị khác (T25e). Chưa có xóa tài khoản.
- Hiển thị thông tin phiên bản ứng dụng.
- Nút **Log out**.
- Nút **đổi ngôn ngữ** Anh / Việt.

### 2.7. Quy tắc đăng nhập

- Ứng dụng **không** yêu cầu đăng nhập ngay khi mở.
- Khi chưa đăng nhập:
  - Bấm vào item trong tab Home sẽ yêu cầu đăng nhập.
  - Tab Favourite / Me hiển thị nút yêu cầu đăng nhập.

### 2.8. Phase 3 (từ 2026-12-25)

Thiết kế: [design/phase3.md](design/phase3.md); lý do: `docs/ideas-261225/` của repo backend. Mỗi tính năng nằm sau một cờ bật / tắt từ server.

- **Tab Explore** (giữa Home và Favourite): giới thiệu quiz, kho quà, bộ sưu tập; xem được khi chưa đăng nhập. Bấm vào mới yêu cầu đăng nhập, xong thì mở thẳng trang đó.
- **Tab Me:** nạp credit và mua gói, mở trang riêng. Chưa đăng nhập thì không thấy.
- **Credit:** một số dư, tặng 20 lần đầu; kiếm từ quiz hoặc nạp; tiêu cho chatbot và đổi quà.
- **Quiz:** đoán tên Pokémon qua bóng đen, tối đa 10 câu mỗi ngày.
- **Chatbot:** hỏi đáp về Pokémon theo mẫu câu (không AI), mở từ nút nổi, 1 credit mỗi câu được trả lời.
- **Kho quà:** đổi credit lấy thẻ ảo có số lượng hạn chế; giỏ không giữ chỗ. Trang làm bằng Compose Multiplatform, bộ sưu tập bằng Flutter.
- **Thanh toán mô phỏng:** nạp credit, gói tháng / năm bằng thẻ ảo trên trang web (Custom Tab, không WebView). Trang web không biết gì về app; app tự hỏi server kết quả.
- **Quyền lợi gói:** giảm giá đổi thẻ, thử lại quiz, khung avatar, giao diện theo hệ. Đổi icon app: không hỗ trợ trên Android.
- **Theo dõi hành vi:** user tắt được trong tab Me. **Tin in-app và push theo user:** tắt được tin khuyến khích.

## 3. Yêu cầu kỹ thuật

### 3.1. Kiến trúc

- Ứng dụng **multi-module**, mỗi module implement theo **Clean Architecture**.
- Mỗi module có 2 module con là `api` và `impl`:
  - Các module giao tiếp với nhau qua `api`.
  - Chỉ module `app` được biết về các module `impl`.
- Single hay multi activity: không bắt buộc, chọn theo best practice.

### 3.2. Testing

- Mỗi module phải có đầy đủ các loại test (**quan trọng**).

### 3.3. UI

- Bắt buộc dùng **Jetpack Compose**.
- Các UI dùng chung phải được tái sử dụng, thống nhất style.
- Thiết kế hỗ trợ **điện thoại gập** (foldable).
- Dùng **SplashScreen API** của Android để tăng tốc độ mở app.

### 3.4. Đa ngôn ngữ

- Hỗ trợ 2 ngôn ngữ: **English** (mặc định) và **Tiếng Việt**.
- Ngôn ngữ hiển thị theo ngôn ngữ máy; nếu máy dùng ngôn ngữ không được hỗ trợ thì dùng English.
- Đổi ngôn ngữ trong app **không cần restart** app.
- Luôn dùng `strings.xml`, **không hardcode** chuỗi.

### 3.4a. Giám sát

- App gửi **heartbeat** cho backend (giai đoạn 10, T29) để dashboard của backend đếm thiết bị đang hoạt động theo flavor / phiên bản. Hợp đồng và lịch gửi: backend api.md §11. Không gửi dữ liệu cá nhân (id cài đặt là UUID ngẫu nhiên).

### 3.5. Navigation

- **Push Pokémon ngẫu nhiên** (giai đoạn 8, T26): cứ mỗi khoảng thời gian (do backend quyết định, cấu hình theo flavor ở server; xem backend api.md §10) nhận một notification về một Pokémon ngẫu nhiên, đủ 4 flavor. Bấm vào → mở Details của Pokémon đó (chưa đăng nhập thì đăng nhập trước). Chỉ xin quyền hiển thị notification sau khi xong onboarding, hỏi một lần.
- Chuẩn bị sẵn điều hướng từ **push notification**, **deep link / app link**:
  - Có thể mở bất kỳ tab nào hoặc màn hình Details.
  - Nếu chưa đăng nhập thì phải đăng nhập xong mới mở màn hình đích.
