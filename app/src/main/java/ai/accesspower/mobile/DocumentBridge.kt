package ai.accesspower.mobile
import android.content.Context
import android.net.Uri
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
object DocumentBridge {
 fun search(context:Context, uri:Uri, name:String, query:String):String = try {
  require(name.substringAfterLast('.').lowercase() in setOf("txt","md","csv")) { "Format neacceptat: TXT, MD și CSV sunt disponibile." }
  val bytes=context.contentResolver.openInputStream(uri)?.use { input ->
   val out=java.io.ByteArrayOutputStream(); val buffer=ByteArray(8192)
   while(true) { val n=input.read(buffer); if(n<0) break; require(out.size()+n<=262144) { "Documentul depășește 256 KiB." }; out.write(buffer,0,n) }; out.toByteArray()
  } ?: error("Document indisponibil.")
  val text=Charsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString()
  synchronized(Python::class.java) { if(!Python.isStarted()) Python.start(AndroidPlatform(context.applicationContext)) }
  Python.getInstance().getModule("document_bridge").callAttr("search",text,query).toString()
 } catch(e:Exception) { e.message ?: "Document indisponibil." } catch(e:LinkageError) { "Motor documente indisponibil." }
}
