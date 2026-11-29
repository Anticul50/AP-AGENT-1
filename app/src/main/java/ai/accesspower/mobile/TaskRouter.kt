package ai.accesspower.mobile
import java.text.Normalizer
import java.util.Locale
object TaskRouter {
 fun normalize(text: String) = Normalizer.normalize(text.lowercase(Locale.ROOT), Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
 fun plan(task: String, apps: List<AppProfile>): ExecutionPlan? {
  val s = normalize(task)
  val capability = when {
   Regex("\\b(email|gmail|mail)\\b").containsMatchIn(s) -> Capability.EMAIL
   Regex("\\b(mesaj|whatsapp)\\b").containsMatchIn(s) -> Capability.MESSAGING
   Regex("\\b(fisier|fisiere|documente)\\b").containsMatchIn(s) -> Capability.FILES
   Regex("\\b(browser|site)\\b").containsMatchIn(s) -> Capability.BROWSING
   Regex("\\b(cerceteaza|cercetare|cauta|research)\\b").containsMatchIn(s) -> Capability.RESEARCH
   Regex("\\b(scrie|redacteaza|rezuma)\\b").containsMatchIn(s) -> Capability.WRITING
   Regex("\\b(ai|inteligenta|chatgpt|claude|gemini)\\b").containsMatchIn(s) -> Capability.AI
   else -> return null
  }
  return ExecutionPlan(capability, apps.filter { capability in it.capabilities }.sortedBy { it.name.lowercase(Locale.ROOT) })
 }
}
