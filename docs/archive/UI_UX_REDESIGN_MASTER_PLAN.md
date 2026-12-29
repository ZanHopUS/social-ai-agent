> **Tài liệu lịch sử:** nội dung và kết quả dưới đây thuộc thời điểm ghi nhận; không thay thế [hướng dẫn hiện tại](../DEVELOPMENT.md) hoặc kết quả kiểm thử mới.

# SocialAI Studio — Master Plan thiết kế lại toàn bộ UI/UX

**Trạng thái:** người dùng đã phê duyệt toàn bộ. Đang triển khai và kiểm thử trên nhánh riêng.
**Ngày:** 09/12/2026.
**Nhánh:** `refactor/socialai-ui-ux-redesign`, tách từ `main` tại `6daab402b419ebbd415f4c6f2ee127c238846cf7`.
**Phạm vi:** toàn bộ giao diện, luồng điều hướng và presentation liên quan F1–F9; giữ Java, XML, Material 3, ViewBinding và dữ liệu đang lưu.

Đây là một kế hoạch thống nhất. Các giai đoạn bên dưới là thứ tự thực thi trong cùng một đợt triển khai sau khi duyệt, không phải các đề xuất cần duyệt riêng từng màn hình.

## Cơ sở khảo sát và quyết định phạm vi

- Nguồn nghiệp vụ: [ProjectRecord.md](../FEATURES.md), [README.md](../../README.md), [CONTRIBUTING.md](../CONTRIBUTING.md), [TEAM_ASSIGNMENT.md](../CONTRIBUTING.md), tài liệu API, ảnh web và nghiệm thu F789 trong `docs/`.
- Nguồn thiết kế: sáu PNG gốc từ `files (1).zip`, giữ nguyên byte trong [design-references/ui-redesign](../design-references/ui-redesign). `manifest.json` lưu SHA-256 từng ảnh.
- Đã xem trực tiếp cả năm ảnh đơn và ảnh tổng hợp; đối chiếu với code UI, layout, tài nguyên, custom view, adapter, dialog, worker/repository liên quan và các regression test hiện có.
- Có 17 ảnh chụp baseline từ bản `main` ở lần khảo sát trước: năm tab, phần cuộn, cấu hình API/usage, nhật ký, hai kênh, preview và bình luận. Chúng **chưa** bao phủ trạng thái đang soạn và kết quả đăng; phải bổ sung fixture screenshot trong nghiệm thu redesign.
- Không coi kết quả 101 unit test của **PR73** là kết quả kiểm thử nhánh này. `main` hiện chưa chứa PR73; không cherry-pick cả PR đó để thực hiện redesign.
- Chưa tạo Issue/commit/push/PR trong giai đoạn kế hoạch. Trước khi triển khai phải liên kết Issue và người phụ trách theo hợp đồng; giữ tên nhánh `refactor/...` đã thống nhất.

### Những quyết định đã chốt trong kế hoạch

1. Giữ tên **SocialAI Studio** và logo hiện tại, không vẽ lại logo theo screenshot.
2. Năm tab: **Trang chủ → Tạo → Hộp thư → Thống kê → Cài đặt**. Bỏ nút cộng nổi ở giữa.
3. Tạo bài có hai bước người dùng nhìn thấy: **Thông tin 1/2 → Xem trước và duyệt 2/2**. Soạn nội dung là trạng thái xử lý giữa hai bước, không phải bước nhập liệu thứ ba.
4. Cài đặt chuyển thành danh mục tóm tắt và các trang con. Không dồn token, key, model và chi phí vào một trang dài.
5. Giữ chức năng viết lại, ba hook, hoàn tác, tối đa ba ảnh web, nguồn ảnh, ảnh dự phòng, retry từng kênh và toàn bộ chốt duyệt.
6. Không thêm hẹn giờ, thư viện ảnh, bộ lọc 30 ngày/toàn thời gian hoặc KPI tiếp cận chỉ vì chúng xuất hiện trong mẫu. Chỉ hiển thị khi có luồng/dữ liệu thực sự hỗ trợ; phạm vi cụ thể tại phần I.
7. Giữ API contract và schema SQLite hiện tại. Ngoài giao diện, phạm vi gồm ba sửa đổi có kiểm thử riêng ở mục F3–F6: tách dữ liệu mẫu khỏi dữ liệu thật, phát bản soạn cục bộ một lần và thống nhất đường xử lý bài đã duyệt trong hàng đợi.

## A. Current UI Audit

### A1. Kiến trúc và hiện trạng

- `MainActivity` quản lý năm Fragment bằng `add/show/hide`, giữ reference từng tab. Bottom navigation hiện xếp Home, Inbox, ô Tạo trống, Analytics, Settings; `fabCenterCreate` phủ lên ô trống.
- UI Native Java/XML, ViewBinding; `compileSdk/targetSdk 37`, `minSdk 24`, Java 17. Các dependency Material, RecyclerView, Lifecycle, WorkManager, SwipeRefresh và Browser đã có; không cần framework UI mới.
- `CreatePostFragment` chứa brief, pipeline và review trong ba container. `PreviewDialogFragment` là editor thứ hai, có working copy và chế độ chỉ đọc. Nhiều handler đăng/rewrite/ảnh nằm ngay trong Fragment.
- `MockDataRepository` là cổng đọc dữ liệu SQLite thực tế dù tên có chữ Mock. Không được thay nó bằng dữ liệu hardcode để dễ làm giao diện.
- `ApiSettingsController` phụ thuộc trực tiếp `FragmentSettingsBinding`; tách Settings sẽ phải điều chỉnh hợp đồng view, không chỉ di chuyển XML.
- `AppDialogHelper` dùng chung các confirmation/info/loading bottom sheet. Nhật ký là `BottomSheetDialog` thường; preview và chi tiết kênh là `DialogFragment`.
- UI hiện dùng nền ngà `#FBF9F5`, gradient cyan, card radius 18–22dp, button pill, nhiều màu badge, text 10–12sp và vùng chạm 28–44dp. Màu và kích thước còn hardcode trong Java.
- Theme chính là Material3 DayNight nhưng tài nguyên night chưa triển khai đồng bộ; chưa thể xem dark mode hiện tại là đạt yêu cầu.

### A2. Danh mục đầy đủ màn hình/thành phần cần xử lý

| ID | Màn hình/thành phần hiện có | Entry point / trạng thái cần giữ |
|---|---|---|
| UI-01 | Khung Activity và 5 tab | Deep link OAuth, thông báo mở đúng bình luận, Insets, keyboard, Back, khôi phục tab |
| UI-02 | Trang chủ | Tổng quan, Demo badge, hai kênh, bình luận cần xử lý, bài gần đây, refresh |
| UI-03 | Danh sách bài / bản nháp / hàng đợi | Hiện nằm trong Home; redesign tạo đích danh sách riêng, cùng dữ liệu Post |
| UI-04 | Brief tạo bài | Topic, tone, goal, audience, language, chọn Facebook/Threads, validation |
| UI-05 | Đang soạn | Stream thực, bước thực, hủy, thành công một phần, lỗi, retry riêng kênh |
| UI-06 | Review trong Create | Editor, counter, cảnh báo, rewrite, undo, chọn/thay/bỏ/khôi phục ảnh, nguồn |
| UI-07 | Preview bài từ Home/Create | Working copy, tabs kênh, ba hook, read-only bài đã đăng/bàn giao, lưu/duyệt |
| UI-08 | Chọn cách đăng | API Facebook/Threads, mở app tương ứng, Android share sheet |
| UI-09 | Form đăng API Facebook | Page ID/token, xác nhận, lỗi quyền, loading, kết quả |
| UI-10 | Form đăng API Threads | User ID/token, xác nhận, loading, lỗi, kết quả |
| UI-11 | Kết quả đăng | Thành công/một phần/lỗi/chờ mạng/bàn giao theo kênh, URL bài gốc |
| UI-12 | Hộp thư | Filter kênh, bài, trạng thái; refresh, thời gian sync, tự động trả lời có kiểm soát |
| UI-13 | Chọn bài để lọc | Danh sách bài từ dữ liệu thực, bỏ lọc, trạng thái không có kết quả |
| UI-14 | Chi tiết/trả lời bình luận | Đã trả lời, chưa trả lời, tự động trả lời, gửi thêm, gợi ý, nhập tay, tái phân tích |
| UI-15 | Cảnh báo bình luận | Tiêu cực, spam, PII, không chắc chắn; mở bản nháp thủ công nếu policy cho phép |
| UI-16 | Thống kê | Like/comment, lịch sử tương tác, follower, ER, so sánh kênh, top bài, ghi chú dữ liệu |
| UI-17 | Cài đặt tổng quan | Ngôn ngữ, tài khoản, provider, usage, log, thử nghiệm, nâng cao |
| UI-18 | Kết nối kênh | OAuth hệ thống, nhập token, làm mới, ngắt kết nối, quyền còn thiếu |
| UI-19 | Chi tiết Facebook / Threads | Tên, handle, trạng thái và các capability thực sự hỗ trợ |
| UI-20 | Cấu hình API | Gemini/Groq/OpenRouter, key che, kiểm tra/lưu, ba selector model, lỗi và draft |
| UI-21 | Usage/chi phí | Hôm nay/tháng/tổng, request thiếu usage, API reported / estimated / unknown |
| UI-22 | Nhật ký + chi tiết bước | Prompt, kết quả, model thực, thời lượng, token, chi phí; xác nhận xóa |
| UI-23 | Demo/ngôn ngữ/nâng cao | VI/EN, Demo riêng biệt với kết nối thật, thao tác reset có giải thích/xác nhận |
| UI-24 | Thành phần hệ thống và trạng thái | Empty/loading/error/offline, Snackbar/Toast, permission, confirm, external browser/app |

### A3. Vấn đề và hệ quả thiết kế

