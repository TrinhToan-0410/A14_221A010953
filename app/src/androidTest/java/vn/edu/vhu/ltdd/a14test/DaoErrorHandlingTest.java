package vn.edu.vhu.ltdd.a14test;

import androidx.test.core.app.ApplicationProvider;
import org.junit.Test;
import static org.junit.Assert.*;

public class DaoErrorHandlingTest {
 @Test public void duplicateStillReturnsMinusOneWithoutChangingExistingRow() {
  android.content.Context context=ApplicationProvider.getApplicationContext();
  org.junit.Assume.assumeTrue("Fixture chỉ dùng bản debug riêng",context.getPackageName().endsWith(".debug"));
  SinhVienDao dao=new SinhVienDao(context);
  String code="T"+java.util.UUID.randomUUID().toString().replace("-","").substring(0,9);
  SinhVien original=new SinhVien(code,"Dao Kiem Thu","LAB",8.5,null);
  try {
   int before=dao.dem();assertTrue(dao.themMoi(original)>0);
   assertEquals(-1,dao.themMoi(new SinhVien(code,"Ten Trung","KHAC",2,"other@example.com")));
   assertEquals(before+1,dao.dem());
   SinhVien stored=dao.layTheoId(original.getId());
   assertEquals("Dao Kiem Thu",stored.getHoTen());assertEquals(8.5,stored.getDiem(),0);assertNull(stored.getEmail());
  } finally {if(original.getId()>0)dao.xoa(original.getId());dao.dong();}
 }
}
