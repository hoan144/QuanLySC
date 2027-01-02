package dao;
import db.DBConnect;
import java.sql.*;
import java.util.*;
import model.HoaDon;

public class HoaDonDAO {
  public List<HoaDon> tim(String ma,String ngay,Long min,Long max) throws SQLException{
    String q="SELECT * FROM invoices WHERE 1=1";
    var p=new ArrayList<Object>();
    if(!ma.isEmpty()){ q+=" AND invoice_id LIKE ?"; p.add("%"+ma+"%"); }
    if(!ngay.isEmpty()){q+=" AND payment_date=?";p.add(ngay);}
    if(min!=null){ q+=" AND total>=?"; p.add(min);}
    if(max!=null){q+=" AND total<=?";  p.add(max); }
    var ds=new ArrayList<HoaDon>();
    try(var c=DBConnect.getConnection(); var ps=c.prepareStatement(q+" ORDER BY invoice_id")){
      for(int i=0;i<p.size();i++) ps.setObject(i+1,p.get(i));
      var r=ps.executeQuery();
      while(r.next()){
        var n=r.getString("notes");
        ds.add(new HoaDon(r.getString("invoice_id"),r.getString("booking_id"),r.getDate("payment_date").toLocalDate(),
            r.getLong("court_fee"), r.getLong("service_fee"),n==null?"":n));
      }
    }
    return ds;
  }

  public boolean them(HoaDon h) throws SQLException{
    try(var c=DBConnect.getConnection()){
      c.setAutoCommit(false);
      if(!doi(c,"UPDATE bookings SET status='Đã thanh toán' WHERE booking_id=? AND status IN('Đã đặt','Đang chơi')",h.bk)) return false;
      doi(c,"INSERT INTO invoices(booking_id,payment_date,court_fee,service_fee,total,notes,invoice_id) VALUES(?,?,?,?,?,?,?)",
          h.bk,h.ngay.toString(),h.san,h.dv,h.tong(),h.note,h.id);
      c.commit(); return true;
    }
  }
  public boolean sua(HoaDon h) throws SQLException{
    try(var c=DBConnect.getConnection()){
      return doi(c,"UPDATE invoices SET payment_date=?,court_fee=?,service_fee=?,total=?,notes=? WHERE invoice_id=? AND booking_id=?",
          h.ngay.toString(),h.san,h.dv,h.tong(),h.note,h.id,h.bk);
    }
  }
  public boolean xoa(String id) throws SQLException{
    try(var c=DBConnect.getConnection()){
      c.setAutoCommit(false);
      doi(c,"UPDATE bookings SET status='Đang chơi' WHERE booking_id=(SELECT booking_id FROM invoices WHERE invoice_id=?)",id);
      boolean ok=doi(c,"DELETE FROM invoices WHERE invoice_id=?",id);
      c.commit(); return ok;
    }
  }
  private boolean doi(Connection c,String q,Object... a) throws SQLException{
    try(var ps=c.prepareStatement(q)){
      for(int i=0;i<a.length;i++)ps.setObject(i+1,a[i]);
      return ps.executeUpdate()>0;
    }
  }
}