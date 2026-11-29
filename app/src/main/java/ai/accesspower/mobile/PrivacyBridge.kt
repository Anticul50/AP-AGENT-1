package ai.accesspower.mobile

import android.content.Context
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform

object PrivacyBridge {
    @Synchronized fun scrub(context: Context, text: String): String? = try {
        if (!Python.isStarted()) Python.start(AndroidPlatform(context.applicationContext))
        Python.getInstance().getModule("jarvis.utils.redact")
            .callAttr("scrub_secrets", text).toJava(String::class.java)
    } catch (_: Exception) { null } catch (_: LinkageError) { null }
}
