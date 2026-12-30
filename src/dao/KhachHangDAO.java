package dao;

import db.DBConnect;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.KhachHang;

public class KhachHangDAO {

    // Chuyển 1 dòng ResultSet thành 1 đối tượng KhachHang
    private KhachHang docDong(ResultSet rs) throws SQLException {
        String ghiChu = rs.getString("notes");
        return new KhachHang(
                rs.getString("customer_id"),
                rs.getString("full_name"),
                rs.getString("phone"),
                rs.getString("membership_tier"),
                ghiChu == null ? "" : ghiChu
        );
    }

    public List<KhachHang> timKiem(String tuKhoa) throws SQLException {
        String kw = (tuKhoa == null) ? "" : tuKhoa.trim();
        String sql = "SELECT customer_id, full_name, phone, membership_tier, notes"
                   + " FROM customers"
                   + " WHERE customer_id LIKE ? OR full_name LIKE ? OR phone LIKE ?"
                   + " ORDER BY customer_id";
        List<KhachHang> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String mau = "%" + kw + "%";
            ps.setString(1, mau);
            ps.setString(2, mau);
            ps.setString(3, mau);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(docDong(rs));
            }
        }
        return ds;
    }

    public List<KhachHang> layTatCa() throws SQLException {
        return timKiem("");                  // LIKE '%%' khớp mọi dòng
    }

    public KhachHang timTheoMa(String maKH) throws SQLException {
        String sql = "SELECT customer_id, full_name, phone, membership_tier, notes"
                   + " FROM customers WHERE customer_id = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maKH);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? docDong(rs) : null;
            }
        }
    }

    public boolean them(KhachHang kh) throws SQLException {
        String sql = "INSERT INTO customers (customer_id, full_name, phone, membership_tier, notes)"
                   + " VALUES (?, ?, ?, ?, ?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kh.getMaKH());
            ps.setString(2, kh.getHoTen());
            ps.setString(3, kh.getSoDienThoai());
            ps.setString(4, kh.getHangThanhVien());
            if (kh.getGhiChu() == null || kh.getGhiChu().trim().isEmpty()) {
                ps.setNull(5, Types.VARCHAR);
            } else {
                ps.setString(5, kh.getGhiChu().trim());
            }
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(KhachHang kh) throws SQLException {
        String sql = "UPDATE customers"
                   + " SET full_name = ?, phone = ?, membership_tier = ?, notes = ?"
                   + " WHERE customer_id = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, kh.getHoTen());
            ps.setString(2, kh.getSoDienThoai());
            ps.setString(3, kh.getHangThanhVien());
            if (kh.getGhiChu() == null || kh.getGhiChu().trim().isEmpty()) {
                ps.setNull(4, Types.VARCHAR);
            } else {
                ps.setString(4, kh.getGhiChu().trim());
            }
            ps.setString(5, kh.getMaKH());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(String maKH) throws SQLException {
        String sql = "DELETE FROM customers WHERE customer_id = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maKH);
            return ps.executeUpdate() > 0;
        }
    }
}
