package qlns;

import java.time.LocalDate;

public final class TruongPhong extends NhanSu {
    private double phuCap;

    public TruongPhong(String maNV, String hoTen, LocalDate ngaySinh, String gioiTinh,
                       String sdt, String maPhongBan, double luongCoBan, double heSoLuong,
                       double phuCap) {
        super(maNV, hoTen, ngaySinh, gioiTinh, sdt, maPhongBan, luongCoBan, heSoLuong);
        setPhuCap(phuCap);
    }

    // Mỗi chức vụ tự xác định khoản thu nhập của mình.
    @Override
    public double tinhLuong() {
        return getLuongCoBan() * getHeSoLuong() + phuCap;
    }

    @Override
    public String getChucVu() {
        return "Trưởng phòng";
    }

    @Override
    public String toDataLine() {
        return super.toDataLine() + "|" + phuCap;
    }

    public double getPhuCap() {
        return phuCap;
    }

    public final void setPhuCap(double phuCap) {
        if (!Double.isFinite(phuCap) || phuCap < 0) {
            throw new IllegalArgumentException("Phụ cấp phải là số hữu hạn không âm.");
        }
        this.phuCap = phuCap;
    }
}