| Phát hiện trong code | Hướng xử lý |
|---|---|
| `HomeFragment.tvViewAll` đang refresh analytics thay vì mở danh sách | Tạo `PostsFragment`, chuyển refresh thành hành động có tên đúng |
| Home hiển thị toàn bộ bài trong vùng recent và nhiều shortcut trùng tab | Recent tối đa 3 bài; “Xem tất cả” và hàng “Bản nháp” mở danh sách lọc |
| `seedInitialDataIfNeeded()` chỉ kiểm tra DB rỗng; `getAccounts()` có thể thêm Threads giả với 8.920 follower | Dừng ghi seed vào DB ứng dụng ở cả hai chế độ. Hiện trạng thái chưa kết nối khi thiếu thông tin kênh |
| Preview dùng window `WRAP_CONTENT`, thao tác quan trọng có thể nằm ngoài phần nhìn thấy | Preview fullscreen, nội dung cuộn, thanh hành động thích ứng bàn phím |
| Brief cài tone/goal bằng ý nghĩa hiện có; mẫu có tone “Ngắn gọn” | Giữ Chuyên gia/Hài hước/Thân thiện. Không ánh xạ sai “Ngắn gọn” thành Hài hước; “Ngắn hơn” vẫn là rewrite |
| Ba tác vụ model có ID riêng và test riêng | Ba selector cùng trang cấu hình; không ẩn mất model bình luận/dịch ảnh |
| Chart hiện vẽ đường; chưa có touch value; HeroSparkline chuẩn hóa dữ liệu thiếu thành mức sàn | Đổi chart tương tác sang cột, giữ missing/zero; không dùng sparkline để giả lập tăng trưởng |
| `getChannelHistory()` giới hạn tuần gần nhất; reach trong repository chưa có nguồn thật | Chỉ công bố 7 ngày ở chart; KPI like/comment có nhãn phạm vi chính xác, không gắn nhãn reach/30 ngày |
| Log tổng cộng dồn cả sentinel chi phí âm; adapter dùng model fallback khi thiếu | Giữ unknown, không cộng thành phí âm, không bịa model. Usage ledger là nguồn chi phí request |
| UI dựng động ở `WebImageChoices`, adapter, các dialog | Cùng dùng token/theme; kiểm kê cả Java, không chỉ đổi XML |
| Callback/khôi phục state giữa editor, tab và modal có nhiều reference trực tiếp | Dùng lifecycle + operation identity, tái gắn listener hoặc Fragment Result sau recreate |

### A4. Ràng buộc dữ liệu cần giải quyết thận trọng

- Không xóa hoặc reset DB, tài khoản, bài nháp, file ảnh và key hiện có để phục vụ redesign.
- Dữ liệu seed cũ không có cột provenance. **Không** nhận diện rồi xóa bằng tên bài/tên tài khoản hay con số follower: có thể trùng dữ liệu người dùng.
- Với DB mới ở cả hai chế độ: không tạo bài/comment/follower mẫu. Hai kênh chưa kết nối có thể được biểu diễn bằng view state trung tính, không tạo account connected giả.
- Với DB cũ: giữ các bản ghi; không tuyên bố chúng là số liệu API đã xác thực khi thiếu external ID/snapshot. Nêu “Dữ liệu đã lưu” hoặc “Chưa xác minh nguồn” ở đúng ngữ cảnh. Không tự ý đổi thành “Demo” nếu không biết provenance.
- Nếu muốn dữ liệu minh họa khi Demo: fixture tách ở presentation/test, chỉ hiện trong Demo, không ghi vào bảng sản xuất hoặc làm nguồn worker đăng/trả lời.
- Trạng thái kết nối phải dùng cùng resolver ở Home/Settings/Detail; phân biệt Page token riêng với OAuth token cũ, phân biệt “đã lưu”, “đã kiểm tra”, “cần kết nối lại”. Chỉ có chuỗi token không chứng minh còn hợp lệ.

## B. Visual Reference Analysis và Design System

### B1. Phân tích trực tiếp ảnh

Ảnh đơn 780×1688px, tương ứng tỷ lệ tham chiếu khoảng 2px/dp cho khung 390dp; không coi kích thước pixel này là kích thước cố định trên thiết bị.

| Ảnh | Bố cục / đặc điểm phải giữ | Điều chỉnh để khớp nghiệp vụ thật |
|---|---|---|
| `_5-man-hinh-chinh.png` | Cùng nền, card viền mỏng, một xanh chủ đạo, thanh đáy trắng đồng nhất | Đây là ảnh tổng hợp, không có tab Settings chi tiết; tự thiết kế Settings cùng hệ thống |
| `01-trang-chu.png` | Logo đầu trang, lời chào, CTA, nhóm cần xử lý, hai kênh dạng hàng, KPI chia đôi, recent | Không hardcode “Hợp”, “GM”, follower, reach, phần trăm hay tên Page |
| `02-tao-bai-viet.png` | Header 1/2, topic lớn, segmented control, hàng checkbox kênh, nút Tiếp tục | Giữ tone/audience/language thật; phần bổ sung thu gọn nhưng truy cập được |
| `03-xem-truoc-duyet.png` | Header 2/2, tab kênh, account row, editor, counter, vùng ảnh và hai CTA | Dùng tìm ảnh web hiện có; không thêm picker/hẹn giờ giả |
| `04-hop-thu.png` | Header + sync nhỏ, filter, auto reply row, danh sách chung divider, avatar chữ cái | Giữ đủ filter trạng thái/bài và safety policy trong chi tiết |
| `05-thong-ke.png` | KPI phẳng, chart cột xanh nhạt, cột đang chọn đậm, so sánh kênh dạng hàng | Chỉ số và kỳ thời gian theo dữ liệu thật; không dựng số từ ảnh |

### B2. Token màu đo từ PNG gốc

Các màu dưới đây là giá trị pixel phổ biến đọc bằng histogram, thay cho các màu ước lượng ban đầu trong brief. Màu pressed/dark là quyết định triển khai, không phải tuyên bố đã đo được từ mẫu.

| Token đề xuất | Light | Vai trò |
|---|---|---|
| `bg_main` | `#F5F7F9` | Nền toàn màn hình |
| `card_bg` | `#FFFFFF` | Surface, hàng/card và nav |
| `primary` | `#0C6FB0` | CTA, liên kết, lựa chọn nav |
| `primary_dark` | `#095C91` | Pressed; kiểm tra tương phản khi triển khai |
| `text_primary` | `#14202B` | Tiêu đề/nội dung |
| `text_secondary` | `#5B6B7A` | Chú thích/thời gian |
| `card_stroke`, `divider` | `#E3E9EF` | Viền và đường chia |
| `control_background` | `#EAEFF4` | Nền segmented; ô chọn trắng |
| `input_stroke` | `#D3DCE5` | Viền input |
| `neutral_badge_background` | `#EEF2F6` | Trạng thái trung tính |
| `avatar_background` | `#DCE5EE` | Avatar chữ cái từ tên thật |
| `chart_bar` | `#BFD8EC` | Cột chưa chọn; giá trị vẫn có nhãn/truy cập |
| `success_background` | `#E7F4EC` | Thành công; chữ xanh kiểm tra ≥4.5:1 |
| `warning_background` | `#FDF3E1` | Cần xử lý/cảnh báo |
| `error_background` | `#FBE9E9` | Lỗi/nguy hiểm |

- Giữ logo/brand Facebook `#1877F2`, Threads và logo SocialAI gốc. Ngoài logo không dùng gradient, glow, neon hoặc shadow trang trí.
- Light là chuẩn bám ảnh. Dark dùng cùng semantic token qua `values-night/colors.xml`: nền `#101820`, surface `#18232D`, chữ chính `#E6EDF4`, chữ phụ `#B5C2CF`, viền `#344454`, primary `#7CC4F4`; phải đo lại contrast, không đảo màu ảnh/logo.
- Giữ tên resource cũ khi ý nghĩa còn đúng; resource mới chỉ cho semantic cần thêm. Loại bỏ alias trang trí không còn được dùng sau khi kiểm tra mọi consumer.

### B3. Typography, spacing và component

| Thành phần | Quy định triển khai |
|---|---|
| Font | Android sans-serif/Roboto, hỗ trợ tiếng Việt; không tải font/dependency mới |
| Page title | 26sp bold; heading dài được xuống dòng |
| Header editor | 20sp medium/bold; step 14sp phụ |
| Section label | 12–13sp medium, uppercase bằng locale phù hợp |
| Card/list title | 16sp medium; body 15–16sp; supporting 13–14sp |
| KPI | 26sp bold; không ép số lớn vào ô hẹp |
| Button | 16sp medium; minHeight 48dp, wrap_content khi font lớn |
| Spacing | 4/8/12/16/20/24/32dp; ngang màn hình 20dp |
| Card | Radius 12–16dp, viền 1dp, elevation 0; không card lồng card để trang trí |
| Input | Nền trắng, radius 10–12dp, label/error rõ; topic/editor multiline theo nội dung |
| Segmented control | Nền `#EAEFF4`, ô chọn trắng, chữ tối; focus/pressed/disabled riêng, hit target ≥48dp |
| Badge | Radius 6dp, text ≥12sp; màu + chữ cùng thể hiện trạng thái, không chỉ màu |
| List row | Padding 16dp, divider nhẹ; tên dài co giãn, action không chèn lên nội dung |
| Navigation | Thanh trắng, viền trên, năm nhãn chữ chia đều như ảnh mẫu. Tab hiện tại có màu xanh và trạng thái selected cho trình đọc màn hình |
| Chart | Cột phẳng, không fill gradient; nhãn ngày/đơn vị và giá trị khi chạm; fallback danh sách accessible |
| Dialog/sheet | Cùng title/body/button styles; vùng nội dung cuộn, action không bị keyboard che |

Giữ vùng chạm mỗi nhãn ít nhất 48×48dp và tính gesture inset một lần. Ở font 150%, cho nhãn xuống dòng và thanh tự tăng chiều cao. Kiểm tra thứ tự focus và trạng thái tab được chọn bằng TalkBack.

Tạo `styles.xml` riêng cho TextAppearance/Widget, `dimens.xml` cho token, `color/` cho selector và `drawable/` cho nền viền/pressed. Mỗi control có default, pressed/focused, selected, disabled; loading/error chỉ áp dụng cho control có trạng thái đó.

