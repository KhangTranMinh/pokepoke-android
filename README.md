# Poke Poke

Ứng dụng Android hiển thị thông tin Pokémon (thông tin, hình ảnh, kỹ năng, các cấp độ tiến hóa) từ backend riêng `pokepoke-backend` (lấy dữ liệu từ [PokeAPI](https://fallendeity.github.io/pokeapi.co/)). Kotlin, Jetpack Compose, Navigation 3, Hilt, Room, Roborazzi.

## Tính năng

- **Onboarding**: chỉ hiện lần đầu sau khi cài.
- **Đăng nhập Google** (Credential Manager) qua backend; access token (JWT, 15 phút) và refresh token lưu ở secure storage; access token gắn vào mọi request (`Authorization: Bearer`) và tự được refresh khi hết hạn. App không bắt đăng nhập ngay khi mở.
- **Home**: danh sách Pokémon phân trang (20 item mỗi lần), tìm kiếm gần đúng (fuzzy).
- **Details**: thông tin, hình ảnh, kỹ năng, chuỗi tiến hóa; nút add / remove favourite.
- **Favourite**: danh sách đã thích, có nút remove. Lưu trên server theo tài khoản (đăng nhập máy khác / cài lại vẫn thấy), máy giữ bản cache để xem offline.
- **Explore** (giữa Home và Favourite): thẻ giới thiệu các tính năng, xem được khi chưa đăng nhập; chỉ hiện khi có ít nhất một thẻ (hiện chưa có).
- **Me**: tên + email tài khoản, phiên bản app, Log out, đổi ngôn ngữ Anh / Việt.
- Deeplink / app link, công cụ debug (`:debugtool`, chỉ có ở bản debug).

## Build

Yêu cầu JDK và Android SDK (xem `docs/design/build.md` §1 cho version). Có 4 flavor (dimension `env`) × `Debug` / `Release`, trừ `devRelease` bị tắt:

| Flavor | Mục đích |
|---|---|
| `dev` | phát triển ở máy |
| `qa` | tester (Firebase App Distribution) |
| `stg` | staging |
| `prod` | production |

```sh
./gradlew :app:assembleDevDebug          # một variant (QaDebug, StgRelease, ProdRelease, ...)
./gradlew assembleDebug assembleRelease  # mọi variant
```

`prodRelease` (và vì vậy `assembleRelease`) cần các file riêng **không nằm trong repo**: `configs/signing/release.keystore` + `release.properties` (khóa ký release), và `configs/env/secrets.toml` (tạo từ `configs/env/secrets.example.toml`, điền giá trị thật). Xem `docs/design/build.md` §4a, §4b. Phát bản cho tester qua fastlane: `docs/design/build.md` §12.

## Test

| Mục đích | Lệnh |
|---|---|
| Unit test `:app` | `./gradlew :app:testDevDebugUnitTest` |
| Check một module | `./gradlew :<module>:check` |
| Ghi / kiểm tra screenshot | `./gradlew recordRoborazziDebug` / `./gradlew verifyRoborazziDebug` |
| Toàn bộ | `./gradlew check verifyRoborazziDebug koverVerify` |
| Báo cáo coverage | `./gradlew koverHtmlReport` (HTML theo từng module ở `<module>/build/reports/kover/html/index.html`, không có báo cáo gộp) |
| Test `build-logic` | `./gradlew -p build-logic check` |

## Cấu trúc module

- `:core:*` — hạ tầng dùng chung, sẽ publish (common, network, storage, securestorage, connectivity, navigation, deeplink, testing).
- `:ui:*` — UI riêng của app: `designsystem`, `state` (UiText, UiMessage...), `translation` (mọi string en / vi).
- `:business:pokemon:api` — model, use case interface của Pokémon (Kotlin thuần); dữ liệu khác nằm ở feature sở hữu.
- `:business:pokemon:impl` — repository, use case, API, DTO, Room (mọi thứ `internal`).
- `:feature:<tên>:api` / `:impl` — onboarding, auth, home, details, favourite, me, main; `api` chỉ có `NavKey` và hợp đồng, `impl` có màn hình, ViewModel.
- `:app` — ghép các module, flavor, signing, Hilt; module duy nhất được phụ thuộc `:impl`, `:debugtool`.
- `:debugtool` — network log, xem DB / storage, thử deeplink (nút con bọ).
- `:konsist` — test kiểm tra kiến trúc và layer tự động.
- `build-logic` — convention plugin; đường dẫn module và luật kiến trúc khai báo ở `configs/build/structure.toml`.

## Tài liệu

- [Yêu cầu](docs/requirements.md) · [Kế hoạch](docs/plan.md) · [Danh sách task](docs/tasks.md) · [Quyết định](docs/decisions.md)
- **[Tích hợp backend và trang cross-platform](docs/design/integration.md)**: đọc khi gọi API mới hoặc cập nhật trang nhúng
- Thiết kế: [contracts](docs/design/contracts.md) · [layers](docs/design/layers.md) · [screens](docs/design/screens.md) · [designsystem](docs/design/designsystem.md) · [deeplinks](docs/design/deeplinks.md) · [build](docs/design/build.md) · [performance](docs/design/performance.md) · [widget](docs/design/widget.md)
- Backend và hợp đồng API: tài liệu trong repo [`pokepoke-backend`](https://github.com/KhangTranMinh/pokepoke-backend) (trong docs ở đây gọi là "docs backend").
- App iOS (SwiftUI, chỉ chạy simulator): repo riêng [`pokepoke-ios`](https://github.com/KhangTranMinh/pokepoke-ios).
- Quy ước làm việc với git / agent: [CLAUDE.md](CLAUDE.md).
