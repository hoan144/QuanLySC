package dao;

import db.DBConnect;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import model.LichDat;

public class LichDatDAO {

    private LichDat docDong(ResultSet rs) throws SQLException {
        String tenKH = rs.getString("full_name");
        return new LichDat(
                rs.getString("booking_id"),
                rs.getString("court_id"),
                rs.getString("customer_id"),
                tenKH == null ? "" : tenKH,
                LocalDate.parse(rs.getString("booking_date")),
                LocalTime.parse(rs.getString("start_time")),
                LocalTime.parse(rs.getString("end_time")),
                rs.getString("status")
        );
    }

    // ngay = null: mọi ngày; maSan, khach rỗng: không lọc
    public List<LichDat> timKiem(LocalDate ngay, String maSan, String khach) throws SQLException {
        String sql = "SELECT b.booking_id, b.court_id, b.customer_id, c.full_name,"
                   + " b.booking_date, b.start_time, b.end_time, b.status"
                   + " FROM bookings b LEFT JOIN customers c ON c.customer_id = b.customer_id"
                   + " WHERE b.court_id LIKE ?"
                   + " AND (b.customer_id LIKE ? OR c.full_name LIKE ?)";
        if (ngay != null) {
            sql += " AND b.booking_date = ?";
        }
        sql += " ORDER BY b.booking_date DESC, b.start_time";

        List<LichDat> ds = new ArrayList<>();
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + maSan.trim() + "%");
            ps.setString(2, "%" + khach.trim() + "%");
            ps.setString(3, "%" + khach.trim() + "%");
            if (ngay != null) {
                ps.setString(4, ngay.toString());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ds.add(docDong(rs));
            }
        }
        return ds;
    }

    // Trả về false nếu sân đã có người đặt trong khung giờ này
    public boolean them(LichDat ld) throws SQLException {
        String sql = "INSERT INTO bookings (court_id, customer_id, booking_date, start_time,"
                   + " end_time, status, booking_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        return luu(sql, ld);
    }

    public boolean sua(LichDat ld) throws SQLException {
        String sql = "UPDATE bookings SET court_id = ?, customer_id = ?, booking_date = ?,"
                   + " start_time = ?, end_time = ?, status = ?"
                   + " WHERE booking_id = ? AND status <> 'Đã thanh toán'";
        return luu(sql, ld);
    }

    // Kiểm tra trùng giờ và ghi trong cùng một transaction
    private boolean luu(String sql, LichDat ld) throws SQLException {
        try (Connection c = DBConnect.getConnection()) {
            c.setTransactionIsolation(Connection.TRANSACTION_SERIALIZABLE);
            c.setAutoCommit(false);
            // Đóng kết nối khi chưa commit thì MySQL tự rollback

            if (!ld.getTrangThai().equals("Hủy") && biTrung(c, ld)) {
                return false;
            }
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setString(1, ld.getMaSan());
                ps.setString(2, ld.getMaKH());
                ps.setString(3, ld.getNgayDat().toString());
                ps.setString(4, ld.getGioBatDau().toString());
                ps.setString(5, ld.getGioKetThuc().toString());
                ps.setString(6, ld.getTrangThai());
                ps.setString(7, ld.getMaDat());
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Lịch đã thanh toán hoặc không còn tồn tại.");
                }
            }
            c.commit();
            return true;
        }
    }

    private boolean biTrung(Connection c, LichDat ld) throws SQLException {
        String sql = "SELECT booking_id FROM bookings"
                   + " WHERE court_id = ? AND booking_date = ? AND booking_id <> ?"
                   + " AND status <> 'Hủy' AND start_time < ? AND end_time > ? FOR UPDATE";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ld.getMaSan());
            ps.setString(2, ld.getNgayDat().toString());
            ps.setString(3, ld.getMaDat());
            ps.setString(4, ld.getGioKetThuc().toString());
            ps.setString(5, ld.getGioBatDau().toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean huy(String maDat) throws SQLException {
        return capNhat("UPDATE bookings SET status = 'Hủy'"
                     + " WHERE booking_id = ? AND status <> 'Đã thanh toán'", maDat);
    }

    public boolean xoa(String maDat) throws SQLException {
        return capNhat("DELETE FROM bookings WHERE booking_id = ? AND status <> 'Đã thanh toán'", maDat);
    }

    private boolean capNhat(String sql, String maDat) throws SQLException {
        try (Connection c = DBConnect.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maDat);
            return ps.executeUpdate() > 0;
        }
    }
}
