# Đóng góp mã nguồn

Làm việc trên nhánh riêng từ trạng thái đã đồng bộ. Trước khi sửa, kiểm tra `git status` và giữ các thay đổi cục bộ đang có. `origin` là kho hiện tại; `upstream` dùng để đối chiếu nguồn gốc khi cần.

## Phạm vi thay đổi

- Giữ hành vi hiện có trong các đợt refactor; tách thay đổi giao diện, nghiệp vụ và nâng cấp dependency thành các thay đổi có thể review riêng.
- Giữ cổng duyệt trước khi đăng, trạng thái riêng từng kênh, khóa/idempotency và cơ chế khôi phục bản nháp.
- Không đổi application ID, tên database, khóa preference hoặc alias Keystore chỉ để đổi tên mã nguồn.
- Không đưa key, token, `local.properties`, keystore, APK, log hoặc ảnh kiểm thử cục bộ vào commit.
- Khi bỏ code/tài nguyên, đối chiếu cả Java, XML, manifest và test. Không dùng kết quả lint làm căn cứ duy nhất để xóa.

## Kiểm tra và review

Chạy các kiểm tra phù hợp trong [DEVELOPMENT.md](DEVELOPMENT.md). Refactor lưu trữ cần kiểm tra round-trip và dữ liệu cũ; sửa vòng đời màn hình cần kiểm tra recreation, Back và callback đến muộn. Test mới chỉ nên bổ sung khi kiểm tra một hành vi hoặc rủi ro thực tế.

PR mô tả vấn đề, thay đổi cuối cùng, kiểm thử đã chạy và giới hạn còn lại. Liên kết issue nếu có. Với thay đổi giao diện, đính kèm minh chứng phù hợp; với thay đổi tích hợp API, phân biệt fixture và kết quả tài khoản thật.

Commit dùng mô tả rõ ràng, có thể áp dụng `fix:`, `refactor:`, `docs:` hoặc `test:`. Giữ `LICENSE` và thông tin bản quyền.