### B4. Ngôn ngữ sản phẩm

“Nhật ký hoạt động”, “Soạn bài”, “Viết lại”, “Gợi ý”, “Tìm ảnh/Thay ảnh”, “Đang soạn bài”, “Xem trước và duyệt”. Bỏ sparkle/robot, phần trăm confidence khỏi danh sách, typing giả và lời chào kiểu trợ lý. Prompt/model/token/chi phí nằm trong trang chi tiết phù hợp. Giữ disclosure AI, quyền riêng tư và giới hạn tự động trả lời khi cần người dùng ra quyết định.

## C. Screen Mapping

Các đường dẫn Java trong bảng tính từ `app/src/main/java/com/tuankiet/myapplication/`; layout từ `app/src/main/res/layout/`.

| Hiện tại → thiết kế mới | File liên quan | Chức năng giữ / thay đổi | Rủi ro và kiểm soát |
|---|---|---|---|
| Activity → 5 tab đúng thứ tự | `MainActivity.java`, `activity_main.xml`, `menu/bottom_nav_menu.xml` | Giữ ID nav/deep link; bỏ `fabCenterCreate` và handler, hiện nhãn chữ Tạo | Recreate/Back: lưu active tag, chỉ một tab RESUMED |
| Home → overview phẳng | `ui/home/HomeFragment.java`, `fragment_home.xml` | Lời chào từ giờ máy; không tên/avatar giả; CTA; pending/draft; kênh; dữ liệu 7 ngày; recent 3 bài | Counters phải cùng predicate với màn danh sách |
| Recent → danh sách đầy đủ | Tạo `ui/home/PostsFragment.java`, `fragment_posts.xml`; `PostAdapter` | Filter ALL/DRAFT/PENDING/FAILED; mở preview cùng postId | Không thêm bản sao bài, không reset idempotency |
| Brief 1/3 → 1/2 | `CreatePostFragment`, `fragment_create_post.xml` | Giữ đủ brief; ngôn ngữ/audience trong “Tùy chọn thêm” | Không đổi ý nghĩa tone/goal khi dịch nhãn |
| Pipeline 2/3 → trạng thái soạn | Cùng Fragment/layout | Stream/progress/cancel/retry/logs có thật; không phần trăm theo timer | Tác vụ cũ không được ghi sang bài mới |
| Review 3/3 → 2/2 | Cùng Fragment/layout | Editor/counter, cảnh báo, ảnh, rewrite/undo; hai CTA chính | Không bỏ selected section hay duyệt trước đăng |
| Dialog preview → editor fullscreen | `ui/preview/PreviewDialogFragment.java`, `dialog_preview.xml` | Giữ working copy/read-only, tab kênh, ba hook, nguồn ảnh, result về parent | Tái gắn callback sau recreate; cancel không âm thầm duyệt |
| Image chooser động → hàng 3 thumbnail phẳng | `ui/preview/WebImageChoices.java` | FIT_CENTER, giữ portrait/landscape, source/credit/license thật | Đổi ảnh xóa approval, ảnh lỗi có nhãn, không bịa quyền sử dụng |
| Các nút đăng rời rạc → một entry đăng | `CreatePostFragment`, `dialog_publish_options.xml` | Một CTA → chọn phương thức và kênh → kiểm nội dung → xác nhận; API đa kênh, API riêng, mở app/share vẫn truy cập được | Tránh gọi hai đường đăng cùng lúc |
| Form token/API đăng → nâng cao theo ngữ cảnh | `dialog_meta_graph_publish.xml`, `dialog_threads_publish.xml` | Dùng credential đã lưu nếu có; form thủ công vẫn truy cập được, che mặc định | Không tự lưu/ghi đè credential chỉ vì mở form |
| Success sheet → kết quả theo kênh | `dialog_publish_success.xml`, handler Create/Home | Success/partial/error/queued/handed-off phân biệt; URL/Retry phù hợp | Không gọi handed-off là đã đăng thành công |
| Inbox → danh sách phẳng | `InboxFragment`, `CommentAdapter`, `fragment_inbox.xml`, `item_comment_card.xml` | Giữ ba loại filter, sync, controlled bot; avatar chữ cái; ẩn confidence khỏi list | Ẩn UI không được bỏ safety policy |
| Reply sheet → detail/sheet có editor rõ | `InboxFragment`, `dialog_reply_comment.xml` | Gợi ý, sửa/gửi, gửi thêm, thủ công với negative, lý do block | Keyboard/rotation/double send; giữ draft nhập |
| Analytics → KPI + chart cột | `AnalyticsFragment`, `fragment_analytics.xml`, hai custom view | Likes/comments/tương tác thật, follower, ER, top bài, lịch sử; explanation ở mục thông tin | Không cộng cumulative snapshot thành tăng trưởng giả |
| Settings dài → danh mục và trang con | `SettingsFragment`, controller API, 5 Fragment con bên dưới | Ngôn ngữ; kênh; API; usage; log; demo/nâng cao | Binding/controller phải di chuyển cùng handler và lifecycle |
| Channel dialog → detail thống nhất | `ChannelDetailDialogFragment`, `dialog_channel_detail.xml` | Capabilities/connection; mở kết nối; ngắt có xác nhận | Dùng chung resolver, không tin cờ account seed |
| Logs → nhật ký hoạt động | `AgentLogsBottomSheet`, `AgentLogAdapter`, `dialog_agent_logs.xml`, `item_agent_log.xml` | Bước/prompt/output/model/duration/token/fee, expand/copy nếu có | Không key/token trong log; không model/chi phí giả |
| Confirmation/loading → component dùng chung | `util/AppDialogHelper.java`, `dialog_action_sheet.xml` | Confirm nguy hiểm, loading, thông tin, lỗi; action đúng ngữ nghĩa | Tránh dialog không thể đóng sau lỗi/lifecycle |

### C1. Bố cục từng trang mới

**Home:** brand header → lời chào theo giờ (không tên nếu không có danh tính thật) → “Tổng quan hôm nay” → CTA → nhóm cần xử lý gồm bản nháp/bình luận/hàng đợi nếu có → hai kênh → tổng quan 7 ngày có đơn vị/phạm vi → 3 bài mới nhất + Xem tất cả. Avatar chỉ từ tên thực đã lưu; không có thì bỏ avatar, không tạo profile-setting giả.

**Tạo:** topic → tone → goal → kênh → ngôn ngữ/audience và tùy chọn bổ sung → Tiếp tục. Các lựa chọn ban đầu giữ nguyên ý nghĩa hiện có. Đang soạn hiện stream của kênh chọn, bước thực và Hủy. Review 2/2 ưu tiên nội dung và ảnh; Viết lại chứa Ngắn hơn/Trang trọng hơn/Đổi mở đầu và Hoàn tác. Tại 2/2 và khi mở nháp từ Trang chủ, “Đổi mở đầu” cho chọn một trong ba phương án rồi hoàn tác được.

**Inbox:** title + last sync → filter kênh → status + lọc bài → auto reply row có disclosure an toàn và action chạy batch nếu chức năng hiện còn dùng → list. Trạng thái ngắn: Đã trả lời/Cần trả lời/Nghi spam/Cần xem xét/Đã trả lời tự động. Chi tiết mới hiện category/confidence/risk reason và gợi ý. Không ẩn cảnh báo cần quyết định trước gửi.

**Analytics:** last sync → tổng like/comment đã lưu, ghi đúng phạm vi → tương tác 7 ngày → follower 7 ngày → theo kênh → top bài có dữ liệu → giải thích phương pháp. Chưa hỗ trợ filter 30 ngày/toàn thời gian. Top hiện có là một bài từ `getRealTopPerformingPost()`, không bịa top 3. “Gợi ý” chỉ nêu kết luận có căn cứ; lời khuyên chung phải ghi là hướng dẫn chung.

**Settings:** các hàng có tên, summary, chevron: Ngôn ngữ; Tài khoản mạng xã hội; Kết nối nhà cung cấp; Mức sử dụng và chi phí; Nhật ký hoạt động; Chế độ thử nghiệm; Nâng cao. Hai mục cuối có thể cùng mở một trang con gồm hai section. Không để key/model/token thành form trên trang index.

## D. F1–F9 Traceability Matrix

