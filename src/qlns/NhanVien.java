package qlns;

import java.time.LocalDate;

public final class NhanVien extends NhanSu {
    public NhanVien(String maNV, String hoTen, LocalDate ngaySinh, String gioiTinh,
                    String sdt, String maPhongBan, double luongCoBan, double heSoLuong) {
        super(maNV, hoTen, ngaySinh, gioiTinh, sdt, maPhongBan, luongCoBan, heSoLuong);
    }

    // Mỗi chức vụ tự xác định khoản thu nhập của mình.
    @Override
    public double tinhLuong() {
        return getLuongCoBan() * getHeSoLuong();
    }

    @Override
    public String getChucVu() {
        return "Nhân viên";
    }
}

