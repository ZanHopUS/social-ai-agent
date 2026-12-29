# Bảo trì ngày 29/12/2026

Nhánh làm việc: `refactor/project-maintenance`, đồng bộ fast-forward từ `origin/main` tại `0bd5bda`. Commit này đã chứa giao diện của nhánh redesign; `upstream/main` vẫn ở `1ab83da`, không có thay đổi mới cần nhập. Không nâng dependency, đổi schema hoặc triển khai dịch vụ ngoài trong đợt này.

## Phạm vi khảo sát

Kiểm kê toàn bộ mã nguồn, manifest/resources, cấu hình Gradle, unit/instrumentation tests và tài liệu trong kho. Đối chiếu các luồng dữ liệu, tác vụ nền, đăng bài, duyệt nội dung, ảnh, bình luận, cấu hình API và thống kê; lưu checksum nguồn trước khi sửa trong `build/maintenance/source-baseline.json` cục bộ.

| Khu vực Java chính | Số file | Trọng tâm |
| --- | ---: | --- |
| Activity | 1 | Năm tab, Back, phục hồi và intent |
| agent | 3 | Pipeline song song, hủy/retry, stream và policy |
| data | 3 | SQLite/migration, preference/Keystore và OAuth |
| model | 10 | Trạng thái bài/bình luận, tài khoản, ảnh và usage |
| repository | 1 | Dữ liệu đã lưu và tổng hợp analytics |
| ui | 20 | Fragment/dialog/adapter/chart và lifecycle |
| util | 19 | HTTP, xuất bản, ảnh, thông báo, ngân sách và báo cáo |
| worker | 3 | Hàng đợi, comment sync và analytics sync |

Mã kiểm thử gồm 26 file JVM và 22 file Android sau khi bổ sung ca kiểm tra lưu trữ. Khảo sát này phục vụ bảo trì và giữ hành vi, không phải chứng nhận hoàn tất mọi yêu cầu hoặc nghiệm thu mọi API thật.

## Thay đổi mã nguồn

- Đổi `MockDataRepository` thành `SocialRepository` và cập nhật toàn bộ caller/test. Lớp này đọc dữ liệu thật từ SQLite; tên mới phản ánh đúng vai trò. Bỏ hàm seed rỗng và import thừa.
- Dùng chung ánh xạ `ContentValues` cho thêm mới/cập nhật bài. Đã đối chiếu tất cả cặp cột/giá trị của hai nhánh trước khi gộp. `created_at` tiếp tục chỉ được ghi khi thêm mới.
- Giữ handler Back hiện đang hoạt động trong một hàm có tên; bỏ handler cũ không được đăng ký và helper chỉ được nhánh cũ gọi.
- Bỏ hai hàm private gọi API ảnh và kiểu kết quả/model hằng chỉ được chúng sử dụng; không có caller trong luồng ảnh hiện tại. Luồng tìm ảnh web và template được giữ.
- Bỏ pipeline demo bình luận private không còn được gọi. `doWork` vẫn giữ hành vi không tạo bình luận khi chưa có credential. Xóa 12 chuỗi demo không còn tham chiếu trong mỗi bộ VI/EN.
- Đổi tên lịch đồng bộ sau đăng từ `scheduleSimulatedSync` sang `schedulePostPublishSync`; giữ nguyên work name, trigger, delay và policy.
- Dọn import không dùng. User-Agent của Openverse dẫn về kho hiện tại.
- Chuyển test hàng đợi sang database tạm riêng và dọn sau test. Thêm test round-trip cho nội dung/ảnh/trạng thái từng kênh, retry, URL, metrics và tính bất biến của thời gian tạo khi cập nhật.

Mã Java chính giảm ròng 375 dòng, vẫn gồm 60 file sau khi đổi tên repository.

Application ID, database/schema version, preference keys, Keystore alias, OAuth callback, work identities, cơ chế duyệt, khóa/idempotency và logic policy được giữ. Toàn bộ layout, theme, màu và hình/icon giữ nguyên byte; hai file strings chỉ mất các mục demo không dùng, không sửa giá trị còn lại.