| Epic / yêu cầu cần giữ | Hiện trạng source | Vị trí/cách truy cập mới | Tiêu chí nghiệm thu |
|---|---|---|---|
| F1 [B] hai kênh, OAuth/token/refresh/disconnect/capability | OAuthManager, Settings, ChannelDetail, publisher | Home → kênh; Settings → Tài khoản → Facebook/Threads | Hai kênh thật; che token; hết hạn/revoked phân biệt; disconnect có confirm, xóa đúng dữ liệu theo API hiện có |
| F2 [B] orchestrator/subagent, pipeline và stream | AIAgentOrchestrator + callback Create | Tạo → Đang soạn → Nhật ký | Giữ thứ tự/parallelism hiện có, stream thật, không mô phỏng; hủy/retry riêng kênh không ghi đè kênh tốt |
| F2 ảnh minh họa/fallback | VisualImageService, WebImageService, template | Review → Ảnh → Thay ảnh/3 lựa chọn/nguồn | Ảnh web chạy song song text, giữ query Việt/fallback Anh, cache, template và source. Đây là giải pháp ảnh đã thống nhất với người dùng; không tuyên bố là API sinh ảnh đúng nguyên văn F2 |
| F2 [B] Agent Logs | SQLite AgentLog, logs sheet | Tạo → Nhật ký; Settings → Nhật ký hoạt động | Có prompt/output/model/token/duration/cost; unknown giữ unknown; clear log có confirm |
| F3 [B] topic + brief đầy đủ | Chip/input Create, Post fields | Tạo 1/2 và Tùy chọn thêm | Không mất tone/goal/audience/VI-EN/kênh khi đổi tab/rotation/back |
| F3 [N] giọng nói, URL, ảnh, share extension, gợi ý topic theo xu hướng/bài hiệu quả | Brief hiện tại dùng văn bản | Ngoài phạm vi redesign | Ghi riêng các mục nâng cao khi đối chiếu hợp đồng |
| F4 [B] preview/edit/counter/rewrite/duyệt | PostReviewPolicy, Create, Preview | Tạo 2/2; Home → bài → preview | Sửa đúng kênh/selection; Threads ≤500 theo policy hiện có; chỉnh sửa/đổi ảnh hủy approval; luôn xác nhận trước publish |
| F4 [N] hook/undo/cảnh báo | generateHookOptions và preview hook cards, safety UI | Review → Viết lại → Đổi mở đầu/Hoàn tác; cảnh báo đúng ngữ cảnh | Giữ ba phương án hook, không mất undo/cảnh báo khi gom nút |
| F4 [N] lịch sử phiên bản và tự sinh alt text | Hoàn tác trong editor chỉ phục hồi thao tác đang sửa. Nhãn TalkBack mô tả control | Chưa có luồng xem phiên bản cũ hoặc tạo alt text cho ảnh bài viết trong kế hoạch | Theo dõi hai mục nâng cao riêng khi báo cáo đồ án |
| F5 [B] đa kênh/offline/idempotency/retry/lưu URL | RealSocialPublisher, PostPublisherWorker, Post + DB | Đăng bài → phương thức/kênh → duyệt → kết quả; Home → hàng đợi | Mỗi kênh trạng thái đúng; double tap chỉ một publish; offline vào queue; URL thật; bàn giao khác đã đăng |
| F6 [B] inbox/filter/sync/classify/suggest/controlled auto reply | InboxFilterHelper, CommentSafetyPolicy, CommentSyncWorker | Inbox → bộ lọc → bình luận → chi tiết | Filter giao nhau đúng; dữ liệu offline; không auto negative/PII/spam/low confidence; gợi ý không tự gửi |
| F6 [N] notification/deep link | NotificationHelper, MainActivity intent handling | Thông báo → Inbox → đúng bình luận | Từ cold/warm start mở đúng ID; từ chối permission không crash/khóa app |
| F7 [B] per-post metrics/history/dashboard | DatabaseHelper snapshots, AnalyticsData, AnalyticsSyncWorker | Analytics; danh sách bài → số liệu bài | Likes/comments/share nếu có; follower/ER đúng denominator; unknown khác zero; thiếu hai kỳ không có % tăng trưởng |
| F7 [N] report chuyên sâu/widget/goals | Chưa có đầy đủ implementation cho các mục này | Không tạo màn/nút giả | Chỉ giữ nội dung có nguồn; không coi lời khuyên chung là báo cáo AI thực |
| F8 [B] ≥2 provider/BYOK/model riêng/usage | Gemini/Groq/OpenRouter, ApiSettingsController, usage ledger | Settings → Nhà cung cấp; Settings → Mức sử dụng | Kiểm tra key, lưu mã hóa, lọc model theo provider. Ba ô chọn có nhãn viết bài, xử lý bình luận và dịch từ khóa tìm ảnh. Ghi nhận sai khác với “model sinh ảnh” trong hợp đồng |
| F8 [N] Demo/budget/failover | Demo có; khả năng khác chỉ dùng nếu code thực hỗ trợ | Settings → Thử nghiệm | Demo tách trạng thái thật; không thêm budget/failover UI không có logic |
| F9 [B] VI/EN và offline | resources, AppCompat locales, SQLite, files/web_images | Settings → Ngôn ngữ; mọi trang đọc dữ liệu đã lưu | Toàn bộ label/validation/dialog VI-EN; offline giữ draft/comment/analytics/usage/ảnh đã tải |

**Chốt về độ đầy đủ:** bảng này là phạm vi bảo toàn/kiểm chứng, không phải tuyên bố tất cả F1–F9 đã nghiệm thu. Các mục [N] chưa có và khác biệt “tìm ảnh web” so với đề bài sinh ảnh phải được ghi rõ trong báo cáo đồ án; redesign không che khoảng trống nghiệp vụ.

## E. Navigation và User Flow

### E1. Điều hướng chính

```mermaid
flowchart TD
  Main[MainActivity] --> Home[Trang chủ]
  Main --> Create[Tạo]
  Main --> Inbox[Hộp thư]
  Main --> Analytics[Thống kê]
  Main --> Settings[Cài đặt]
  Home --> Posts[Danh sách bài: tất cả / nháp / hàng đợi / lỗi]
  Posts --> Preview[Xem trước bài]
  Home --> Channel[Chi tiết kênh]
  Home -->|Bình luận chưa trả lời| Inbox
  Notification[Thông báo có commentId] --> Inbox
  OAuth[Callback trình duyệt] --> Channel
```

### E2. Tạo và duyệt

```mermaid
flowchart TD
  Brief[Thông tin 1/2] --> Validate{Brief hợp lệ?}
  Validate -->|Không| Error[Lỗi cạnh trường nhập]
  Validate -->|Có| Working[Đang soạn: stream và tiến độ thực]
  Working -->|Hủy có xác nhận| Brief
  Working -->|Lỗi một kênh| Partial[Giữ phần đã xong / retry kênh lỗi]
  Partial --> Review[Xem trước và duyệt 2/2]
  Working -->|Xong| Review
  Review --> Edit[Sửa / viết lại / hook / chọn ảnh]
  Edit -->|Đặt approval=false| Review
  Review --> Draft[Lưu nháp]
  Review --> Publish[Đăng bài]
  Review -->|Back, giữ dữ liệu hoặc lưu nháp| Brief
```

### E3. Xuất bản

```mermaid
flowchart TD
  Start[Đăng bài] --> Method[Chọn phương thức và kênh đích]
  Method --> Preflight{Nội dung và ảnh hợp lệ cho các kênh này?}
  Preflight -->|Không| Fix[Hiện lý do và quay về bản đang sửa]
  Preflight -->|Có| Confirm{Duyệt đúng bản và phương thức đã chọn?}
  Confirm -->|Hủy| Review[Giữ bản đang sửa]
  Confirm -->|Đồng ý| Route{Phương thức đã duyệt}
  Route -->|Đăng qua hàng đợi| Queue[Lưu bản đã duyệt và xếp việc theo bài]
  Queue --> Worker[Chờ có mạng và đăng từng kênh]
  Worker --> Result[Kết quả từng kênh]
  Route -->|API riêng Facebook hoặc Threads| Direct[Gọi API của kênh đã duyệt]
  Direct --> Result
  Route -->|Mở ứng dụng hoặc chia sẻ| Share[Mở đích đã chọn]
  Share --> Handoff[Ghi bàn giao khi mở được đích]
  Result --> URL[Mở bài gốc nếu có URL]
```

### E4. Quản lý bình luận

```mermaid
flowchart TD
  List[Inbox và ba bộ lọc] --> Detail[Chi tiết bình luận]
  Detail --> Policy{CommentSafetyPolicy}
  Policy -->|An toàn| Suggest[Gợi ý → sửa hoặc nhập tay → gửi]
  Policy -->|Cần xem xét| Manual[Cảnh báo → xem nháp thủ công khi cho phép]
  Policy -->|Spam / PII / chưa chắc chắn| Block[Chặn tự động; hành động thủ công theo policy]
  Auto[Người dùng bật chế độ tự động] --> Eligible{Khen ngợi / FAQ và đủ điều kiện?}
  Eligible -->|Có| ExistingBot[Batch/worker hiện có]
  Eligible -->|Không| Block
```

### E5. Cài đặt

```mermaid
flowchart TD
  S[Cài đặt: mục và trạng thái tóm tắt] --> Lang[Ngôn ngữ VI/EN]
  S --> Social[Tài khoản xã hội → OAuth/token/chi tiết]
  S --> Provider[Provider → key che → 3 model]
  Provider --> Check[Kiểm tra catalog/key]
  Provider --> Activate[Kết nối và lưu cấu hình đã xác minh]
  S --> Usage[Usage: ngày / tháng / tổng / request]
  S --> Logs[Nhật ký hoạt động → chi tiết bước]
  S --> Advanced[Thử nghiệm / nâng cao]
```

### E6. Offline và retry

```mermaid
flowchart TD
  Offline[Mất mạng] --> Cache[Xem dữ liệu và ảnh đã lưu]
  Offline --> Approved{Bài đã được duyệt đăng?}
  Approved -->|Có| Pending[PENDING_QUEUE trong DB]
  Approved -->|Chưa| Draft[Giữ nháp, không xếp hàng đăng]
  Pending --> Worker[WorkManager chờ kết nối]
  Worker --> Guard[Idempotency và trạng thái từng kênh]
  Guard --> Success[Đã đăng + lưu URL]
  Guard --> Retry[Lỗi mạng/rate limit: retry theo logic hiện có]
  Guard --> Reconnect[Lỗi quyền/token: báo kết nối lại]
```

### E7. Quy tắc state và Back

- Giữ ID nav để không phá notification/deep link. Tách active tab khỏi trang con; Back đóng modal → pop trang con → xử lý editor → về Home → thoát.
- Tab dùng show/hide với `setMaxLifecycle`: tab hiện RESUMED, tab ẩn STARTED; không giữ nhiều tab RESUMED. Không gọi transaction sau `isStateSaved()`; trì hoãn route đến `onResume` khi cần.
- Khi rời pipeline: chuyển tab không âm thầm hủy hoặc làm mất stream; Back/Hủy có xác nhận. Không cho tác vụ A ghi callback sang bài B.
- Dùng một UI view state cho brief, processing, review; nếu giữ số bước nội bộ cũ thì mapping `1→1/2`, `2→Đang soạn`, `3→2/2`. Không đổi serialized state cũ thiếu tương thích.
- Editor lưu current Post, selected platform, selected image, editor selection, dirty flag; form cấu hình API giữ draft trong RAM/ViewModel, không ghi key rõ vào Bundle/log/screenshot fixture.
- Rời editor có thay đổi: Giữ lại/Lưu nháp/Bỏ thay đổi với ý nghĩa rõ. “Bỏ” không xóa bài gốc đang lưu. Recreate khôi phục working copy và listener bằng Fragment Result hoặc đăng ký lại theo tag.
- Với process death: khôi phục draft/brief; tác vụ mạng đang chạy được báo đã gián đoạn và có Retry. Không hiển thị loading vô hạn hay tự đăng lại.

