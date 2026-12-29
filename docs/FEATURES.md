# Chức năng và giới hạn

Tài liệu mô tả mã nguồn hiện tại, thay cho đề bài học phần và bảng phân công cũ. Các báo cáo nghiệm thu trước đây nằm trong [archive](archive/README.md).

| Nhóm | Hành vi hiện có |
| --- | --- |
| F1 — Kênh | Facebook Page và Threads, OAuth qua trình duyệt hoặc nhập token, kiểm tra/làm mới token, trạng thái tài khoản và xác nhận ngắt kết nối. |
| F2 — AI | Orchestrator lập dàn ý, chạy tác vụ theo kênh song song với tìm ảnh, stream chữ, hủy/thử lại và lưu nhật ký. Demo dùng nội dung cục bộ. |
| F3 — Brief | Chủ đề, mục tiêu, độc giả, giọng văn, ngôn ngữ và lựa chọn kênh; giữ nội dung biểu mẫu khi tái tạo màn hình. |
| F4 — Duyệt | Preview theo kênh, sửa nội dung, đếm code point, cảnh báo an toàn, viết lại, chọn hook, chọn/tìm lại ảnh và duyệt trước khi đăng. |
| F5 — Xuất bản | Chọn phương thức, xác nhận cuối, hàng đợi ngoại tuyến, unique work, khóa đăng, idempotency, retry có giới hạn và kết quả/URL riêng từng kênh. Bàn giao sang app khác là trạng thái riêng. |
| F6 — Bình luận | Inbox hợp nhất, lọc theo kênh/bài/trạng thái, đồng bộ nền/thủ công, phân loại, gợi ý phản hồi, giữ bản trả lời chưa gửi và xác nhận bỏ nháp. |
| F7 — Thống kê | Metrics theo bài/kênh, snapshot theo ngày, biểu đồ 7 ngày, follower nếu có dữ liệu và báo cáo tuần có cache. |
| F8 — BYOK | Gemini, Groq, OpenRouter; key mã hóa; model riêng từng tác vụ; kiểm tra cấu hình; ledger usage, phí API/ước tính tách riêng và hạn mức token/ngân sách. |
| F9 — Cài đặt | Một trang cuộn; ngôn ngữ VI/EN; xem bản nháp, bình luận, thống kê và usage đã lưu khi ngoại tuyến. |

## Các quy tắc cần giữ

- Tạo bài không tự xuất bản. Sửa nội dung hoặc đổi ảnh làm mất trạng thái duyệt trước đó; phải xác nhận lại phương thức và nội dung trước khi gửi.
- Kênh đã đăng thành công không được đăng lại khi chỉ retry kênh còn lỗi. Không gộp `HANDED_OFF` thành `PUBLISHED`.
- Không tự trả lời bình luận tiêu cực, spam, chứa thông tin cá nhân, độ tin cậy thấp hoặc ngoài nhóm khen ngợi/FAQ được phép.
- Không có credential thì đồng bộ Inbox không sinh bình luận mẫu. Demo soạn bài vẫn hoạt động.
- Ảnh hiện được tìm và tải từ web, có lựa chọn/nguồn lưu cùng nháp; model ảnh là model dịch truy vấn tìm ảnh. Không dùng API sinh pixel trong luồng đang hoạt động.
- Dữ liệu không biết được giữ khác với 0. ER dùng mẫu số follower có dữ liệu; thay đổi tuần dựa trên chênh lệch quan sát giữa snapshot, không cộng các bộ đếm tích lũy.
- Ledger ghi từng HTTP attempt và metadata đã nhận, kể cả retry/probe/stream ngắt; không suy token từ chiều dài văn bản. Ngân sách dùng ledger, không dùng số ước tính cũ trong preference.
- Failover giữa các provider đã xác minh được dùng trong luồng báo cáo tuần khi nhận HTTP 429 hoặc 5xx. Các tác vụ soạn bài giữ cơ chế fallback model hiện tại của chúng.

## Giới hạn vận hành

OAuth, quyền API, token, quota và các metric thực tế phụ thuộc tài khoản/nền tảng. Kiểm thử fixture không xác minh việc đăng hoặc trả lời thật. Android có thể trì hoãn WorkManager; offline chỉ xem được dữ liệu đã lưu.

Chưa có đầy đủ nhập topic bằng giọng nói/URL/ảnh, share extension, widget, lịch sử mọi phiên bản nháp hoặc alt text tự động. Các trường LinkedIn còn trong model/schema phục vụ tương thích dữ liệu cũ; hai kênh vận hành hiện tại là Facebook và Threads.
