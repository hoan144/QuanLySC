/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package ui;
import dao.DichVuDAO;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.DichVu;

/**
 *
 * @author hp_pc
 */
public class DichVuUI extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(DichVuUI.class.getName());

    /**
     * Creates new form DichVuUI
     */
        private final DichVuDAO dao = new DichVuDAO();
    private DefaultTableModel tableModel;
    private final DecimalFormat fmtGia = new DecimalFormat("#,###");

    public DichVuUI() {
        initComponents();
        setTitle("Quản lý Dịch vụ & Đồ bán kèm");
        setLocationRelativeTo(null); // Căn giữa màn hình

        // Cấu hình bảng chỉ đọc và chỉ chọn 1 dòng
        tableModel = new DefaultTableModel(
            new String[]{"Mã DV", "Tên dịch vụ", "Loại dịch vụ", "Đơn vị tính", "Giá bán/thuê (VNĐ)", "Tồn kho"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblDichVu.setModel(tableModel);
        tblDichVu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Căn phải 2 cột Giá và Tồn kho cho dễ nhìn
        DefaultTableCellRenderer canPhai = new DefaultTableCellRenderer();
        canPhai.setHorizontalAlignment(JLabel.RIGHT);
        tblDichVu.getColumnModel().getColumn(4).setCellRenderer(canPhai);
        tblDichVu.getColumnModel().getColumn(5).setCellRenderer(canPhai);

        // Chuẩn hóa danh sách loại dịch vụ (không dính dấu cách thừa)
        cboLoaiDV.setModel(new DefaultComboBoxModel<>(
            new String[]{"Đồ uống", "Dụng cụ", "Thuê thiết bị", "Khác"}
        ));
        cboLocLoai.setModel(new DefaultComboBoxModel<>(
            new String[]{"Tất cả", "Đồ uống", "Dụng cụ", "Thuê thiết bị", "Khác"}
        ));

        // Gắn sự kiện cho các nút, ô tìm kiếm và bảng
        btnThem.addActionListener(e -> themDichVu());
        btnSua.addActionListener(e -> suaDichVu());
        btnXoa.addActionListener(e -> xoaDichVu());
        btnLamMoi.addActionListener(e -> lamMoi());
        btnTim.addActionListener(e -> timKiem());
        txtTimKiem.addActionListener(e -> timKiem());
        tblDichVu.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                chonDong();
            }
        });

        taiDuLieu("", "Tất cả");
    }

    private void taiDuLieu(String tuKhoa, String loaiDV) {
        if (tableModel == null) return;
        try {
            List<DichVu> ds = dao.timKiem(tuKhoa, loaiDV);
            tableModel.setRowCount(0);
            for (DichVu dv : ds) {
                tableModel.addRow(new Object[]{
                    dv.getMaDV(),
                    dv.getTenDV(),
                    dv.getLoaiDV(),
                    dv.getDonViTinh(),
                    fmtGia.format(dv.getGia()),
                    dv.getSoLuongTon()
                });
            }
            lblTong.setText("Tổng số dịch vụ: " + ds.size());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu: " + e.getMessage());
        }
    }

    private void timKiem() {
        String tuKhoa = txtTimKiem.getText().trim();
        Object selected = cboLocLoai.getSelectedItem();
        String loai = (selected == null) ? "Tất cả" : selected.toString();
        taiDuLieu(tuKhoa, loai);
    }

    private DichVu docForm() {
        String maDV = txtMaDV.getText().trim();
        String tenDV = txtTenDV.getText().trim();
        String loaiDV = cboLoaiDV.getSelectedItem().toString();
        String donVi = txtDonVi.getText().trim();
        String giaStr = txtGia.getText().trim().replace(",", "").replace(".", "").replace(" ", "");
        String slStr = txtSoLuong.getText().trim();

        if (maDV.isEmpty() || tenDV.isEmpty() || donVi.isEmpty() || giaStr.isEmpty() || slStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin dịch vụ!");
            return null;
        }

        long gia;
        try {
            gia = Long.parseLong(giaStr);
            if (gia < 0) {
                JOptionPane.showMessageDialog(this, "Giá bán/thuê phải lớn hơn hoặc bằng 0!");
                return null;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Giá bán/thuê phải là số nguyên hợp lệ!");
            return null;
        }

        int soLuong;
        try {
            soLuong = Integer.parseInt(slStr);
            if (soLuong < 0) {
                JOptionPane.showMessageDialog(this, "Số lượng tồn kho phải lớn hơn hoặc bằng 0!");
                return null;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng tồn kho phải là số nguyên hợp lệ!");
            return null;
        }

        return new DichVu(maDV, tenDV, loaiDV, donVi, gia, soLuong);
    }

    private void chonDong() {
        int row = tblDichVu.getSelectedRow();
        if (row == -1) return;

        txtMaDV.setText(tableModel.getValueAt(row, 0).toString());
        txtTenDV.setText(tableModel.getValueAt(row, 1).toString());
        cboLoaiDV.setSelectedItem(tableModel.getValueAt(row, 2).toString());
        txtDonVi.setText(tableModel.getValueAt(row, 3).toString());
        txtGia.setText(tableModel.getValueAt(row, 4).toString().replace(",", "").replace(".", ""));
        txtSoLuong.setText(tableModel.getValueAt(row, 5).toString());
        txtMaDV.setEditable(false); // Khóa Mã DV khi đang sửa
    }

    private void themDichVu() {
        DichVu dv = docForm();
        if (dv == null) return;
        try {
            if (dao.them(dv)) {
                JOptionPane.showMessageDialog(this, "Thêm dịch vụ thành công!");
                lamMoi();
            }
        } catch (SQLException e) {
            xuLyLoiSQL(e);
        }
    }

    private void suaDichVu() {
        if (tblDichVu.getSelectedRow() == -1 && txtMaDV.isEditable()) {
            JOptionPane.showMessageDialog(this, "Hãy chọn dịch vụ cần sửa trên bảng!");
            return;
        }
        DichVu dv = docForm();
        if (dv == null) return;
        try {
            if (dao.sua(dv)) {
                JOptionPane.showMessageDialog(this, "Cập nhật dịch vụ thành công!");
                lamMoi();
            } else {
                JOptionPane.showMessageDialog(this, "Không tìm thấy mã dịch vụ để cập nhật!");
            }
        } catch (SQLException e) {
            xuLyLoiSQL(e);
        }
    }

    private void xoaDichVu() {
        int row = tblDichVu.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Hãy chọn dịch vụ cần xóa trên bảng!");
            return;
        }
        String maDV = tableModel.getValueAt(row, 0).toString();
        int chon = JOptionPane.showConfirmDialog(
            this,
            "Bạn có chắc muốn xóa dịch vụ " + maDV + "?",
            "Xác nhận xóa",
            JOptionPane.YES_NO_OPTION
        );
        if (chon != JOptionPane.YES_OPTION) return;

        try {
            if (dao.xoa(maDV)) {
                JOptionPane.showMessageDialog(this, "Xóa dịch vụ thành công!");
                lamMoi();
            }
        } catch (SQLException e) {
            xuLyLoiSQL(e);
        }
    }

    private void lamMoi() {
        txtMaDV.setText("");
        txtTenDV.setText("");
        cboLoaiDV.setSelectedIndex(0);
        txtDonVi.setText("");
        txtGia.setText("");
        txtSoLuong.setText("");
        txtTimKiem.setText("");
        cboLocLoai.setSelectedIndex(0);
        txtMaDV.setEditable(true);
        tblDichVu.clearSelection();
        taiDuLieu("", "Tất cả");
    }

    private void xuLyLoiSQL(SQLException e) {
        if (e.getErrorCode() == 1062) {
            JOptionPane.showMessageDialog(this, "Mã dịch vụ đã tồn tại!");
        } else if (e.getErrorCode() == 1451) {
            JOptionPane.showMessageDialog(this, "Không thể xóa vì dịch vụ này đang được sử dụng!");
        } else {
            JOptionPane.showMessageDialog(this, "Lỗi CSDL: " + e.getMessage());
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        txtMaDV = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtTenDV = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        cboLoaiDV = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtDonVi = new javax.swing.JTextField();
        txtGia = new javax.swing.JTextField();
        txtSoLuong = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtTimKiem = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        cboLocLoai = new javax.swing.JComboBox<>();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblDichVu = new javax.swing.JTable();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        lblTong = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setText("QUẢN LÝ DỊCH VỤ & ĐỒ BÁN KÈM");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setText("Mã DV:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("Tên dịch vụ:");

        cboLoaiDV.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đồ uống", "Dụng cụ", "Thuê thiết bị", "Khác " }));

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("Loại Dịch Vụ");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setText("Đơn Vị Tính ");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("Giá Bán/Thuê");

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setText("Tồn Kho");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel8.setText("Tìm Kiếm:");

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel9.setText("Loại");

        cboLocLoai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Đồ uống", "Dụng cụ", "Thuê thiết bị", "Khác ", " " }));
        cboLocLoai.addActionListener(this::cboLocLoaiActionPerformed);

        btnTim.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnTim.setText("Tìm Kiếm ");

        tblDichVu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblDichVu);

        btnThem.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnThem.setText("Thêm");

        btnSua.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnSua.setText("Sửa");

        btnXoa.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnXoa.setText("Xóa");

        btnLamMoi.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        btnLamMoi.setText("Làm Mới");

        lblTong.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTong.setText("Tổng số dịch vụ: 0");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(202, 202, 202)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(layout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jScrollPane1)
                        .addContainerGap())
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel2)
                                        .addGap(46, 46, 46)
                                        .addComponent(txtMaDV))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel3)
                                            .addComponent(jLabel4))
                                        .addGap(18, 18, 18)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(txtTenDV)
                                            .addComponent(cboLoaiDV, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                                .addGap(76, 76, 76))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel8)
                                .addGap(3, 3, 3)
                                .addComponent(txtTimKiem)
                                .addGap(26, 26, 26)))
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel7)
                                    .addComponent(jLabel5))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txtDonVi, javax.swing.GroupLayout.DEFAULT_SIZE, 203, Short.MAX_VALUE)
                                    .addComponent(txtGia)
                                    .addComponent(txtSoLuong)))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel9)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cboLocLoai, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnTim, javax.swing.GroupLayout.DEFAULT_SIZE, 107, Short.MAX_VALUE)))
                        .addGap(28, 28, 28))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnThem)
                        .addGap(30, 30, 30)
                        .addComponent(btnSua)
                        .addGap(26, 26, 26)
                        .addComponent(btnXoa)
                        .addGap(32, 32, 32)
                        .addComponent(btnLamMoi)
                        .addGap(132, 132, 132)
                        .addComponent(lblTong)
                        .addContainerGap(71, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtMaDV, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtTenDV, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cboLoaiDV, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4)))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(txtDonVi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(txtGia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(txtSoLuong, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9)
                    .addComponent(cboLocLoai, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTim))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 344, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(29, 29, 29)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem)
                    .addComponent(btnSua)
                    .addComponent(btnXoa)
                    .addComponent(btnLamMoi)
                    .addComponent(lblTong))
                .addContainerGap(62, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void cboLocLoaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboLocLoaiActionPerformed
        timKiem();
        
    }//GEN-LAST:event_cboLocLoaiActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new DichVuUI().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboLoaiDV;
    private javax.swing.JComboBox<String> cboLocLoai;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblTong;
    private javax.swing.JTable tblDichVu;
    private javax.swing.JTextField txtDonVi;
    private javax.swing.JTextField txtGia;
    private javax.swing.JTextField txtMaDV;
    private javax.swing.JTextField txtSoLuong;
    private javax.swing.JTextField txtTenDV;
    private javax.swing.JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
