/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author hp_pc
 */
public class DichVu {
    private String maDV;
    private String tenDV;
    private String loaiDV;
    private String donViTinh;
    private long gia;
    private int soLuongTon;

    public DichVu(String maDV, String tenDV, String loaiDV,
                  String donViTinh, long gia, int soLuongTon) {
        this.maDV = maDV;
        this.tenDV = tenDV;
        this.loaiDV = loaiDV;
        this.donViTinh = donViTinh;
        this.gia = gia;
        this.soLuongTon = soLuongTon;
    }

    public String getMaDV() { return maDV; }
    public String getTenDV() { return tenDV; }
    public String getLoaiDV() { return loaiDV; }
    public String getDonViTinh() { return donViTinh; }
    public long getGia() { return gia; }
    public int getSoLuongTon() { return soLuongTon; }

    @Override
    public String toString() {
        return maDV + " - " + tenDV;
    }
}
