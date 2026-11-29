package ai.accesspower.mobile
import android.content.Context
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
object WebBridge {
 fun search(context:Context, query:String):String = try {
  synchronized(Python::class.java) { if(!Python.isStarted()) Python.start(AndroidPlatform(context.applicationContext)) }
  Python.getInstance().getModule("web_bridge").callAttr("search",query).toString()
 } catch(e:Exception) { "Căutarea web nu este disponibilă." } catch(e:LinkageError) { "Motorul web nu este disponibil." }
}