## F. File-level Implementation Plan

### F1. Tài nguyên dùng chung — làm trước các màn hình

**Sửa:**

- `res/values/colors.xml`: áp palette đo được; giữ alias semantic cũ cần dùng.
- `res/values/themes.xml`, `res/values-night/themes.xml`: đồng bộ Material, typography, status/nav bars, dialog, không force-dark ảnh.
- `res/values/strings.xml`, `res/values-en/strings.xml`: đổi thuật ngữ, thêm strings cho route/state/form mới; không thay dữ liệu nội dung người dùng.
- `res/color/bottom_nav_color.xml`, `chip_bg_selector.xml`, `chip_text_selector.xml`: selected/pressed/disabled/focus đồng bộ.
- `res/drawable/bg_soft_input.xml`, `bg_provider_tab_selector.xml`, `bg_badge_rounded.xml`, `bg_image_placeholder.xml`: nền phẳng/viền; placeholder chỉ là trạng thái trống, không phải ảnh đã tạo.

**Tạo:** `res/values/dimens.xml`, `res/values/styles.xml`, `res/values-night/colors.xml`; các drawable `bg_surface_outlined.xml`, `bg_segmented_control.xml`, `bg_segment_selected.xml`, `bg_avatar_initial.xml`, `bg_status_neutral.xml`, `bg_image_dropzone.xml`; selector màu mới chỉ khi resource hiện tại không đáp ứng.

**Dừng dùng và chỉ xóa khi không còn reference:** `bg_hero_ocean`, `bg_center_plus_fab`, `bg_pill_gradient`, `bg_soft_underline`, `bg_qa_blue/teal/amber/stone`, `ic_sparkles`. Không sửa/xóa các mipmap, `ic_launcher*`, `drawable-nodpi/socialai_launcher_artwork.png` hoặc logo nền tảng.

### F2. Khung điều hướng và state

**Sửa `MainActivity.java`, `activity_main.xml`, `menu/bottom_nav_menu.xml`:**

- Bỏ view/handler `fabCenterCreate`; đổi menu theo thứ tự mới; cả năm mục hiển thị nhãn chữ từ resource và có trạng thái chọn. Giữ `fragmentContainer`, `bottomNavigation`, `main`.
- Route Settings detail/Posts bằng child FragmentManager trong từng tab; tránh thêm Navigation dependency.
- Tạo `ui/navigation/TabRoute.java` cho tên tab/route và `ui/navigation/BackNavigationPolicy.java` cho quyết định Back; không tạo framework navigation tổng quát.
- UI state dùng AndroidX ViewModel đã có; tạo `ui/create/CreatePostViewModel.java` giữ brief/Post/runId và state. Không giữ Activity/ViewBinding trong ViewModel. Bundle chỉ dữ liệu người dùng an toàn, không key/token.
- Xử lý system bar/IME inset đúng một chủ sở hữu; không cộng gesture inset hai lần vào nav. Chỉ ẩn/nav-resize khi IME theo chính sách nhất quán.

### F3. Home, danh sách bài và dữ liệu kênh

**Sửa:** `HomeFragment.java`, `PostAdapter.java`, `fragment_home.xml`, `item_post_card.xml`.

- Giữ ID `cardFbChannel`, `cardThreadsChannel`, `tvFbStatus`, `tvThreadsStatus`, `rvRecentPosts`, `tvViewAll`; sửa binding/consumer khi bỏ `qa*`, hero và FAB, không để view ẩn làm đường truy cập duy nhất.
- Thêm `btnCreatePost`, `rowDrafts`, `rowPendingComments`, `rowPublishQueue`, `tvGreeting`, `tvTodayOverview`, `tvHomeSyncTime` theo bố cục mới. Dùng ngày/tháng/giờ của thiết bị và locale.
- `tvViewAll` mở danh sách, không gọi sync; refresh analytics có entry riêng đúng nhãn. Counter và query list dùng chung predicate.
- `PostsFragment.java` + `fragment_posts.xml`: ALL/DRAFT/PENDING/FAILED từ `repository.getPosts()`, giữ thứ tự mới nhất. Dùng PostAdapter chung và saved filter/scroll; không thêm table.
- Đưa truy vấn/metrics batch khỏi bind item và main thread nếu cần. Không cache snapshot cũ mà không có cơ chế refresh.
- Tạo `ui/common/ChannelConnectionUiState.java` + mapper cho Home/Settings/ChannelDetail từ credential/verification/expiry/capability hiện có; mapper không gọi mạng khi bind.
- `MockDataRepository.java`: bỏ thao tác ghi seed vào SQLite khi khởi tạo và khi đọc danh sách account, kể cả khi Demo bật; giữ API gateway và bản ghi cũ. Bổ sung test DB sạch/DB cũ. Không đổi database version/schema.

### F4. Tạo, preview và ảnh

**Sửa:** `CreatePostFragment.java`, `fragment_create_post.xml`, `PreviewDialogFragment.java`, `dialog_preview.xml`, `WebImageChoices.java`.

- Giữ ID và handlers `etTopic`, `chipGroupTone`, `chipGroupGoal`, `chipGroupAudience`, `chipGroupLanguage`, `cbFacebook`, `cbThreads`, `btnStartGenerate`, `btnCancelPipeline`, `tvLiveStreamOutput`, `pbPipeline`, `btnOpenAgentLogs` khi còn cùng ý nghĩa.
- Step labels được thay bằng header 1/2 và 2/2; không cần giữ view cũ 0dp chỉ để giả tương thích. Cập nhật toàn bộ binding và test consumer cùng commit.
- Review giữ `etReviewContent`, `tabPlatformReview`, `tvCharCounter`, `btnRetryCurrentChannel`, các `btnRewrite*`, `btnUndoRewrite`, `webImageChoices`, `ivReviewImagePreview`, `btnSaveDraft`, `btnPublishNow`.
- Preview giữ các ID hiện có theo layout của chính nó, không ép rename thành ID Create. Tái sử dụng style và tạo `ui/preview/ReviewUiBinder.java` chỉ cho render cảnh báo/counter/ảnh/toolbar; không chuyển business logic sang một editor mới cùng lúc.
- Tái sử dụng luồng `generateHookOptions` của Preview cho cả trang 2/2 và editor fullscreen từ Home. Mỗi lần mở chỉ có một bản đang sửa theo bài và kênh. Chọn một trong ba hook, hoàn tác, xoay màn hình và lưu đều tác động đúng bản đó. Chỉ bỏ `btnOpenPreviewDialog` khi trang 2/2 đã có đủ các thao tác. Bài đã đăng/bàn giao mở ở chế độ chỉ đọc.
- Vẫn tối đa 3 ảnh, `FIT_CENTER`, `adjustViewBounds`, cap chiều cao khi thích hợp; ảnh dọc/ngang không bị crop. Source, creator, license có dữ liệu thì hiện link đúng; không đổi `image_url`, options JSON hoặc file cache khi chỉ xem.
- Trong lúc tìm ảnh khóa chọn/bỏ/thay ảnh theo request; callback có runId và view lifecycle. Việc load bitmap hoàn tất không được mở khóa một request tìm ảnh còn chạy.
- UI callback của rewrite/hook/pipeline kiểm tra lại identity ngay lúc chạy trên main thread. Tác vụ cũ không được hồi sinh khi run mới reset cờ cancel.
- `AIAgentOrchestrator.streamLocalDraft()` hiện phát lại từng từ của bản Demo hoặc fallback. Trả toàn bộ bản cục bộ một lần, ghi rõ nguồn và cho thử lại khi provider lỗi. Phần trả lời SSE thật vẫn cập nhật theo chunk, API không stream trả kết quả một lần. Giữ song song tạo bài và tìm ảnh.
- Nếu thiếu API dọn executor khi đóng editor, bổ sung `close/shutdown` tối thiểu trong orchestrator và test lifecycle riêng; không đổi prompt, model fallback, thứ tự pipeline, image service hoặc logic usage.

### F5. Xuất bản và toàn bộ dialog liên quan

**Sửa đầy đủ:** `dialog_publish_options.xml`, `dialog_meta_graph_publish.xml`, `dialog_threads_publish.xml`, `dialog_publish_success.xml`, `dialog_action_sheet.xml`, `AppDialogHelper.java`, các handler Create/Home.

