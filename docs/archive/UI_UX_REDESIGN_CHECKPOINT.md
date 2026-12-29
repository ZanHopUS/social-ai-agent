> **Tài liệu lịch sử:** nội dung và kết quả dưới đây thuộc thời điểm ghi nhận; không thay thế [hướng dẫn hiện tại](../DEVELOPMENT.md) hoặc kết quả kiểm thử mới.

# Checkpoint triển khai UI/UX

Nhánh `refactor/socialai-ui-ux-redesign`, nền main `6daab40`.

Người dùng đã phê duyệt toàn bộ master plan và cho phép triển khai, build, kiểm thử, chụp ảnh. Chưa được merge main.

## Đã sửa source

- Giai đoạn 1. Semantic colors light/night, card phẳng, typography nhỏ nâng lên 13sp, nút tối thiểu 48dp, tắt lưu state ô key/token.
- Giai đoạn 2. Bỏ FAB, nav năm nhãn chữ đúng thứ tự, giới hạn lifecycle tab.
- Giai đoạn 3. Bỏ seed tự động, account giả khi đọc; recent tối đa ba bài, Xem tất cả mở rộng danh sách. Đang cần màn Posts và filter riêng.
- Giai đoạn 4. Header hai bước, preview fullscreen, bản soạn cục bộ phát một lần. Còn lifecycle/ba hook dùng chung và các ca regression.
- Giai đoạn 5. Scanner queue chỉ enqueue per-post unique work; worker kiểm tra trạng thái/khóa, lấy Page token đúng accessor; bỏ enqueue kép. Còn hoàn thiện lựa chọn phương thức trước duyệt và observer phục hồi.
- Giai đoạn 6. Thiếu credential không tạo comment mẫu. Còn redesign sheet/state reply.
- Giai đoạn 7. Chart cột, chọn cột và nội dung TalkBack. Còn kiểm thử unknown/partial, metric label, touch/font.
- Giai đoạn 8. Index Settings sáu mục, route giữ binding/controller hiện có, usage tách khỏi API. Cần hoàn thiện route nâng cao, lifecycle và test.

## Xác minh đang thực hiện

- Gradle phải gọi Java trực tiếp với đối số `'-Dfile.encoding=UTF-8'` và `-classpath ./gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain` vì đường dẫn tiếng Việt làm gradlew.bat lỗi.
- Gradle cần quyền dùng cache ngoài workspace. Build lần đầu ra APK, unit runner lỗi chạy class trên đường dẫn Windows. Cần chẩn đoán và chạy lại, chưa tính pass.
- Log tạm `build-redesign.log`, không commit log này.
- Đã khởi động AVD Pixel_8, kiểm tra lại adb. Chưa chụp ảnh nghiệm thu.
- Tiếp tục kiểm tra các cấu hình responsive và các trạng thái phụ trước khi nghiệm thu.

## Checkpoint vòng kiểm thử 2

- Build debug và APK instrumentation thành công. JUnit chạy trực tiếp với classes và Android 37.0 SDK cho kết quả 89/89 pass. Gradle test runner vẫn gặp ClassNotFoundException khi đường dẫn dự án chứa tiếng Việt.
- 7/7 kiểm thử hành trình, ảnh và review pass ở vòng đầu. Vòng mở rộng 24 test có một lỗi ER khi chuyển locale, 23 pass. Đã sửa Analytics nạp dữ liệu trong onViewCreated. Chạy lại chuỗi UI/API/F789/review/ảnh đạt 12/12.
- Lưu trữ F789/API/Threads/ảnh đạt 18/18 trong vòng mở rộng.
- Đã bổ sung danh sách bài fullscreen và bốn bộ lọc dùng PostAdapter, ba hook trong Create, xác nhận nội dung theo phương thức, status read-only cho bài đang chờ.
- Settings dùng các trang trong cùng host và giữ controller/ViewBinding. Đây là quyết định triển khai thay cho năm Fragment riêng trong đề xuất để giữ việc xác minh API, model và callback hiện có.
- Bản nháp API giữ trong ViewModel RAM qua configuration change. Process death bỏ key chưa lưu.
- Đã lưu 12 screenshot chuẩn trong artifacts/redesign/vi-light-411-100. Đang bổ sung tab Threads, phương thức đăng và nhật ký, cùng ảnh 320dp/font150/night.
- Chưa commit/push/merge. Tiếp tục từ working tree hiện tại, không reset dữ liệu hoặc source.


## Checkpoint mới nhất

Các ghi chú “đang cần” phía trên là lịch sử của vòng trước. Đọc [UI_REDESIGN_PROGRESS.md](UI_REDESIGN_PROGRESS.md) để tiếp tục đúng trạng thái hiện tại. Reply sheet, Home filter, Demo route và navigation đã bổ sung. Build/lint đạt, 32 regression test cùng 4 journey test mở rộng pass. Bộ ảnh hiện có 115 screenshot cùng manifest tại artifacts/redesign.
