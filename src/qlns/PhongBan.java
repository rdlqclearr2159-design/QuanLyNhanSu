package qlns;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PhongBan {
    private final String maPB;
    private String tenPB;
    private final List<NhanSu> dsNhanSu = new ArrayList<>();

    public PhongBan(String maPB, String tenPB) {
        if (maPB == null || maPB.trim().isEmpty() || maPB.matches("(?s).*[|\\r\\n].*")) {
            throw new IllegalArgumentException("Mã phòng ban không được trống, xuống dòng hoặc chứa dấu |.");
        }
        this.maPB = maPB.trim();
        setTenPB(tenPB);
    }

    void themNhanSu(NhanSu ns) {
        if (ns != null && !dsNhanSu.contains(ns)) {
            dsNhanSu.add(ns);
        }
    }

    boolean xoaNhanSu(String maNV) {
        if (maNV == null) return false;
        return dsNhanSu.removeIf(ns -> ns.getMaNV().equalsIgnoreCase(maNV.trim()));
    }

    public int soNhanSu() {
        return dsNhanSu.size();
    }

    public double tongLuong() {
        double tong = 0;
        for (NhanSu ns : dsNhanSu) {
            tong += ns.tinhLuong();
        }
        return tong;
    }

    public String getMaPB() {
        return maPB;
    }

    public String getTenPB() {
        return tenPB;
    }

    void setTenPB(String tenPB) {
        if (tenPB == null || tenPB.trim().isEmpty() || tenPB.matches("(?s).*[|\\r\\n].*")) {
            throw new IllegalArgumentException("Tên phòng ban không được trống, xuống dòng hoặc chứa dấu |.");
        }
        this.tenPB = tenPB.trim();
    }

    public List<NhanSu> getDsNhanSu() {
        return Collections.unmodifiableList(dsNhanSu);
    }

    @Override
    public String toString() {
        return maPB + " · " + tenPB;
    }
}
