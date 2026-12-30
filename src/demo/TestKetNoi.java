package demo;

import dao.KhachHangDAO;
import db.DBConnect;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;

public class TestKetNoi {
    public static void main(String[] args) {
        try (Connection conn = DBConnect.getConnection()) {
            DatabaseMetaData md = conn.getMetaData();
            System.out.println("Ket noi thanh cong");
            System.out.println("CSDL   : " + conn.getCatalog());
            System.out.println("May chu: " + md.getDatabaseProductName()
                    + " " + md.getDatabaseProductVersion());
            int soKH = new KhachHangDAO().layTatCa().size();
            System.out.println("So khach hang trong bang customers: " + soKH);
        } catch (SQLException e) {
            System.out.println("loi ket noi: " + e.getMessage());
        }
    }
}
