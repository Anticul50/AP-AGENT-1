package ai.accesspower.mobile

import java.text.Normalizer
import java.util.Locale

/** Deterministic local intent parser. Never claims an external action succeeded. */
object LocalBackend {
 data class Intent(val action: String, val argument: String = "")
 private fun normalize(s: String) = Normalizer.normalize(s, Normalizer.Form.NFD)
  .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)
 fun parse(input: String): Intent {
  val text = input.trim()
  if (text.isEmpty() || text.length > 10000) return Intent("invalid")
  val normalized = normalize(text)
  val exact = mapOf("stare telefon" to "phone_status", "baterie" to "phone_status", "aprinde lanterna" to "torch_on", "stinge lanterna" to "torch_off", "aplicatii ai" to "ai_apps", "aplicatii" to "apps", "resurse" to "resources", "dispozitiv" to "resources", "istoric" to "history")
  exact[normalized]?.let { return Intent(it) }
  val prefixes = listOf("deschide site " to "website", "deschide aplicatia " to "open_app", "deschide " to "open_app", "cauta " to "search", "recomanda " to "recommend")
  for ((prefix, action) in prefixes) if (normalized.startsWith(prefix)) {
   val arg = text.substring(prefix.length).trim()
   if (arg.isEmpty()) return Intent("invalid")
   if (action == "open_app" && normalize(arg).startsWith("documentul ")) return Intent("unavailable")
   return Intent(action, arg)
  }
  return Intent("unavailable")
 }
}
