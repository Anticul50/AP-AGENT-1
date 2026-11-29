package ai.accesspower.mobile

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.util.Locale

class DeviceBridge(private val context: Context) {
 data class App(val name: String, val packageName: String)
 fun apps(): List<App> = context.packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0).map { App(it.loadLabel(context.packageManager).toString(), it.activityInfo.packageName) }.distinctBy { it.packageName }.sortedBy { it.name.lowercase(Locale.ROOT) }
 fun openApp(name: String): String {
  val matches = apps().filter { it.name.equals(name.trim(), true) || it.packageName.equals(name.trim(), true) }
  if (matches.size != 1) return if (matches.isEmpty()) "Aplicația nu a fost găsită. Folosește comanda aplicații." else "Mai multe aplicații au acest nume. Folosește identificatorul pachetului."
  val intent = context.packageManager.getLaunchIntentForPackage(matches.single().packageName) ?: return "Aplicația nu poate fi lansată."
  return launch(intent, "Aplicația ${matches.single().name} a fost lansată.")
 }
 fun openWeb(raw: String): String {
  val uri = Uri.parse(if (raw.contains("://")) raw else "https://$raw")
  if (uri.scheme !in listOf("https", "http") || uri.host.isNullOrBlank() || uri.userInfo != null) return "Adresă web invalidă."
  return launch(Intent(Intent.ACTION_VIEW, uri), "Adresa a fost transferată browserului.")
 }
 private fun launch(intent: Intent, success: String): String = try { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); success } catch (e: Exception) { "Nu am putut deschide resursa." }
}
