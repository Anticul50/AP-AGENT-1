package ai.accesspower.mobile
import android.content.Context
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
object ReasoningBridge {
 fun answer(context:Context, model:String, query:String, data:String):String = try {
  synchronized(Python::class.java) { if(!Python.isStarted()) Python.start(AndroidPlatform(context.applicationContext)) }
  Python.getInstance().getModule("reasoning_bridge").callAttr("answer",model,query,data).toString()
 } catch(e:Exception) { "Motorul AI local indisponibil." } catch(e:LinkageError) { "Motorul AI local indisponibil." }
}
