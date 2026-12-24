package qlns;

import java.util.Objects;

// Tài khoản minh họa dùng cho bài tập, không dùng mật khẩu thật.
public final class TaiKhoan {
    private final String tenDangNhap;
    private final String matKhau;

    public TaiKhoan(String tenDangNhap, String matKhau) {
        this.tenDangNhap = tenDangNhap;
        this.matKhau = matKhau;
    }

    public boolean kiemTraDangNhap(String ten, String mk) {
        if (ten == null || mk == null) return false;
        return Objects.equals(tenDangNhap, ten.trim()) && Objects.equals(matKhau, mk);
    }

    public String getTenDangNhap() {
        return tenDangNhap;
    }
}
