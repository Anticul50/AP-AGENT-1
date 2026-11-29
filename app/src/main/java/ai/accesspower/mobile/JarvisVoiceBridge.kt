package ai.accesspower.mobile
import android.content.Context
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
object JarvisVoiceBridge {
 fun call(context: Context, method: String, vararg args: Any): String? = try {
  synchronized(Python::class.java) { if (!Python.isStarted()) Python.start(AndroidPlatform(context.applicationContext)) }
  Python.getInstance().getModule("voice_bridge").callAttr(method, *args).toString()
 } catch (_: Exception) { null } catch (_: LinkageError) { null }
}
