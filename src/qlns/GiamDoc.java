package qlns;

import java.time.LocalDate;

public final class GiamDoc extends NhanSu {
    private double thuong;

    public GiamDoc(String maNV, String hoTen, LocalDate ngaySinh, String gioiTinh,
                   String sdt, String maPhongBan, double luongCoBan, double heSoLuong,
                   double thuong) {
        super(maNV, hoTen, ngaySinh, gioiTinh, sdt, maPhongBan, luongCoBan, heSoLuong);
        setThuong(thuong);
    }

    // Mỗi chức vụ tự xác định khoản thu nhập của mình.
    @Override
    public double tinhLuong() {
        return getLuongCoBan() * getHeSoLuong() + thuong;
    }

    @Override
    public String getChucVu() {
        return "Giám đốc";
    }

    @Override
    public String toDataLine() {
        return super.toDataLine() + "|" + thuong;
    }

    public double getThuong() {
        return thuong;
    }

    public final void setThuong(double thuong) {
        if (!Double.isFinite(thuong) || thuong < 0) {
            throw new IllegalArgumentException("Thưởng phải là số hữu hạn không âm.");
        }
        this.thuong = thuong;
    }
}
