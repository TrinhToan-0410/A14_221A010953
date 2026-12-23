# A14 — kiểm thử release v2, 23/12/2026

**Đã có kết quả tiếp nối:** hai ca điểm trống và đầy bộ nhớ đã khép trên release 1.2, có sửa lỗi báo nhầm trùng mã khi `SQLITE_FULL`. Xem [kết quả mới](DIEM_TRONG_VA_DUNG_LUONG.md). Nội dung bên dưới giữ phạm vi phiên release 1.1 trước đó.

APK cuối: **versionCode 2, versionName 1.1**, cùng applicationId `vn.edu.vhu.ltdd.a14test` và khóa release với v1; R8 vẫn bật. [Build](release_v2_build.txt), [xác minh chữ ký](release_v2_chu_ky.txt), [SHA-256 APK/mapping](release_v2_metadata.json). APK ở `app/build/outputs/apk/release/app-release.apk`; mapping ở `app/build/outputs/mapping/release/mapping.txt`. Khóa và mật khẩu không đưa lên Git.

## Kết quả trên Medium Phone API 37.1

| Ca | Quan sát trên APK release |
|---|---|
| Thêm hợp lệ | Tạo bản ghi thử `994A010953`, tên `Kiem Thu Moi`, điểm 8.5 qua form |
| Mã trùng | Mã đã có bị chặn, form còn và popup “Mã sinh viên này đã tồn tại” |
| Điểm sai | 11 bị chặn với popup khoảng 0–10. Dán `tám` khi ô điểm có focus bị bộ lọc nhập liệu từ chối, giữ giá trị số cũ |
| Sửa rồi tắt/mở | Đổi tên fixture thành `Kiem Thu Da Sua Moi`; force-stop/mở lại vẫn còn tên mới |
| Xóa/Hoàn tác | Xóa qua hộp thoại, Hoàn tác đưa fixture trở lại; sau thử xóa riêng fixture này, không xóa dữ liệu gốc |
| Tìm tiếng Việt | Nhập đúng `Nguyễn`, chỉ còn dòng `Nguyễn Văn A` |
| Xoay lúc lọc | Xoay ngang thật; truy vấn `Nguyễn` và kết quả vẫn còn; trả thiết lập xoay về ban đầu |
| Nâng bản release | Từ versionCode 1 cài đè 2 bằng install-r, cùng khóa. Snapshot chỉ đọc trước/sau giữ đủ 4 dòng, mọi cột và ID |

Các popup `setError` xuất hiện trong ảnh nhưng có lúc không nằm trong hierarchy. Kết luận lỗi nhập dựa thêm vào việc đọc ảnh thật, không gọi một lượt polling timeout là test tự động đạt. Dán Unicode dùng helper clipboard cục bộ và phím Ctrl+V; không coi đó là thử mọi bàn phím. Nội dung clipboard trước thử được khôi phục, không đưa vào log.

Lượt đầu điều khiển Hoàn tác bỏ lỡ SnackBar ngắn. Lượt cuối đặt tạm thời timeout điều khiển tương tác của Android thành 15 giây, bấm theo resource-id `snackbar_action`, rồi trả setting về đúng giá trị trước thử. Không đổi thời lượng trong mã ứng dụng và không tính lượt bỏ lỡ là đạt.

[Đối chiếu UI](doi_chieu_release_v2_ui.json), [đối chiếu CSDL đầy đủ](doi_chieu_release_v2_csdl.json). Bản ghi fixture có thể làm tăng bộ đếm tự tăng SQLite; bốn bản ghi gốc và ID không thay đổi. Các ca này là thao tác APK thật qua bộ điều khiển ADB, không phải một bộ Espresso release mới.

Ảnh/XML:

- [Sau nâng bản](minh_chung/release_v2_cai_de.png), [điểm 11](minh_chung/release_v2_diem_11.png), [mã trùng](minh_chung/release_v2_ma_trung.png).
- [Dán chữ bị chặn](minh_chung/release_v2_chu_bi_chan.png).
- [Thêm hợp lệ](minh_chung/release_v2_them_hop_le.png), [sửa và mở lại](minh_chung/release_v2_sua_mo_lai.png), [Hoàn tác](minh_chung/release_v2_hoan_tac.png).
- [Tìm tiếng Việt](minh_chung/release_v2_tim_tieng_viet.png), [xoay khi lọc](minh_chung/release_v2_xoay_khi_loc.png).

## Probe đọc dữ liệu release

`SnapshotProbe` trong `test_support/release-probe` dùng `android.app.Instrumentation`/SQLite framework để đọc snapshot, không phụ thuộc AndroidX/Kotlin bị R8 tối ưu trong APK release. Runner snapshot được ký cùng khóa release để Android cho phép truy cập target; không thêm vào APK sản phẩm, không sửa DB và không xuất khóa ký. Runner tương tác mới `ReleaseCasesProbe` được mô tả riêng trong tài liệu tiếp nối.

```powershell
./scripts/build-release-probe.ps1 -Sdk D:/AndroidStudio/Sdk
adb -s emulator-5554 install -r build/release-probe/probe.apk
adb -s emulator-5554 shell am force-stop vn.edu.vhu.ltdd.a14test
adb -s emulator-5554 shell am instrument -w vn.edu.vhu.ltdd.a14test.releaseprobe/.SnapshotProbe
```

Script cần JDK qua JAVA_HOME, build-tools 36.1.0/platform android-37.0 và cấu hình khóa release cục bộ. Mật khẩu truyền bằng biến môi trường tạm thời rồi xóa. Probe chỉ đọc bảng `sinh_vien`, sắp theo ID và trả JSON; không thay thế các thao tác UI.

## Ca chưa khép

**Ca ổ gần đầy chưa có kết quả ứng dụng.** Đã tạo AVD dùng dữ liệu riêng trong workspace và thử khởi động với phân vùng 1 GB/2 GB RAM, nhưng AVD vẫn offline ở các lần kiểm tra. Đã dừng fixture; không đổ tệp vào phân vùng máy ảo chính, không làm đầy ổ máy làm việc và không dùng cờ giả trạng thái low-storage để đánh dấu đạt. Cần một thiết bị/AVD dùng một lần khởi động ổn định rồi dựng điều kiện dung lượng thực tế trước khi xác nhận ca này.

Chưa có ảnh breakpoint/Variables, ảnh giao diện JUnit xanh, Word/PDF hoặc video. Không phát hiện lỗi logic ứng dụng mới trong các ca release đã hoàn tất. Thay đổi APK lần này là tăng phiên bản để thử nâng bản; hạ tầng probe và minh chứng nằm ngoài mã ứng dụng.

Lượt thử thêm điểm trống không đủ căn cứ: thao tác xóa đã làm MSSV còn 9 ký tự, nên lưu bị chặn ở mã trước khi kiểm tra điểm. Ảnh đó đã bị loại khỏi bộ minh chứng đạt; không kết luận ca điểm trống release đã được kiểm tra đúng.