- Từ Create và Home, chọn phương thức và đích trước khi duyệt. Hiện đúng nội dung của từng kênh, ảnh và nơi sẽ gửi. Nếu đổi dữ liệu, quay lại bước duyệt. Hủy ở đây phải tạo 0 job, 0 lời gọi API và 0 intent chia sẻ. Gọi `PostReviewPolicy` tại bước gửi với quyết định duyệt thật. Luồng API thủ công chỉ gửi nội dung của kênh đã chọn.
- `Post.isUserApproved()` chỉ tồn tại trong RAM. Với đường đăng nền, ghi nội dung, ảnh, các kênh, `PENDING_QUEUE` và khóa idempotency ổn định cùng một lần ghi DB sau khi duyệt, rồi mới enqueue. Khôi phục các hàng còn chờ khi app mở lại nếu bị dừng sau lần ghi. Bản đang chờ đăng chỉ đọc. Muốn sửa, tạo nháp riêng và duyệt lại. Worker chỉ xử lý trạng thái đang chờ hoặc lần đang đăng cần phục hồi có khóa khớp. Với hàng cũ đã chờ nhưng thiếu khóa, ghi khóa một lần trước khi xếp lại. Job cũ sai khóa, trỏ nháp hoặc trỏ bài đã kết thúc phải dừng an toàn.
- Hiện nhánh offline xếp cả job theo bài và job quét toàn bộ. Chỉ job `publish_post_<postId>` được gọi publisher. Job quét cũ còn trong WorkManager chỉ tìm bài đủ điều kiện và xếp việc theo cùng tên với `KEEP`. Home/Create theo dõi công việc thực qua `getWorkInfosForUniqueWorkLiveData` và trạng thái DB của đúng bài/lần duyệt. Bỏ qua lịch sử cũ, kết thúc loading khi job hoàn tất, hủy hoặc lỗi. UUID của request mới có thể bị `KEEP` bỏ qua.
- Chỉ ghi bàn giao khi mở được ứng dụng hoặc trình chia sẻ. Nếu người dùng quay về, kết quả đăng tại mạng xã hội vẫn chưa xác minh. Khi mất phản hồi sau khi gửi API, giữ trạng thái chưa rõ và yêu cầu kiểm tra trước khi gửi lại nếu nhà cung cấp thiếu cơ chế chống trùng từ xa.
- Đăng Page qua worker hiện đọc `getFacebookToken()`, còn form API đọc `getFacebookPageToken()`. Dùng cùng cách lấy token Page cho cùng đích. Ca nghiệm thu dùng riêng Page token đã lưu, để trống OAuth token và xác nhận fake publisher nhận đúng credential. [PostPublisherWorker](../../app/src/main/java/com/tuankiet/myapplication/worker/PostPublisherWorker.java) · [SecurePreferenceManager](../../app/src/main/java/com/tuankiet/myapplication/data/SecurePreferenceManager.java)
- Rà ID `cardOptFacebookApi`, `cardOptThreadsApi`, `cardOptOpenFacebook`, `cardOptOpenThreads`, `btnOptShareSystem`; tên hiển thị giải thích rõ cách bàn giao.
- Giữ form ID/token thủ công nếu đang có người dùng sử dụng; thu gọn mặc định, che token, không tự động kết nối/lưu khi người dùng chưa bấm.
- Kết quả hiển thị từng kênh và error message; CTA retry chỉ kênh chưa đăng, URL chỉ khi có; không xóa draft/ảnh hoặc reset form trước khi xử lý xong callback.
- `btnPublishMetaApi`, `btnShareToRealApp` cũ được chuyển vào menu phương thức; cập nhật Java/test chứ không chỉ ẩn nút.

### F6. Inbox và reply

**Sửa:** `InboxFragment.java`, `CommentAdapter.java`, `fragment_inbox.xml`, `item_comment_card.xml`, `dialog_reply_comment.xml`.

- Giữ ID `tabFilterAll/Facebook/Threads`, `tabStatusAll/Unanswered/Answered`, `layoutPostFilter`, `tvClearPostFilter`, `swipeRefreshLayout`, auto-reply switch và batch action hiện có.
- Cho `tvAuthorAvatar` kích thước hiển thị phù hợp; initials lấy từ tên Unicode, không avatar giả. `tvConfidenceMeta` chuyển thông tin sang detail; category/risk trên list chỉ một nhãn hữu ích, không badge chồng badge.
- Giữ toàn bộ `CommentSafetyPolicy` và `InboxFilterHelper`; vẫn lưu category/confidence/risk để policy quyết định dù list không hiện phần trăm.
- `CommentSyncWorker.doWork()` hiện chuyển sang `runDemoSyncWithAiPipeline()` khi thiếu token và có thể ghi bình luận mẫu vào DB. Thay nhánh này bằng kết quả đồng bộ 0 bình luận và trạng thái chưa kết nối. Không gọi LLM, gửi phản hồi hoặc ghi fixture từ worker này khi thiếu credential. Với kênh có credential, giữ luồng đồng bộ thật và chính sách duyệt phản hồi hiện có.
- Trong detail giữ `etReplyInput`, `btnApplySuggestion`, `btnRegenerateSuggestion`, `btnRequestManualDraft`, `btnSendReply`, `btnAddExtraReply`; form tự nới theo keyboard, có draft theo commentId khi recreate.
- Migrate sheet nhập dài sang BottomSheetDialogFragment để lưu state/lifecycle; tạo `ui/inbox/CommentDetailSheet.java`, callback về Inbox bằng Fragment Result. Không thay endpoint gửi hay tự động duyệt.
- Filter chọn bài dùng dialog Material cùng style; không cần màn mới. Empty phân biệt “chưa có bình luận” với “không có kết quả bộ lọc”.

### F7. Analytics và custom view

**Sửa:** `AnalyticsFragment.java`, `fragment_analytics.xml`, `CustomAnalyticsChartView.java`, `HeroSparklineView.java`.

- Giữ contract `setData(List<DayMetric>)`; thêm mode/metric label cho engagement/follower để cùng view không đánh đồng đơn vị.
- Engagement = các tổng đã ghi nhận theo ngày, hiển thị là snapshot khi nguồn cumulative; không gắn nhãn “tương tác mới mỗi ngày” nếu chưa tính delta đúng. Tăng trưởng tuần dùng hàm observed growth hiện có và nhãn giải thích phù hợp, không tự lấy tổng cột làm growth.
- Vẽ cột có giá trị; ngày không biết bỏ cột/hiện chưa đo, số 0 có nhãn 0. Không tạo giá trị để đủ 7 cột. Một kênh thiếu đo phải ghi “dữ liệu một phần”.
- KPI tổng dùng số mẫu của `getChannelTotals()` cho từng kênh. Không có bản ghi thì hiện “Chưa có dữ liệu”; có bản ghi với tổng bằng 0 thì hiện `0`. Ghi rõ phạm vi tổng bài đã đo và phạm vi biểu đồ 7 ngày. Chỉ tính biến động của kênh khi đủ hai mốc thời gian so sánh được.
- Chạm cột chọn ngày, hiện ngày + tổng + breakdown hai kênh + đơn vị. TalkBack có danh sách giá trị tương đương, không buộc đọc canvas.
- `HeroSparklineView` bỏ khỏi Home nếu mẫu không cần; nếu tái dùng thì sửa xử lý missing/zero và màu semantic. Không dùng đường trắng/mức sàn 0.08 làm dữ liệu thật.
- `tvErFormula` chuyển vào info sheet với công thức hiện có; không đổi denominator hoặc biểu diễn ER thiếu dữ liệu thành 0%.
- Không mở rộng query sang 30 ngày trong scope. Không đổi schema, polling worker hay API metrics để có chart giống ảnh.

### F8. Settings, API, usage và log

**Sửa:** `SettingsFragment.java`, `fragment_settings.xml`, `ApiSettingsController.java`, `ChannelDetailDialogFragment.java`, `dialog_channel_detail.xml`, các class/layout log.

**Tạo các trang con** trong `ui/settings/` và layout cùng tên snake_case:

| Java mới | XML mới | Trách nhiệm và ID cần chuyển |
|---|---|---|
| `LanguageSettingsFragment.java` | `fragment_language_settings.xml` | `rgLanguage`, `rbVi`, `rbEn`; locale áp dụng ngay, giữ route sau recreate |
| `SocialAccountsFragment.java` | `fragment_social_accounts.xml` | OAuth buttons, token fields, save/refresh/disconnect hai kênh; không mất capabilities |
| `ApiConfigurationFragment.java` | `fragment_api_configuration.xml` | `rgProvider`, `etApiKey`, 3 `spnModel*`, `tvApiKeyStatus`, check/save/get-key |
| `UsageFragment.java` | `fragment_usage.xml` | `tvTodayTokens`, `tvMonthTokens`, `tvTotalTokens`, `tvTotalCost`, `tvRecentUsage`; status và đơn vị chính xác |
| `AdvancedSettingsFragment.java` | `fragment_advanced_settings.xml` | `switchDemoMode`, thao tác reset hiện có với mô tả rõ tác động; không thêm nút budget/failover rỗng |

- `fragment_settings.xml` trở thành index và child container. Mọi trang con có header Back và cùng style; selected Settings tab không đổi khi mở detail.
- Tạo `ApiSettingsViews.java` làm hợp đồng các view API, hoặc constructor typed binding riêng của trang API; chọn typed binding nếu chỉ có một host. Cập nhật controller khỏi `FragmentSettingsBinding`, và callback `refreshUsage()` khỏi ép kiểu SettingsFragment sang callback do host cung cấp.
- `getFacebookPageToken()` có thể trả về token OAuth dự phòng. Resolver cần phân biệt token Page đã lưu riêng với trường hợp dùng lại OAuth, thông qua metadata của credential. Khi chỉ biết token đã lưu, dùng nhãn “Đã lưu”.
- Công tắc Demo điều khiển nguồn soạn bài. Bật dùng bản cục bộ. Khi tắt, mở trang API để kiểm tra và lưu cấu hình. Đóng trang giữa chừng giữ nguyên chế độ hiệu lực. Kiểm tra quyền đăng và trả lời độc lập theo trạng thái kết nối từng mạng xã hội.
- Key đang nhập chỉ nằm trong RAM cho provider hiện tại khi xoay màn hình. Bỏ phần sửa chưa lưu khi đổi provider hoặc process bị hủy. Tắt lưu state tự động của ô key/token, kể cả form đăng thủ công. Khi khôi phục màn hình chỉ nạp lại credential đã lưu qua kho mã hóa.
- Ba selector model hiện cùng trang. Giữ catalog lọc theo provider, draft/verified/active tách biệt, key che khi đổi provider. Không nạp lại default model đã bị catalog loại bỏ.
- Tìm ảnh ngay bằng nguyên văn topic khi bắt đầu soạn. Ưu tiên bản dịch tiếng Anh đã kèm trong phản hồi dàn ý. Chỉ gọi model “Dịch từ khóa tìm ảnh” khi cần tiếng Anh và chưa có bản dịch. Ca kiểm thử đếm 0 lần gọi dịch riêng nếu đã có bản dịch dùng được. [AIAgentOrchestrator](../../app/src/main/java/com/tuankiet/myapplication/agent/AIAgentOrchestrator.java)
- Usage trình bày ba nhóm: token API ghi nhận; phí API báo; ước tính khi không có phí API. Unknown đếm riêng. API trả $0 và estimate $0 là hai nguồn khác nhau. Không làm tròn che mất phí nhỏ.
- Mở `AgentLogsBottomSheet` từ Settings và Create. Nên chuyển owner sang DialogFragment hoặc bảo đảm lifecycle/reattach, không cho mở trùng. Log bước là chi tiết kỹ thuật; tổng phí request dựa usage ledger, không cộng double với step log.
- `AgentLogAdapter` không fallback model `gemini-3.1-flash-lite` khi model null; hiển thị chưa ghi nhận. Không cộng sentinel âm thành total cost; log unknown có nhãn. `item_agent_log.xml` giữ expanded state theo ID.
- Xóa log và reset bộ đếm phải mô tả đúng bảng/giá trị đang tác động. Không được gọi “xóa hóa đơn API”; không xóa usage ledger nếu hành động chỉ reset counter cũ.

