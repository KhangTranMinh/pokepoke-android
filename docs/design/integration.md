# Tích hợp backend và trang cross-platform

> Đọc trang này đầu tiên khi cần gọi API mới hoặc cập nhật trang nhúng. Ở đây chỉ có **phía app Android**: nối ở đâu, thêm thế nào, kiểm ra sao. Endpoint và JSON theo docs backend; giao diện và hành vi bên trong trang nhúng theo docs cross-platform.

## 1. Backend

### 1.1. Nối ở đâu

| Việc | Chỗ làm | Chi tiết |
|---|---|---|
| Địa chỉ server theo flavor | `BASE_URL` trong `configs/env/config.toml`; `qa` và `stg` dùng chung backend qa | build.md §4b |
| Header chung mọi request | `:app` `ClientHeadersInterceptor`: ngôn ngữ, tên máy, nền tảng, phiên bản, id bản cài, id phiên sử dụng | contracts.md §2.1 |
| Đăng nhập, Bearer, refresh token | `:feature:auth:impl` `BearerInterceptor`, `SessionRefresher` | contracts.md §10 |
| Mã lỗi server → lỗi của app | `:app` `BackendErrorCodeParser` đọc `error.code`; chữ hiển thị là bản dịch của app, không dùng `message` của server | contracts.md §1, §2.1 |
| Cờ tính năng, `403 feature_disabled` | `:feature:featureflag` | contracts.md §12d |
| Bản app quá cũ, `426 update_required` | `:feature:appupdate:impl` | contracts.md §12c |
| Báo có tin in-app đang chờ | `:app` `InAppMessagePendingInterceptor` | contracts.md §12m |

Nhờ các chỗ trên, feature **không tự** gắn header, gắn token, refresh hay xử lý `401` / `403 feature_disabled` / `426`.

### 1.2. Thêm một API

1. Đọc endpoint trong docs backend: field nào có thể `null`, các mã lỗi, có cần đăng nhập không, có cờ không.
2. Trong `impl` của feature: DTO và interface Retrofit ở `data/remote/`, repository ở `data/repository/` (trả `DataResult`), use case ở `domain/usecase/` (trả `AppResult`). Mẫu gọn để chép: `:feature:quiz:impl`.
3. DTO đọc dễ dãi: field lạ bỏ qua; giá trị enum lạ có đường xử lý riêng, không làm hỏng cả response.
4. Thao tác tiêu credit hoặc tiền: sinh mã yêu cầu một lần và **giữ nguyên mã đó khi gửi lại**, để server không trừ hai lần.
5. Màn sau cờ: `NavKey` implement `FeatureGated`; cờ mới thì thêm vào `AppFeature`.
6. Test bằng `MockWebServer` với JSON mẫu `src/test/resources/backend_*.json` trong chính module đó: một response thành công và từng mã lỗi mà màn hình xử lý riêng.

JSON mẫu hiện chép tay từ docs backend. Backend đã lên kế hoạch xuất OpenAPI và mẫu sinh tự động; khi có thì thay cách chép tay này (T77 trong [tasks.md](../tasks.md)).

## 2. Trang cross-platform

Hai trang do repo cross-platform làm, app nhúng dưới dạng thư viện:

| Trang | Công nghệ | Thư viện (`libs-repo/`) | Màn trong app |
|---|---|---|---|
| Kho quà, giỏ, đổi quà | Compose Multiplatform | `com.khangtm.pokepoke:rewards` | `RewardsNavKey` |
| Bộ sưu tập | Flutter | `com.khangtm.pokepoke.collection:flutter_release` | `CollectionNavKey` |

### 2.1. Ai lo gì

| App | Trang |
|---|---|
| Token, header, refresh, `401`, `403 feature_disabled`, `426` | Nội dung, bố cục, trạng thái tải / trống / lỗi |
| Mở, đóng màn; back hệ thống; đăng nhập; mở màn nạp credit | Thanh trên, nút đóng, nút nạp credit |
| Đưa vào ngôn ngữ và 12 màu | Vẽ theo ngôn ngữ và màu nhận được |
| Ghi sự kiện `screen_viewed` | Báo tên màn đang hiện |

Trang **không** giữ token và **không** tự gọi API. Nó nhờ app gửi request qua `HostApi` (kho quà) hoặc `CollectionHostApi` (bộ sưu tập). Ảnh thì trang tự tải theo URL.

### 2.2. Nối ở đâu

Tất cả nằm trong `:feature:crossplatform:impl`; chữ ký và từng tình huống: contracts.md §12g.

| Phần | Việc |
|---|---|
| `SendHostRequestUseCase` | Danh sách method + đường dẫn mỗi trang được gọi; ngoài danh sách thì từ chối, không gửi gì |
| `PageHostApi`, `PageCollectionHostApi` | Đổi kết quả của app thành kiểu trang chờ; mất mạng phải ném đúng exception riêng của trang |
| `PageColors` | Đổi `ColorScheme` của app thành 12 màu cho trang |
| `RewardsViewModel`, `CollectionViewModel` | Callback của trang: đóng, nạp credit, số dư đổi, tên màn |
| `RetainedCollectionPage` | Giữ một engine Flutter qua xoay máy, hủy khi rời màn |
| `ShowPageBadge` | Bật nhãn công nghệ cho người test (dev, qa, stg); prod tắt |

Hai điều dễ sai:

- Đóng trang kho quà thì **luôn tải lại số dư**: đơn đổi quà có thể đã trừ credit mà trang chưa kịp báo.
- Body và response đi qua cầu nối phải **giữ nguyên**, kể cả field phụ trong `error`.

### 2.3. Cập nhật thư viện

1. Build và chép theo [libs-repo/README.md](../../libs-repo/README.md) (có đủ lệnh, version và commit nguồn).
2. Đổi version ở `gradle/libs.versions.toml` (`rewards`, `collection`).
3. Trang gọi thêm API thì thêm đúng cặp method + đường dẫn vào `SendHostRequestUseCase`; trang báo thêm tên màn thì thêm vào tập tên trong ViewModel của trang đó.
4. Chạy test của `:feature:crossplatform:impl` và `RewardsE2eTest`, `CollectionE2eTest`, `CrossPlatformE2eTest` của `:app`.
5. Thử tay trên dev: mở hai trang, đổi một món, xoay máy khi đang mở, tắt mạng rồi thử lại, đăng xuất khi đang mở.

Đổi hợp đồng (thêm callback, field cấu hình) thì sửa ở repo cross-platform trước, app cập nhật sau.
