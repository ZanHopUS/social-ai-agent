# Catalog model trong mã nguồn

Đây là danh sách được `ApiProvider` cho phép, không phải xác nhận model đang khả dụng, miễn phí hoặc đủ quota cho một tài khoản cụ thể. Đợt bảo trì giữ nguyên danh sách và model đã lưu.

| Provider | Các ID được mã nguồn cho phép |
| --- | --- |
| Google Gemini | `gemini-3.5-flash-lite`, `gemini-3.1-flash-lite`, `gemma-4-26b-a4b-it`, `gemma-4-31b-it` |
| Groq | `openai/gpt-oss-20b`, `openai/gpt-oss-120b`, `qwen/qwen3.8-27b` |
| OpenRouter | `openrouter/free` và ID `:free` hợp lệ theo bộ lọc của ứng dụng |

Nguồn thực thi: [`ApiProvider.java`](../app/src/main/java/com/tuankiet/myapplication/model/ApiProvider.java), [`LLMConfig.java`](../app/src/main/java/com/tuankiet/myapplication/model/LLMConfig.java) và [`SecurePreferenceManager.java`](../app/src/main/java/com/tuankiet/myapplication/data/SecurePreferenceManager.java).

**Check key** tải catalog tài khoản và lọc theo quy tắc ứng dụng. Sau refresh, dropdown không thêm lại model mặc định không có trong kết quả. **Connect & save** thử từng model tác vụ khác nhau trước khi lưu/kích hoạt. OpenRouter còn lọc phí catalog và gửi trần giá 0; cache động có thời hạn 24 giờ.

Model tác vụ ảnh dịch truy vấn tìm ảnh khi cần, không sinh pixel. Xem [cấu hình API](API_CONFIGURATION.md) và [tìm ảnh](WEB_IMAGE_SEARCH.md).

Các phân tích và kết quả kiểm tra model trước đây được giữ riêng trong [báo cáo lịch sử](archive/MODEL_CATALOG.md); không dùng ngày, giá hoặc số test trong đó như kết quả kiểm chứng mới.
