/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author hp_pc
 */
import db.DBConnect;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.DichVu;

public class DichVuDAO {

    // Chuyển 1 dòng ResultSet thành 1 đối tượng DichVu
    private DichVu docDong(ResultSet rs) throws SQLException {
        return new DichVu(
                rs.getString("service_id"),
                rs.getString("service_name"),
                rs.getString("service_type"),
                rs.getString("unit"),
                rs.getLong("price"),
                rs.getInt("stock_quantity")
        );
    }

    // Tìm theo mã / tên / loại, kết hợp lọc theo ComboBox Loại dịch vụ
    public List<DichVu> timKiem(String tuKhoa, String loaiDV) throws SQLException {
        String kw = (tuKhoa == null) ? "" : tuKhoa.trim();
        String loai = (loaiDV == null) ? "" : loaiDV.trim();
        boolean locTheoLoai = !loai.isEmpty() && !loai.equalsIgnoreCase("Tất cả");

        String sql = "SELECT service_id, service_name, service_type, unit, price, stock_quantity"
                   + " FROM services"
                   + " WHERE (service_id LIKE ? OR service_name LIKE ? OR service_type LIKE ?)";
        if (locTheoLoai) {
            sql += " AND service_type = ?";
        }
        sql += " ORDER BY service_id";

        List<DichVu> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            String mau = "%" + kw + "%";
            ps.setString(1, mau);
            ps.setString(2, mau);
            ps.setString(3, mau);
            if (locTheoLoai) {
                ps.setString(4, loai);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(docDong(rs));
            }
        }
        return ds;
    }

    public List<DichVu> timKiem(String tuKhoa) throws SQLException {
        return timKiem(tuKhoa, "Tất cả");
    }

    public List<DichVu> layTatCa() throws SQLException {
        return timKiem("", "Tất cả");
    }

    public DichVu timTheoMa(String maDV) throws SQLException {
        String sql = "SELECT service_id, service_name, service_type, unit, price, stock_quantity"
                   + " FROM services WHERE service_id = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maDV);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? docDong(rs) : null;
            }
        }
    }

    public boolean them(DichVu dv) throws SQLException {
        String sql = "INSERT INTO services (service_id, service_name, service_type, unit, price, stock_quantity)"
                   + " VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, dv.getMaDV());
            ps.setString(2, dv.getTenDV());
            ps.setString(3, dv.getLoaiDV());
            ps.setString(4, dv.getDonViTinh());
            ps.setLong(5, dv.getGia());
            ps.setInt(6, dv.getSoLuongTon());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean sua(DichVu dv) throws SQLException {
        String sql = "UPDATE services"
                   + " SET service_name = ?, service_type = ?, unit = ?, price = ?, stock_quantity = ?"
                   + " WHERE service_id = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, dv.getTenDV());
            ps.setString(2, dv.getLoaiDV());
            ps.setString(3, dv.getDonViTinh());
            ps.setLong(4, dv.getGia());
            ps.setInt(5, dv.getSoLuongTon());
            ps.setString(6, dv.getMaDV());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoa(String maDV) throws SQLException {
        String sql = "DELETE FROM services WHERE service_id = ?";
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maDV);
            return ps.executeUpdate() > 0;
        }
    }
}