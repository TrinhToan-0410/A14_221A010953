# Đóng gói A14

Ứng dụng dùng applicationId riêng `vn.edu.vhu.ltdd.a14test` để chạy song song với A12/A13, không ghi đè dữ liệu bài trước. Schema SQLite vẫn phiên bản 2.

## Cấu hình khóa ký

Tạo khóa riêng bằng `keytool -genkeypair` (RSA 3072, alias `a14`), giữ khóa ở `signing/a14-release.jks`. Sao chép `keystore.properties.example` thành `keystore.properties`, điền mật khẩu cục bộ. Không dùng mật khẩu mẫu. `.gitignore` loại cả kho khóa và tệp mật khẩu.

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:assembleRelease
```

APK: `app/build/outputs/apk/release/app-release.apk`. Bản release bật R8; giữ `app/build/outputs/mapping/release/mapping.txt` cùng APK để giải mã stack trace. Thiếu cấu hình khóa ký sẽ tạo APK chưa ký; cần cấu hình trước khi phát hành.

AGP 9.4 đọc các quy tắc `.keep` trong `src/release/keepRules/`, theo [tài liệu R8 của Android](https://developer.android.com/topic/performance/app-optimization/enable-app-optimization). Quy tắc của bài giữ model Serializable để truyền giữa Activity. Các thư viện còn lại vẫn được R8 tối ưu.

Espresso chạy trên debug, có suffix `.debug` để cài song song với release. Build `:app:assembleDebugAndroidTest`, cài APK debug và APK test, rồi chạy `adb shell am instrument -w vn.edu.vhu.ltdd.a14test.debug.test/androidx.test.runner.AndroidJUnitRunner`. Kiểm tra release riêng bằng thao tác thực tế; kết quả debug không thay kết quả release.

Khóa debug và release khác nhau. Chỉ cài đè được khi cùng applicationId và cùng khóa ký; không gỡ một bản có dữ liệu cần giữ chỉ để vượt lỗi chữ ký. Sao lưu khóa và mật khẩu ở nơi riêng, không đưa vào repo.

## Phiên gỡ lỗi cần chụp

Chạy Debug trong Android Studio, đặt breakpoint ở `FormActivity.luu` sau dòng đọc dữ liệu và trong `ValidateUtil.kiemTraDiem`. Nhập `8,5`, bấm lưu; quan sát `maSv`, `hoTen`, `sDiem`, `diem`. Dùng Step Into để vào validator, Step Over để đi qua phép chuyển đổi, Evaluate Expression với `Double.parseDouble(sDiem.replace(',', '.'))`. Có thể đặt điều kiện `sDiem.equals("11")` để chỉ dừng ca sai.

Chụp thật màn hình breakpoint đang dừng cùng cửa sổ Variables; không dùng ảnh minh họa thay bằng chứng. Lọc Logcat `tag:A14_221A010953`; log lỗi SQLite có Throwable và không ghi dữ liệu cá nhân nhập vào log.

## Bản release 1.1

VersionCode 2 đã dùng để thử cài đè bản 1 cùng khóa. Mã nguồn probe chỉ đọc CSDL, script build probe và bằng chứng theo đúng APK/mapping được mô tả tại [KIEM_THU_RELEASE_V2.md](KIEM_THU_RELEASE_V2.md). Khóa ký vẫn ở cục bộ; probe không được đóng gói trong app chính.

## Bản release 1.2

VersionCode 3 sửa phân biệt lỗi ghi đầy đĩa với lỗi trùng mã. [Kiểm thử điểm trống/dung lượng](DIEM_TRONG_VA_DUNG_LUONG.md) có checksum và log theo đúng APK cuối. APK probe hiện có runner snapshot chỉ đọc và runner tương tác riêng để thử UI trên AVD dùng một lần; cả hai đều nằm ngoài APK sản phẩm.
