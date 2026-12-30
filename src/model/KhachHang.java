package model;

public class KhachHang {
    private String maKH;
    private String hoTen;
    private String soDienThoai;
    private String hangThanhVien;
    private String ghiChu;

    public KhachHang(String maKH, String hoTen, String soDienThoai,
                     String hangThanhVien, String ghiChu) {
        this.maKH = maKH;
        this.hoTen = hoTen;
        this.soDienThoai = soDienThoai;
        this.hangThanhVien = hangThanhVien;
        this.ghiChu = ghiChu;
    }

    public String getMaKH() { return maKH; }
    public String getHoTen() { return hoTen; }
    public String getSoDienThoai() { return soDienThoai; }
    public String getHangThanhVien() { return hangThanhVien; }
    public String getGhiChu() { return ghiChu; }

    @Override
    public String toString() {
        return maKH + " - " + hoTen;
    }
}
