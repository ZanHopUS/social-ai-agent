> **Tài liệu lịch sử:** nội dung và kết quả dưới đây thuộc thời điểm ghi nhận; không thay thế [hướng dẫn hiện tại](../DEVELOPMENT.md) hoặc kết quả kiểm thử mới.

# Tiến độ UI redesign

Nhánh `refactor/socialai-ui-ux-redesign`, nền `6daab402b419ebbd415f4c6f2ee127c238846cf7`. Người dùng đã duyệt toàn bộ Master Plan. Tiếp tục working tree hiện tại, giữ dữ liệu đã lưu.

## Checkpoint kế thừa

- Đã triển khai design tokens light/night, navigation năm tab, form tạo hai bước, hook/undo, preview fullscreen.
- Home recent ba bài, danh sách fullscreen/filter, Settings index cùng controller hiện có.
- Tách seed, worker thiếu token trả 0 bình luận, scanner queue chỉ enqueue per-post unique work.
- Chart cột/chọn ngày, unknown/zero, usage và model nguồn đúng.
- Back editor, draft API trong RAM, callback identity, mapper trạng thái kết nối và retry kênh lỗi.
- Build debug và APK test thành công. 89 unit test và 31 instrumentation test pass ở checkpoint trước.
- 76 screenshot ở artifacts/redesign/acceptance-*, có gallery, ZIP và manifest.

## Tiếp tục hiện tại

- Đã đọc Master Plan và checkpoint cũ, kiểm tra Git. File này được tạo vì trước đó chưa tồn tại.
- Chuyển reply sheet sang CommentDetailSheet có lifecycle, lưu draft/con trỏ/quyết định thủ công qua recreation.
- Lưu ba bộ lọc Inbox qua recreation.
- Build pass, test reply draft qua rotation pass 1/1. Đã chụp hai ảnh reply trước/sau recreate.

## Checkpoint sau reply sheet

- Bộ regression gồm UI/API/F789/review/ảnh/storage đạt 32/32, bao gồm reply draft qua recreation.
- Thêm Home Bản nháp/Hàng đợi với cùng predicate như màn Posts, empty state danh sách.
- Tắt Demo mở cấu hình API. Chế độ hiệu lực chỉ thay đổi khi lưu cấu hình đã kiểm tra.
- Pipeline callback kiểm tra generationVersion cùng binding của đúng lần tạo bài.
- Đang chụp lại các trạng thái mới và kiểm tra route mới trên APK vừa build.

## Bổ sung sau kiểm thử

- Trang chủ và Tạo dùng chung lựa chọn phương thức đăng. Xác nhận ở preview không tự enqueue. Chốt duyệt cuối áp dụng sau khi chọn phương thức.
- Bổ sung regression hủy phương thức từ Trang chủ giữ Post ở DRAFT, ID=0 và approval=false.
- Điều hướng nhận sau stateSaved được giữ đến onPostResume.
- Reply sheet không bind lại draft khi chỉ background/foreground.
- Chuẩn hóa XML nhiều dòng, git diff --check đạt.

## Checkpoint bàn giao

- Build debug và APK instrumentation đạt. Lint 0 lỗi, 432 cảnh báo.
- Regression 32/32 pass sau reply sheet. Sau hợp nhất phương thức đăng từ Home, bộ hành trình 4/4 pass, gồm thêm ca hủy từ Home giữ DRAFT, approval=false, id=0.
- Kết quả 89 unit test được kế thừa từ checkpoint đã chạy JUnit trực tiếp. Lượt tiếp tục chỉ sửa UI, navigation và lifecycle.
- 115 screenshot, gồm 23 trang/trạng thái ở năm cấu hình. Gallery, ZIP và manifest đã cập nhật tại artifacts/redesign.
- Đã xem ảnh reply trước/sau recreate và đối chiếu form Tạo. Đã khôi phục density/font/theme emulator và mở app debug.
- git diff --check đạt, main vẫn tại 6daab40. Source đang trong working tree, chưa commit/push/merge.

## Quyết định triển khai

Settings dùng các trang trong cùng Fragment với controller hiện có. Posts dùng fullscreen DialogFragment. Reply dùng BottomSheetDialogFragment. Các thay đổi tổ chức này giữ những entry point và state cần thiết của kế hoạch.

