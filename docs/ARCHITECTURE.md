# Kiến trúc

Ứng dụng Android Native dùng Java, XML/ViewBinding, Material Components, SQLite, OkHttp/Gson và WorkManager. Một module `app`; không có backend riêng trong kho mã nguồn.

## Các tầng

Đường dẫn gốc Java: `app/src/main/java/com/tuankiet/myapplication/`.

| Thành phần | Vai trò |
| --- | --- |
| `MainActivity` | Năm tab Home/Create/Inbox/Analytics/Settings, giới hạn lifecycle của tab, Back, intent thông báo và OAuth deep link. |
| `agent/` | `AIAgentOrchestrator`: tạo nội dung/ảnh, stream, cancel/retry và nhật ký; `PostReviewPolicy` và `CommentSafetyPolicy`: quy tắc duyệt/phản hồi. |
| `data/` | `DatabaseHelper`: schema/migration và dữ liệu cục bộ; `SecurePreferenceManager`: cấu hình/key/token; `OAuthManager`: kết nối và xác minh tài khoản. |
| `model/` | Post, CommentItem, SocialAccount, LLMConfig, ledger usage và thông tin nguồn/giấy phép ảnh. |
| `repository/SocialRepository` | Truy cập dữ liệu đã lưu và tổng hợp thống kê; cung cấp hàng tài khoản chưa kết nối mà không seed dữ liệu giả vào SQLite. |
| `ui/` | Fragment, DialogFragment, adapter và custom view; Settings một trang dùng `ApiSettingsController` cho cấu hình LLM. |
| `util/` | Giao tiếp provider/social API, tìm/tải/hiển thị ảnh, thông báo, usage, ngân sách và báo cáo tuần. |
| `worker/` | Đăng bài, đồng bộ bình luận và đọc analytics khi chạy nền. |

## Luồng chính

Brief → dàn ý → tác vụ viết theo kênh và tìm ảnh → bản nháp → preview/chỉnh sửa → chọn phương thức → duyệt cuối → API/hàng đợi hoặc bàn giao sang ứng dụng mạng xã hội.

Kết quả xuất bản và lỗi được lưu riêng cho Facebook/Threads. `PostPublisherWorker` dùng unique work, khóa SQLite có điều kiện và idempotency key; có khôi phục trạng thái đang đăng bị bỏ dở. Giữ nguyên tên work và dữ liệu khóa khi refactor.

Comment sync → phân loại và policy → lưu Inbox → gợi ý/duyệt hoặc auto-reply nếu đủ điều kiện. `CommentDetailSheet` giữ trạng thái editor khi tái tạo màn hình; nút Back và thao tác đóng phải đi qua kiểm tra nháp.

Analytics sync lưu metrics/snapshot. `SocialRepository` tổng hợp cho UI; `WeeklyInsightsGenerator` tạo báo cáo cục bộ hoặc gọi provider và cache theo ngày, ngôn ngữ, cấu hình, tài khoản. Usage interceptor ghi metadata JSON/SSE thành từng request trong ledger.

## Lưu trữ và tương thích

- Application ID/namespace: `com.tuankiet.myapplication`.
- Database: `social_ai.db`, schema version 10; các bảng posts, comments, accounts, agent_logs, threads_publications, analytics_history, post_channel_metrics và llm_usage.
- Preferences/key alias và các định dạng cũ được giữ để đọc dữ liệu hiện có. Đổi tên repository không đổi database hoặc singleton dữ liệu.
- Key/token mới dùng AES-GCM qua Android Keystore. Quy tắc backup/transfer loại secret preferences; không commit credential hoặc cấu hình máy.
- Ảnh web được lưu trong thư mục nội bộ của ứng dụng, kèm metadata trong nháp. Không xóa ảnh dùng chung khi chỉ xóa một bản nháp.

Các file điều phối, policy, publisher và Fragment tạo bài/Inbox/Preview còn lớn. Tách sâu hơn cần thay đổi riêng với kiểm thử lifecycle, tác vụ bất đồng bộ và lỗi từng kênh; đợt làm sạch hiện tại tập trung code không còn được gọi và phần lặp đã đối chiếu.
