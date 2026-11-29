package ai.accesspower.mobile

sealed interface ActionPlan {
 data object ReadScreen : ActionPlan
 data object Back : ActionPlan
 data object Home : ActionPlan
 data class Click(val label: String) : ActionPlan
 data class Scroll(val direction: String) : ActionPlan
 companion object {
  fun parse(command: String): ActionPlan? = when(command.trim().lowercase(java.util.Locale.ROOT)) {
   "citește ecranul", "citeste ecranul" -> ReadScreen
   "înapoi", "inapoi" -> Back
   "acasă", "acasa" -> Home
   "derulează jos", "deruleaza jos" -> Scroll("down")
   "derulează sus", "deruleaza sus" -> Scroll("up")
   "derulează stânga", "deruleaza stanga" -> Scroll("left")
   "derulează dreapta", "deruleaza dreapta" -> Scroll("right")
   else -> Regex("^(?:apasă|apasa) pe (.{1,120})$", RegexOption.IGNORE_CASE).matchEntire(command.trim())?.groupValues?.get(1)?.trim()?.takeIf { it.isNotEmpty() }?.let { Click(it) }
  }
 }
}
