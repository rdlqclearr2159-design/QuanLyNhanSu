package qlns;

import java.io.BufferedReader;
import java.io.PrintWriter;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Locale;
import java.io.File;
import java.io.FileReader;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class QuanLyNhanSu {
    private final List<NhanSu> dsNhanSu = new ArrayList<>();
    private final List<PhongBan> dsPhongBan = new ArrayList<>();

    public QuanLyNhanSu() {
        khoiTaoPhongBanMacDinh();
    }

    private void khoiTaoPhongBanMacDinh() {
        dsPhongBan.clear();
        dsNhanSu.clear();
        dsPhongBan.add(new PhongBan("PB01", "Kế toán"));
        dsPhongBan.add(new PhongBan("PB02", "Kỹ thuật"));
        dsPhongBan.add(new PhongBan("PB03", "Nhân sự"));
    }

    public boolean themNhanSu(NhanSu ns) {
        if (ns == null) return false;
        if (!Double.isFinite(ns.tinhLuong())) return false;
        if (timTheoMa(ns.getMaNV()) != null) return false;
        PhongBan pb = timPhongBan(ns.getMaPhongBan());
        if (pb == null) return false;

        ns.setMaPhongBan(pb.getMaPB());
        dsNhanSu.add(ns);
        pb.themNhanSu(ns);
        return true;
    }

    public boolean suaNhanSu(String maNV, NhanSu moi) {
        if (maNV == null || moi == null || !Double.isFinite(moi.tinhLuong())) return false;
        if (!maNV.trim().equalsIgnoreCase(moi.getMaNV())) return false;

        NhanSu cu = timTheoMa(maNV);
        if (cu == null) return false;

        PhongBan phongMoi = timPhongBan(moi.getMaPhongBan());
        if (phongMoi == null) return false;

        PhongBan phongCu = timPhongBan(cu.getMaPhongBan());
        if (phongCu != null) {
            phongCu.xoaNhanSu(cu.getMaNV());
        }

        int idx = dsNhanSu.indexOf(cu);
        moi.setMaPhongBan(phongMoi.getMaPB());
        if (idx >= 0) {
            dsNhanSu.set(idx, moi);
        } else {
            dsNhanSu.add(moi);
        }
        phongMoi.themNhanSu(moi);
        return true;
    }

    public boolean xoaNhanSu(String maNV) {
        if (maNV == null) return false;
        NhanSu ns = timTheoMa(maNV);
        if (ns == null) return false;

        PhongBan pb = timPhongBan(ns.getMaPhongBan());
        if (pb != null) {
            pb.xoaNhanSu(ns.getMaNV());
        }
        return dsNhanSu.removeIf(item -> item.getMaNV().equalsIgnoreCase(maNV.trim()));
    }

    public List<NhanSu> layDanhSach() {
        return Collections.unmodifiableList(dsNhanSu);
    }

    public List<PhongBan> layDanhSachPhongBan() {
        return Collections.unmodifiableList(dsPhongBan);
    }

    public NhanSu timTheoMa(String maNV) {
        if (maNV == null) return null;
        String target = maNV.trim();
        for (NhanSu ns : dsNhanSu) {
            if (ns.getMaNV().equalsIgnoreCase(target)) {
                return ns;
            }
        }
        return null;
    }

    public List<NhanSu> timTheoTen(String tuKhoa) {
        List<NhanSu> kq = new ArrayList<>();
        if (tuKhoa == null) return kq;
        String lower = tuKhoa.trim().toLowerCase();
        for (NhanSu ns : dsNhanSu) {
            if (ns.getHoTen().toLowerCase().contains(lower)) {
                kq.add(ns);
            }
        }
        return kq;
    }

    public List<NhanSu> timTheoPhongBan(String maPB) {
        List<NhanSu> kq = new ArrayList<>();
        if (maPB == null) return kq;
        String target = maPB.trim();
        for (NhanSu ns : dsNhanSu) {
            if (ns.getMaPhongBan().equalsIgnoreCase(target)
                    || timPhongBan(ns.getMaPhongBan()).getTenPB().equalsIgnoreCase(target)) {
                kq.add(ns);
            }
        }
        return kq;
    }

    public List<NhanSu> timTheoChucVu(String chucVu) {
        List<NhanSu> kq = new ArrayList<>();
        if (chucVu == null) return kq;
        String target = chucVu.trim();
        for (NhanSu ns : dsNhanSu) {
            if (ns.getChucVu().equalsIgnoreCase(target)) {
                kq.add(ns);
            }
        }
        return kq;
    }

    public PhongBan timPhongBan(String maPB) {
        if (maPB == null) return null;
        String target = maPB.trim();
        for (PhongBan pb : dsPhongBan) {
            if (pb.getMaPB().equalsIgnoreCase(target)) {
                return pb;
            }
        }
        return null;
    }

    public boolean themPhongBan(PhongBan pb) {
        if (pb == null) return false;
        if (timPhongBan(pb.getMaPB()) != null) return false;
        for (PhongBan item : dsPhongBan) {
            if (item.getTenPB().equalsIgnoreCase(pb.getTenPB())) {
                return false;
            }
        }
        dsPhongBan.add(pb);
        return true;
    }

    public boolean xoaPhongBan(String maPB) {
        PhongBan pb = timPhongBan(maPB);
        if (pb == null || pb.soNhanSu() > 0) {
            return false;
        }
        return dsPhongBan.remove(pb);
    }

    public boolean chuyenPhongBan(String maNV, String maPBMoi) {
        NhanSu ns = timTheoMa(maNV);
        PhongBan pbMoi = timPhongBan(maPBMoi);
        if (ns == null || pbMoi == null) return false;

        PhongBan pbCu = timPhongBan(ns.getMaPhongBan());
        if (pbCu != null) {
            pbCu.xoaNhanSu(ns.getMaNV());
        }
        ns.setMaPhongBan(pbMoi.getMaPB());
        pbMoi.themNhanSu(ns);
        return true;
    }

    public List<NhanSu> sapXepTheoTen() {
        return sapXepTheoTen(dsNhanSu);
    }

    public List<NhanSu> sapXepTheoTen(List<NhanSu> nguon) {
        List<NhanSu> copy = new ArrayList<>(nguon);
        copy.sort(Comparator.comparing(NhanSu::getHoTen, String.CASE_INSENSITIVE_ORDER));
        return copy;
    }

    public List<NhanSu> sapXepTheoLuong() {
        return sapXepTheoLuong(dsNhanSu);
    }

    public List<NhanSu> sapXepTheoLuong(List<NhanSu> nguon) {
        List<NhanSu> copy = new ArrayList<>(nguon);
        copy.sort(Comparator.comparingDouble(NhanSu::tinhLuong).reversed());
        return copy;
    }

    public Map<String, Integer> demTheoPhongBan() {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (PhongBan pb : dsPhongBan) {
            map.put(pb.getTenPB(), pb.soNhanSu());
        }
        return map;
    }

    public double tongLuong() {
        double tong = 0;
        for (NhanSu ns : dsNhanSu) {
            tong += ns.tinhLuong();
        }
        return tong;
    }

    public NhanSu luongCaoNhat() {
        if (dsNhanSu.isEmpty()) return null;
        NhanSu max = dsNhanSu.get(0);
        for (NhanSu ns : dsNhanSu) {
            if (ns.tinhLuong() > max.tinhLuong()) {
                max = ns;
            }
        }
        return max;
    }

    public boolean doiTenPhong(String ma, String ten) {
        PhongBan pb = timPhongBan(ma);
        if (pb == null || ten == null) return false;
        for (PhongBan khac : dsPhongBan) {
            if (khac != pb && khac.getTenPB().equalsIgnoreCase(ten.trim())) return false;
        }
        pb.setTenPB(ten);
        return true;
    }

    public double luongTrungBinh() {
        if (dsNhanSu.isEmpty()) return 0;
        return tongLuong() / dsNhanSu.size();
    }

    public NhanSu luongThapNhat() {
        NhanSu min = null;
        for (NhanSu ns : dsNhanSu) {
            if (min == null || ns.tinhLuong() < min.tinhLuong()) min = ns;
        }
        return min;
    }

    private String loiDoc = "";
    public String getLoiDoc() { return loiDoc; }

    // Ghi xong tệp tạm mới thay tệp chính. Giữ một phiên bản trước đó.
    public void luuFile(String duongDan) throws IOException {
        Path dich = Path.of(duongDan).toAbsolutePath();
        Path tam = Files.createTempFile(dich.getParent(), "qlns-", ".tmp");
        try {
            try (PrintWriter out = new PrintWriter(tam.toFile(), StandardCharsets.UTF_8)) {
                out.println("[PHONGBAN]");
                for (PhongBan pb : dsPhongBan) {
                    out.println(pb.getMaPB() + "|" + pb.getTenPB());
                }
                out.println("[NHANSU]");
                for (NhanSu ns : dsNhanSu) out.println(ns.toDataLine());
                if (out.checkError()) throw new IOException("Ghi dữ liệu thất bại.");
            }
            if (Files.exists(dich)) {
                if (!Files.isRegularFile(dich)) throw new IOException("Đường dẫn không phải tệp.");
                Files.copy(dich, Path.of(dich + ".bak"), StandardCopyOption.REPLACE_EXISTING);
            }
            try {
                Files.move(tam, dich, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tam, dich, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tam);
        }
    }

    // Đọc toàn bộ vào danh sách tạm để lỗi một dòng không làm mất phiên hiện tại.
    public boolean docFile(String duongDan) {
        QuanLyNhanSu tam = new QuanLyNhanSu();
        tam.dsPhongBan.clear();
        HashSet<String> maDaDoc = new HashSet<>();
        int dong = 0;
        int phan = 0;
        loiDoc = "";
        try (BufferedReader br = new BufferedReader(
                new FileReader(new File(duongDan), StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                dong++;
                if (dong == 1 && line.startsWith("\uFEFF")) line = line.substring(1);
                line = line.trim();
                if (line.isEmpty()) continue;
                if (phan == 0 && line.equals("[PHONGBAN]")) {
                    phan = 1;
                    continue;
                }
                if (phan == 1 && line.equals("[NHANSU]")) {
                    phan = 2;
                    continue;
                }
                String[] a = line.split("\\|", -1);
                for (int i = 0; i < a.length; i++) a[i] = a[i].trim();
                if (phan == 1) {
                    if (a.length != 2 || !tam.themPhongBan(new PhongBan(a[0], a[1])))
                        throw new IOException("Phòng sai định dạng hoặc trùng mã, tên.");
                } else if (phan == 2) {
                    NhanSu ns = docNhanSu(a);
                    if (!maDaDoc.add(ns.getMaNV().toUpperCase(Locale.ROOT)))
                        throw new IOException("Trùng mã " + ns.getMaNV());
                    if (!tam.themNhanSu(ns)) throw new IOException("Kiểm tra phòng, mã và lương.");
                } else throw new IOException("Thiếu [PHONGBAN].");
            }
            if (phan != 2) throw new IOException("Thiếu tiêu đề dữ liệu.");
        } catch (IOException | IllegalArgumentException | java.time.DateTimeException ex) {
            loiDoc = "Dòng " + dong + " – " + ex.getMessage();
            return false;
        }
        dsPhongBan.clear();
        dsPhongBan.addAll(tam.dsPhongBan);
        dsNhanSu.clear();
        dsNhanSu.addAll(tam.dsNhanSu);
        return true;
    }

    private NhanSu docNhanSu(String[] a) throws IOException {
        if (a.length < 9) throw new IOException("Thiếu trường nhân sự.");
        LocalDate ngay = LocalDate.parse(a[3], NhanSu.DATE_FORMAT);
        double luong = Double.parseDouble(a[7]);
        double heSo = Double.parseDouble(a[8]);
        if (a.length == 9 && (a[0].equalsIgnoreCase("Nhân viên") || a[0].equalsIgnoreCase("Nhan vien")))
            return new NhanVien(a[1],a[2],ngay,a[4],a[5],a[6],luong,heSo);
        if (a.length != 10) throw new IOException("Sai chức vụ hoặc số trường.");
        double them = Double.parseDouble(a[9]);
        if (a[0].equalsIgnoreCase("Trưởng phòng") || a[0].equalsIgnoreCase("Truong phong"))
            return new TruongPhong(a[1],a[2],ngay,a[4],a[5],a[6],luong,heSo,them);
        if (a[0].equalsIgnoreCase("Giám đốc") || a[0].equalsIgnoreCase("Giam doc"))
            return new GiamDoc(a[1],a[2],ngay,a[4],a[5],a[6],luong,heSo,them);
        throw new IOException("Chức vụ không hợp lệ.");
    }
}
