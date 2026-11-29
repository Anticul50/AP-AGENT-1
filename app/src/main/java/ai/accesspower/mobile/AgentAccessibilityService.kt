package ai.accesspower.mobile

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AgentAccessibilityService : AccessibilityService() {
 companion object { var active: AgentAccessibilityService? = null; private set }
 private var overlay: AgentOverlay? = null
 private val prefs by lazy { getSharedPreferences("agent_local", MODE_PRIVATE) }
 private val listener = android.content.SharedPreferences.OnSharedPreferenceChangeListener { _, key -> if(key == "overlay") updateOverlay() }
 private fun updateOverlay() { if(prefs.getBoolean("overlay",false)) overlay?.show() else overlay?.hide() }
 override fun onServiceConnected() { super.onServiceConnected(); active = this; overlay = AgentOverlay(this) { readScreen() }; prefs.registerOnSharedPreferenceChangeListener(listener); updateOverlay() }
 override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
 override fun onInterrupt() {}
 override fun onDestroy() { prefs.unregisterOnSharedPreferenceChangeListener(listener); overlay?.hide(); if (active === this) active = null; super.onDestroy() }
 fun scrollScreen(direction: String): String {
  val root = rootInActiveWindow ?: return "Ecran indisponibil."
  if (root.packageName?.toString() == packageName || root.isPassword) return "Derulare indisponibilă în acest ecran."
  val dm = resources.displayMetrics
  val w = dm.widthPixels; val h = dm.heightPixels
  if (w < 100 || h < 100) return "Dimensiuni ecran indisponibile."
  val cx = w / 2; val cy = h / 2; val dx = (w * .3f).toInt(); val dy = (h * .3f).toInt()
  val stroke = when(direction) {
   "down" -> com.phoneuse.service.EdgeGuard.Stroke(cx, cy+dy, cx, cy-dy)
   "up" -> com.phoneuse.service.EdgeGuard.Stroke(cx, cy-dy, cx, cy+dy)
   "left" -> com.phoneuse.service.EdgeGuard.Stroke(cx-dx, cy, cx+dx, cy)
   "right" -> com.phoneuse.service.EdgeGuard.Stroke(cx+dx, cy, cx-dx, cy)
   else -> return "Direcție invalidă."
  }
  val g = com.phoneuse.service.EdgeGuard.keepOff(stroke,w,h,w/10,h/10,h/10)
  val path = android.graphics.Path().apply { moveTo(g.x1.toFloat(),g.y1.toFloat()); lineTo(g.x2.toFloat(),g.y2.toFloat()) }
  val gesture = android.accessibilityservice.GestureDescription.Builder().addStroke(android.accessibilityservice.GestureDescription.StrokeDescription(path,0,350)).build()
  return if(dispatchGesture(gesture,null,null)) "Gest de derulare acceptat; rezultatul nu este verificat." else "Gestul nu a fost acceptat."
 }
 fun clickLabel(label: String): String {
  val root = rootInActiveWindow ?: return "Ecran indisponibil."
  val pkg = root.packageName?.toString() ?: return "Aplicație indisponibilă."
  if (pkg == packageName || pkg == "com.android.systemui" || pkg.contains("permissioncontroller") || pkg.contains("packageinstaller")) return "Acțiune indisponibilă în acest ecran."
  fun norm(s: String?) = java.text.Normalizer.normalize(s.orEmpty().trim(), java.text.Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "").lowercase(java.util.Locale.ROOT)
  val wanted = norm(label)
  if (wanted.isBlank()) return "Etichetă invalidă."
  val matches = mutableListOf<Pair<com.phoneuse.screen.UiNode, AccessibilityNodeInfo>>()
  var visited = 0
  fun visit(n: AccessibilityNodeInfo, path: List<Int>) {
   if (path.size > 30 || visited++ >= 300 || !n.isVisibleToUser || n.isPassword || n.isEditable || n.packageName?.toString() != pkg) return
   if (n.isEnabled && n.isClickable && (norm(n.text?.toString()) == wanted || norm(n.contentDescription?.toString()) == wanted)) {
    val r = android.graphics.Rect(); n.getBoundsInScreen(r)
    matches.add(com.phoneuse.screen.UiNode(n.windowId,path,n.className?.toString(),n.text?.toString(),n.contentDescription?.toString(),null,n.viewIdResourceName,com.phoneuse.screen.Bounds(r.left,r.top,r.right,r.bottom)) to n)
   }
   for (i in 0 until minOf(n.childCount,100)) { if (visited >= 300) break; n.getChild(i)?.let { visit(it,path+i) } }
  }
  visit(root, emptyList())
  if (visited >= 300) return "Ecran prea complex; acțiunea nu a fost executată."
  if (matches.size != 1) return if(matches.isEmpty()) "Elementul nu a fost găsit." else "Mai multe elemente au aceeași etichetă."
  val (expected,node) = matches.single()
  if (!node.refresh() || !node.isVisibleToUser || !node.isEnabled || !node.isClickable || node.isPassword || node.isEditable || node.packageName?.toString() != pkg || (norm(node.text?.toString()) != wanted && norm(node.contentDescription?.toString()) != wanted)) return "Elementul s-a schimbat."
  val current = rootInActiveWindow ?: return "Ecranul s-a schimbat."
  if (current.windowId != expected.windowId || current.packageName?.toString() != pkg) return "Ecranul s-a schimbat."
  val r = android.graphics.Rect(); node.getBoundsInScreen(r)
  if (!com.phoneuse.service.NodeMatch.atPath(expected,node.className?.toString(),node.viewIdResourceName,node.text?.toString(),node.contentDescription?.toString(),com.phoneuse.screen.Bounds(r.left,r.top,r.right,r.bottom))) return "Elementul s-a schimbat."
  return if(node.performAction(AccessibilityNodeInfo.ACTION_CLICK)) "Apăsare acceptată; rezultatul nu este verificat." else "Apăsarea nu a fost acceptată."
 }
 fun readScreen(): String {
  val root = rootInActiveWindow ?: return "Ecran indisponibil."
  if (root.packageName?.toString() == packageName) return "AP AGENT este în prim-plan."
  var visited = 0
  fun visit(node: AccessibilityNodeInfo, depth: Int, path: List<Int>): com.phoneuse.screen.UiNode? {
   if (depth > 30 || visited++ >= 300 || node.isPassword || !node.isVisibleToUser) return null
   val rect = android.graphics.Rect(); node.getBoundsInScreen(rect)
   val children = (0 until minOf(node.childCount, 100)).mapNotNull { i ->
    if (visited >= 300) null else node.getChild(i)?.let { visit(it, depth + 1, path + i) }
   }
   return com.phoneuse.screen.UiNode(node.windowId, path, node.className?.toString(),
    if (node.isEditable) null else node.text?.toString()?.take(200),
    if (node.isEditable) null else node.contentDescription?.toString()?.take(200), null, null,
    com.phoneuse.screen.Bounds(rect.left, rect.top, rect.right, rect.bottom),
    clickable = node.isClickable, scrollable = node.isScrollable, enabled = node.isEnabled, children = children)
  }
  val tree = visit(root, 0, emptyList()) ?: return "Ecran indisponibil."
  val dm = resources.displayMetrics
  val snapshot = com.phoneuse.screen.ScreenSnapshot(root.packageName?.toString(), dm.widthPixels, dm.heightPixels, listOf(tree), density = dm.density)
  return com.phoneuse.screen.TreeCompressor.compress(snapshot, 50).text.take(3500)
 }
}
