package qlns;

import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Giao diện Swing. Quy tắc quản lý danh sách nằm trong QuanLyNhanSu. */
public final class Main extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final String FILE = "data_qlns.txt";
    private static final Color NAVY = new Color(22,48,74);
    private static final Color GREEN = new Color(0,108,100);
    private static final Color BG = new Color(240,245,248);
    private static final Color RED = new Color(161,47,49);
    private static final Color WHITE = Color.WHITE;
    private static final Locale VN = Locale.forLanguageTag("vi-VN");
    private final transient QuanLyNhanSu ql = new QuanLyNhanSu();
    private final transient TaiKhoan admin = new TaiKhoan("admin","admin123");
    private boolean daVao, daSua, daMoTep;
    private String maChon;
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel trangThai = nhan(" ",13,NAVY);
    private final JLabel dem = nhan("",13,GREEN);
    private final JTextField user = new JTextField("admin");
    private final JPasswordField pass = new JPasswordField();
    private final JTextField ma = new JTextField(), ten = new JTextField();
    private final JTextField ngay = new JTextField(), sdt = new JTextField();
    private final JTextField luong = new JTextField(), heSo = new JTextField(), cong = new JTextField();
    private final JLabel loaiCong = nhan("Khoản cộng",13,NAVY);
    private final JComboBox<String> gt = hop("Nam","Nữ");
    private final JComboBox<String> cv = hop("Nhân viên","Trưởng phòng","Giám đốc");
    private final JComboBox<PhongBan> pb = new JComboBox<>();
    private final JComboBox<String> theo = hop("Họ tên","Mã NV","Phòng ban","Chức vụ");
    private final JComboBox<String> xep = hop("Mặc định","Họ tên A–Z","Lương giảm dần");
    private final JTextField tuKhoa = new JTextField(14);
    private String loc = "";
    private int kieuLoc;
    private final JTable ds = bang("Mã NV","Họ tên","Phòng ban","Chức vụ","Lương (đ)");
    private final JTable tong = bang("Mã phòng","Phòng ban","Nhân sự","Quỹ lương (đ)");
    private final JTable phong = bang("Mã phòng","Phòng ban","Nhân sự","Quỹ lương (đ)");
    private final JTable bangLuong = bang("Mã NV","Họ tên","Cơ bản (đ)","Hệ số","Khoản cộng (đ)","Lương (đ)");
    private final JLabel[] so = new JLabel[6];
    private final JTextField maPB = new JTextField(8), tenPB = new JTextField(16);
    private final JComboBox<String> nguoi = new JComboBox<>();
    private final JComboBox<PhongBan> dich = new JComboBox<>();

    public Main() {
        super(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(1110,700));
        tabs.setFont(new Font("SansSerif",Font.BOLD,15));
        tabs.addTab("  Tổng quan  ", tongQuan(false));
        tabs.addTab("  Nhân sự  ", nhanSu());
        tabs.addTab("  Phòng ban  ", phongBan());
        tabs.addTab("  Lương và thống kê  ", tongQuan(true));
        dangNhap();
    }

    // Các thành phần dùng chung cho bốn tab.
    private static JLabel nhan(String t,int size,Color mau) {
        JLabel l = new JLabel(t);
        l.setFont(new Font("SansSerif",Font.BOLD,size));
        l.setForeground(mau);
        return l;
    }
    private static JComboBox<String> hop(String... muc) { return new JComboBox<>(muc); }
    private static JPanel khung(LayoutManager layout, Color mau, int le) {
        JPanel p = new JPanel(layout);
        p.setBackground(mau);
        p.setBorder(new EmptyBorder(le,le,le,le));
        return p;
    }
    private static JPanel hang(Component... ds) {
        JPanel p = khung(new FlowLayout(FlowLayout.LEFT,7,4),WHITE,3);
        for (Component c : ds) p.add(c);
        return p;
    }
    private JButton nut(String t, Color mau, Runnable viec) {
        JButton b = new JButton(t);
        b.setBackground(mau);
        b.setForeground(WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(9,14,9,14));
        b.addActionListener(e -> {
            try { viec.run(); }
            catch (DateTimeParseException ex) { bao("Ngày sinh không hợp lệ. Nhập dd/MM/yyyy.",true); }
            catch (NumberFormatException ex) { bao("Kiểm tra số tiền và hệ số. Không dùng dấu phân cách hàng nghìn.",true); }
            catch (IllegalArgumentException ex) { bao(ex.getMessage(),true); }
        });
        return b;
    }
    private static JTable bang(String... cot) {
        JTable b = new JTable(new DefaultTableModel(cot,0) {
            public boolean isCellEditable(int r,int c) { return false; }
        });
        b.setRowHeight(34);
        b.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        b.setShowVerticalLines(true);
        b.setGridColor(BG);
        b.setSelectionBackground(new Color(198,233,227));
        b.setSelectionForeground(NAVY);
        b.setForeground(NAVY);
        b.setFillsViewportHeight(true);
        b.getTableHeader().setReorderingAllowed(false);
        b.getTableHeader().setPreferredSize(new Dimension(30,36));
        b.getTableHeader().setBackground(new Color(219,232,240));
        b.getTableHeader().setForeground(NAVY);
        b.getColumnModel().getColumn(1).setPreferredWidth(140);
        DefaultTableCellRenderer phai = new DefaultTableCellRenderer();
        phai.setHorizontalAlignment(SwingConstants.RIGHT);
        for (int i=0;i<cot.length;i++) {
            if (cot[i].equals("Hệ số")) {
                DefaultTableCellRenderer giua = new DefaultTableCellRenderer();
                giua.setHorizontalAlignment(SwingConstants.CENTER);
                b.getColumnModel().getColumn(i).setCellRenderer(giua);
            }
            if (cot[i].contains("(đ)")) b.getColumnModel().getColumn(i).setCellRenderer(phai);
        }
        return b;
    }
    private static JScrollPane cuon(JTable b) {
        JScrollPane pane = new JScrollPane(b);
        pane.setColumnHeaderView(b.getTableHeader());
        return pane;
    }
    private static DefaultTableModel model(JTable t) { return (DefaultTableModel)t.getModel(); }
    private static String tien(double x) { return String.format(VN,"%,.0f",x); }
    private void bao(String t,boolean loi) {
        trangThai.setText(t);
        trangThai.setToolTipText(t);
        trangThai.setForeground(loi ? RED : GREEN);
    }
    private void hien(JPanel p) {
        removeAll();
        add(p,BorderLayout.CENTER);
        add(trangThai,BorderLayout.SOUTH);
        trangThai.setBorder(new EmptyBorder(9,20,10,10));
        revalidate();
        repaint();
    }
    private void dangNhap() {
        daVao = false;
        pass.setText("");
        JPanel nen = khung(new GridBagLayout(),NAVY,20);
        JPanel form = khung(new GridLayout(8,1,0,7),WHITE,32);
        form.setPreferredSize(new Dimension(420,400));
        form.add(nhan("QUẢN LÝ NHÂN SỰ",24,NAVY));
        form.add(nhan("Đăng nhập quản trị viên",16,GREEN));
        form.add(new JLabel("Tên đăng nhập"));
        form.add(user);
        form.add(new JLabel("Mật khẩu"));
        form.add(pass);
        form.add(Box.createVerticalStrut(4));
        JButton vao = nut("Đăng nhập",GREEN,this::vao);
        form.add(vao);
        for (ActionListener a : pass.getActionListeners()) pass.removeActionListener(a);
        pass.addActionListener(e -> vao.doClick());
        nen.add(form);
        hien(nen);
        bao("Nhập thông tin tài khoản để mở sổ nhân sự.",false);
    }
    private void vao() {
        boolean ok = admin.kiemTraDangNhap(user.getText(),new String(pass.getPassword()));
        pass.setText("");
        if (!ok) { bao("Sai tên đăng nhập hoặc mật khẩu.",true); return; }
        File f = new File(FILE);
        boolean moi = java.nio.file.Files.notExists(f.toPath());
        if (moi && daMoTep) {
            bao("Tệp đã bị di chuyển. Hãy khôi phục tệp hoặc khởi động lại ứng dụng.",true);
            return;
        }
        if (!moi && !ql.docFile(FILE)) {
            bao("Không mở được tệp. " + ql.getLoiDoc() + "  •  Tệp gốc được giữ nguyên.",true);
            return;
        }
        daVao = true;
        daMoTep = true;
        daSua = moi;
        JPanel p = khung(new BorderLayout(0,10),BG,10);
        JPanel dau = khung(new BorderLayout(),NAVY,12);
        dau.add(nhan("  QUẢN LÝ NHÂN SỰ",22,WHITE),BorderLayout.WEST);
        JPanel phai = hang(nhan("Quản trị viên   ",13,WHITE),nut("Lưu tệp",GREEN,this::luu),
                nut("Đăng xuất",new Color(54,83,110),this::thoat));
        phai.setBackground(NAVY);
        dau.add(phai,BorderLayout.EAST);
        p.add(dau,BorderLayout.NORTH);
        p.add(tabs);
        tabs.setSelectedIndex(0);
        hien(p);
        capNhat();
        bao(moi ? "Phiên mới với 3 phòng mặc định. Chọn Lưu tệp để tạo dữ liệu." : "Đã đọc " + FILE,false);
    }
    private boolean luu() {
        if (!daVao) return false;
        try {
            if (daSua) ql.luuFile(FILE);
            daSua = false;
            bao("Dữ liệu đã được lưu trong " + FILE,false);
            return true;
        } catch (IOException ex) {
            bao("Chưa lưu được dữ liệu. " + ex.getMessage(),true);
            return false;
        }
    }
    private void thoat() {
        if (luu()) dangNhap();
    }

    private JPanel tongQuan(boolean chiTiet) {
        JPanel p = khung(new BorderLayout(0,16),BG,16);
        JPanel tren = khung(new BorderLayout(0,18),BG,0);
        JPanel the = khung(new GridLayout(1,3,16,0),BG,0);
        String[] tenThe = {"Tổng nhân sự","Phòng ban","Tổng quỹ lương (đ)",
                "Thấp nhất (đ)","Trung bình (đ)","Cao nhất (đ)"};
        int dau = chiTiet ? 3 : 0;
        for (int i=dau;i<dau+3;i++) {
            JPanel o = khung(new GridLayout(2,1,0,6),WHITE,18);
            o.add(nhan(tenThe[i],14,NAVY));
            so[i] = nhan("0",26,GREEN);
            o.add(so[i]);
            the.add(o);
        }
        tren.add(the);
        tren.add(nhan(chiTiet ? "Bảng lương theo hồ sơ" : "Phân bổ nhân sự và quỹ lương",18,NAVY),BorderLayout.SOUTH);
        p.add(tren,BorderLayout.NORTH);
        p.add(cuon(chiTiet ? bangLuong : tong));
        p.add(new JLabel(chiTiet ? "Lương = Lương cơ bản × Hệ số + Phụ cấp hoặc thưởng theo chức vụ."
                : "Chọn tab Nhân sự để lập hồ sơ hoặc tab Phòng ban để điều chuyển."),BorderLayout.SOUTH);
        return p;
    }

    private JPanel nhanSu() {
        JPanel p = khung(new BorderLayout(0,10),BG,12);
        JButton tim = nut("Tìm kiếm",GREEN,this::tim);
        tuKhoa.addActionListener(e -> tim.doClick());
        xep.addActionListener(e -> hienDanhSach());
        p.add(hang(theo,tuKhoa,tim,nut("Tất cả",NAVY,this::boLoc),new JLabel("Sắp xếp"),xep,dem),BorderLayout.NORTH);
        ds.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && ds.getSelectedRow()>=0) chonNhanSu();
        });
        p.add(cuon(ds));
        JPanel duoi = khung(new BorderLayout(0,6),WHITE,10);
        JPanel form = khung(new GridLayout(4,5,12,5),WHITE,4);
        for (String t : new String[]{"Mã NV","Họ tên","Ngày sinh (dd/MM/yyyy)","Giới tính","Điện thoại"})
            form.add(nhan(t,13,NAVY));
        for (Component c : new Component[]{ma,ten,ngay,gt,sdt}) form.add(c);
        for (String t : new String[]{"Phòng ban","Chức vụ","Lương cơ bản (đ)","Hệ số"})
            form.add(nhan(t,13,NAVY));
        form.add(loaiCong);
        for (Component c : new Component[]{pb,cv,luong,heSo,cong}) form.add(c);
        cv.addActionListener(e -> doiChucVu());
        duoi.add(form);
        duoi.add(hang(nut("Thêm",GREEN,()->ghi(false)),nut("Sửa",NAVY,()->ghi(true)),
                nut("Xóa",RED,this::xoa),nut("Làm mới",NAVY,this::trang),
                nut("Tính lương",GREEN,this::tinh)),BorderLayout.SOUTH);
        p.add(duoi,BorderLayout.SOUTH);
        return p;
    }
    private void doiChucVu() {
        int i = cv.getSelectedIndex();
        loaiCong.setText(i == 1 ? "Phụ cấp (đ)" : i == 2 ? "Thưởng (đ)" : "Khoản cộng");
        cong.setEnabled(i!=0);
        cong.setText("");
    }
    private void trang() {
        ds.clearSelection();
        maChon = null;
        ma.setEditable(true);
        for (JTextField f : new JTextField[]{ma,ten,ngay,sdt,luong,cong}) f.setText("");
        gt.setSelectedIndex(0);
        cv.setSelectedIndex(0);
        doiChucVu();
        heSo.setText("1");
        if (pb.getItemCount()>0) pb.setSelectedIndex(0);
    }
    private void chonNhanSu() {
        bao("Đã chọn hồ sơ. Chọn Làm mới để nhập người khác.",false);
        maChon = ds.getValueAt(ds.getSelectedRow(),0).toString();
        NhanSu ns = ql.timTheoMa(maChon);
        ma.setText(maChon);
        ma.setEditable(false);
        ten.setText(ns.getHoTen());
        ngay.setText(ns.getNgaySinh().format(NhanSu.DATE_FORMAT));
        gt.setSelectedItem(ns.getGioiTinh());
        sdt.setText(ns.getSdt());
        pb.setSelectedItem(ql.timPhongBan(ns.getMaPhongBan()));
        cv.setSelectedItem(ns.getChucVu());
        luong.setText(String.valueOf(ns.getLuongCoBan()));
        heSo.setText(String.valueOf(ns.getHeSoLuong()));
        if (ns instanceof TruongPhong tp) cong.setText(String.valueOf(tp.getPhuCap()));
        if (ns instanceof GiamDoc gd) cong.setText(String.valueOf(gd.getThuong()));
    }
    private double soNhap(JTextField f) {
        return Double.parseDouble(f.getText().trim().replace(',','.'));
    }
    private NhanSu tuForm() {
        PhongBan donVi = (PhongBan)pb.getSelectedItem();
        if (donVi == null) throw new IllegalArgumentException("Hãy tạo phòng ban trước.");
        LocalDate date = LocalDate.parse(ngay.getText().trim(),NhanSu.DATE_FORMAT);
        String id=ma.getText(), hoten=ten.getText(), g=(String)gt.getSelectedItem();
        String dt=sdt.getText(), phongId=donVi.getMaPB();
        double l=soNhap(luong), h=soNhap(heSo);
        if (cv.getSelectedIndex()==1)
            return new TruongPhong(id,hoten,date,g,dt,phongId,l,h,soNhap(cong));
        if (cv.getSelectedIndex()==2)
            return new GiamDoc(id,hoten,date,g,dt,phongId,l,h,soNhap(cong));
        return new NhanVien(id,hoten,date,g,dt,phongId,l,h);
    }
    private void tinh() {
        double kq = tuForm().tinhLuong();
        if (!Double.isFinite(kq)) throw new IllegalArgumentException("Mức lương quá lớn.");
        bao("Lương theo biểu mẫu của " + ten.getText() + "   •   " + tien(kq) + " đồng",false);
    }
    private void ghi(boolean sua) {
        if (sua && maChon==null) { bao("Chọn hồ sơ cần sửa.",true); return; }
        if (!sua && maChon!=null) { bao("Chọn Làm mới trước khi thêm.",true); return; }
        NhanSu ns = tuForm();
        boolean ok = sua ? ql.suaNhanSu(maChon,ns) : ql.themNhanSu(ns);
        if (ok) thayDoi((sua ? "Đã sửa " : "Đã thêm ") + ns.getMaNV());
        else bao("Kiểm tra mã trùng, phòng và mức lương.",true);
    }
    private void xoa() {
        if (maChon==null) { bao("Chọn hồ sơ cần xóa.",true); return; }
        if (JOptionPane.showConfirmDialog(this,"Xóa hồ sơ " + maChon + "?", "Xác nhận",
                JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION && ql.xoaNhanSu(maChon))
            thayDoi("Đã xóa " + maChon);
    }
    private void tim() {
        kieuLoc = theo.getSelectedIndex();
        loc = tuKhoa.getText().trim();
        hienDanhSach();
    }
    private void boLoc() {
        loc = "";
        tuKhoa.setText("");
        xep.setSelectedIndex(0);
        hienDanhSach();
    }
    // Lọc trước, sau đó chỉ sắp xếp những hồ sơ đã lọc.
    private void hienDanhSach() {
        trang();
        List<NhanSu> kq = ql.layDanhSach();
        if (!loc.isEmpty()) {
            switch (kieuLoc) {
                case 0: kq = ql.timTheoTen(loc); break;
                case 1:
                    NhanSu ns = ql.timTheoMa(loc);
                    kq = ns == null ? List.of() : List.of(ns);
                    break;
                case 2: kq = ql.timTheoPhongBan(loc); break;
                case 3: kq = ql.timTheoChucVu(loc); break;
            }
        }
        if (xep.getSelectedIndex()==1) kq = ql.sapXepTheoTen(kq);
        if (xep.getSelectedIndex()==2) kq = ql.sapXepTheoLuong(kq);
        model(ds).setRowCount(0);
        for (NhanSu ns : kq) {
            String donVi = ql.timPhongBan(ns.getMaPhongBan()).getTenPB();
            model(ds).addRow(new Object[]{ns.getMaNV(),ns.getHoTen(),donVi,ns.getChucVu(),tien(ns.tinhLuong())});
        }
        dem.setText(kq.size()+" hồ sơ");
    }

    private JPanel phongBan() {
        JPanel p = khung(new BorderLayout(0,12),BG,16);
        p.add(nhan("Danh sách phòng ban",18,NAVY),BorderLayout.NORTH);
        p.add(cuon(phong));
        phong.getSelectionModel().addListSelectionListener(e -> {
            int r = phong.getSelectedRow();
            if (r>=0 && !e.getValueIsAdjusting()) {
                maPB.setEditable(false);
                maPB.setText(phong.getValueAt(r,0).toString());
                tenPB.setText(phong.getValueAt(r,1).toString());
            }
        });
        JPanel duoi = khung(new GridLayout(2,1,0,10),BG,0);
        duoi.add(hang(new JLabel("Mã"),maPB,new JLabel("Tên phòng"),tenPB,
                nut("Thêm phòng",GREEN,this::themPhong),nut("Đổi tên",NAVY,this::doiTen),
                nut("Xóa phòng",RED,this::xoaPhong),nut("Làm mới",NAVY,this::trangPhong)));
        nguoi.setPreferredSize(new Dimension(260,30));
        dich.setPreferredSize(new Dimension(200,30));
        duoi.add(hang(new JLabel("Nhân sự"),nguoi,new JLabel("Đến phòng"),dich,
                nut("Chuyển phòng",GREEN,this::chuyen)));
        p.add(duoi,BorderLayout.SOUTH);
        return p;
    }
    private void trangPhong() {
        phong.clearSelection();
        maPB.setEditable(true);
        maPB.setText("");
        tenPB.setText("");
    }
    private void themPhong() {
        if (ql.themPhongBan(new PhongBan(maPB.getText(),tenPB.getText()))) thayDoi("Đã thêm phòng");
        else bao("Mã hoặc tên phòng đã tồn tại.",true);
    }
    private void doiTen() {
        if (phong.getSelectedRow()<0) { bao("Chọn phòng cần đổi tên.",true); return; }
        if (ql.doiTenPhong(maPB.getText(),tenPB.getText())) thayDoi("Đã đổi tên phòng");
        else bao("Tên phòng đã tồn tại.",true);
    }
    private void xoaPhong() {
        if (phong.getSelectedRow()<0) { bao("Chọn phòng cần xóa.",true); return; }
        if (JOptionPane.showConfirmDialog(this,"Xóa phòng " + maPB.getText() + "?","Xác nhận",
                JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION) return;
        if (ql.xoaPhongBan(maPB.getText())) thayDoi("Đã xóa phòng");
        else bao("Hãy chuyển hết nhân sự trước khi xóa phòng.",true);
    }
    private void chuyen() {
        int i = nguoi.getSelectedIndex();
        PhongBan p = (PhongBan)dich.getSelectedItem();
        if (i<0 || p==null) { bao("Chọn nhân sự và phòng đích.",true); return; }
        NhanSu ns = ql.layDanhSach().get(i);
        if (ns.getMaPhongBan().equals(p.getMaPB())) { bao("Nhân sự đã thuộc phòng này.",true); return; }
        if (ql.chuyenPhongBan(ns.getMaNV(),p.getMaPB()))
            thayDoi("Đã chuyển " + ns.getMaNV() + " sang " + p.getTenPB());
    }
    private void thayDoi(String tin) {
        daSua = true;
        capNhat();
        bao(tin + "   •   Chọn Lưu tệp để ghi thay đổi.",false);
    }
    // Sau khi cập nhật, đồng bộ cả bốn tab từ cùng một nguồn dữ liệu.
    private void capNhat() {
        trangPhong();
        model(phong).setRowCount(0);
        model(tong).setRowCount(0);
        model(bangLuong).setRowCount(0);
        pb.removeAllItems();
        dich.removeAllItems();
        nguoi.removeAllItems();
        Map<String,Integer> demPhong = ql.demTheoPhongBan();
        for (PhongBan p : ql.layDanhSachPhongBan()) {
            pb.addItem(p);
            dich.addItem(p);
            Object[] dong = {p.getMaPB(),p.getTenPB(),demPhong.get(p.getTenPB()),tien(p.tongLuong())};
            model(phong).addRow(dong);
            model(tong).addRow(dong);
        }
        for (NhanSu ns : ql.layDanhSach()) {
            nguoi.addItem(ns.getMaNV()+" · "+ns.getHoTen()+" ("+ns.getMaPhongBan()+")");
            double them = 0;
            if (ns instanceof TruongPhong tp) them = tp.getPhuCap();
            if (ns instanceof GiamDoc gd) them = gd.getThuong();
            model(bangLuong).addRow(new Object[]{ns.getMaNV(),ns.getHoTen(),tien(ns.getLuongCoBan()),
                    ns.getHeSoLuong(),tien(them),tien(ns.tinhLuong())});
        }
        so[0].setText(""+ql.layDanhSach().size());
        so[1].setText(""+ql.layDanhSachPhongBan().size());
        so[2].setText(tien(ql.tongLuong()));
        NhanSu min = ql.luongThapNhat(), max = ql.luongCaoNhat();
        so[3].setText(min==null ? "—" : tien(min.tinhLuong()));
        so[4].setText(min==null ? "—" : tien(ql.luongTrungBinh()));
        so[5].setText(max==null ? "—" : tien(max.tinhLuong()));
        boLoc();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Quản lý nhân sự • Bá Khí");
            Main m = new Main();
            f.setContentPane(m);
            f.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            f.addWindowListener(new WindowAdapter() {
                @Override public void windowClosing(WindowEvent e) {
                    if (!m.daVao || m.luu()) f.dispose();
                }
            });
            f.pack();
            f.setMinimumSize(new Dimension(1020,620));
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