## Giới hạn nghiệm thu cần giữ trong báo cáo

- Chưa chạy end-to-end live OAuth, publish và reply bằng tài khoản mạng xã hội thật.
- Chưa kiểm tra thủ công TalkBack hoặc mọi tổ hợp locale/theme/font. F789 có kiểm thử VI/EN và offline.
- Bộ ảnh có 23 route/state, chưa bao phủ toàn bộ state lỗi API, permission và partial của H4.
- Ảnh 411dp được cập nhật trên APK cuối. Bốn cấu hình khác được chụp ngay trước lần dùng chung route phương thức đăng từ Home, cùng layout.
- Checklist DoD chưa đánh dấu toàn bộ vì các mục live/manual và người dùng tự test APK còn cần xác minh.


## Checkpoint sửa 8 mục người dùng báo

- Người dùng yêu cầu bàn giao ảnh và kết quả kiểm thử, không cần bàn giao APK.
- Dialog kênh có width rõ ràng, chiều cao giới hạn theo thiết bị, nội dung cuộn và hai hàng nút cố định.
- Trạng thái, tên tài khoản và mô tả lấy credential thay cho account mẫu. Có xác nhận ngắt kết nối.
- Nav có icon nhỏ, padding gọn và active indicator xanh nhạt theo phương án đã chốt.
- Xóa nháp qua menu ⋮, xác nhận, DELETE có điều kiện status DRAFT và chưa publish, cập nhật danh sách/counter. Giữ file ảnh cache dùng chung.
- Sau lưu nháp có Tạo bài mới; trên review có thêm entry Tạo bài mới để luôn truy cập được.
- Thống kê dùng bố cục KPI/chart/theo kênh, công thức nằm trong thông tin. Follower và bài hiệu quả ở mục mở rộng.
- Hộp thư gom lọc trạng thái/bài vào Bộ lọc, bot action vào menu. Danh sách có một status ngắn, giữ cảnh báo đầy đủ trong detail.
- Vòng kiểm thử đầu đạt 12/12. Đang chạy thêm test lưu nháp rồi tạo mới và chụp VI/EN.

## Tiếp tục ngày 16/12/2026

- Quay lại `refactor/socialai-ui-ux-redesign`, apply stash `2b0c343` đúng nhánh; giữ nguyên stash dự phòng, không trộn thay đổi PR74 và không merge main.
- Đọc Master Plan, checkpoint và log cũ. Lượt kiểm thử sửa 8 mục trước khi cất stash thực tế đã đạt 13/13; ghi chú “đang chạy” ở trên là lịch sử.
- Bổ sung kiểm tra menu xóa nháp thực tế: Hủy giữ bản ghi; xác nhận xóa cập nhật adapter/callback; dọn duy nhất ID fixture sau test.
- Tinh chỉnh Thống kê theo mẫu: tiêu đề nhóm ngoài card, đường phân cách KPI, nhãn tối thiểu 13sp, biểu đồ có dữ liệu cao 160dp, không hiện thanh so sánh rỗng.
- Lượt baseline chạy Gradle `testDebugUnitTest` đạt 89/89 (khắc phục lỗi runner Unicode bằng ổ Q tạm); build debug/test và lint thành công sau 6m41s. Lint mới đang xác minh sau chỉnh sửa cuối, chưa dùng kết quả baseline thay cho source cuối.
- Chưa commit/push/merge. Không bàn giao APK theo yêu cầu đã có.

- Hoàn tất lượt tiếp tục: build debug/test và lint thành công; 89/89 unit, 34/34 instrumentation, 4/4 hành trình EN, 2/2 kiểm tra 320dp/font150%/dark. Lint còn 440 cảnh báo.
- Đã sửa chữ nút dialog kênh bị cắt khi font lớn bằng bố cục một cột khi cần; test xác nhận nhãn không cắt và nút hiển thị ở VI/EN.
- Gallery ảnh mới: artifacts/ui-resume-20261216/index.html. Emulator đã khôi phục density/font/theme/animation. Chưa kiểm thử live OAuth, đăng bài hoặc trả lời thật. Chưa commit/push/merge.

## Cài đặt một trang
- Ngôn ngữ, tài khoản, API, usage, nâng cao và nhật ký cùng trang cuộn; bỏ điều hướng vào mục con.
- Gradle unit/build thành công; 9/9 test emulator API, usage và hành trình đạt. Chưa commit/push.

