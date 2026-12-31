# Widget "Pokémon hôm nay"

> Trạng thái: **kế hoạch** (2026-12-31), chưa code. Task: Android T80, iOS I53. §1–§2 dùng chung cho hai app.

## 1. Hành vi chung

- Widget ở màn hình chính, hiện một Pokémon mỗi ngày: ảnh, tên, số thứ tự, hệ. Không cần đăng nhập để xem.
- **Android và iOS hiện cùng một Pokémon trong cùng một ngày**, đổi lúc 0 giờ theo giờ của máy.
- Bấm vào mở `<scheme>://pokemon/{id}`, đi đường deeplink đang có: chưa đăng nhập thì Login trước, rồi mới tới Details.
- Hai cỡ: **nhỏ** (ảnh, tên) và **vừa** (thêm số thứ tự, hệ). Sáng / tối theo máy, màu của giao diện mặc định; không theo giao diện theo hệ user chọn trong app.
- **Không cần backend làm gì:** dùng `GET /v1/pokemon/{id}`. Không thêm cờ tính năng.

| Trạng thái | Widget hiện |
|---|---|
| Đang tải lần đầu | Khung chờ |
| Có dữ liệu hôm nay | Pokémon hôm nay |
| Lỗi mạng, có dữ liệu cũ | Giữ Pokémon cũ, thử lại sau |
| Lỗi mạng, chưa có gì | "Chưa tải được", bấm để mở app |

## 2. Chọn Pokémon theo ngày

```
n  = số ngày từ 1970-01-01 tới ngày hôm nay (lịch Gregory, múi giờ của máy)
id = (n × 613) mod 1025 + 1
```

613 và 1025 không có ước chung nên 1025 ngày liền không lặp lại, và hai ngày cạnh nhau cách xa nhau trong danh sách. 1025 là hằng số (National Dex), không lấy theo `total` của API vì `total` gồm cả các dạng đặc biệt có id từ 10001.

Cả hai app phải có test với đúng bảng này:

| Ngày | n | id |
|---|---|---|
| 2026-12-31 | 20818 | 185 |
| 2027-01-01 | 20819 | 798 |
| 2027-01-02 | 20820 | 386 |
| 2028-02-29 | 21243 | 360 |

## 3. Android

- Module `:feature:widget:impl` (không có `:api`: không module nào cần gọi). Glance `glance-appwidget` **1.2.0** (stable ngày 2026-12-31), kèm bản testing.
- `GetTodayPokemonUseCase` (`AppResult`) dùng `Clock` và `ObservePokemonDetailUseCase` của `:business:pokemon:api`, nên có sẵn cache Room.
- Ảnh tải bằng Coil thành bitmap thu nhỏ đúng cỡ widget (Glance không nhận URL, và `RemoteViews` có giới hạn dung lượng).
- Cập nhật: một việc WorkManager chạy sau 0 giờ, cần mạng, tự đặt lịch cho ngày kế; cập nhật thêm khi mở app và khi đổi ngày / múi giờ. Hệ thống có thể chạy trễ vài phút, chấp nhận được. Widget cuối cùng bị gỡ thì hủy lịch.
- Chuỗi `widget_*` ở `:ui:translation`. Màu lấy từ `ColorScheme` của `:ui:designsystem`, không viết mã màu trong module.
- Test: công thức theo bảng trên; đủ 4 trạng thái; đúng URI khi bấm; lịch kế tiếp khi đổi múi giờ và qua ngày đổi giờ mùa hè; gỡ widget thì hết lịch. Thử tay trên emulator: hai cỡ, sáng / tối, TalkBack đọc tên Pokémon.

## 4. iOS

Thiết kế riêng ở `docs/widget.md` của repo iOS (WidgetKit).
