package ui;

import dao.KhachHangDAO;
import dao.LichDatDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import model.KhachHang;
import model.LichDat;

public class LichDatUI extends javax.swing.JFrame {

    private static final DateTimeFormatter NGAY =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter GIO = DateTimeFormatter.ofPattern("H:mm");

    private final LichDatDAO dao = new LichDatDAO();
    private final KhachHangDAO khachDao = new KhachHangDAO();
    private DefaultTableModel tableModel;

    public LichDatUI() {
        initComponents();
        setTitle("Quản lý Lịch đặt sân");
        setLocationRelativeTo(null);

        tableModel = new DefaultTableModel(
            new String[]{"Mã đặt", "Mã sân", "Mã KH", "Khách hàng", "Ngày đặt", "Bắt đầu", "Kết thúc", "Trạng thái"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblLichDat.setModel(tableModel);
        tblLichDat.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        btnThem.addActionListener(e -> luu(true));
        btnSua.addActionListener(e -> luu(false));
        btnHuy.addActionListener(e -> huyHoacXoa(false));
        btnXoa.addActionListener(e -> huyHoacXoa(true));
        btnLamMoi.addActionListener(e -> lamMoi());
        btnTim.addActionListener(e -> taiDuLieu());
        tblLichDat.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                chonDong();
            }
        });

