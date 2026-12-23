# A14 — điểm trống và dung lượng thực tế, 23/12/2026

Đã khép **hai ca trên APK release 1.2, versionCode 3, bật R8**, chạy trên AVD riêng `LTDD_A14_Cases` (image Android 37.1). README không thay đổi; không thực hiện A15. Không khởi động, cài đè hoặc xóa dữ liệu trên AVD `Medium_Phone` chính.

[Đối chiếu môi trường và dọn fixture](a14_cases_environment.json): file tạo áp lực đã được xóa, phân vùng đã có lại hơn 8 GiB khả dụng trước khi dừng; thư mục AVD thử trong workspace đã được dọn.

## Điểm trống

Driver đặt MSSV `996A010953`, họ tên `Sinh Vien Kiem Thu`, lớp `LAB`, email `case@example.com`, để điểm thực sự rỗng rồi bấm nút Lưu của form thật.

- Ô điểm báo **“Chưa nhập điểm”**; MSSV vẫn đủ 10 ký tự, tên và các trường còn lại giữ nguyên, không có lỗi tại mã/tên.
- Form không kết thúc, có focus; CSDL trước/sau cùng 3 bản ghi với mọi cột/ID không đổi.
- Không phát hiện lỗi validator; lỗi của lượt thử trước là thao tác điều khiển sai trường. Đã thêm test hồi quy cho đúng điều kiện này.

[Kết quả release](a14_empty_v3.json), [ảnh thật](minh_chung/a14_empty_v3_empty.png).

## Đầy đĩa và lỗi đã sửa

Đã tái hiện trên bản 1.1/versionCode 2: `df` báo **0 KiB khả dụng**, `StatFs` đo **0 byte ngay trong callback trước và sau Lưu**, Logcat ghi `SQLiteFullException` / `SQLITE_FULL`. Tuy nhiên form lại báo **“Mã sinh viên này đã tồn tại”** dù mã đó chưa có.

Nguyên nhân: `SQLiteDatabase.insert()` bắt lỗi SQL rồi trả `-1`; DAO trả tiếp giá trị đó và form diễn giải là vi phạm mã duy nhất. Sửa DAO sang `insertOrThrow()`, chỉ bắt `SQLiteConstraintException` để trả `-1`. Lỗi đầy đĩa/I/O được truyền lên nhánh `SQLiteException` sẵn có trong form.

| Quan sát | Trước sửa, release 1.1 | Sau sửa, release 1.2 |
|---|---|---|
| Dung lượng tại callback Lưu | 0 byte | 0 byte |
| Lỗi SQLite thực tế | `SQLITE_FULL` | `SQLITE_FULL` |
| Thông báo trên form | Sai: mã đã tồn tại | Đúng: “Không lưu được dữ liệu. Kiểm tra dung lượng thiết bị.” |
| Dữ liệu nhập khi lỗi | Form còn | Form còn, đủ năm trường không đổi |
| Ghi dở / thay đổi dòng cũ | Không | Không; mọi dòng/cột/ID trước thử còn nguyên |
| Dọn file tạo áp lực rồi bấm Lưu lại | Lưu được | Lưu được đúng dữ liệu; các dòng cũ vẫn nguyên |

Trước sửa: [JSON](a14_storage_v2_stress.json), [Logcat](a14_storage_v2_stress_sqlite.txt), [ảnh](minh_chung/a14_storage_v2_stress_full.png).

Sau sửa: [JSON](a14_storage_v3.json), [Logcat đúng PID của app](a14_storage_v3_sqlite.txt), [ảnh](minh_chung/a14_storage_v3_full.png).

## Điều kiện của ca dung lượng

Đây là cấp phát thật trên filesystem của AVD, **không mock SQLite, không ném ngoại lệ giả và không bật cờ giả low-storage**. Script dùng `fallocate` tạo extent thật, để lại khoảng 16 MiB, rồi ghi một file đuôi nhỏ bằng `dd` đến `ENOSPC`. Có số đo trước cấp phát, gần đầy, hết chỗ và sau giải phóng trong JSON. Không làm đầy ổ Windows hoặc phân vùng AVD chính.

