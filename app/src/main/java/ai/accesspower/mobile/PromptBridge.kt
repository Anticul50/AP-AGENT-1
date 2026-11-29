package ai.accesspower.mobile
import android.content.Context
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import org.json.JSONArray
object PromptBridge {
 @Synchronized fun command(context: Context, action:String, arg:String):String = try {
  if (!Python.isStarted()) Python.start(AndroidPlatform(context.applicationContext))
  val module=Python.getInstance().getModule("prompt_engine")
  val source=java.io.File(context.filesDir,"prompts-original.csv")
  if(!source.exists()) { val temp=java.io.File(context.filesDir,"prompts.tmp"); context.assets.open("prompts/prompts.csv").use { input -> temp.outputStream().use { input.copyTo(it) } }; check(temp.renameTo(source)) }
  val db=java.io.File(context.filesDir,"prompts.sqlite").absolutePath
  module.callAttr("initialize",db,source.absolutePath)
  when(action) {
   "search" -> { val rows=JSONArray(module.callAttr("search",db,arg).toString()); (0 until rows.length()).joinToString("\n") { val r=rows.getJSONObject(it); "${r.getInt("id")}: ${r.getString("title")}" }.ifBlank { "Niciun prompt găsit." } }
   "get" -> module.callAttr("get",db,arg.trim().toInt()).toString().ifBlank { "Prompt inexistent." }
   "save" -> { require(arg.contains("|")); val id=module.callAttr("save",db,arg.substringBefore("|"),arg.substringAfter("|")); "Prompt salvat: $id" }
   else -> "Comandă necunoscută."
  }
 } catch(e:Exception) { "Biblioteca de prompturi nu este disponibilă sau comanda este invalidă." } catch(e:LinkageError) { "Motorul local nu este disponibil." }
}
