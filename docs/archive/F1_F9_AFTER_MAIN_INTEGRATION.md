> **Tài liệu lịch sử:** nội dung và kết quả dưới đây thuộc thời điểm ghi nhận; không thay thế [hướng dẫn hiện tại](../DEVELOPMENT.md) hoặc kết quả kiểm thử mới.

# Đối chiếu F1–F9 sau tích hợp main

Nhánh refactor/socialai-ui-ux-redesign, nền main 5c2fabc. Nguồn yêu cầu: ProjectRecord.md, bảng D của UI_UX_REDESIGN_MASTER_PLAN.md. Không xem việc build thành công là nghiệm thu toàn bộ nghiệp vụ.

| Nhóm | Hiện trạng và bằng chứng | Phần chưa nghiệm thu / khác biệt |
|---|---|---|
| F1 | OAuthManager và SecurePreferenceManager mới từ PR75 được giữ; Facebook Page/Threads, refresh/disconnect/capability và trạng thái kênh có entry UI. Unit token logic + test storage/OAuth. | Cần đăng nhập, cấp quyền, thu hồi và refresh bằng tài khoản Meta thật. |
| F2 | Orchestrator/subagent, stream, logs, cancelEpoch và shutdown từ PR73; pipeline/version/binding guard của UI được giữ. | Ảnh dùng tìm web + cache + template theo quyết định người dùng, không phải API sinh ảnh như nguyên văn đề bài. Chưa kiểm chứng LLM live. |
| F3 | Topic/tone/language/goal/audience và kênh có trong form; draft qua recreation có test. | Voice/URL/ảnh/share extension/trends là nâng cao chưa đủ. |
| F4 | Preview/edit/count/rewrite/hook/undo và xác nhận người dùng được giữ; test draft và cổng duyệt. | Chưa có lịch sử phiên bản đầy đủ hoặc tự sinh alt text. Tạo lại ảnh hiện là tìm ảnh. |
| F5 | Worker theo main mới, khóa đăng/idempotency/per-channel/retry/offline và credential mới được giữ; unit worker logic. | Cần kiểm tra publish thật, URL, rate-limit/permission và partial hai kênh với tài khoản thật. |
| F6 | Inbox hợp nhất, bộ lọc, reply draft và policy auto-reply có source/test; không gửi khi chỉ tạo gợi ý. | Chưa nghiệm thu sync/reply thật trên cả hai nền tảng. |
| F7 | SQLite metrics/snapshots, follower, ER/unknown, chart và dashboard; F789 acceptance kiểm tra dữ liệu lưu sẵn. | Dữ liệu thực phụ thuộc quyền API; không công bố reach thiếu nguồn. Báo cáo AI tuần trong PR74 chưa nằm trong main 5c2fabc. |
| F8 | Gemini/Groq/OpenRouter, BYOK mã hóa, 3 selector, usage ngày/tháng, Demo; API/storage tests. | Selector ảnh là dịch query tìm ảnh, khác model sinh ảnh theo hợp đồng. Budget/failover của PR74 chưa được tích hợp vào nhánh này. Không coi Demo là xác minh key live. |
| F9 | VI/EN, dữ liệu offline, Settings một trang cuộn theo yêu cầu mới, lifecycle và lớp data/repository/UI. | TalkBack thủ công và E2E live chưa được nghiệm thu đầy đủ. |

## Tích hợp

Hai stash dự phòng được giữ. Đã bỏ toàn bộ marker conflict; giữ cả strings main/UI, kiểm tra XML không trùng resource. Worker dùng luồng khóa/retry main mới, không ghép thêm xử lý queue trùng. Agent có shutdown và close tương thích UI. Các sửa giao diện và Cài đặt một trang được giữ.

## Kiểm thử

- Build debug + APK test thành công.
- Gradle testDebugUnitTest: 113/113 passed, 0 failures/errors/skipped.
- Emulator: 31/31 passed, gồm ReportedUiFixesTest, RedesignJourneyTest, ApiSettingsUiTest, F789AcceptanceTest, F789StorageTest, ApiConfigurationStorageTest và OAuthManagerTest. Assertion disconnect dùng resource theo locale thay vì chuỗi tiếng Việt cố định.
- Lint debug: 0 errors, 460 warnings. Công cụ quick-fix typography phát sinh cảnh báo nội bộ khi tính sửa ellipsis trong XML có entity; task lint vẫn thành công. Không áp dụng auto-fix.
- Bản cuối bổ sung cổng giới hạn nội dung cho nút Facebook API trực tiếp. Unit/build/lint đã chạy lại; RedesignJourneyTest đạt thêm 4/4 trên APK cuối sau thay đổi này.
- git diff --check và --cached --check đạt; không còn unmerged paths hoặc marker conflict trong app/src.
- Gallery 27 ảnh: ../artifacts/main-integration-20261216/index.html (ảnh emulator, không chứng minh API thật).
- Chưa commit/push, chưa merge PR. Tích hợp source không đồng nghĩa tất cả F1–F9 đã đạt nghiệm thu thực tế.

## Regression được xử lý khi tích hợp

- Thẻ bài Home/danh sách đầy đủ nhận lại channel metrics từ SQLite; tải trên executor, có request/binding guard để kết quả cũ không ghi đè trang mới. Không truy vấn DB trong onBind của adapter.
- Hộp xác nhận đăng hiện cảnh báo an toàn. Nút Facebook API trực tiếp có cổng kiểm tra nội dung trước khi mở cấu hình đăng, giữ điều kiện từ main.
- Settings giữ một trang cuộn toàn bộ theo yêu cầu mới nhất của người dùng.

## Kết luận phạm vi

Đạt tích hợp source và kiểm thử tự động đã liệt kê; chưa xác nhận tất cả yêu cầu bắt buộc F1–F9 đã hoàn thành. Đặc biệt, F2/F4/F8 còn khác yêu cầu sinh ảnh/model sinh ảnh do người dùng đã chọn tìm và tải ảnh web. F1/F5/F6 cần E2E với Meta thật; F2/F8 cần provider thật để nghiệm thu kết quả/usage. Các mục nâng cao chưa làm không được đánh dấu hoàn thành; PR74 không được tự nhập thêm vào nhánh UI.
