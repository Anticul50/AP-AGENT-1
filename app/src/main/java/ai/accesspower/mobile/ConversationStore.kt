package ai.accesspower.mobile
import android.content.Context
import android.content.SharedPreferences
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.content.ContentValues
import org.json.JSONArray
import java.util.UUID
class ConversationStore(context:Context, private val prefs:SharedPreferences) {
 data class Turn(val command:String,val answer:String)
 data class Thread(val id:String,val project:String,val turns:List<Turn>) { val title get()=turns.firstOrNull()?.command?.take(80) ?: "Conversație nouă" }
 private val helper=object:SQLiteOpenHelper(context.applicationContext,"agent_conversations.db",null,1){
  override fun onConfigure(db:SQLiteDatabase){db.setForeignKeyConstraintsEnabled(true)}
  override fun onCreate(db:SQLiteDatabase){
   db.execSQL("CREATE TABLE threads(id TEXT PRIMARY KEY, project TEXT NOT NULL)")
   db.execSQL("CREATE TABLE turns(seq INTEGER PRIMARY KEY AUTOINCREMENT, thread_id TEXT NOT NULL REFERENCES threads(id) ON DELETE CASCADE, command TEXT NOT NULL, answer TEXT NOT NULL)")
   db.execSQL("CREATE INDEX turns_thread ON turns(thread_id,seq)")
   db.execSQL("CREATE TABLE metadata(key TEXT PRIMARY KEY,value TEXT NOT NULL)")
  }
  override fun onUpgrade(db:SQLiteDatabase,oldVersion:Int,newVersion:Int){error("Unsupported migration")}
 }
 private val db by lazy { helper.writableDatabase.also { migrate(it) } }
 private fun putMeta(d:SQLiteDatabase,key:String,value:String){d.insertWithOnConflict("metadata",null,ContentValues().apply{put("key",key);put("value",value)},SQLiteDatabase.CONFLICT_REPLACE)}
 private fun meta(d:SQLiteDatabase,key:String)=d.rawQuery("SELECT value FROM metadata WHERE key=?",arrayOf(key)).use{if(it.moveToFirst())it.getString(0) else ""}
 private fun insertThread(d:SQLiteDatabase,id:String,project:String){d.insertOrThrow("threads",null,ContentValues().apply{put("id",id);put("project",project)})}
 private fun insertTurn(d:SQLiteDatabase,id:String,command:String,answer:String){d.insertOrThrow("turns",null,ContentValues().apply{put("thread_id",id);put("command",command);put("answer",answer)})}
 private fun migrate(d:SQLiteDatabase){
  if(meta(d,"migration_v1")=="done")return
  val a=JSONArray(prefs.getString("threads","[]"))
  d.beginTransaction()
  try { for(i in 0 until a.length()){val o=a.getJSONObject(i);val id=o.getString("id");insertThread(d,id,o.optString("project"));val turns=o.getJSONArray("turns");for(j in 0 until turns.length()){val t=turns.getJSONObject(j);insertTurn(d,id,t.getString("command"),t.getString("answer"))}}
   putMeta(d,"active",prefs.getString("active_thread","").orEmpty());putMeta(d,"migration_v1","done");d.setTransactionSuccessful()
  } finally {d.endTransaction()}
 }
 val active:String
  @Synchronized get()=meta(db,"active")
 @Synchronized fun all():List<Thread> = db.rawQuery("SELECT id,project FROM threads ORDER BY rowid",null).use{c->buildList{while(c.moveToNext()){val id=c.getString(0);val project=c.getString(1);val turns=db.rawQuery("SELECT command,answer FROM turns WHERE thread_id=? ORDER BY seq",arrayOf(id)).use{t->buildList{while(t.moveToNext())add(Turn(t.getString(0),t.getString(1)))}};add(Thread(id,project,turns))}}}
 @Synchronized fun start(project:String=""):String {val id=UUID.randomUUID().toString();db.beginTransaction();try{insertThread(db,id,project);putMeta(db,"active",id);db.setTransactionSuccessful()}finally{db.endTransaction()};return id}
 @Synchronized fun open(id:String):Thread?=all().find{it.id==id}?.also{putMeta(db,"active",id)}
 @Synchronized fun append(command:String,answer:String){val id=active.takeIf{a->db.rawQuery("SELECT 1 FROM threads WHERE id=?",arrayOf(a)).use{it.moveToFirst()}}?:start();insertTurn(db,id,command,answer)}
 fun search(query:String)=all().filter { query.isBlank() || ContextIndex.score(query,it.project+" "+it.turns.joinToString(" "){ t->t.command+" "+t.answer })>0 }.reversed()
 fun transcript(id:String=active)=all().find { it.id==id }?.turns?.joinToString("\n\n") { "Tu: ${it.command}\nAP Agent: ${it.answer}" }.orEmpty()
 fun context(query:String,project:String)=all().filter { project.isBlank() || it.project==project }.flatMap { it.turns }.map { it to ContextIndex.score(query,it.command+" "+it.answer) }.filter { it.second>0 }.sortedByDescending { it.second }.take(5).joinToString("\n") { it.first.command.take(300)+" — "+it.first.answer.take(500) }
}