        lamMoi();
    }

    private void taiKhachHang() {
        try {
            cboKhach.removeAllItems();
            for (KhachHang kh : khachDao.layTatCa()) {
                cboKhach.addItem(kh.toString());   // "MaKH - HoTen"
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải khách hàng: " + e.getMessage());
        }
    }

    private void taiDuLieu() {
        try {
            String s = txtTimNgay.getText().trim();
            LocalDate ngay = s.isEmpty() ? null : LocalDate.parse(s, NGAY);
            List<LichDat> ds = dao.timKiem(ngay, txtTimSan.getText(), txtTimKhach.getText());
            tableModel.setRowCount(0);
            for (LichDat ld : ds) {
                tableModel.addRow(new Object[]{
                    ld.getMaDat(), ld.getMaSan(), ld.getMaKH(), ld.getTenKH(),
                    ld.getNgayDat().format(NGAY), ld.getGioBatDau().toString(),
                    ld.getGioKetThuc().toString(), ld.getTrangThai()
                });
            }
            lblTong.setText("Tổng số lịch: " + ds.size());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Ngày tìm kiếm phải có dạng dd/MM/yyyy!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private LichDat docForm() {
        String maDat = txtMaDat.getText().trim();
        String maSan = txtMaSan.getText().trim();
        Object khach = cboKhach.getSelectedItem();
        if (maDat.isEmpty() || maSan.isEmpty() || khach == null) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ Mã đặt, Mã sân và Khách hàng!");
            return null;
        }
        try {
            LocalDate ngay = LocalDate.parse(txtNgay.getText().trim(), NGAY);
            LocalTime batDau = LocalTime.parse(txtBatDau.getText().trim(), GIO);
            LocalTime ketThuc = LocalTime.parse(txtKetThuc.getText().trim(), GIO);
            if (!ketThuc.isAfter(batDau)) {
                JOptionPane.showMessageDialog(this, "Giờ kết thúc phải sau giờ bắt đầu!");
                return null;
            }
            String maKH = khach.toString().split(" - ", 2)[0];
            return new LichDat(maDat, maSan, maKH, "", ngay, batDau, ketThuc,
                    cboTrangThai.getSelectedItem().toString());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Ngày nhập dạng dd/MM/yyyy, giờ dạng HH:mm!");
            return null;
        }
    }

    private void chonDong() {
        int row = tblLichDat.getSelectedRow();
        if (row == -1) return;

        txtMaDat.setText(tableModel.getValueAt(row, 0).toString());
        txtMaSan.setText(tableModel.getValueAt(row, 1).toString());
        String maKH = tableModel.getValueAt(row, 2).toString();
        cboKhach.setSelectedIndex(-1);
        for (int i = 0; i < cboKhach.getItemCount(); i++) {
            if (cboKhach.getItemAt(i).startsWith(maKH + " - ")) {
                cboKhach.setSelectedIndex(i);
            }
        }
        txtNgay.setText(tableModel.getValueAt(row, 4).toString());
        txtBatDau.setText(tableModel.getValueAt(row, 5).toString());
        txtKetThuc.setText(tableModel.getValueAt(row, 6).toString());
        cboTrangThai.setSelectedItem(tableModel.getValueAt(row, 7).toString());
        txtMaDat.setEditable(false); // Khóa Mã đặt khi đang sửa
    }

    private void luu(boolean themMoi) {
        if (!themMoi && txtMaDat.isEditable()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn lịch cần sửa trên bảng!");
            return;
        }
        LichDat ld = docForm();
        if (ld == null) return;
        try {
            if (themMoi ? dao.them(ld) : dao.sua(ld)) {
                JOptionPane.showMessageDialog(this, "Lưu lịch đặt sân thành công!");
                lamMoi();
            } else {
                JOptionPane.showMessageDialog(this, "Sân đã có người đặt trong khung giờ này!");
            }
        } catch (SQLException e) {
            xuLyLoiSQL(e);
        }
    }

    private void huyHoacXoa(boolean xoaHan) {
        int row = tblLichDat.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Hãy chọn một lịch trên bảng!");
            return;
        }
        String maDat = tableModel.getValueAt(row, 0).toString();
        int chon = JOptionPane.showConfirmDialog(this,
                "Bạn có chắc muốn " + (xoaHan ? "xóa" : "hủy") + " lịch " + maDat + "?",
                "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (chon != JOptionPane.YES_OPTION) return;
        try {
            if (xoaHan ? dao.xoa(maDat) : dao.huy(maDat)) {
                lamMoi();
            } else {
                JOptionPane.showMessageDialog(this, "Lịch đã thanh toán hoặc không còn tồn tại!");
            }
        } catch (SQLException e) {
            xuLyLoiSQL(e);
        }
    }

    private void lamMoi() {
        taiKhachHang();
        txtMaDat.setText("");
        txtMaDat.setEditable(true);
        txtMaSan.setText("");
        txtNgay.setText(LocalDate.now().format(NGAY));
        txtBatDau.setText("17:00");
        txtKetThuc.setText("18:00");
        cboTrangThai.setSelectedIndex(0);
        txtTimNgay.setText("");
        txtTimSan.setText("");
        txtTimKhach.setText("");
        tblLichDat.clearSelection();
        taiDuLieu();
    }

    private void xuLyLoiSQL(SQLException e) {
        if (e.getErrorCode() == 1062) {
            JOptionPane.showMessageDialog(this, "Mã đặt sân đã tồn tại!");
        } else if (e.getErrorCode() == 1452) {
            JOptionPane.showMessageDialog(this, "Mã sân hoặc mã khách hàng không tồn tại!");
        } else if (e.getErrorCode() == 1451) {
            JOptionPane.showMessageDialog(this, "Không thể xóa vì lịch này đã có hóa đơn!");
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi CSDL: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTieuDe = new javax.swing.JLabel();
        lblMaDat = new javax.swing.JLabel();
        txtMaDat = new javax.swing.JTextField();
        lblNgay = new javax.swing.JLabel();
        txtNgay = new javax.swing.JTextField();
        lblMaSan = new javax.swing.JLabel();
        txtMaSan = new javax.swing.JTextField();
        lblBatDau = new javax.swing.JLabel();
        txtBatDau = new javax.swing.JTextField();
        lblKhach = new javax.swing.JLabel();
        cboKhach = new javax.swing.JComboBox<>();
        lblKetThuc = new javax.swing.JLabel();
        txtKetThuc = new javax.swing.JTextField();
        lblTrangThai = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        lblTimNgay = new javax.swing.JLabel();
        txtTimNgay = new javax.swing.JTextField();
        lblTimSan = new javax.swing.JLabel();
        txtTimSan = new javax.swing.JTextField();
        lblTimKhach = new javax.swing.JLabel();
        txtTimKhach = new javax.swing.JTextField();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTong = new javax.swing.JLabel();
        tblLichDat = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTieuDe.setText("QUẢN LÝ LỊCH ĐẶT SÂN");
        lblMaDat.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMaDat.setText("Mã đặt:");
        lblNgay.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblNgay.setText("Ngày đặt:");
        lblMaSan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblMaSan.setText("Mã sân:");
        lblBatDau.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblBatDau.setText("Giờ bắt đầu:");
        lblKhach.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblKhach.setText("Khách hàng:");
        lblKetThuc.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblKetThuc.setText("Giờ kết thúc:");
        lblTrangThai.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTrangThai.setText("Trạng thái:");
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đã đặt", "Đang chơi", "Đã thanh toán", "Hủy" }));
        lblTimNgay.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTimNgay.setText("Tìm theo ngày:");
        lblTimSan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTimSan.setText("Sân:");
        lblTimKhach.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTimKhach.setText("Khách (tên/mã):");
        btnTim.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnTim.setText("Tìm kiếm");
        btnThem.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnThem.setText("Thêm");
        btnSua.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSua.setText("Sửa");
        btnHuy.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnHuy.setText("Hủy lịch");
        btnXoa.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnXoa.setText("Xóa");
        btnLamMoi.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLamMoi.setText("Làm mới");
        lblTong.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTong.setText("Tổng số lịch: 0");
        jScrollPane1.setViewportView(tblLichDat);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTieuDe))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblMaDat, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtMaDat, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40)
                        .addComponent(lblNgay, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtNgay, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblMaSan, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtMaSan, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40)
                        .addComponent(lblBatDau, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtBatDau, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblKhach, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboKhach, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(40, 40, 40)
                        .addComponent(lblKetThuc, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtKetThuc, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblTimNgay, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTimNgay, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblTimSan, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTimSan, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblTimKhach, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtTimKhach, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnTim, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 780, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHuy, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)
                        .addComponent(lblTong, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTieuDe, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMaDat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMaDat, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblMaSan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMaSan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblBatDau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtBatDau, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblKhach, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboKhach, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblKetThuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtKetThuc, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTimNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTimNgay, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTimSan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTimSan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTimKhach, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTimKhach, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTim, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHuy, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblTong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new LichDatUI().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboKhach;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblBatDau;
    private javax.swing.JLabel lblKetThuc;
    private javax.swing.JLabel lblKhach;
    private javax.swing.JLabel lblMaDat;
    private javax.swing.JLabel lblMaSan;
    private javax.swing.JLabel lblNgay;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JLabel lblTimKhach;
    private javax.swing.JLabel lblTimNgay;
    private javax.swing.JLabel lblTimSan;
    private javax.swing.JLabel lblTong;
    private javax.swing.JLabel lblTrangThai;
    private javax.swing.JTable tblLichDat;
    private javax.swing.JTextField txtBatDau;
    private javax.swing.JTextField txtKetThuc;
    private javax.swing.JTextField txtMaDat;
    private javax.swing.JTextField txtMaSan;
    private javax.swing.JTextField txtNgay;
    private javax.swing.JTextField txtTimKhach;
    private javax.swing.JTextField txtTimNgay;
    private javax.swing.JTextField txtTimSan;
    // End of variables declaration//GEN-END:variables
}
