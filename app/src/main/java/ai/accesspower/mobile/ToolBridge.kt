package ai.accesspower.mobile
import android.content.Context
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
object ToolBridge {
 fun discover(context:Context, query:String):String = try {
  synchronized(Python::class.java) { if(!Python.isStarted()) Python.start(AndroidPlatform(context.applicationContext)) }
  Python.getInstance().getModule("tool_bridge").callAttr("discover",query).toString()
 } catch(e:Exception) { "Registrul instrumentelor indisponibil." } catch(e:LinkageError) { "Registrul instrumentelor indisponibil." }
}
