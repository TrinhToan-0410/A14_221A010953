package vn.edu.vhu.ltdd.a14test.releaseprobe;

/** Framework-only probe: avoids AndroidX/Kotlin references optimized by R8. */
public class SnapshotProbe extends android.app.Instrumentation {
 @Override public void onCreate(android.os.Bundle arguments) {super.onCreate(arguments);start();}
 @Override public void onStart() {
  android.os.Bundle result=new android.os.Bundle();
  try {
   java.io.File file=getTargetContext().getDatabasePath("quanlysv.db");
   org.json.JSONObject snapshot=new org.json.JSONObject();
   try(android.database.sqlite.SQLiteDatabase db=android.database.sqlite.SQLiteDatabase.openDatabase(file.getPath(),null,android.database.sqlite.SQLiteDatabase.OPEN_READONLY)){
    snapshot.put("version",db.getVersion());
    org.json.JSONArray rows=new org.json.JSONArray();
    try(android.database.Cursor c=db.rawQuery("SELECT * FROM sinh_vien ORDER BY id",null)){
     while(c.moveToNext()){
      org.json.JSONObject row=new org.json.JSONObject();
      for(int i=0;i<c.getColumnCount();i++){
       Object value;
       switch(c.getType(i)){
        case android.database.Cursor.FIELD_TYPE_NULL:value=org.json.JSONObject.NULL;break;
        case android.database.Cursor.FIELD_TYPE_INTEGER:value=c.getLong(i);break;
        case android.database.Cursor.FIELD_TYPE_FLOAT:value=c.getDouble(i);break;
        default:value=c.getString(i);
       }
       row.put(c.getColumnName(i),value);
      }
      rows.put(row);
     }
    }
    snapshot.put("rows",rows);
   }
   result.putString("stream","SNAPSHOT:"+snapshot.toString()+"\n");
   finish(android.app.Activity.RESULT_OK,result);
  }catch(Exception e){result.putString("stream","PROBE FAILED: "+e.toString());finish(android.app.Activity.RESULT_CANCELED,result);}
 }
}