Một lượt ghi nhỏ vẫn lưu được dù đo 0 KiB trước thao tác; không dùng lượt đó để kết luận đường báo lỗi ghi đã đạt. Ca tái hiện dùng payload stress mà form thực tế chấp nhận: tên/lớp/email dài lần lượt **5000/5000/4995 ký tự**, tổng 44.965 byte UTF-8, để SQLite phải cấp phát thêm trang. Không bỏ hay sửa bộ lọc đầu vào. Tên có hai từ, không có chữ số; email có đúng một `@` và miền `a.vn`, đáp ứng validator hiện tại. Đây là dữ liệu stress tổng hợp, không phải thông tin sinh viên thật hoặc ví dụ nhập liệu thông thường.

Để mô phỏng ứng dụng đã mở trước khi hết chỗ, driver cho form thực hiện kiểm tra một mã đã có, rồi đổi lại mã fixture và xóa lỗi cũ trước khi tạo áp lực đĩa. Sau lỗi, script xóa file filler và cho chính form đó Lưu lại. Nội dung dài được so sánh nguyên vẹn trong driver; JSON chỉ rút gọn chuỗi dài thành độ dài/đầu/cuối, và log công khai đánh dấu rõ các dòng payload bị rút gọn. Raw output giữ trong `build/release-cases` cục bộ.

## Kiểm tra hồi quy và artifact

- **2/2 ca release đạt**: điểm trống, đầy đĩa + khôi phục/lưu lại.
- **6/6 instrumentation debug đạt**: 4 test chức năng form/CRUD/tìm kiếm, 1 test DAO trùng mã, 1 scaffold package. Test DAO xác nhận lỗi ràng buộc vẫn trả `-1` và không thay dữ liệu dòng cũ. [Log](release_v3_regression.txt).
- **29 test logic + 1 scaffold unit đạt**, lint debug và build debug/release/test thành công. [Build](release_v3_build.txt), [logic XML](release_v3_logic_tests.xml), [scaffold XML](release_v3_scaffold_test.xml).
- APK 1.2 đã xác minh chữ ký; SHA-256 APK/mapping và nhận diện bản trước/sau: [metadata](release_v3_metadata.json), [chữ ký](release_v3_chu_ky.txt).

Chỉ các test release được dùng để kết luận hai ca release; số test debug không thay cho kết quả release. Không khẳng định đã phủ mọi thao tác khi đầy đĩa, mọi kiểu lỗi I/O hoặc mọi thiết bị. Ảnh debugger/Variables, Word/PDF và video vẫn thuộc phần hồ sơ còn lại.

## Chạy lại có kiểm soát

Chuẩn bị **AVD dùng một lần tên chính xác `LTDD_A14_Cases`**, không dùng lại một AVD có dữ liệu cần giữ. Phiên này dùng dữ liệu riêng trong workspace, phân vùng 10 GiB, RAM 4 GiB. QEMU thông thường, SwiftShader và tắt Vulkan đã boot được; các lượt headless/boot đầu gặp offline hoặc System UI ANR không được tính là đạt. Form phải có focus trước khi thao tác. Driver javac dùng UTF-8 để so chuỗi tiếng Việt chính xác.

Build APK release và `scripts/build-release-probe.ps1` với khóa release cục bộ. Probe thử ký cùng khóa nhưng nằm ngoài APK sản phẩm. `SnapshotProbe` chỉ đọc; `ReleaseCasesProbe` đặt giá trị qua widget rồi bấm handler UI thật.

```powershell
./gradlew.bat :app:assembleRelease
./scripts/build-release-probe.ps1 -Sdk D:/AndroidStudio/Sdk
node scripts/test-release-cases.cjs empty a14_empty_v3 emulator-5556 D:/AndroidStudio/Sdk/platform-tools/adb.exe
node scripts/test-release-cases.cjs storage a14_storage_v3 emulator-5556 D:/AndroidStudio/Sdk/platform-tools/adb.exe
```

Script từ chối reset/cấp phát nếu tên AVD không khớp; **mỗi ca xóa dữ liệu app thử trên AVD riêng**, cài app/probe, có giới hạn phân vùng/tệp và kiểm tra còn ít nhất 16 GiB trên ổ host. File filler được xóa cả trong đường lỗi. Không chạy bằng cách đổi tên AVD chính để vượt guard. Kết quả/ảnh dùng đưa vào docs; stdout có `passed`, log raw trong `build/release-cases` không được commit.