## Dọn tài liệu và workspace

- Viết lại README, hướng dẫn đóng góp và PR template cho kho hiện tại; bổ sung kiến trúc, chức năng/giới hạn và hướng dẫn build/test.
- Bỏ `ProjectRecord.md`, `docs/TEAM_ASSIGNMENT.md` và tài liệu Word đề bài học phần khỏi cây làm việc. Yêu cầu chức năng còn giá trị được tổng hợp tại [FEATURES.md](FEATURES.md).
- Chuyển 10 báo cáo/kế hoạch kỹ thuật và minh chứng cũ vào [archive](archive/README.md), có nhãn thời điểm và sửa đường dẫn liên quan. Catalog model hiện hành mô tả danh sách trong code; phân tích catalog cũ được lưu riêng.
- Giữ `LICENSE`, tài liệu API/prompt/tìm ảnh, ảnh thiết kế tham chiếu và `docs/oauth-callback.html`.
- Giữ các gallery chưa được Git theo dõi trong `artifacts/`, thêm ignore cho minh chứng cục bộ. Chuyển log `fork-*` vào `build/maintenance/previous-logs/` và ảnh chẩn đoán ở gốc vào `artifacts/local-diagnostics/`.
- Bản sao cục bộ của các tài liệu tổ chức đã bỏ và hướng dẫn trước khi viết lại: `build/maintenance/legacy-documents.zip`. Có thể khôi phục các file đã tracked từ lịch sử Git.

## Xác minh

- JVM unit tests: 145/145 đạt trên mã nguồn sau refactor.
- `assembleDebug`, `assembleDebugAndroidTest`, `lintDebug`: thành công. Lint 0 lỗi, 469 cảnh báo, bằng số lượng nền trước sửa. Lint vẫn có stack trace nội bộ khi tính quick-fix typography; task hoàn thành, không áp dụng auto-fix giao diện.
- Android storage/API/deep-link: 24/24 đạt; bao gồm ca round-trip mới, hàng đợi trên DB riêng, migration v9→v10, ledger đồng thời, lịch sử/unknown, cache model và metadata ảnh.
- Android UI: 22/22 đạt; gồm hành trình năm tab, chọn phương thức/duyệt trước khi đăng, giữ reply/brief/API draft qua recreation, xóa nháp có xác nhận, preview/ảnh, model selector, ngân sách và báo cáo tuần cục bộ.
- Tổng Android: 46/46 đạt trên APK sau refactor. Mạng được tạm tắt; không dùng các ca live hoặc các test OAuth cũ ghi đè token/tài khoản trong database chung.
- Kiểm tra XML, đối chiếu tài nguyên, liên kết tài liệu và `git diff --check`: đạt. Layout/theme/icon và các giá trị string còn lại không đổi; 11 ảnh minh chứng chuyển thư mục giữ nguyên checksum. Nội dung giấy phép không đổi.

Log cục bộ: `build/maintenance/final-build.log`, `device-storage-tests.log`, `device-ui-tests.log`. Bộ Android chạy trên Pixel_8, tạm tắt mạng để không gửi request tới dịch vụ thật; cài đặt emulator được khôi phục sau chạy.

## Giới hạn còn lại

Chưa kiểm thử live OAuth, đăng bài, gửi phản hồi hoặc gọi provider bằng credential thật. Những kết quả cũ trong archive không thay thế kiểm thử lần này. Các file điều phối/policy/publisher và Create/Preview/Inbox còn lớn; tách kiến trúc sâu hơn cần một thay đổi riêng có kiểm thử hành vi, thay vì gộp vào đợt dọn dẹp giữ giao diện.

Các cảnh báo lint còn lại gồm tài nguyên cũ, typography, accessibility, bố cục và dependency. Không sửa đại trà các cảnh báo có thể làm thay đổi giao diện hoặc phiên bản thư viện trong phạm vi hiện tại.
