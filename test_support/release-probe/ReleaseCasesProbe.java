package vn.edu.vhu.ltdd.a14test.releaseprobe;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.*;
import android.widget.EditText;
import org.json.*;

/** Drives real release form handlers; never injects database failures or changes app code. */
public class ReleaseCasesProbe extends Instrumentation {
 private Bundle arguments;
 private volatile boolean go, retry;
 private Activity form;
 private Context target;
 private static final String CODE="996A010953";
 private static final String NAME="Sinh Vien Kiem Thu";
 private String repeated(int count){char[] value=new char[count];java.util.Arrays.fill(value,'Ứ');return new String(value);}
 private String storageClass(){return repeated(5000);}
 private String storageName(){return "Sinh "+repeated(4995);}
 private String storageEmail(){return repeated(4990)+"@a.vn";}
 private void compact(Object value) throws JSONException {
  if(value instanceof JSONObject){JSONObject object=(JSONObject)value;java.util.List<String> keys=new java.util.ArrayList<>();java.util.Iterator<String> iterator=object.keys();while(iterator.hasNext())keys.add(iterator.next());for(String key:keys){Object item=object.get(key);if(item instanceof String&&((String)item).length()>512){String text=(String)item;object.put(key,new JSONObject().put("length",text.length()).put("prefix",text.substring(0,40)).put("suffix",text.substring(text.length()-40)));}else compact(item);}}
  else if(value instanceof JSONArray){JSONArray array=(JSONArray)value;for(int i=0;i<array.length();i++)compact(array.get(i));}
 }
 @Override public void onCreate(Bundle args){super.onCreate(args);arguments=args;start();}
 private int id(String name){return target.getResources().getIdentifier(name,"id",target.getPackageName());}
 private EditText edit(String name){return (EditText)form.findViewById(id(name));}
 private void awaitFocus(){
  long end=SystemClock.uptimeMillis()+30000;
  while(!form.hasWindowFocus()&&SystemClock.uptimeMillis()<end)SystemClock.sleep(200);
  if(!form.hasWindowFocus())throw new IllegalStateException("Form has no window focus; dismiss emulator system dialogs before retrying");
 }
 private void emit(String value){Bundle status=new Bundle();status.putString("stream",value+"\n");sendStatus(1,status);}
 private JSONObject fields() throws Exception {
  JSONObject result=new JSONObject();
  runOnMainSync(()->{
   for(String name:new String[]{"edtMaSv","edtHoTen","edtLop","edtDiem","edtEmail"}){
    try{EditText view=edit(name);JSONObject v=new JSONObject();v.put("text",view.getText().toString());v.put("error",view.getError()==null?JSONObject.NULL:view.getError().toString());result.put(name,v);}catch(JSONException e){throw new RuntimeException(e);}
   }
  });return result;
 }
 private boolean sameText(JSONObject left,JSONObject right) throws JSONException {
  for(String name:new String[]{"edtMaSv","edtHoTen","edtLop","edtDiem","edtEmail"})if(!left.getJSONObject(name).getString("text").equals(right.getJSONObject(name).getString("text")))return false;
  return true;
 }
 private JSONArray rows() throws Exception {
  JSONArray out=new JSONArray();
  try(SQLiteDatabase db=SQLiteDatabase.openDatabase(target.getDatabasePath("quanlysv.db").getPath(),null,SQLiteDatabase.OPEN_READONLY);
      Cursor c=db.rawQuery("SELECT * FROM sinh_vien ORDER BY id",null)){
   while(c.moveToNext()){
    JSONObject row=new JSONObject();
    for(int i=0;i<c.getColumnCount();i++){
     Object v;
     switch(c.getType(i)){
      case Cursor.FIELD_TYPE_NULL:v=JSONObject.NULL;break;
      case Cursor.FIELD_TYPE_INTEGER:v=c.getLong(i);break;
      case Cursor.FIELD_TYPE_FLOAT:v=c.getDouble(i);break;
      default:v=c.getString(i);
     }row.put(c.getColumnName(i),v);
    }out.put(row);
   }
  }return out;
 }
 private void screenshot(String label) throws Exception {
  SystemClock.sleep(2000);
  android.graphics.Bitmap bitmap=getUiAutomation().takeScreenshot();
  if(bitmap==null)throw new IllegalStateException("Screenshot unavailable");
  java.io.ByteArrayOutputStream output=new java.io.ByteArrayOutputStream();
  bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG,100,output);bitmap.recycle();
  emit("IMAGE_"+label+":"+android.util.Base64.encodeToString(output.toByteArray(),android.util.Base64.NO_WRAP));
 }
 private void await(boolean isRetry){
  long end=SystemClock.uptimeMillis()+240000;
  while(!(isRetry?retry:go)&&SystemClock.uptimeMillis()<end)SystemClock.sleep(100);
  if(!(isRetry?retry:go))throw new IllegalStateException("Controller did not signal "+(isRetry?"retry":"go"));
 }
 @Override public void onStart(){
  JSONObject report=new JSONObject();BroadcastReceiver receiver=null;
  try{
   target=getTargetContext();String mode=arguments.getString("case","empty");
   report.put("case",mode);report.put("versionCode",target.getPackageManager().getPackageInfo(target.getPackageName(),0).versionCode);
   if(!target.getPackageName().equals("vn.edu.vhu.ltdd.a14test"))throw new IllegalStateException("Unexpected target package");
   startActivitySync(new Intent().setClassName(target,"vn.edu.vhu.ltdd.a14test.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();
   JSONArray before=rows();report.put("before",before);
   for(int i=0;i<before.length();i++)if(CODE.equals(before.getJSONObject(i).getString("ma_sv")))throw new IllegalStateException("Fixture already exists; use a fresh disposable AVD or remove its fixture explicitly");
   form=startActivitySync(new Intent().setClassName(target,"vn.edu.vhu.ltdd.a14test.FormActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));waitForIdleSync();awaitFocus();
   runOnMainSync(()->{edit("edtMaSv").setText(CODE);edit("edtHoTen").setText(mode.equals("storage")?storageName():NAME);edit("edtLop").setText(mode.equals("storage")?storageClass():"LAB");edit("edtEmail").setText(mode.equals("storage")?storageEmail():"case@example.com");edit("edtDiem").setText(mode.equals("empty")?"":"8.5");});
   waitForIdleSync();report.put("fieldsBefore",fields());
   if(mode.equals("empty")){
    runOnMainSync(()->form.findViewById(id("btnLuu")).performClick());waitForIdleSync();
    JSONObject afterFields=fields();JSONArray after=rows();report.put("fieldsAfter",afterFields);report.put("after",after);report.put("formFinishing",form.isFinishing());report.put("windowFocus",form.hasWindowFocus());report.put("sameRows",before.toString().equals(after.toString()));
    report.put("inputRetained",sameText(report.getJSONObject("fieldsBefore"),afterFields));
    report.put("passed","Chưa nhập điểm".equals(afterFields.getJSONObject("edtDiem").optString("error"))&&CODE.equals(afterFields.getJSONObject("edtMaSv").getString("text"))&&afterFields.getJSONObject("edtMaSv").isNull("error")&&afterFields.getJSONObject("edtHoTen").isNull("error")&&!form.isFinishing()&&before.toString().equals(after.toString())&&report.getBoolean("inputRetained"));
    screenshot("empty");
   }else if(mode.equals("storage")){
    // Open the real form DAO through normal duplicate validation before filling storage.
    // This models an already-open app losing free space, not only a database-open failure.
    final String existingCode=before.getJSONObject(0).getString("ma_sv");
    runOnMainSync(()->{edit("edtMaSv").setText(existingCode);form.findViewById(id("btnLuu")).performClick();});waitForIdleSync();
    report.put("connectionPrimedUsingDuplicateValidation",fields().getJSONObject("edtMaSv").optString("error").contains("đã tồn tại"));
    if(!report.getBoolean("connectionPrimedUsingDuplicateValidation"))throw new IllegalStateException("Could not prime database via duplicate validation");
    runOnMainSync(()->{edit("edtMaSv").setText(CODE);edit("edtMaSv").setError(null);});waitForIdleSync();
    report.put("storagePayloadClassChars",edit("edtLop").getText().length());
    if(report.getInt("storagePayloadClassChars")!=5000||edit("edtHoTen").getText().length()!=5000||edit("edtEmail").getText().length()!=4995)throw new IllegalStateException("Payload was truncated");
    report.put("storagePayloadBytes",(storageClass()+storageName()+storageEmail()).getBytes(java.nio.charset.StandardCharsets.UTF_8).length);
    java.io.File database=target.getDatabasePath("quanlysv.db");report.put("databaseBytesBefore",database.length());report.put("walBytesBefore",new java.io.File(database.getPath()+"-wal").length());report.put("journalBytesBefore",new java.io.File(database.getPath()+"-journal").length());
    receiver=new BroadcastReceiver(){@Override public void onReceive(Context c,Intent i){if(i.getAction().endsWith(".RETRY"))retry=true;else go=true;}};
    IntentFilter filter=new IntentFilter("vn.edu.vhu.ltdd.a14test.probe.GO");filter.addAction("vn.edu.vhu.ltdd.a14test.probe.RETRY");
    if(Build.VERSION.SDK_INT>=33)target.registerReceiver(receiver,filter,Context.RECEIVER_EXPORTED);else target.registerReceiver(receiver,filter);
    emit("STORAGE_READY");await(false);
    runOnMainSync(()->{try{report.put("availableBytesBeforeClick",new StatFs(target.getFilesDir().getPath()).getAvailableBytes());form.findViewById(id("btnLuu")).performClick();report.put("availableBytesAfterClick",new StatFs(target.getFilesDir().getPath()).getAvailableBytes());}catch(JSONException e){throw new RuntimeException(e);}});waitForIdleSync();
    JSONObject errors=fields();JSONArray during=rows();report.put("fieldsOnFull",errors);report.put("rowsOnFull",during);report.put("formRetained",!form.isFinishing());
    report.put("inputRetained",sameText(report.getJSONObject("fieldsBefore"),errors));
    report.put("fullErrorCorrect","Không lưu được dữ liệu. Kiểm tra dung lượng thiết bị.".equals(errors.getJSONObject("edtMaSv").optString("error")));
    report.put("noPartialWrite",before.toString().equals(during.toString()));
    screenshot("full");emit("FULL_RESULT_READY");await(true);
    runOnMainSync(()->form.findViewById(id("btnLuu")).performClick());waitForIdleSync();SystemClock.sleep(500);
    JSONArray after=rows(),oldRows=new JSONArray();boolean saved=false;
    for(int i=0;i<after.length();i++){JSONObject r=after.getJSONObject(i);if(CODE.equals(r.getString("ma_sv"))&&storageName().equals(r.getString("ho_ten"))&&storageClass().equals(r.getString("lop"))&&storageEmail().equals(r.getString("email"))&&r.getDouble("diem")==8.5)saved=true;if(!CODE.equals(r.getString("ma_sv")))oldRows.put(r);}
    report.put("afterRetry",after);report.put("retrySaved",saved&&form.isFinishing()&&after.length()==before.length()+1);
    report.put("existingRowsPreservedAfterRetry",before.toString().equals(oldRows.toString()));
    report.put("passed",report.getBoolean("fullErrorCorrect")&&report.getBoolean("formRetained")&&report.getBoolean("noPartialWrite")&&report.getBoolean("retrySaved")&&report.getBoolean("inputRetained")&&report.getBoolean("existingRowsPreservedAfterRetry"));
   }else throw new IllegalArgumentException("Unknown case");
  }catch(Throwable e){try{report.put("passed",false);report.put("failure",e.toString());}catch(JSONException ignored){}}
  finally{if(receiver!=null)target.unregisterReceiver(receiver);try{compact(report);}catch(JSONException ignored){}Bundle result=new Bundle();result.putString("stream","CASE_RESULT:"+report.toString()+"\n");finish(report.optBoolean("passed")?Activity.RESULT_OK:Activity.RESULT_CANCELED,result);}
 }
}
