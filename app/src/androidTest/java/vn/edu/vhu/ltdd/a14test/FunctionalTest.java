package vn.edu.vhu.ltdd.a14test;
import androidx.test.core.app.ActivityScenario;
import org.junit.Test;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static org.hamcrest.Matchers.notNullValue;
public class FunctionalTest {
 @Test public void emptyGradeKeepsValidFieldsAndDatabase() {
  android.content.Context context=androidx.test.core.app.ApplicationProvider.getApplicationContext();
  SinhVienDao dao=new SinhVienDao(context);int before=dao.dem();
  try(ActivityScenario<FormActivity> scenario=ActivityScenario.launch(FormActivity.class)) {
   onView(withId(R.id.edtMaSv)).perform(replaceText("995A010953"),closeSoftKeyboard());
   onView(withId(R.id.edtHoTen)).perform(replaceText("Kiem Thu Diem Trong"),closeSoftKeyboard());
   onView(withId(R.id.edtLop)).perform(replaceText("LAB"),closeSoftKeyboard());
   onView(withId(R.id.edtEmail)).perform(replaceText("case@example.com"),closeSoftKeyboard());
   onView(withId(R.id.edtDiem)).perform(replaceText(""),closeSoftKeyboard());
   onView(withId(R.id.btnLuu)).perform(click());
   onView(withId(R.id.edtDiem)).check(matches(hasErrorText("Chưa nhập điểm")));
   onView(withId(R.id.edtMaSv)).check(matches(withText("995A010953")));
   onView(withId(R.id.edtHoTen)).check(matches(withText("Kiem Thu Diem Trong")));
   org.junit.Assert.assertEquals(before,dao.dem());
  } finally {dao.dong();}
 }
 @Test public void searchSurvivesRecreate() {
  try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)) {
   s.onActivity(a->{
    android.view.Menu menu=((androidx.appcompat.widget.Toolbar)a.findViewById(R.id.toolbar)).getMenu();
    menu.findItem(R.id.action_tim).expandActionView();
    ((androidx.appcompat.widget.SearchView)menu.findItem(R.id.action_tim).getActionView()).setQuery("REV_FIND_NOT_PRESENT",false);
   });
   s.recreate();
   s.onActivity(a->{
    android.view.Menu menu=((androidx.appcompat.widget.Toolbar)a.findViewById(R.id.toolbar)).getMenu();
    org.junit.Assert.assertEquals("REV_FIND_NOT_PRESENT",((androidx.appcompat.widget.SearchView)menu.findItem(R.id.action_tim).getActionView()).getQuery().toString());
    org.junit.Assert.assertEquals(0,((androidx.recyclerview.widget.RecyclerView)a.findViewById(R.id.rvSinhVien)).getAdapter().getItemCount());
   });
  }
 }
 @Test public void createDuplicateEditReopenDeleteUndo() {
  android.content.Context context = androidx.test.core.app.ApplicationProvider.getApplicationContext();
  SinhVienDao dao = new SinhVienDao(context);
  String ma = "993A010953";
  for (SinhVien old : dao.danhSach(ma, SinhVienDao.SX_MA_SV)) dao.xoa(old.getId());
  try {
   try(ActivityScenario<FormActivity> s=ActivityScenario.launch(FormActivity.class)) {
    onView(withId(R.id.edtMaSv)).perform(typeText(ma),closeSoftKeyboard());
    onView(withId(R.id.edtHoTen)).perform(replaceText("Kiem Thu Release"));
    onView(withId(R.id.edtDiem)).perform(replaceText("8.5"),closeSoftKeyboard());
    onView(withId(R.id.btnLuu)).perform(click());
   }
   SinhVien sv = dao.danhSach(ma,SinhVienDao.SX_MA_SV).get(0);
   org.junit.Assert.assertEquals(8.5, sv.getDiem(), 0);
   try(ActivityScenario<FormActivity> s=ActivityScenario.launch(FormActivity.class)) {
    onView(withId(R.id.edtMaSv)).perform(typeText(ma),closeSoftKeyboard());
    onView(withId(R.id.edtHoTen)).perform(replaceText("Kiem Thu Trung"));
    onView(withId(R.id.edtDiem)).perform(replaceText("8"),closeSoftKeyboard());
    onView(withId(R.id.btnLuu)).perform(click());
    onView(withId(R.id.edtMaSv)).check(matches(hasErrorText(context.getString(R.string.loi_ma_trung))));
   }
   try(ActivityScenario<FormActivity> s=ActivityScenario.launch(FormActivity.intentSua(context,sv))) {
    onView(withId(R.id.edtHoTen)).perform(replaceText("Kiem Thu Da Sua"),closeSoftKeyboard());
    onView(withId(R.id.btnLuu)).perform(click());
   }
   dao.dong(); dao = new SinhVienDao(context);
   sv = dao.danhSach(ma,SinhVienDao.SX_MA_SV).get(0);
   org.junit.Assert.assertEquals("Kiem Thu Da Sua",sv.getHoTen());
   final SinhVien selected = sv;
   try(ActivityScenario<MainActivity> s=ActivityScenario.launch(MainActivity.class)) {
    s.onActivity(a->a.onBamGiu(selected));
    androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().waitForIdleSync();
    onView(withId(android.R.id.button1)).inRoot(androidx.test.espresso.matcher.RootMatchers.isDialog()).perform(click());
    org.junit.Assert.assertNull(dao.layTheoId(selected.getId()));
    onView(withText(context.getString(R.string.hoan_tac))).perform(click());
    SinhVien restored=dao.danhSach(ma,SinhVienDao.SX_MA_SV).get(0);
    org.junit.Assert.assertEquals(selected.getHoTen(),restored.getHoTen());
    org.junit.Assert.assertEquals(selected.getDiem(),restored.getDiem(),0);
   }
  } finally {
   for(SinhVien sv:dao.danhSach(ma,SinhVienDao.SX_MA_SV)) dao.xoa(sv.getId());
   dao.dong();
  }
 }
 @Test public void invalidGradeShowsError() {
  try(ActivityScenario<FormActivity> scenario=ActivityScenario.launch(FormActivity.class)) {
   onView(withId(R.id.edtMaSv)).perform(typeText("221A010953"),closeSoftKeyboard());
   onView(withId(R.id.edtHoTen)).perform(replaceText("Trịnh Thanh Toàn"));
   onView(withId(R.id.edtDiem)).perform(replaceText("11"),closeSoftKeyboard());
   onView(withId(R.id.btnLuu)).perform(click());
   onView(withId(R.id.edtDiem)).check(matches(hasErrorText("Điểm phải trong khoảng 0–10")));
  }
 }
}
