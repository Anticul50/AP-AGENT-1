package ai.accesspower.mobile

import android.accessibilityservice.AccessibilityService

object ActionExecutor {
 fun execute(plan: ActionPlan): String {
  val service = AgentAccessibilityService.active ?: return "Serviciul de accesibilitate AP AGENT nu este activ."
  return when(plan) {
   is ActionPlan.Click -> service.clickLabel(plan.label)
   is ActionPlan.Scroll -> service.scrollScreen(plan.direction)
   ActionPlan.ReadScreen -> service.readScreen()
   ActionPlan.Back -> if(service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK)) "Comanda Înapoi acceptată." else "Comanda Înapoi a eșuat."
   ActionPlan.Home -> if(service.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME)) "Comanda Acasă acceptată." else "Comanda Acasă a eșuat."
  }
 }
}
