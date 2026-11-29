package ai.accesspower.mobile
import android.content.Context
import android.content.Intent
class AIAppInteractor(private val context: Context) {
 fun prepare(command: String): String {
  val request = AIRequest.parse(command) ?: return "Folosește: întreabă ChatGPT: textul întrebării"
  val app = AIAppRegistry.installed(AppAnalyzer(DeviceBridge(context)).inventory()).singleOrNull { it.packageName == request.packageName } ?: return "Aplicația AI nu este disponibilă."
  val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, request.prompt).setPackage(app.packageName)
  return try { context.startActivity(intent); "Text transferat către ${app.name}. Verifică și trimite manual dacă aplicația solicită." } catch(e: Exception) { "Aplicația nu acceptă transferul textului. Deschide-o și introdu întrebarea manual." }
 }
}
