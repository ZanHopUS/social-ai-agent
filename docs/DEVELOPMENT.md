# Phát triển và kiểm thử

## Môi trường

| Cấu hình trong kho | Giá trị |
| --- | --- |
| Gradle wrapper | 9.6.0 |
| Android Gradle Plugin | 9.3.0 |
| Gradle daemon toolchain | JDK 25 (`gradle/gradle-daemon-jvm.properties`) |
| Java source/target | 17 |
| compileSdk / targetSdk | 37 / 37 |
| minSdk | 24 |

Dùng Android Studio với SDK tương ứng. Phiên bản dependency được quản lý tại `gradle/libs.versions.toml`; không tự nâng dependency trong một đợt refactor giữ hành vi.

`local.properties` chứa đường dẫn SDK của máy và có thể chứa các cấu hình build được `app/build.gradle.kts` đọc. File này được Git bỏ qua. LLM key nhập trong ứng dụng, không đặt vào mã nguồn hoặc test.

## Cấu hình OAuth

Build script đọc từ `local.properties` hoặc biến môi trường các tên `META_APP_ID`, `META_APP_SECRET`, `THREADS_APP_ID`, `THREADS_APP_SECRET`. Không đưa giá trị thật vào commit/log. Cần cấu hình ứng dụng Meta và quyền truy cập phù hợp trước khi thử kết nối.

Callback HTTPS hiện giữ nguyên tại `https://kikimeomeo.github.io/social-ai-agent-nhom4/oauth-callback.html`; trang trong `docs/oauth-callback.html` chuyển tiếp query/fragment về `socialai://oauth-callback`, được manifest xử lý.

Đây là liên kết vận hành được kế thừa, không phải tài liệu nhóm có thể xóa khi dọn kho. Khi chuyển hosting, phải cập nhật đồng bộ redirect URI trong `OAuthManager`, trang được host và cấu hình ứng dụng Meta. Đợt dọn dẹp không thay đổi callback, application ID, quyền hay credential.

## Build và kiểm tra

Chạy từ thư mục gốc, với Java/SDK đã cấu hình:

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug assembleDebugAndroidTest lintDebug
```

Nếu máy chỉ có Java đi kèm Android Studio, có thể gọi wrapper trực tiếp:

```powershell
& 'C:\Program Files\Android\Android Studio\jbr\bin\java.exe' '-Dfile.encoding=UTF-8' -classpath '.\gradle\wrapper\gradle-wrapper.jar' org.gradle.wrapper.GradleWrapperMain testDebugUnitTest assembleDebug assembleDebugAndroidTest lintDebug --console=plain
```

`--offline` chỉ phù hợp khi dependency và toolchain đã có trong cache. Với đường dẫn Windows có dấu, ưu tiên workspace có đường dẫn ổn định; không dùng báo cáo kiểm thử cũ thay cho kết quả code vừa sửa.

| Loại | Vị trí |
| --- | --- |
| JVM unit tests | `app/src/test/java/` |
| Android instrumentation tests | `app/src/androidTest/java/` |
| Kết quả JVM | `app/build/test-results/testDebugUnitTest/` |
| Báo cáo JVM | `app/build/reports/tests/testDebugUnitTest/` |
| Lint | `app/build/reports/lint-results-debug.html` và XML |
| APK | `app/build/outputs/apk/debug/` và `app/build/outputs/apk/androidTest/debug/` |

## Kiểm thử thiết bị

Chọn emulator/thiết bị có dữ liệu kiểm thử. Các lớp có tên `LiveTest` gọi mạng thật; đọc test trước khi chạy. Chạy một nhóm phù hợp thay vì tự động chạy mọi bài tích hợp:

```powershell
.\gradlew.bat connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.tuankiet.myapplication.data.PostStorageRegressionTest,com.tuankiet.myapplication.ui.RedesignJourneyTest,com.tuankiet.myapplication.ui.ReportedUiFixesTest'
```

Các kiểm tra cần giữ khi refactor: SQLite insert/update/migration và dữ liệu ảnh; duyệt trước khi đăng; retry độc lập; Back/recreate của brief, review và reply; cấu hình provider/model; usage, ngân sách và báo cáo tuần. Không xóa dữ liệu ứng dụng để làm test qua; fixture phải được dọn theo ID và trạng thái cấu hình được khôi phục.

## Tài liệu và file phát sinh

Tài liệu đang dùng nằm trong `docs/`; báo cáo cũ ở [archive](archive/README.md). `artifacts/` dành cho minh chứng cục bộ và được bỏ qua bởi Git; ảnh thiết kế tham chiếu hiện tại vẫn ở `docs/design-references/`. Log nằm trong thư mục build hoặc thư mục cục bộ đã bỏ qua.
