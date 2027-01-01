package model;

import java.time.LocalDate;
import java.time.LocalTime;

public class LichDat {
    private String maDat;
    private String maSan;
    private String maKH;
    private String tenKH;
    private LocalDate ngayDat;
    private LocalTime gioBatDau;
    private LocalTime gioKetThuc;
    private String trangThai;

    public LichDat(String maDat, String maSan, String maKH, String tenKH, LocalDate ngayDat,
                   LocalTime gioBatDau, LocalTime gioKetThuc, String trangThai) {
        this.maDat = maDat;
        this.maSan = maSan;
        this.maKH = maKH;
        this.tenKH = tenKH;
        this.ngayDat = ngayDat;
        this.gioBatDau = gioBatDau;
        this.gioKetThuc = gioKetThuc;
        this.trangThai = trangThai;
    }

    public String getMaDat() { return maDat; }
    public String getMaSan() { return maSan; }
    public String getMaKH() { return maKH; }
    public String getTenKH() { return tenKH; }
    public LocalDate getNgayDat() { return ngayDat; }
    public LocalTime getGioBatDau() { return gioBatDau; }
    public LocalTime getGioKetThuc() { return gioKetThuc; }
    public String getTrangThai() { return trangThai; }
}
