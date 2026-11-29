package ai.accesspower.mobile

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** Explicitly enabled, non-focusable accessibility overlay. No background screen capture. */
class AgentOverlay(private val service: AccessibilityService, private val read: () -> String) {
 private val wm = service.getSystemService(WindowManager::class.java)
 private var view: LinearLayout? = null
 fun show() {
  if (view != null) return
  val density = service.resources.displayMetrics.density
  fun dp(n: Int) = (n*density).toInt()
  val panel = LinearLayout(service).apply { orientation = LinearLayout.VERTICAL; setPadding(dp(8),dp(8),dp(8),dp(8)); setBackgroundColor(Color.rgb(55,25,90)) }
  val result = TextView(service).apply { setTextColor(Color.WHITE); textSize=16f; maxLines=6; text="AP AGENT"; accessibilityLiveRegion=android.view.View.ACCESSIBILITY_LIVE_REGION_POLITE }
  val controls = LinearLayout(service).apply { orientation=LinearLayout.VERTICAL }
  fun button(label: String, action: () -> Unit) = Button(service).apply { text=label; minHeight=dp(48); setOnClickListener { action() } }
  panel.addView(button("AP AGENT – meniu") { controls.visibility = if(controls.visibility == android.view.View.VISIBLE) android.view.View.GONE else android.view.View.VISIBLE })
  controls.addView(button("Citește ecranul") { result.text=read() })
  controls.addView(button("Înapoi") { result.text=ActionExecutor.execute(ActionPlan.Back) })
  controls.addView(button("Acasă") { result.text=ActionExecutor.execute(ActionPlan.Home) })
  controls.addView(button("Închide meniul") { result.text="AP AGENT"; controls.visibility=android.view.View.GONE })
  controls.addView(button("Oprește fereastra") { service.getSharedPreferences("agent_local",0).edit().putBoolean("overlay",false).apply(); hide() })
  controls.addView(button("Apasă un element") {
   val root = service.rootInActiveWindow
   val targetPackage = root?.packageName?.toString()
   val targetWindow = root?.windowId
   if (targetPackage == null || targetPackage == service.packageName) { result.text="Deschide întâi aplicația țintă."; return@button }
   val input = android.widget.EditText(service).apply { hint="Eticheta exactă"; setSingleLine(true); filters=arrayOf(android.text.InputFilter.LengthFilter(120)) }
   val dialog = android.app.AlertDialog.Builder(service).setTitle("Apasă un element").setView(input).setNegativeButton("Anulează",null).setPositiveButton("Execută") { _, _ ->
    val label=input.text.toString().trim()
    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
     val current=service.rootInActiveWindow
     if (view == null || AgentAccessibilityService.active !== service || current?.packageName?.toString()!=targetPackage || current?.windowId!=targetWindow) result.text="Ecranul s-a schimbat; acțiune anulată."
     else if(label.isNotBlank()) result.text=ActionExecutor.execute(ActionPlan.Click(label))
    },350)
   }.create()
   dialog.window?.setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY)
   runCatching { dialog.show() }.onFailure { result.text="Comanda nu poate fi deschisă." }
  })
  controls.addView(button("Secvență Android") {
   val root = service.rootInActiveWindow
   val pkg = root?.packageName?.toString()
   val window = root?.windowId
   if (pkg == null || pkg == service.packageName) { result.text="Deschide aplicația țintă."; return@button }
   val input = android.widget.EditText(service).apply { hint="citește ecranul; derulează jos"; filters=arrayOf(android.text.InputFilter.LengthFilter(1000)) }
   val dialog = android.app.AlertDialog.Builder(service).setTitle("Confirmă secvența (2–8 pași)").setView(input).setNegativeButton("Anulează",null).setPositiveButton("Execută") { _, _ ->
    val steps = TaskSequence.androidPlan(input.text.toString())
    if (steps == null) { result.text="Secvență invalidă; nimic executat." } else {
     android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
      val report = TaskSequence.runAndroid(steps, {
       val current = service.rootInActiveWindow
       view != null && AgentAccessibilityService.active === service && current?.packageName?.toString() == pkg && current?.windowId == window
      }) { step ->
       val message = ActionExecutor.execute(step)
       TaskSequence.Outcome(message, step == ActionPlan.ReadScreen && message != "Ecran indisponibil." && message != "AP AGENT este în prim-plan.")
      }
      result.text = report.render().ifBlank { "Secvență anulată." }
     },350)
    }
   }.create()
   dialog.window?.setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY)
   runCatching { dialog.show() }.onFailure { result.text="Comanda nu poate fi deschisă." }
  })
  controls.addView(button("Derulează jos") { result.text=ActionExecutor.execute(ActionPlan.Scroll("down")) })
  controls.addView(button("Derulează sus") { result.text=ActionExecutor.execute(ActionPlan.Scroll("up")) })
  controls.addView(result); controls.visibility=android.view.View.GONE; panel.addView(controls)
  val params=WindowManager.LayoutParams(dp(240),WindowManager.LayoutParams.WRAP_CONTENT,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,PixelFormat.TRANSLUCENT).apply { gravity=Gravity.BOTTOM or Gravity.START; y=dp(80) }
  if(runCatching { wm.addView(panel,params) }.isSuccess) view=panel
 }
 fun hide() { view?.let { runCatching { wm.removeView(it) } }; view=null }
}
