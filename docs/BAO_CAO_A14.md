# Lab A14 – Gỡ lỗi, kiểm thử và đóng gói

Trịnh Thanh Toàn – 221A010953 – INT421104.

## Thay đổi từ A13

- Hai lớp Java thuần `DiemUtil` và `ValidateUtil`, không phụ thuộc Android. Form dùng validator; thống kê danh sách gọi tỉ lệ đạt từ DiemUtil.
- 29 test logic: ca thường, rỗng/null, các mốc xếp loại, làm tròn, trọng số không hợp lệ và rất lớn, MSSV, họ tên, email và điểm. Chặn NaN/Infinity; chuẩn hóa trọng số để tránh tràn số.
- MSSV cho phép 10 ký tự chữ/số vì MSSV thực tế là `221A010953`; ô nhập dùng textCapCharacters thay vì bàn phím số.
- Giữ từ khóa/sắp xếp khi recreate; báo lỗi ghi SQLite thay vì để ngoại lệ thoát khỏi thao tác lưu. Log có TAG `A14_221A010953`, lỗi ghi có Throwable.
- Release dùng applicationId riêng `vn.edu.vhu.ltdd.a14test`; debug dùng suffix `.debug`. Không cài đè A12/A13.
- Release 1.2 sửa DAO: chỉ lỗi ràng buộc trả `-1`; lỗi đầy đĩa/I/O được truyền đến form thay vì báo nhầm trùng mã. Hai ca điểm trống và đầy đĩa thật đã có kết quả release; thêm test hồi quy form/DAO.
- Khóa ký RSA 3072 được tạo cục bộ; JKS và mật khẩu bị loại bởi `.gitignore`. Release bật R8, giữ model Serializable và có mapping.txt.

## Kiểm tra tự động

29 test logic đã đạt; ngoài ra có 1 test scaffold. Lint debug không có lỗi, còn cảnh báo về phiên bản thư viện, bố cục và chuỗi giao diện. Xem `ket_qua_unit_test.xml`, `ra_soat_build_2026-12-23.txt` và báo cáo lint trong app/build/reports.

Runner trực tiếp chọn FunctionalTest trên Medium Phone API 37.1 đạt **3/3 test chức năng**, đầu ra `ra_soat_thiet_bi_2026-12-23.txt`. Bộ test gồm giữ truy vấn sau recreate; nhập MSSV có chữ A và điểm ngoài khoảng; luồng thêm → mã trùng → sửa → mở DAO mới → xóa → hoàn tác. Không tính test scaffold vào con số này. Bản debug dùng applicationId riêng để không phải gỡ release.

Đã thử runner trên release có R8 nhưng runner gặp NoSuchMethodError ở tracing rồi NoClassDefFoundError ở Kotlin do phụ thuộc dùng chung bị tối ưu. Đây không phải kết quả đạt cho release. Cấu hình cuối giữ Espresso trên debug; kiểm tra release riêng. Không giữ toàn bộ thư viện chỉ để runner release chạy được.

## Bảng 10 ca theo đề

| # | Tình huống | Bằng chứng / phạm vi |
|---|---|---|
| 1 | Thêm hợp lệ | Release v2 nhập/lưu `994A010953`, tên và điểm đúng |
| 2 | Mã trùng | Release v2 chặn mã đã có, popup báo trùng, không thêm dòng |
| 3 | Điểm sai kiểu | Release v2 chặn 11/paste chữ; release 1.2 xác nhận riêng điểm trống, đúng lỗi tại điểm, các trường khác và CSDL không đổi |
| 4 | Sửa, tắt, mở lại | Release v2 sửa fixture rồi force-stop/mở lại giữ tên mới |
| 5 | Xóa và hoàn tác | Release v2 xóa rồi Hoàn tác đưa fixture trở lại; dọn riêng fixture sau thử |
| 6 | Tìm tiếng Việt | Release v2 tìm `Nguyễn`, chỉ hiện Nguyễn Văn A |
| 7 | Xoay khi lọc | Xoay ngang thật trên release v2 giữ truy vấn có dấu và đúng kết quả |
| 8 | Gần đầy bộ nhớ | Đạt release 1.2 với cấp phát đĩa thật tới 0 byte; payload stress buộc SQLite cấp phát mới, báo đúng dung lượng, giữ form/CSDL cũ và lưu lại được sau giải phóng |
| 9 | Release lặp ca 1–5 | Có ảnh/quan sát trên release v2 cho đủ 1–5; bản 1.2 chạy riêng hai ca release và hồi quy debug 6 test, không gọi đó là lặp toàn bộ CRUD release 1.2 |
| 10 | Cài đè release | Cùng khóa, versionCode 1→2; probe chỉ đọc đối chiếu 4/4 dòng, mọi cột và ID giữ nguyên |

## Đóng gói và phần còn thiếu

`docs/DONG_GOI.md` mô tả tạo khóa, build, mapping và kịch bản debugger. APK đã được apksigner xác nhận có một chữ ký v2 hợp lệ. Chưa có ảnh phiên debugger dừng tại breakpoint cùng Variables, video hoặc báo cáo Word/PDF. Không dựng ảnh để thay minh chứng thật.

Không dùng chênh lệch kích thước debug/release làm phép đo trước/sau R8 vì hai biến thể còn khác cấu hình khác. Phần nâng cao của bài dùng Espresso.

Minh chứng thao tác release: `ket_qua_thao_tac_release.txt`, ảnh danh sách và XML sau thêm trong `minh_chung/`. XML sau thêm thể hiện MSSV `992A010953`, tên `Kiem Thu Release` trong RecyclerView. Bản ghi sau thao tác sửa/hoàn tác mang tên `Kiem Thu Da Sua`.

Phần trên giữ kết quả phiên release đầu. Kết quả cuối **versionCode 2 / 1.1**, bộ ảnh mới, probe framework và giới hạn ca gần đầy ở [kiểm thử release v2](KIEM_THU_RELEASE_V2.md). Probe là APK thử ký cùng khóa, không thêm vào APK sản phẩm. Không phát hiện lỗi logic mới trong các ca đã hoàn tất.

Kết quả tiếp nối mới nhất: **versionCode 3 / 1.2**, hai ca release đạt, tái hiện rồi sửa lỗi `SQLITE_FULL` bị báo thành trùng mã; 29 logic + 1 scaffold unit, 6 instrumentation debug đều đạt. [Chi tiết và giới hạn](DIEM_TRONG_VA_DUNG_LUONG.md).
