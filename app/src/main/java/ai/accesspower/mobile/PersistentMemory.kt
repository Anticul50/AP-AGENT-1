package ai.accesspower.mobile
import android.content.SharedPreferences
class PersistentMemory(private val prefs: SharedPreferences) {
 fun remember(value: String): String {
  val parts = value.split('=', limit=2).map { it.trim() }
  if(parts.size != 2 || parts[0].isBlank() || parts[0].length > 80 || parts[1].isBlank() || parts[1].length > 2000) return "Folosește: memorează cheie=valoare"
  if(!prefs.contains(parts[0]) && prefs.all.size >= 100) return "Memoria este plină."
  prefs.edit().putString(parts[0],parts[1]).apply(); return "Preferință memorată local."
 }
 fun recall(key: String) = prefs.getString(key.trim(),null) ?: "Preferință inexistentă."
 fun clear(): String { prefs.edit().clear().apply(); return "Memoria preferințelor a fost ștearsă." }
}
