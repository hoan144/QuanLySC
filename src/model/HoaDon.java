package model;
import java.time.LocalDate;

public class HoaDon{
  public String id,bk, note;
  public LocalDate ngay;
  public long san,dv;
  public HoaDon(String id,String bk,LocalDate ngay,long san,long dv,String note){
    this.id=id; this.bk=bk;this.ngay=ngay;
    this.san=san; this.dv=dv;this.note=note;
  }
  public long tong(){ return san+dv; }
}
