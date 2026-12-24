package qlns;

import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.List;

// Chạy như Java Application trong gói qlns. Chỉ sử dụng tệp tạm.
public class KiemTraQLNS {
    static final LocalDate DOB = LocalDate.of(2000, 1, 1);
    static int errors;
    static void check(String label, boolean ok) {
        System.out.println((ok ? "ĐẠT  " : "LỖI  ") + label);
        if (!ok) errors++;
    }
    static NhanVien nv(String id, double salary) {
        return new NhanVien(id, "Nguyễn An", DOB, "Nam", "0900000000", "PB01", salary, 1.5);
    }
    static boolean rejected(Runnable r) {
        try { r.run(); return false; }
        catch (IllegalArgumentException | DateTimeParseException e) { return true; }
    }
    public static void main(String[] args) throws Exception {
        var q = new QuanLyNhanSu();
        var t = Files.createTempFile("qlns-test-", ".txt");
        String file = t.toString();
        try {
            var n = nv("NV01",6000000);
            var tp = new TruongPhong("TP01","Lê Bình", DOB,"Nữ","0911111111","PB02",6000000,1.5,1000000);
            var gd = new GiamDoc("GD01","Trần Hà", DOB,"Nữ","0922222222","PB03",6000000,1.5,2000000);
            check("Thêm đủ ba chức vụ",q.themNhanSu(n) && q.themNhanSu(tp) && q.themNhanSu(gd));
            check("Chặn mã trùng khác hoa thường",!q.themNhanSu(nv("nv01",6000000)));
            check("Lương 9 + 10 + 11 triệu",n.tinhLuong()==9000000 && tp.tinhLuong()==10000000 && gd.tinhLuong()==11000000 && q.tongLuong()==30000000);
            check("Sắp xếp giảm dần",q.sapXepTheoLuong().equals(List.of(gd,tp,n)));
            check("Chuyển phòng và giữ tổng lương",q.chuyenPhongBan("NV01","PB02") && q.timPhongBan("PB01").soNhanSu()==0 && q.timPhongBan("PB02").soNhanSu()==2 && q.tongLuong()==30000000);
            check("Chặn xóa phòng có người",!q.xoaPhongBan("PB02"));
            q.luuFile(file);
            var copy = new QuanLyNhanSu();
            check("Đọc lại đúng lương và phòng",copy.docFile(file) && copy.tongLuong()==30000000 && copy.timPhongBan("PB02").soNhanSu()==2);
            check("Sửa hồ sơ và cập nhật phòng",copy.suaNhanSu("NV01",nv("NV01",4000000)) && copy.tongLuong()==27000000 && copy.timPhongBan("PB01").soNhanSu()==1);
            check("Xóa nhân viên",copy.xoaNhanSu("NV01") && copy.tongLuong()==21000000);
            Files.writeString(t,gd.toDataLine()+System.lineSeparator(),StandardOpenOption.APPEND);
            boolean loaded=copy.docFile(file);
            System.out.println("Tệp lặp GD01, đọc thành công = "+loaded+", tổng = "+(long)copy.tongLuong()+", số hồ sơ = "+copy.layDanhSach().size()+", tổng người theo phòng = "+copy.demTheoPhongBan().values().stream().mapToInt(Integer::intValue).sum());
            check("Từ chối tệp lặp mã",!loaded);
            Files.writeString(t,"[PHONGBAN]\nPB01|Kế toán\n[NHANSU]\nlỗi\n");
            check("Đọc lỗi giữ nguyên dữ liệu trong bộ nhớ",!q.docFile(file) && q.layDanhSach().size()==3);
            check("Từ chối ngày 31/04/2025",rejected(()->LocalDate.parse("31/04/2025",NhanSu.DATE_FORMAT)));
            check("Từ chối lương NaN",rejected(()->nv("X",Double.NaN)));
            check("Từ chối lương vô hạn",rejected(()->nv("X",Double.POSITIVE_INFINITY)));
            var test = new QuanLyNhanSu();
            check("Chặn mã chứa dấu phân cách hoặc đọc lại nguyên vẹn",rejected(()->nv("A|B",1)) || !test.themNhanSu(nv("A|B",1)) || roundTrip(test,file));
            var empty = new QuanLyNhanSu();
            for (String id: List.of("PB01","PB02","PB03")) empty.xoaPhongBan(id);
            int count=empty.layDanhSachPhongBan().size();
            empty.luuFile(file);
            check("Lưu rồi mở lại sau khi thử xóa hết phòng",empty.docFile(file) && count==empty.layDanhSachPhongBan().size());
        } finally { Files.deleteIfExists(t); }
        System.out.println("Số ca chưa đạt = "+errors);
        if(errors!=0) System.exit(1);
    }
    static boolean roundTrip(QuanLyNhanSu test,String file) throws Exception {
        test.luuFile(file);
        return test.docFile(file) && test.timTheoMa("A|B")!=null;
    }
}