### F9. Giới hạn thay đổi nghiệp vụ

- `DatabaseHelper` schema/version/migration; `Post`, `CommentItem`, `WebImageOption` serialization; file `files/web_images` và encryption format.
- `OAuthManager` OAuth/endpoints/token refresh; `SecurePreferenceManager` key names, lưu mã hóa và semantics xác minh. Chỉ thêm read accessor metadata tối thiểu nếu resolver thiếu thông tin; không đổi định dạng token.
- Giữ endpoint của `RealSocialPublisher`, chu kỳ sync và cách lấy số liệu của `AnalyticsSyncWorker`. `PostPublisherWorker` thay đổi cách nhận và theo dõi công việc như F5. `CommentSyncWorker` thay nhánh thiếu credential như F6. Giữ cơ chế backoff và đánh dấu kết quả cho từng kênh.
- `PostReviewPolicy`, `CommentSafetyPolicy`: toàn bộ gate/counter/safety rule. Đổi wording trên UI không đổi điều kiện.
- Prompt, LLM model catalog/pricing, `ApiConnectionService`, `LlmUsageInterceptor`, ảnh web/downloader/search và fallback service giữ contract. Chỉ style UI; ảnh template thực là nội dung người dùng, không được tùy tiện bỏ fallback vì nó có màu.
- `AndroidManifest.xml` giữ deep link/permission/export rules. Chỉ sửa cấu hình UI nếu có lý do, không mở component để dễ test.

### F10. Test cần cập nhật/tạo

- Cập nhật `ApiSettingsUiTest` theo host/binding mới; giữ cả bốn kịch bản catalog/model/draft/unchanged callbacks.
- Cập nhật `ReviewStateRegressionTest` và `WebImageChoicesTest` theo header hai bước/fullscreen; giữ test ảnh dọc/ngang, pending search lock, recreate text/image/platform, preview result reattach và legacy attachment.
- Sửa helper chờ ảnh: đợi đúng request/URI/bitmap mới + layout ổn định, không chấp nhận drawable cũ ngay sau click thumbnail.
- Cập nhật `F789AcceptanceTest` khi usage tách route; giữ kiểm tra ER, unknown, chi phí và offline VI/EN.
- Tạo `NavigationStateTest`, `CreateReviewJourneyTest`, `SettingsRoutesTest`, `InboxReplyStateTest`, `RedesignVisualStateTest` trong androidTest; dùng fake publisher/LLM và dữ liệu fixture đã cô lập.
- Tạo unit test cho mapping hai bước/Back, mapper connection độc lập Page token, recent/filter counters, mapping unknown/zero, chart selection/value formatter và log unknown cost/model. Không viết test chỉ lặp lại màu hoặc XML implementation.
- Giữ và chạy các test domain/storage đang có: review/safety policy, queue/idempotency, API configuration/storage, F789Storage, ThreadsPublicationStorage, WebImageDraft, usage/pricing và image query/parallelism. Không thay assertion nghiệp vụ chỉ để UI mới pass.

## G. Implementation Roadmap — một đợt triển khai đầy đủ

| Thứ tự | Công việc và phụ thuộc | Điều kiện chuyển bước |
|---|---|---|
| 0 | Liên kết Issue/assignee; ghi baseline branch/SHA, build/test; fixture screenshots bổ sung, hash logo và dữ liệu kiểm thử | Phân biệt lỗi baseline/PR73 với lỗi redesign; backup dữ liệu test, không chứa key |
| 1 | Design tokens/theme/light-night/component/strings | Các component mẫu đạt contrast/touch/font; app còn build |
| 2 | Navigation + state + Back + routes con | Năm tab đúng thứ tự, deep link và recreate ổn, bỏ FAB không mất entry Tạo |
| 3 | Home + Posts + connection resolver + tách fixture khỏi DB | DB mới không dữ liệu giả, DB cũ giữ nguyên; counters/list khớp |
| 4 | Create hai bước + processing + preview fullscreen + ảnh/rewrite/hook | Các regression review/image/cancel pass; SSE thật và bản trả một lần hiển thị đúng, tìm ảnh vẫn chạy song song |
| 5 | Phương thức/kênh → duyệt → worker theo bài hoặc bàn giao, kèm kết quả từng kênh | Fake publisher chứng minh không gửi trước duyệt, không double publish và partial đúng |
| 6 | Inbox/list/filter + detail/reply + controlled auto reply | Safety/filter/state regression pass; không gửi thật |
| 7 | Analytics + chart touch/accessibility/unknown | Snapshot/zero/missing/partial/ER và offline đúng nguồn |
| 8 | Settings index + 5 trang con + API/usage/log/Demo + channel detail | Provider draft và model selectors còn đủ; usage/log không số giả |
| 9 | Rà toàn bộ XML/Java dựng động, VI/EN, night, empty/error/loading/offline/permission | Không còn màn phụ theo style cũ hoặc chức năng mất đường truy cập |
| 10 | Full build/unit/instrumentation + visual QA + sửa regression + ảnh nghiệm thu toàn bộ | Hoàn thành DoD; báo cáo phần môi trường không chạy được, không tuyên bố pass giả |

Chia commit theo nhóm phụ thuộc có thể build/review, không cần người dùng duyệt từng nhóm. Chưa push/PR cho đến khi có yêu cầu phù hợp của người dùng. Không merge vào main khi chưa đủ review theo hợp đồng.

## H. Testing và Visual QA

### H1. Baseline và mức kiểm thử

- Build debug main đã thành công ở lần chụp ảnh trước. Kế hoạch hiện tại không thay source và không tuyên bố đã chạy lại test redesign.
- Khi triển khai: `assembleDebug`, `testDebugUnitTest`, `assembleDebugAndroidTest`, `lintDebug`; chạy `connectedDebugAndroidTest` hoặc instrumentation theo lớp trên emulator đang mở khóa.
- Nếu Gradle/JUnit môi trường Windows cần workaround classpath, ghi lệnh/dependency và kết quả riêng; không coi lỗi môi trường là pass.
- Bộ thường ngày không gọi API thật, không bấm đăng/gửi bình luận thật, không bật worker fixture có token thật. Live ảnh/LLM là opt-in riêng, không làm điều kiện duy nhất để UI pass.
- Chạy test trên emulator/profile riêng với publisher và LLM giả, fixture có nguồn rõ và không cài token mạng xã hội thật. Riêng việc bật Demo chưa đủ để cô lập tác vụ nền. Trong suốt kiểm thử, không đưa fixture vào DB người dùng. Không xóa app data, credential hoặc ảnh gốc sau test.

### H2. Ma trận responsive và accessibility

| Trục | Phạm vi bắt buộc |
|---|---|
| Width | 320, 360, 390, 411dp; thêm tablet khoảng 600–840dp |
| Font scale | 100%, 130%, 150% |
| Locale/theme | VI/EN × light/dark |
| Nội dung | Topic/body dài, tên Page/author dài, token/key dài nhưng che, 0/1/3 ảnh, ảnh dọc/ngang |
| System UI | Gesture và điều hướng ba nút; IME; permission denied; keyboard suggestion/insets |
| State | Normal/loading/empty/error/offline/partial/retry/read-only/dirty/recreated |
| Accessibility | TalkBack focus order/heading/contentDescription; touch ≥48dp; contrast text ≥4.5:1, text lớn ≥3:1 |

Chạy luồng chính qua các width/font; chạy smoke mọi trang ở VI/EN light/dark. Chụp đầy đủ baseline so sánh ở 390dp/font100/light; chụp toàn bộ màn hình ở cấu hình hẹp/font150 để kiểm tra tràn/cắt. Với tablet dùng content max-width khoảng 720dp, không kéo editor thành cột chữ quá dài, không tạo dashboard nghiệp vụ mới.

### H3. Kịch bản regression bắt buộc

