# SocialAI Studio

Ứng dụng Android hỗ trợ soạn nội dung bằng AI, duyệt bài, xuất bản lên Facebook Page và Threads, quản lý bình luận và theo dõi số liệu đã đồng bộ.

Kho mã nguồn hiện tại: [ZanHopUS/social-ai-agent](https://github.com/ZanHopUS/social-ai-agent).

## Chức năng

- Soạn brief theo chủ đề, mục tiêu, độc giả, giọng văn, ngôn ngữ và kênh đích.
- Điều phối AI theo kênh, stream nội dung, hủy và thử lại; hỗ trợ Demo không cần key.
- Tìm ảnh web, lưu lựa chọn và nguồn ảnh cùng bản nháp; dùng template cục bộ khi không tìm được ảnh.
- Xem trước, sửa tay, viết lại, chọn hook và kiểm tra nội dung trước khi duyệt đăng.
- Đăng qua API, đưa vào hàng đợi ngoại tuyến hoặc bàn giao sang ứng dụng mạng xã hội; theo dõi trạng thái từng kênh.
- Hộp thư hợp nhất, lọc bình luận, gợi ý phản hồi và tự động trả lời có kiểm soát.
- Biểu đồ, số liệu từng kênh, báo cáo tuần, usage LLM và hạn mức ngân sách.
- Cài đặt một trang, giao diện Việt/Anh và xem lại dữ liệu đã lưu khi ngoại tuyến.

Chi tiết hành vi và giới hạn: [FEATURES.md](docs/FEATURES.md). Build/test tự động không thay thế kiểm thử OAuth, đăng bài và phản hồi bằng tài khoản thật.

## Chạy dự án

```powershell
git clone https://github.com/ZanHopUS/social-ai-agent.git
cd social-ai-agent
```

Mở thư mục bằng Android Studio và cấu hình Android SDK. Dự án hiện dùng Gradle 9.6.0, Android Gradle Plugin 9.3.0, SDK 37 và Java nguồn 17; cấu hình Gradle daemon yêu cầu JDK 25. Android tối thiểu là API 24.

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest lintDebug
```

APK debug: `app/build/outputs/apk/debug/app-debug.apk`.

Trong ứng dụng, mở **Cài đặt** để chọn Demo hoặc cấu hình Gemini, Groq, OpenRouter. Key và model phải được kiểm tra trước khi kích hoạt. OAuth cần cấu hình ứng dụng Meta tương ứng; xem [hướng dẫn phát triển](docs/DEVELOPMENT.md).

## Tài liệu

| Tài liệu | Nội dung |
| --- | --- |
| [FEATURES.md](docs/FEATURES.md) | Các luồng chức năng và giới hạn hiện tại |
| [ARCHITECTURE.md](docs/ARCHITECTURE.md) | Cấu trúc code, dữ liệu và xử lý nền |
| [DEVELOPMENT.md](docs/DEVELOPMENT.md) | Môi trường, cấu hình, build và kiểm thử |
| [API_CONFIGURATION.md](docs/API_CONFIGURATION.md) | Cấu hình provider, key, model và usage |
| [MODEL_CATALOG.md](docs/MODEL_CATALOG.md) | Danh sách model được mã nguồn cho phép |
| [API_PROMPTS.md](docs/API_PROMPTS.md) | Mẫu prompt của ứng dụng |
| [WEB_IMAGE_SEARCH.md](docs/WEB_IMAGE_SEARCH.md) | Tìm ảnh, cache và attribution |
| [CONTRIBUTING.md](docs/CONTRIBUTING.md) | Quy ước đóng góp và kiểm tra thay đổi |
| [MAINTENANCE.md](docs/MAINTENANCE.md) | Phạm vi dọn dẹp và kết quả xác minh |
| [archive/](docs/archive/README.md) | Báo cáo kỹ thuật và minh chứng lịch sử |

## Giấy phép

[MIT](LICENSE). Giữ thông tin bản quyền và giấy phép của mã nguồn gốc khi phân phối hoặc phát triển tiếp.