## Tích hợp main 5c2fabc — 16/12/2026

- Nhánh làm việc vẫn refactor/socialai-ui-ux-redesign. Main/local và origin/main tại 5c2fabc trong lượt tích hợp; đã ff main vào nhánh UI rồi apply checkpoint. Không merge nhánh UI vào main, không commit/push.
- Đã xử lý toàn bộ conflict, giữ cả resource main/UI và kiểm tra không trùng khóa VI/EN. Hai stash dự phòng được giữ.
- Giữ worker khóa/idempotency/retry/per-channel từ main; agent shutdown/cancelEpoch và alias close; giữ luồng draft/new-post và Settings một trang.
- Sửa regression số liệu thẻ bài bằng prefetch async; bổ sung cảnh báo xác nhận và cổng giới hạn nội dung nút Facebook API trực tiếp.
- Unit 113/113, emulator 31/31; build debug/test thành công. Lint 0 lỗi, 460 cảnh báo (kèm lỗi nội bộ tính quick-fix ellipsis, không làm task thất bại). RedesignJourneyTest đạt thêm 4/4 trên APK cuối sau bổ sung cổng trực tiếp.
- Đối chiếu đầy đủ và giới hạn: docs/F1_F9_AFTER_MAIN_INTEGRATION.md. Không tuyên bố F1–F9 đã nghiệm thu API thật.
- Gallery mới 27 ảnh: artifacts/main-integration-20261216/index.html. Không bàn giao APK.

## Fork SocialAIagent — tích hợp main 1ab83da

- Workspace hiện tại D:/CNTT/SocialAIagent, origin ZanHopUS/social-ai-agent. Nhánh refactor/socialai-ui-ux-redesign đã fast-forward lên main 1ab83da và apply checkpoint UI. Stash dự phòng được giữ.
- Giải quyết 3 conflict InboxFragment, PreviewDialogFragment và dialog_preview.xml. Giữ policy kênh readonly/retry, xóa nháp an toàn, nội dung VI/EN và fixes auto-reply từ main.
- Reply tiếp tục dùng CommentDetailSheet có phục hồi nội dung. Ghép xác nhận bỏ nháp, Back callback theo vòng đời dialog và cleanup qua onDismiss của DialogFragment.
- Nối lại callback xóa Preview cho Home và Posts, bao gồm Preview được khôi phục.
- Bản cuối build debug/test và lint thành công, 145 unit test đạt. Lint 0 errors, 469 warnings.
- Test UI chưa nghiệm thu. Pixel 8 có nhiều ANR ứng dụng hệ thống, dịch vụ ActivityManager restart gây DeadObjectException, runner kẹt ở test đầu. Đã thử khởi động nguội và giải phóng daemon. Kết quả lượt cũ không được dùng thay kết quả bản cuối.
- Log build fork-integration-final-build.log, các lượt emulator fork-integration-*.log. Không commit/push. Dự án cũ giữ nguyên.

### Nghiệm thu cuối sau khởi động nguội và dọn cache emulator

- Đã xác định timeout UI do Binder chờ dịch vụ cửa sổ Android trong Dialog.show, kèm ANR/dịch vụ hệ thống restart ở các lượt trước. Sau phục hồi, 23/23 test dữ liệu và 23/23 test UI đạt trên APK cuối (tổng 46). Log fork-integration-storage-tests.log và fork-final-ui-tests.log.
- Ca Reply kiểm tra recreate, giữ nội dung sau Back/Hủy và xác nhận bỏ nháp đều đạt. Đã bỏ mã chẩn đoán tạm khỏi test.
- Unit 145/145, build debug/test thành công; lint 0 errors, 469 warnings. Không còn conflict và diff check đạt.
- Theo yêu cầu đã gỡ cả vn.fithub.mobile và vn.fithub.mobile.main, dọn cache Android và ảnh chẩn đoán tạm. Dữ liệu app SocialAI được giữ. Khôi phục animation, gỡ helper instrumentation sau nghiệm thu.
- Nhánh vẫn refactor/socialai-ui-ux-redesign trên nền main 1ab83da, code giao diện trong working tree. Chưa commit/push. Thư mục dự án nhóm cũ không bị sửa.
