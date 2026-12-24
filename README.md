# Quản lý nhân sự bằng Java Swing

Ứng dụng quản lý hồ sơ nhân viên, phòng ban, điều chuyển, tìm kiếm, sắp xếp, tính lương và thống kê. Dữ liệu lưu cục bộ dưới dạng văn bản UTF-8.

## Chạy bằng Eclipse

1. Chọn JDK 21 và mã hóa UTF-8.
2. Trong Eclipse, chọn **File → Import → General → Existing Projects into Workspace**, rồi chọn thư mục chứa tệp `.project`.
3. Nếu muốn thử với ba hồ sơ giả có tổng lương 30 triệu đồng, sao chép `data_qlns.example.txt` thành `data_qlns.txt` ở thư mục gốc trước lần chạy đầu tiên. Giữ riêng tệp dữ liệu cũ nếu đã có.
4. Mở `src/qlns/Main.java` rồi chọn **Run As → Java Application**.

Tài khoản minh họa là `admin` với mật khẩu `admin123`. Chỉ dùng dữ liệu giả. Tệp dữ liệu làm việc và bản sao lưu được loại khỏi Git.

## Chạy từ thư mục gốc bằng JDK 21

```sh
javac -encoding UTF-8 -d out src/module-info.java src/qlns/*.java
java -cp out qlns.Main
```

## Kiểm thử nghiệp vụ

```sh
javac -encoding UTF-8 -d out src/qlns/*.java kiem-thu/KiemTraQLNS.java
java -cp out qlns.KiemTraQLNS
```
