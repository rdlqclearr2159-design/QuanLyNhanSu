package qlns;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public abstract class NhanSu {
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(java.time.format.ResolverStyle.STRICT);

    private final String maNV;
    private String hoTen;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private String sdt;
    private String maPhongBan;
    private double luongCoBan;
    private double heSoLuong;

    public NhanSu(String maNV, String hoTen, LocalDate ngaySinh, String gioiTinh,
                  String sdt, String maPhongBan, double luongCoBan, double heSoLuong) {
        if (maNV == null || maNV.trim().isEmpty() || maNV.matches("(?s).*[|\\r\\n].*")) {
            throw new IllegalArgumentException("Mã nhân viên không được trống, xuống dòng hoặc chứa dấu |.");
        }
        this.maNV = maNV.trim();
        setHoTen(hoTen);
        setNgaySinh(ngaySinh);
        setGioiTinh(gioiTinh);
        setSdt(sdt);
        setMaPhongBan(maPhongBan);
        setLuongCoBan(luongCoBan);
        setHeSoLuong(heSoLuong);
    }

    public abstract double tinhLuong();

    public abstract String getChucVu();

    public String toDataLine() {
        return String.join("|",
                getChucVu(),
                maNV,
                hoTen.replace("|", " "),
                ngaySinh.format(DATE_FORMAT),
                gioiTinh,
                sdt,
                maPhongBan,
                String.valueOf(luongCoBan),
                String.valueOf(heSoLuong)
        );
    }

    public String getMaNV() {
        return maNV;
    }

    public String getHoTen() {
        return hoTen;
    }

    public final void setHoTen(String hoTen) {
        if (hoTen == null || hoTen.trim().isEmpty() || hoTen.matches("(?s).*[|\\r\\n].*")) {
            throw new IllegalArgumentException("Họ tên không được trống, xuống dòng hoặc chứa dấu |.");
        }
        this.hoTen = hoTen.trim();
    }

    public LocalDate getNgaySinh() {
        return ngaySinh;
    }

    public final void setNgaySinh(LocalDate ngaySinh) {
        if (ngaySinh == null) {
            throw new IllegalArgumentException("Ngày sinh không hợp lệ.");
        }
        if (ngaySinh.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày sinh không được ở tương lai.");
        }
        this.ngaySinh = ngaySinh;
    }

    public String getGioiTinh() {
        return gioiTinh;
    }

    public final void setGioiTinh(String gioiTinh) {
        if (gioiTinh == null) {
            throw new IllegalArgumentException("Giới tính phải là Nam hoặc Nữ.");
        }
        String gt = gioiTinh.trim();
        if (!"Nam".equalsIgnoreCase(gt) && !"Nu".equalsIgnoreCase(gt) && !"Nữ".equalsIgnoreCase(gt)) {
            throw new IllegalArgumentException("Giới tính phải là Nam hoặc Nữ.");
        }
        this.gioiTinh = "Nam".equalsIgnoreCase(gt) ? "Nam" : "Nữ";
    }

    public String getSdt() {
        return sdt;
    }

    public final void setSdt(String sdt) {
        if (sdt == null || !sdt.trim().matches("\\d{10}")) {
            throw new IllegalArgumentException("Số điện thoại phải gồm đúng 10 chữ số.");
        }
        this.sdt = sdt.trim();
    }

    public String getMaPhongBan() {
        return maPhongBan;
    }

    // Chi dung trong cung package de QuanLyNhanSu dong bo voi PhongBan
    final void setMaPhongBan(String maPhongBan) {
        if (maPhongBan == null || maPhongBan.trim().isEmpty() || maPhongBan.matches("(?s).*[|\\r\\n].*")) {
            throw new IllegalArgumentException("Mã phòng ban không được trống, xuống dòng hoặc chứa dấu |.");
        }
        this.maPhongBan = maPhongBan.trim();
    }

    public double getLuongCoBan() {
        return luongCoBan;
    }

    public final void setLuongCoBan(double luongCoBan) {
        if (!Double.isFinite(luongCoBan) || luongCoBan <= 0) {
            throw new IllegalArgumentException("Lương cơ bản phải là số hữu hạn lớn hơn 0.");
        }
        this.luongCoBan = luongCoBan;
    }

    public double getHeSoLuong() {
        return heSoLuong;
    }

    public final void setHeSoLuong(double heSoLuong) {
        if (!Double.isFinite(heSoLuong) || heSoLuong <= 0) {
            throw new IllegalArgumentException("Hệ số phải là số hữu hạn lớn hơn 0.");
        }
        this.heSoLuong = heSoLuong;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof NhanSu other)) return false;
        return maNV.equalsIgnoreCase(other.maNV);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maNV.toUpperCase(java.util.Locale.ROOT));
    }

    @Override
    public String toString() {
        return String.format("%-8s | %-20s | %-8s | %-12s | %14.0f",
                maNV, hoTen, maPhongBan, getChucVu(), tinhLuong());
    }
}
