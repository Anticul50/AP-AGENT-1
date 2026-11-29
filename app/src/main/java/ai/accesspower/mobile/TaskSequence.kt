package ai.accesspower.mobile

/** Local sequential planner. External handoffs are barriers, not completed tasks. */
object TaskSequence {
 data class Plan(val commands: List<String>, val error: String? = null)
 data class Outcome(val text: String, val completed: Boolean)
 data class Report(val outcomes: List<Outcome>, val total: Int) {
  fun render() = outcomes.mapIndexed { i, o -> "${i+1}. ${o.text}" }.joinToString("\n") +
   if(outcomes.size < total) "\nOprit: ${total-outcomes.size} pași neexecutați." else ""
 }
 private val separator = Regex("\\s+(?:și apoi|si apoi|apoi|și|si)\\s+(?=(?:deschide|caut[ăa]|resurse|istoric|aplica[țt]ii|recomand[ăa])(?:\\s|$))", RegexOption.IGNORE_CASE)
 private val safe = setOf("apps", "ai_apps", "resources", "history", "recommend")
 private val handoff = setOf("open_app", "website", "search")
 fun plan(input: String): Plan? {
  val parts = input.trim().split(separator)
  if(parts.size < 2) return null
  if(input.length > 10000 || parts.size > 8) return Plan(emptyList(), "Plan prea lung.")
  if(parts.any { LocalBackend.parse(it).action !in safe + handoff }) return Plan(emptyList(), "Planul conține o comandă nesuportată. Nimic executat.")
  return Plan(parts)
 }
 /** Explicitly confirmed Android steps. Never continue after an unverified action. */
 fun androidPlan(input: String): List<ActionPlan>? {
  if (input.length > 1000) return null
  val parts = input.split(';').map { it.trim() }
  if (parts.size !in 2..8) return null
  return parts.map { ActionPlan.parse(it) ?: return null }
 }
 fun runAndroid(steps: List<ActionPlan>, allowed: () -> Boolean, execute: (ActionPlan) -> Outcome): Report {
  if (steps.size !in 2..8) return Report(emptyList(), steps.size)
  val results = mutableListOf<Outcome>()
  for (step in steps) {
   if (!allowed()) break
   val result = try { execute(step) } catch (e: Exception) { Outcome("Eroare la executarea pasului.", false) }
   results.add(result)
   if (!result.completed || step != ActionPlan.ReadScreen) break
  }
  return Report(results, steps.size)
 }
 fun run(plan: Plan, execute: (String) -> Outcome): Report {
  if(plan.error != null) return Report(listOf(Outcome(plan.error,false)),1)
  val results = mutableListOf<Outcome>()
  for(command in plan.commands) {
   val result = try { execute(command) } catch(e: Exception) { Outcome("Eroare la executarea pasului.",false) }
   results.add(result)
   if(!result.completed || LocalBackend.parse(command).action in handoff) break
  }
  return Report(results,plan.commands.size)
 }
}
