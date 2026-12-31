# Đo tốc độ mở app và mở trang

> Trạng thái: **kế hoạch** (2026-12-31), chưa code. Task: T78, T79 ([tasks.md](../tasks.md)).

## 1. Câu hỏi cần trả lời

1. App mở nguội mất bao lâu, và Baseline Profile giúp được bao nhiêu?
2. Mở trang **CMP** (kho quà) và **Flutter** (bộ sưu tập) chậm hơn trang **native** (quiz) bao nhiêu? Ba trang cùng mở từ thẻ trong tab Explore nên so được với nhau.

## 2. Thành phần

| Phần | Nội dung |
|---|---|
| Module `:benchmark` | `com.android.test`, nằm ngoài app, chỉ chạy khi gọi lệnh. Convention plugin riêng trong `build-logic`; luật module khai ở `configs/build/structure.toml` |
| Thư viện | Bản stable trên Google Maven ngày 2026-12-31: `benchmark-macro-junit4` và plugin `androidx.baselineprofile` **1.5.0**, `profileinstaller` **1.4.1**, `uiautomator` **2.4.1**, `tracing-ktx` **2.0.5**. Thêm vào build.md §1 khi làm |
| Flavor đo | **`qa`**, bản release (có R8). `devRelease` đang bị tắt, `prodRelease` cần khóa thật và gọi server prod |
| Baseline Profile | Sinh từ `qa`, gộp vào `src/main` để mọi flavor dùng. Commit file profile |

`qa` có `:debugtool` nên **số tuyệt đối cao hơn prod**. Số này chỉ dùng để so trước / sau và so các trang với nhau.

**Rủi ro chính:** chưa xác nhận plugin `androidx.baselineprofile` 1.5.0 chạy với AGP 9.5.2 và project có flavor. T78 thử việc này **đầu tiên**. Không chạy được thì bỏ plugin, sinh profile bằng `BaselineProfileRule` rồi chép tay vào `src/main/baseline-prof.txt`, ghi `decisions.md`.

## 3. Đo gì

| Phép đo | Cách đo | Lần lặp |
|---|---|---|
| Mở nguội tới khung hình đầu | `StartupTimingMetric`, chạy với `CompilationMode.None` và `Partial(BaselineProfile)` | 10 |
| Mở nguội tới khi Home có danh sách | `ReportDrawnWhen` ở Home, đọc cùng metric. Có cache sẵn để ít phụ thuộc mạng | 10 |
| Cuộn danh sách Home | `FrameTimingMetric` | 5 |
| Mở trang quiz / CMP / Flutter | Trace section từ lúc bấm thẻ tới **khung hình đầu của trang**. Tách "lần đầu trong tiến trình" và "các lần sau" | 10 mỗi loại |

- Khung hình đầu **không tính dữ liệu từ mạng**: cả ba trang đều vẽ trạng thái đang tải trước. Nhờ vậy so được công nghệ, không so tốc độ server.
- Flutter vẽ trên surface riêng nên `FrameTimingMetric` không đại diện cho nó. Điểm kết thúc của Flutter phải lấy từ sự kiện "đã vẽ khung đầu" của engine. `CollectionPage` hiện **chưa mở** sự kiện này: T79 tìm cách nghe từ `View` trước; không được mới thêm callback ở repo cross-platform thành task riêng.
- Trace section chỉ đánh dấu, không đổi hành vi, nên để ở mọi flavor.

## 4. Điều kiện khi đo

- Ba trang đều cần **đăng nhập** và bật cờ `quiz`, `rewards`, `collection` trên qa. Đăng nhập Google không tự động hóa được: user đăng nhập tay một lần. Kiểm trước rằng lệnh đo không xóa dữ liệu app; thiếu điều kiện thì test dừng với thông báo rõ, không ra số sai.
- Phần mở app, cuộn Home và sinh profile chạy được khi chưa đăng nhập.
- Máy thật cho số đáng tin. Emulator chỉ để kiểm lệnh chạy; kết quả phải ghi rõ là emulator.
- **Không** đưa vào CI hay lệnh "Giống CI". Không đặt ngưỡng đỏ / xanh ở lần đầu.

## 5. Kết quả

Bảng số ở cuối file này: ngày, máy, commit, trung vị và khoảng min–max. Kèm kết luận ngắn: profile có đáng giữ không, trang nào chậm và chậm ở bước nào.