1. DB sạch + Demo tắt → Home/Inbox/Analytics trống đúng, không Page/username/follower/comment giả.
2. DB cũ → nháp, bình luận, URL, ảnh và cấu hình còn; dữ liệu chưa rõ provenance không bị xóa/đổi thành API-confirmed.
3. Brief đủ các option → đổi tab → Back → rotation → vẫn giữ. Không chặn người dùng đọc dữ liệu offline.
4. Pipeline → hủy giữa stream/tìm ảnh; worker xong nhưng callback UI còn chờ; tác vụ mới sau hủy; callback cũ không ghi vào view mới.
5. Một kênh lỗi → giữ nội dung kênh tốt → retry riêng; không duplicate request đăng hoặc reset idempotency.
6. Review edit selection/full text, đổi tab kênh, undo, chọn ba hook, đổi ảnh → approval bị xóa đúng; Threads vượt 500 chặn theo policy.
7. Ảnh 600×1000 và 1000×500 → Create/Preview fullscreen; đúng URI, FIT_CENTER, metadata; search pending không mở khóa từ bitmap callback.
8. Chưa duyệt → publisher không được gọi; duyệt rồi double tap → một job; offline → queue; resume worker fake → status/URL đúng; handed-off không thành published.
9. Inbox filter kênh+bài+status giao nhau; click notification đúng ID; đổi locale/recreate giữ filter/draft reply.
10. Negative/PII/spam/low-confidence → không auto send, không hiện gợi ý nguy hiểm mặc định; FAQ/khen đủ điều kiện mới theo controlled policy.
11. API: hai key provider độc lập; catalog loại model cũ; draft không kích hoạt trước save; callback đổi provider/đóng màn không ghi nhầm trạng thái.
12. Connection: OAuth hết hạn + Page credential độc lập; revoked/unverified/missing permission; Home/Settings/Detail hiển thị cùng trạng thái.
13. Usage: API fee=0, unknown fee, estimate nhỏ, request thiếu tokens, canceled request có usage; không sentinel âm/tổng trùng/làm tròn thành miễn phí.
14. Chart: unknown vs 0, một kênh thiếu, một mẫu/no comparison, counter giảm, chọn cột và TalkBack value; không bịa phần trăm/30 ngày.
15. Back/system recreate ở preview, detail, API loading, share-return, kết quả publish; không dialog trùng hoặc loading treo.
16. DB sạch, bật/tắt Demo, thiếu token cả hai kênh → mở Home, đọc accounts và chạy `CommentSyncWorker` thủ công lẫn nền. Số lần ghi fixture, gọi LLM và gửi bình luận từ worker đều bằng 0. Khi chỉ một kênh kết nối, sync đúng kênh đó.
17. Queue với fake publisher → hủy duyệt, nhấn hai lần, quét cũ chạy cùng job theo bài, dừng app giữa ghi DB và enqueue, `KEEP` giữ job có sẵn, mở lại từ Home/Create. Kiểm tra số lần gửi từng kênh, spinner kết thúc và URL đúng. Kiểm tra job trỏ nháp, khóa cũ, hàng chờ thiếu khóa và kênh đã đăng trong lần trước.
18. Provider giả lần lượt trả SSE, trả trọn bản và lỗi phải dùng fallback. Chỉ SSE phát nhiều phần. Hủy rồi tạo bài mới trong khi tìm ảnh vẫn chạy phải giữ ảnh và nội dung của đúng lần tạo.
19. Từ cả Create và Home, chọn một trong ba hook rồi hoàn tác và xoay máy. Từ Settings, đổi provider giữa lúc đang nhập key, hủy tắt Demo và giả lập process death. Kiểm tra nguồn soạn đang dùng và xác nhận Bundle không chứa key/token.

### H4. Screenshot manifest nghiệm thu

Lưu dưới `artifacts/redesign/<sha>/<locale>-<theme>-<width>-<font>/`, kèm manifest nguồn fixture, device/API, route/state và timestamp. Không chụp key/token rõ. Bộ ảnh phải có:

- Home: đủ dữ liệu/empty/offline, phần cuộn; Posts: all/draft/queue/error.
- Brief expanded/collapsed; đang soạn/partial/error/cancel confirm; review hai kênh, ảnh dọc/ngang/no image/loading/three options; hook/undo/warning/read-only.
- Publish method/confirm/manual credential/loading/partial/success/error/queued/handed-off bằng fake, không gọi mạng xã hội thật.
- Inbox: các filter/empty/normal; detail chưa trả lời/đã trả lời/auto reply/negative/spam/PII/manual draft/keyboard.
- Analytics: đủ dữ liệu/partial/missing/zero/follower/ER unknown, chart selected và info.
- Settings index, language, social accounts, hai channel detail, API ba provider/model empty/loading/error/verified, usage reported/estimated/unknown, logs empty/expanded/delete confirm, Demo/nâng cao.
- Permission denied, common error/info/loading/confirm và VI/EN/night/font150.

So sánh với năm ảnh gốc ở content viewport tương đương; bỏ khác biệt status bar/gesture của OS khi đánh giá. Không lấy ngưỡng pixel toàn ảnh duy nhất vì font/device khác; so palette, thứ tự section, hierarchy, padding/radius, vị trí CTA và state trực quan. Mọi khác biệt nghiệp vụ với ảnh mẫu phải trỏ đến quyết định tại phần I.

## I. Risk Assessment và giới hạn có chủ đích

| Rủi ro/khác biệt | Quyết định và phòng ngừa |
|---|---|
| Hẹn giờ / badge Lên lịch trong ảnh | Không tạo nút Hẹn giờ vì chưa có publishAt/luồng scheduler tương ứng trong Post/queue; tách mở rộng ngoài redesign |
| Thêm ảnh/chọn thư viện trong ảnh | Đợt này giữ tìm ảnh web và ảnh gắn sẵn; không thêm picker cần permission/persistable URI mới chỉ để giống nhãn mẫu |
| Reach 142,5K, ER/% tăng trưởng minh họa | Không sao chép; dùng metric thực có nguồn, unavailable hiện chưa có dữ liệu; không gọi likes/comments là reach |
| 30 ngày/toàn thời gian | Chart hiện chỉ 7 ngày; không hiển thị control không hoạt động. Có thể mở rộng query trong task nghiệp vụ riêng sau này |
| Top bài / nhận định AI | Hiện top một bài và lời khuyên chung; không bịa top nhiều bài, phân tích nguyên nhân hoặc nguồn AI |
| F2 đề bài nói sinh ảnh, app đã chuyển tìm web | Ghi đúng là tìm ảnh; giữ fallback và nguồn, phản ánh khác biệt trong traceability, không dùng UI để che khác biệt |
| Tone mẫu không giống các tone thực | Giữ tone thật; dùng style segmented của mẫu, không thay prompt/semantics chỉ để giống chữ |
| Seed cũ thiếu provenance | Không xóa tự động, không heuristic theo tên; dừng seed vào DB; label nguồn chưa xác minh phù hợp |
| Tách Settings mất draft/verification/usage | Migrate controller và callback refreshUsage cùng host, test provider/config state trước và sau recreate |
| Gộp luồng đăng làm mất phương thức/chốt an toàn | Một entry UI, giữ handler/gate/idempotency; fake publisher đếm lời gọi và verify trước duyệt=0 |
| Editor/preview trùng state, callback sau cancel | Working copy, operation ID immutable, recheck trong Runnable UI; recreate listener/Fragment Result |
| Code PR73 chưa có trong main | Không giả định back/lifecycle đã fix; áp dụng thay đổi cần thiết có test, không cherry-pick toàn PR hoặc mang regression token/log vào |
| Dark/large font lệch mẫu | Light bám ảnh; dark dùng semantic đồng nhất. Ưu tiên đọc được/touch được hơn pixel tuyệt đối |
| UI đẹp nhưng làm chậm main thread | DB/cost computation ngoài bind và ngoài main khi đáng kể; không network trong render, không refresh liên tục khi chuyển tab |
| Phạm vi lớn dễ bỏ dialog động | Đối chiếu UI-01…24, toàn bộ 18 XML hiện tại và Java tạo view; không nghiệm thu chỉ năm tab |

**Rollback:** chia commit theo phụ thuộc, giữ schema và prefs format không đổi. Khi cần revert giao diện, revert commit redesign theo thứ tự ngược; không restore DB bằng bản cũ, không clear storage. Snapshot fixture chỉ cho môi trường test. Giữ ảnh baseline, manifest logo/ref và báo cáo thay đổi để so sánh. Không đưa dữ liệu/API key người dùng vào Git.

## J. Definition of Done

- [ ] Năm tab đúng thứ tự; bỏ FAB/gradient trang trí; logo/name giữ nguyên hash.
- [ ] Năm màn theo phong cách ảnh, toàn bộ dialog/trang con và Java dựng động theo cùng token.
- [ ] Hai bước Create hiển thị đúng; stream/progress/cancel/retry/log/hook/undo/ảnh/nguồn vẫn dùng được.
- [ ] Home recent giới hạn, Xem tất cả/Bản nháp/Bình luận/Hàng đợi có đích thật; không CTA giả.
- [ ] Settings index + các trang chi tiết đầy đủ; ba model task hiện rõ; provider draft/verified/active đúng.
- [ ] Fixture Demo chỉ đọc. Mở app hoặc chạy sync khi thiếu token tạo 0 bản ghi mẫu trong SQLite. DB cũ, nháp, file ảnh, URL, key và token được bảo toàn.
- [ ] Từng requirement [B] có kiểm tra F1–F9; khác biệt F2 ảnh và [N] chưa hỗ trợ được ghi đúng, không tự nhận hoàn thành.
- [ ] Khi hủy duyệt, số lần gọi publisher là 0. Khi nhấn hai lần hoặc cùng có job cũ và mới, fake publisher chỉ nhận một lần cho mỗi kênh thành công. Trạng thái chờ, lỗi, đăng thành công và bàn giao hiển thị đúng sau khi mở lại app.
- [ ] Controlled reply giữ nguyên safety; ẩn confidence khỏi list không làm mất policy.
- [ ] KPI/chart/ER/usage phân biệt zero, unknown, partial, estimate và reported; không phí âm/model giả.
- [ ] Không nút hẹn giờ/picker/filter thời gian hay dashboard nghiệp vụ không có logic hỗ trợ.
- [ ] Back, deep link, notification, tab restore, rotation, process recreation, callback muộn và keyboard đạt test.
- [ ] VI/EN, light/dark, 320/360/390/411dp và tablet, font 100/130/150% không cắt/chồng; TalkBack/contrast/touch đạt.
- [ ] Build debug, unit, lint và instrumentation phù hợp đạt; lỗi môi trường và baseline được báo riêng.
- [ ] Có screenshot manifest phủ các route/state tại H4, so với reference; không key/token lộ, không live publish/comment.
- [ ] Tài liệu route/mapping/test cập nhật; không file cũ mất consumer, không dead menu/ID hoặc chức năng mất entry.
- [ ] Người dùng test bản debug và cho phép bước push/PR khi đến giai đoạn đó; main không bị chỉnh trực tiếp.

**Theo dõi thực thi:** xem [tiến độ mới nhất](UI_REDESIGN_PROGRESS.md), [checkpoint lịch sử](UI_UX_REDESIGN_CHECKPOINT.md) và bộ ảnh trong artifacts/redesign/.
