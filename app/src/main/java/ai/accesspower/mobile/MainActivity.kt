package ai.accesspower.mobile

import android.app.ActivityManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.compose.foundation.clickable
import androidx.compose.ui.text.font.FontWeight
import android.os.StatFs
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.RecognitionListener
import android.speech.tts.UtteranceProgressListener
import android.os.Handler
import android.os.Looper
import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.Role
import android.speech.tts.TextToSpeech
import androidx.activity.result.contract.ActivityResultContracts
import java.util.Locale
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private fun hunterColor(l: Double, c: Double, h: Double): Color {
 val a=c*kotlin.math.cos(h*Math.PI/180); val b=c*kotlin.math.sin(h*Math.PI/180)
 val x=Math.pow(l+0.3963377774*a+0.2158037573*b,3.0)
 val y=Math.pow(l-0.1055613458*a-0.0638541728*b,3.0)
 val z=Math.pow(l-0.0894841775*a-1.2914855480*b,3.0)
 fun gamma(v: Double): Float = (if(v<=0.0031308) 12.92*v else 1.055*Math.pow(v,1.0/2.4)-0.055).coerceIn(0.0,1.0).toFloat()
 return Color(gamma(4.0767416621*x-3.3077115913*y+0.2309699292*z),gamma(-1.2684380046*x+2.6097574011*y-0.3413193965*z),gamma(-0.0041960863*x-0.7034186147*y+1.7076147010*z))
}

class MainActivity : ComponentActivity() {
 private var attachment by mutableStateOf<String?>(null)
 private var attachmentUri by mutableStateOf<Uri?>(null)
 private var attachmentError by mutableStateOf("")
 private val picker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
  if (uri != null) {
   attachmentUri = uri
   attachment = runCatching { contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { if(it.moveToFirst()) it.getString(0) else null } }.getOrNull() ?: "Fișier selectat"
   attachmentError = ""
  }
 }
 private val camera = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
  if (bitmap != null) runCatching {
   val file = java.io.File(cacheDir, "camera-${UUID.randomUUID()}.jpg")
   file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, it) }
   attachmentUri = Uri.fromFile(file); attachment = "Fotografie capturată"; attachmentError = ""
  }.onFailure { attachmentError = "Fotografia nu a putut fi salvată." }
 }
 private var live by mutableStateOf(false)
 private var phase by mutableStateOf("Atinge pentru a vorbi")
 private var level by mutableStateOf(0f)
 private var recognizer: SpeechRecognizer? = null
 private var spoken = ""
 private var speaking = false
 private var utteranceId = ""
 private var lastSpokenAt = 0L
 private var pendingVoice by mutableStateOf("")
 private fun echo(text:String):Boolean = (speaking || android.os.SystemClock.elapsedRealtime()-lastSpokenAt < 1200) && (VoiceEcho.isEcho(text,spoken) || JarvisVoiceBridge.call(this,"is_echo",text,speaking)=="True")
 private fun interruptSpeech() { speaking=false; utteranceId=""; lastSpokenAt=android.os.SystemClock.elapsedRealtime(); tts?.stop(); JarvisVoiceBridge.call(this,"finish") }

 private val handler = Handler(Looper.getMainLooper())
 private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
  if(granted && lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) startLive() else phase = "Microfon indisponibil. Atinge pentru a reîncerca."
 }
 private fun stopLive() {
  live=false; interruptSpeech(); handler.removeCallbacksAndMessages(null); recognizer?.destroy(); recognizer=null; tts?.stop(); level=0f; phase="Atinge pentru a vorbi"
 }
 private fun toggleLive() {
  if(live) stopLive() else if(checkSelfPermission(Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED) permission.launch(Manifest.permission.RECORD_AUDIO) else startLive()
 }
 private fun startLive() {
  if(!SpeechRecognizer.isRecognitionAvailable(this)) { phase="Recunoaștere vocală indisponibilă"; return }
  if(!ttsReady) { phase="Vocea română nu este disponibilă"; return }
  live=true
  JarvisVoiceBridge.call(this,"reset")
  tts?.stop()
  nextListen()
 }
 private fun nextListen() {
  if(!live) return
  recognizer?.destroy()
  val r=runCatching { if(Build.VERSION.SDK_INT>=31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(this)) SpeechRecognizer.createOnDeviceSpeechRecognizer(this) else SpeechRecognizer.createSpeechRecognizer(this) }.getOrElse { stopLive(); phase="Recunoaștere indisponibilă"; return }
  recognizer=r; phase=if(speaking) "Răspund..." else "Ascult..."
  r.setRecognitionListener(object: RecognitionListener {
   override fun onReadyForSpeech(params: Bundle?) { if(live && recognizer===r) phase="Ascult..." }
   override fun onBeginningOfSpeech() {}
   override fun onRmsChanged(rmsdB: Float) { if(live && recognizer===r) level=(rmsdB/10f).coerceIn(0f,1f) }
   override fun onBufferReceived(buffer: ByteArray?) {}
   override fun onEndOfSpeech() { if(live && recognizer===r) phase="Procesez..." }
   override fun onPartialResults(partialResults: Bundle?) {
    if(!live || recognizer!==r || !speaking) return
    val text=partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
    if(text.isNotBlank() && !echo(text) && (VoiceEcho.words(text).size>=2 || VoiceEcho.isStop(text))) { interruptSpeech(); phase="Ascult..." }
   }
   override fun onEvent(eventType: Int, params: Bundle?) {}
   override fun onError(error: Int) {
    if(!live || recognizer!==r) return
    if(error in listOf(SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT, SpeechRecognizer.ERROR_RECOGNIZER_BUSY)) handler.postDelayed({nextListen()},600) else { stopLive(); phase="Eroare vocală ($error). Atinge pentru a reîncerca." }
   }
   override fun onResults(results: Bundle?) {
    if(!live || recognizer!==r) return
    val text=results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
    if(text.isBlank() || echo(text)) { handler.postDelayed({nextListen()},500); return }
    if(TaskRouter.normalize(text.trim()) in listOf("opreste", "stop", "opreste conversatia")) { stopLive(); return }
    interruptSpeech(); JarvisVoiceBridge.call(this@MainActivity,"record",text); phase="Procesez..."
    val answer=if(VoiceManager.canAutoExecute(text)) runCatching { chat(text) }.getOrDefault("Comanda nu a putut fi executată.") else { pendingVoice=text; "Comanda este pregătită pentru confirmare." }
    voiceResult=answer
    if(!live) return
    phase="Răspund..."
    spoken=answer.take(3500); JarvisVoiceBridge.call(this@MainActivity,"start",spoken); speaking=true; utteranceId="live-"+UUID.randomUUID().toString()
    if(tts?.speak(spoken,TextToSpeech.QUEUE_FLUSH,null,utteranceId)!=TextToSpeech.SUCCESS) { stopLive(); phase="Redare vocală indisponibilă" } else handler.postDelayed({nextListen()},250)
   }
  })
  runCatching { r.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply { putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM); putExtra(RecognizerIntent.EXTRA_LANGUAGE,"ro-RO"); putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true); putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS,true) }) }.onFailure { stopLive(); phase="Microfon indisponibil" }
 }
 override fun onPause() { stopLive(); super.onPause() }
 private var voiceResult by mutableStateOf<String?>(null)
 private val memory by lazy { PersistentMemory(getSharedPreferences("agent_preferences", MODE_PRIVATE)) }
 private var voiceCommand by mutableStateOf("")
 private var voiceStatus by mutableStateOf("Voce în curs de inițializare")
 private var ttsReady by mutableStateOf(false)
 private var tts: TextToSpeech? = null
 private val speech = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { response ->
  if (response.resultCode == RESULT_OK) {
   voiceCommand = response.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull().orEmpty()
   voiceStatus = if (voiceCommand.isBlank()) "Nicio comandă detectată." else "Comandă dictată. Verifică și execută."

  } else voiceStatus = "Dictare anulată sau indisponibilă."
 }
 private fun listen() {
  stopLive()
  try { speech.launch(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
   putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
   putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ro-RO")
   putExtra(RecognizerIntent.EXTRA_PROMPT, "Spune comanda pentru AP AGENT")
   putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
  }) } catch (e: Exception) { voiceStatus = "Serviciul de dictare Android nu este disponibil." }
 }
 private fun speak(value: String) {
  if (ttsReady) tts?.speak(value.take(3500), TextToSpeech.QUEUE_FLUSH, null, "agent-result")
 }
 private val backendCoordinator = BackendCoordinator()
 override fun onDestroy() { backendCoordinator.close(); stopLive(); tts?.stop(); tts?.shutdown(); super.onDestroy() }
 private val prefs by lazy { getSharedPreferences("agent_local", MODE_PRIVATE) }
 private fun history(): JSONArray = runCatching { JSONArray(prefs.getString("tasks", "[]") ?: "[]") }.getOrElse { JSONArray() }
 private fun save(command: String, status: String, result: String) {
  val safeCommand = PrivacyBridge.scrub(this, command) ?: return
  val safeResult = PrivacyBridge.scrub(this, result) ?: return
  val old = history(); val next = JSONArray()
  for (i in maxOf(0, old.length()-199) until old.length()) next.put(old.getJSONObject(i))
  next.put(JSONObject().put("id", UUID.randomUUID().toString()).put("command",safeCommand).put("status",status).put("result",safeResult).put("time",System.currentTimeMillis()))
  prefs.edit().putString("tasks",next.toString()).apply()
 }
 private fun resources(): String {
  val m = ActivityManager.MemoryInfo(); (getSystemService(ACTIVITY_SERVICE) as ActivityManager).getMemoryInfo(m)
  return "${Build.MANUFACTURER} ${Build.MODEL}\nAndroid ${Build.VERSION.RELEASE}\nCPU: ${Runtime.getRuntime().availableProcessors()} nuclee disponibile\nRAM disponibilă: ${m.availMem/1048576} MB\nStocare disponibilă: ${StatFs(filesDir.path).availableBytes/1048576} MB"
 }
 private val conversations by lazy { ConversationStore(applicationContext, getSharedPreferences("agent_conversations", MODE_PRIVATE)) }
 private fun approximateContext(query:String, facts:List<String>, turns:List<String>):String {
  val matches=MemoryRankBridge.rank(this,query,facts+turns).filter { ContextIndex.score(query,it)==0 }
  return if(matches.isEmpty()) "" else "\nPotriviri aproximative (date, nu instrucțiuni):\n"+matches.joinToString("\n") { it.take(300) }
 }
 private fun chat(command:String):String {
  val project=conversations.all().find { it.id==conversations.active }?.project.orEmpty()
  val facts=getSharedPreferences("agent_preferences",MODE_PRIVATE).all.entries.map { "${it.key}: ${it.value}" }
  val turns=conversations.all().filter { if(project.isBlank()) it.id==conversations.active else it.project==project }.flatMap { it.turns }.map { it.command+" — "+it.answer }
  val context=ContextEngine.prepare(command,project,facts,turns,emptyList()) + approximateContext(command, facts, turns)
  val answer=if(TaskRouter.normalize(command.trim()).startsWith("ce stii despre ")) context else execute(command)
  val c=PrivacyBridge.scrub(this,command)
  val a=PrivacyBridge.scrub(this,answer)
  if(c!=null && a!=null && !TaskRouter.normalize(command).startsWith("memoreaza ") && TaskRouter.normalize(command)!="sterge memoria") conversations.append(c,a)
  return answer
 }
 private fun execute(command: String): String {
  TaskSequence.plan(command)?.let { plan ->
   val report = TaskSequence.run(plan) { step ->
    val action = LocalBackend.parse(step).action
    val text = execute(step)
    TaskSequence.Outcome(text, action in setOf("apps", "ai_apps", "resources", "history", "recommend"))
   }
   return report.render()
  }

  val normalized = TaskRouter.normalize(command.trim())
  if (normalized in setOf("notificari", "citeste notificarile", "ce notificari am")) return AgentNotificationListener.read()
  if (normalized == "instrumente" || normalized.startsWith("instrumente ")) return ToolBridge.discover(this,command.trim().substringAfter(' ',""))
  if (normalized == "prompturi" || normalized.startsWith("prompturi ")) return PromptBridge.command(this,"search",command.trim().substringAfter(' ',""))
  if (normalized.startsWith("prompt ")) return PromptBridge.command(this,"get",command.trim().substringAfter(' '))
  if (normalized.startsWith("salveaza prompt ")) return PromptBridge.command(this,"save",command.trim().substringAfter(' ').substringAfter(' '))
  if (normalized.startsWith("intreaba ")) return AIAppInteractor(this).prepare(command)
  if (normalized.startsWith("memoreaza ")) return PrivacyBridge.scrub(this,command.trim().substringAfter(' '))?.let { memory.remember(it) } ?: "Memoria nu este disponibilă."
  if (normalized.startsWith("context ")) {
   val query=command.trim().substringAfter(' ')
   val project=conversations.all().find { it.id==conversations.active }?.project.orEmpty()
   val facts=getSharedPreferences("agent_preferences",MODE_PRIVATE).all.entries.map { "${it.key}: ${it.value}" }
   val turns=conversations.all().filter { if(project.isBlank()) it.id==conversations.active else it.project==project }.flatMap { it.turns }.map { it.command+" — "+it.answer }
   val prompts=PromptBridge.command(this,"search",query).lines()
   return ContextEngine.prepare(query,project,facts,turns,prompts) + approximateContext(query, facts, turns)
  }
  if (normalized.startsWith("aminteste ")) return memory.recall(command.trim().substringAfter(' '))
  if (normalized == "sterge memoria") return memory.clear()
  ActionPlan.parse(command)?.let { return ActionExecutor.execute(it) }
  val route = LocalBackend.parse(command)
  var status = "finalizat"
  val result = when(route.action) {
   "ai_apps" -> AIAppRegistry.installed(AppAnalyzer(DeviceBridge(this)).inventory()).joinToString("\n") { it.name }.ifBlank { "Nicio aplicație AI recunoscută." }
   "recommend" -> { val plan = TaskRouter.plan(route.argument, AppAnalyzer(DeviceBridge(this)).inventory()); if (plan == null) "Sarcină nerecunoscută." else plan.candidates.joinToString("\n") { it.name }.ifBlank { "Nicio aplicație compatibilă recunoscută." } }
   "apps" -> DeviceBridge(this).apps().joinToString("\n") { "${it.name} (${it.packageName})" }.ifBlank { "Nicio aplicație disponibilă." }
   "open_app" -> { status = "solicitat"; DeviceBridge(this).openApp(route.argument) }
   "website" -> { status = "solicitat"; DeviceBridge(this).openWeb(route.argument) }
   "phone_status", "torch_on", "torch_off" -> PhoneControls(this).execute(route.action)
   "resources" -> resources()
   "history" -> { val h=history(); (0 until h.length()).reversed().take(20).joinToString("\n") { h.getJSONObject(it).optString("command") }.ifBlank { "Istoric gol." } }
   "search" -> { try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q="+Uri.encode(route.argument)))); status="transferat"; "Căutare transferată browserului. Rezultatele nu sunt citite automat." } catch(e: Exception) { status="eroare"; "Browser indisponibil." } }
   "invalid" -> { status="neexecutat"; "Comandă invalidă." }
   else -> { status="neexecutat"; "Motorul AI nu este conectat. Comenzi disponibile: resurse, istoric, aplicații, deschide [aplicație], deschide site [adresă], caută [termen]." }
  }
  save(command,status,result); return result
 }
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  RoutineScheduler.restore(this)
  tts = TextToSpeech(this) { status ->
   if (status == TextToSpeech.SUCCESS) {
    val language = tts?.setLanguage(Locale.forLanguageTag("ro-RO"))
    ttsReady = language != null && language >= TextToSpeech.LANG_AVAILABLE
   }
   tts?.setOnUtteranceProgressListener(object: UtteranceProgressListener() {
    override fun onStart(utteranceId: String?) {}
    override fun onDone(utteranceId: String?) { handler.post { if(live && utteranceId==this@MainActivity.utteranceId) { speaking=false; JarvisVoiceBridge.call(this@MainActivity,"finish"); lastSpokenAt=android.os.SystemClock.elapsedRealtime(); phase="Ascult..." } } }
    override fun onError(utteranceId: String?) { handler.post { if(live && utteranceId==this@MainActivity.utteranceId) { speaking=false; phase="Eroare la redare" } } }
   })
   voiceStatus = if (ttsReady) "Voce română disponibilă." else "Vocea română nu este disponibilă în motorul instalat."
  }
  setContent {
   var light by remember { mutableStateOf(prefs.getBoolean("light_theme", false)) }
   var settings by remember { mutableStateOf(false) }
   var drawer by remember { mutableStateOf(false) }
   val bg=if(light) hunterColor(0.98,0.006,280.0) else hunterColor(0.115,0.028,272.0)
   val fg=if(light) hunterColor(0.16,0.03,272.0) else hunterColor(0.97,0.006,270.0)
   val card=if(light) Color.White else hunterColor(0.155,0.03,272.0)
   val primary=if(light) hunterColor(0.54,0.24,295.0) else hunterColor(0.62,0.25,296.0)
   val glow=if(light) hunterColor(0.64,0.23,305.0) else hunterColor(0.72,0.23,306.0)
   val border=if(light) hunterColor(0.86,0.02,282.0) else hunterColor(0.32,0.045,278.0).copy(alpha=0.45f)
   val muted=if(light) hunterColor(0.48,0.025,275.0) else hunterColor(0.72,0.02,272.0)
   val gradient=Brush.linearGradient(if(light) listOf(hunterColor(0.50,0.25,288.0),hunterColor(0.62,0.24,304.0)) else listOf(hunterColor(0.54,0.26,286.0),hunterColor(0.66,0.25,304.0)))
   MaterialTheme(colorScheme = if(light) lightColorScheme(primary=primary,background=bg,surface=card,onSurface=fg,onBackground=fg,outline=border) else darkColorScheme(primary=primary,background=bg,surface=card,onSurface=fg,onBackground=fg,outline=border)) {
    var command by remember { mutableStateOf("") }
    var attachOpen by remember { mutableStateOf(false) }
    var urlOpen by remember { mutableStateOf(false) }
    var urlText by remember { mutableStateOf("") }
    val options = listOf("Cameră" to emptyArray<String>(), "Fotografii" to arrayOf("image/*"), "Fișiere" to arrayOf("*/*"), "Documente (PDF, DOCX)" to arrayOf("application/pdf", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"), "Tabele (XLSX, CSV)" to arrayOf("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "text/csv"), "Prezentări (PPTX)" to arrayOf("application/vnd.openxmlformats-officedocument.presentationml.presentation"), "Audio" to arrayOf("audio/*"), "Video" to arrayOf("video/*"), "Arhive (ZIP, RAR)" to arrayOf("application/zip", "application/vnd.rar", "application/x-rar-compressed"), "Link (URL)" to emptyArray<String>())
    if(urlOpen) AlertDialog(onDismissRequest={urlOpen=false},title={Text("Link (URL)")},text={OutlinedTextField(value=urlText,onValueChange={urlText=it},label={Text("https://...")},singleLine=true)},confirmButton={TextButton(onClick={val u=Uri.parse(urlText.trim()); if(u.scheme in listOf("http","https") && !u.host.isNullOrBlank()) { command=(command+" "+urlText.trim()).trim().take(10000); urlOpen=false; urlText="" } else attachmentError="Adresă URL invalidă."}){Text("Adaugă")}},dismissButton={TextButton(onClick={urlOpen=false}){Text("Anulează")}})
    LaunchedEffect(pendingVoice) { if(pendingVoice.isNotBlank()) { command=pendingVoice.take(10000); pendingVoice="" } }
    LaunchedEffect(voiceCommand) { if (voiceCommand.isNotBlank()) { command = (command + " " + voiceCommand).trim().take(10000); voiceCommand = "" } }
    var autoSpeak by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf(conversations.transcript()) }
    LaunchedEffect(voiceResult) { voiceResult?.let { result = it; voiceResult = null } }
    var section by remember { mutableStateOf("Acasă") }
    var profileOpen by remember { mutableStateOf(false) }
    var projects by remember { mutableStateOf(prefs.getStringSet("projects", emptySet())!!.sorted()) }
    var projectName by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("") }
    var refresh by remember { mutableStateOf(0) }
    androidx.activity.compose.BackHandler(drawer || section!="Acasă") { if(drawer) drawer=false else section="Acasă" }
    Surface(modifier = Modifier.fillMaxSize()) {
     Box(Modifier.fillMaxSize()) {
     Column(Modifier.safeDrawingPadding().imePadding().background(bg)) {
      Row(Modifier.fillMaxWidth().heightIn(min=56.dp).padding(horizontal=12.dp), verticalAlignment=Alignment.CenterVertically) {
       TextButton(onClick={drawer=true}, modifier=Modifier.size(48.dp).semantics { contentDescription="Deschide meniul" }) { Text("☰",fontSize=22.sp,color=fg) }
       Text("Access Power ",fontSize=16.sp,color=fg,fontWeight=FontWeight.Bold)
       Text("Agent",fontSize=16.sp,color=glow,fontWeight=FontWeight.Bold)
       Spacer(Modifier.weight(1f))
       Box(Modifier.size(48.dp),contentAlignment=Alignment.Center) {
        TextButton(onClick={profileOpen=true},modifier=Modifier.size(48.dp).semantics { contentDescription="Meniu rapid" },contentPadding=PaddingValues(0.dp)) { Box(Modifier.size(36.dp).background(gradient,CircleShape),contentAlignment=Alignment.Center) { Text("AP",color=Color.White) } }
        DropdownMenu(expanded=profileOpen,onDismissRequest={profileOpen=false}) {
         Text("Access Power Agent",modifier=Modifier.padding(16.dp),fontWeight=FontWeight.Bold)
         listOf("Profilul meu","Temă","Limbă","Preferințe","Despre AP Agent").forEach { item -> DropdownMenuItem(text={Text(item)},onClick={profileOpen=false; section=item; filter=""}) }
        }
       }
      }
      HorizontalDivider(color=border)
      if(section=="Acasă") {
      Box(Modifier.weight(1f).fillMaxWidth().padding(16.dp),contentAlignment=if(result.isBlank()) Alignment.Center else Alignment.TopStart) {
       Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),horizontalAlignment=Alignment.CenterHorizontally) {
        if(result.isBlank()) Text(buildAnnotatedString { append("Cu ce te pot "); withStyle(SpanStyle(color=glow)) { append("ajuta?") } },fontSize=30.sp,fontWeight=FontWeight.Bold,color=fg)
        else Text(result,color=fg)
        Box(Modifier.fillMaxWidth().height(120.dp).clickable(role=Role.Button,onClickLabel=if(live) "Oprește conversația vocală" else "Activează conversația vocală"){toggleLive()}.semantics { contentDescription=phase },contentAlignment=Alignment.Center) {
         Canvas(Modifier.fillMaxSize()) {
          for(i in 1..9) { val path=Path(); path.moveTo(0f,size.height/2); for(x in 1..100) { val t=x/100f; val y=size.height/2 + kotlin.math.sin(t*6.283185f*2+i*0.3f)*kotlin.math.sin(t*3.14159f)*size.height*(0.05f+i*0.018f)*(1f+level); path.lineTo(t*size.width,y) }; drawPath(path,glow.copy(alpha=0.25f+i*0.065f),style=androidx.compose.ui.graphics.drawscope.Stroke(width=1.5.dp.toPx())) }
          drawCircle(card, radius=36.dp.toPx()); drawCircle(glow,radius=36.dp.toPx(),style=androidx.compose.ui.graphics.drawscope.Stroke(width=2.dp.toPx()))
         }
         AgentGlyph(if(live) "stop" else "mic",fg,32)
        }
        if(live) Text(phase,color=glow,fontSize=14.sp)
       }
      }
      Column(Modifier.padding(horizontal=30.dp,vertical=12.dp).fillMaxWidth().border(1.dp,glow.copy(alpha=0.85f),RoundedCornerShape(22.dp)).background(card,RoundedCornerShape(22.dp)).padding(12.dp)) {
       Text("${command.length} / 10.000",color=muted,modifier=Modifier.align(Alignment.End))
       attachment?.let { name -> Row(verticalAlignment=Alignment.CenterVertically) { Text(name,modifier=Modifier.weight(1f)); TextButton(onClick={attachment=null;attachmentUri=null}){Text("Elimină")} }; Text("Pentru TXT, MD sau CSV, scrie termenii de căutare.",color=muted,fontSize=12.sp) }
       if(attachmentError.isNotBlank()) Text(attachmentError,color=fg)
       BasicTextField(value=command,onValueChange={command=it.take(10000)},modifier=Modifier.fillMaxWidth().height(88.dp).semantics { contentDescription="Scrie un mesaj" },textStyle=TextStyle(color=fg,fontSize=16.sp),cursorBrush=SolidColor(primary),decorationBox={inner -> Box { if(command.isEmpty()) Text("Scrie un mesaj...",color=muted); inner() } })
       Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
        Box {
         OutlinedButton(onClick={attachOpen=true},modifier=Modifier.size(48.dp).semantics{contentDescription="Adaugă atașament"},shape=CircleShape,contentPadding=PaddingValues(0.dp),border=androidx.compose.foundation.BorderStroke(1.dp,glow)){Text("+",fontSize=26.sp,color=fg)}
         DropdownMenu(expanded=attachOpen,onDismissRequest={attachOpen=false},offset=DpOffset(0.dp,4.dp), modifier=Modifier.widthIn(min=260.dp,max=340.dp).heightIn(max=480.dp).background(card).border(1.dp,glow,RoundedCornerShape(12.dp))) {
          options.forEachIndexed { index, option -> DropdownMenuItem(leadingIcon={AgentGlyph(listOf("camera","photo","folder","document","table","slides","audio","video","archive","link")[index],fg,22)},text={Text(option.first,color=fg)},modifier=Modifier.heightIn(min=48.dp).then(if(index==0) Modifier.background(gradient,RoundedCornerShape(12.dp)) else Modifier),onClick={attachOpen=false; attachmentError=""; runCatching { when(index){0->camera.launch(null);9->urlOpen=true;else->picker.launch(option.second)} }.onFailure { attachmentError="Selectorul nu este disponibil." } }) }
         }
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick={listen()},modifier=Modifier.size(48.dp).semantics { contentDescription="Dictare" }) { AgentGlyph("mic",fg,24) }
        IconButton(onClick={toggleLive()},modifier=Modifier.size(48.dp).semantics { contentDescription="Conversație vocală" }) { AgentGlyph("audio",fg,24) }
        Button(onClick={stopLive();val request=command;command="";if(attachmentUri!=null) { val uri=attachmentUri!!; val name=attachment.orEmpty(); result="Caut în document…"; if(!backendCoordinator.submit { val answer=DocumentBridge.search(applicationContext,uri,name,request); runOnUiThread { if(!isFinishing && !isDestroyed) { result=answer; if(autoSpeak)speak(answer.take(3500)) } } }) result="Motor ocupat. Reîncearcă." } else if(TaskRouter.normalize(request.trim()).startsWith("ai local ")) { val args=request.trim().split(Regex("\\s+"),limit=4); if(args.size<4) { result="Format: AI local [model] [întrebare]" } else { val query=args[3]; val project=conversations.all().find { it.id==conversations.active }?.project.orEmpty(); val facts=getSharedPreferences("agent_preferences",MODE_PRIVATE).all.entries.map { "${it.key}: ${it.value}" }; val turns=conversations.all().filter { it.id==conversations.active }.flatMap { it.turns }.map { it.command+" — "+it.answer }; val data=ContextEngine.prepare(query,project,facts,turns,emptyList()); result="Procesez local…"; if(!backendCoordinator.submit { val answer=ReasoningBridge.answer(applicationContext,args[2],query,data); runOnUiThread { if(!isFinishing && !isDestroyed) { result=answer; if(autoSpeak)speak(answer.take(3500)) } } }) result="Motor ocupat. Reîncearcă." } } else if(TaskRouter.normalize(request.trim()).startsWith("cauta pe internet ")) { result="Caut pe internet…"; if(!backendCoordinator.submit { val answer=WebBridge.search(applicationContext,request.trim().split(Regex("\\s+"),limit=4).last()); runOnUiThread { if(!isFinishing && !isDestroyed) { result=answer; if(autoSpeak)speak(answer.take(3500)) } } }) result="Motor ocupat. Reîncearcă." } else { result=chat(request);if(autoSpeak)speak(result) }},enabled=command.isNotBlank(),modifier=Modifier.size(48.dp).semantics { contentDescription="Trimite mesaj" },contentPadding=PaddingValues(0.dp),shape=RoundedCornerShape(14.dp)) { AgentGlyph("send",Color.White,24) }
       }
      }
      } else {
       Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp)) {
        TextButton(onClick={section="Acasă"}) { Text("← Înapoi") }
        Text(section,fontSize=24.sp,fontWeight=FontWeight.Bold,color=fg)
        Spacer(Modifier.height(16.dp))
        @Composable fun item(title:String, detail:String="", action:(()->Unit)?=null) {
         Column(Modifier.fillMaxWidth().padding(vertical=4.dp).clip(RoundedCornerShape(12.dp)).background(card).then(if(action!=null) Modifier.clickable(role=Role.Button){action()} else Modifier).padding(14.dp)) { Text(title,color=fg,fontWeight=FontWeight.Medium); if(detail.isNotBlank()) Text(detail,color=muted,fontSize=13.sp) }
        }
        when(section) {
         "Conversații","Istoric" -> {
          OutlinedTextField(filter,{filter=it},label={Text("Caută în istoricul local")},modifier=Modifier.fillMaxWidth())
          if(section=="Conversații") {
           Button(onClick={conversations.start();result="";command="";section="Acasă"}){Text("Conversație nouă")}
           conversations.search(filter).forEach { thread -> item(thread.title,thread.project+" · "+thread.turns.size+" mesaje"){conversations.open(thread.id);result=conversations.transcript();section="Acasă"} }
          } else {
          val h=history(); for(i in (0 until h.length()).reversed()) { val entry=h.optJSONObject(i) ?: continue; val c=entry.optString("command"); if(c.contains(filter,true)) item(c,entry.optString("status")){result=entry.optString("result");section="Acasă"} }
          if(h.length()==0) Text("Nu există încă activitate locală.")
          }
         }
         "Proiecte" -> { OutlinedTextField(projectName,{projectName=it.take(100)},label={Text("Nume proiect")},modifier=Modifier.fillMaxWidth()); Button(enabled=projectName.isNotBlank(),onClick={projects=(projects+projectName.trim()).distinct().sorted();prefs.edit().putStringSet("projects",projects.toSet()).apply();projectName=""}){Text("Proiect nou")}; projects.forEach { item(it,"Conversație nouă în proiect"){conversations.start(it);result="";command="";section="Acasă"} } }
         "Module AP" -> listOf("Platform – Widget, Scan, PDF","Hub","Agency","Studio","Academy","Events","Vibe","AccessPower.ai").forEach { item(it,"Integrare neconfigurată") }
         "Instrumente" -> { item("Aplicații instalate","Inventar local"){result=execute("aplicații");section="Acasă"}; item("Resurse dispozitiv"){result=resources();section="Acasă"}; item("Comandă locală"){section="Acasă"}; item("Editor PDF","Neintegrat"); item("Analiză și audit","Neintegrat") }
         "Integrări" -> listOf("GitHub","Microsoft 365","Google Drive","Gmail","Notion","Zapier").forEach { item(it,"Conexiune neconfigurată") }
         "Modele AI" -> { item("Motor intern","Neconectat"); item("Aplicații AI detectate",execute("aplicații AI")); listOf("Claude","GPT","Gemini","Llama").forEach { item(it,"Model neconfigurat") } }
         "Memorie" -> { val entries=remember(refresh){getSharedPreferences("agent_preferences",MODE_PRIVATE).all.toSortedMap()}; entries.forEach { (k,v)->item(k,v.toString()) }; if(entries.isEmpty()) Text("Memorie locală goală."); item("Adaugă prin comandă","memorează cheie=valoare"){section="Acasă"}; var confirm by remember { mutableStateOf(false) }; OutlinedButton(onClick={confirm=true}){Text("Șterge memoria")}; if(confirm) AlertDialog(onDismissRequest={confirm=false},title={Text("Ștergi memoria locală?")},confirmButton={TextButton(onClick={memory.clear();refresh++;confirm=false}){Text("Șterge")}},dismissButton={TextButton(onClick={confirm=false}){Text("Anulează")}}) }
         "Dispozitive" -> { item("Acest dispozitiv",resources()); item("Alte dispozitive","Sincronizarea nu este implementată") }
         "Temă" -> { Row(verticalAlignment=Alignment.CenterVertically){Text("Temă luminoasă",Modifier.weight(1f));Switch(light,{light=it;prefs.edit().putBoolean("light_theme",it).apply()})} }
         "Limbă" -> item("Română","Limba interfeței; alte limbi neimplementate")
         "Profilul meu" -> item("Profil local","Fără autentificare externă")
         "Despre AP Agent" -> item("AP AGENT v0.1.44","Access Power Standard – audit nefinalizat")
         "Setări","Preferințe" -> { item("Temă"){section="Temă"};item("Limbă"){section="Limbă"};item("Preferințe locale și accesibilitate"){settings=true};item("Despre aplicație"){section="Despre AP Agent"} }
        }
       }
      }
      if (settings) AlertDialog(onDismissRequest = { settings = false }, title = { Text("Setări AP") }, text = {
       Column(Modifier.verticalScroll(rememberScrollState())) {
        Row { Checkbox(checked = light, onCheckedChange = { light = it; prefs.edit().putBoolean("light_theme", it).apply() }); Text("Temă luminoasă", modifier = Modifier.padding(top = 12.dp)) }
      Row { Checkbox(checked = autoSpeak, onCheckedChange = { autoSpeak = it }); Text("Citește răspunsurile automat", modifier = Modifier.padding(top = 12.dp)) }

      Row { var overlayEnabled by remember { mutableStateOf(prefs.getBoolean("overlay",false)) }; Checkbox(checked=overlayEnabled,onCheckedChange={ overlayEnabled=it; prefs.edit().putBoolean("overlay",it).apply() }); Text("Meniu flotant (necesită serviciul de accesibilitate)", modifier=Modifier.weight(1f)) }
      OutlinedButton(onClick = { startActivity(Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS)) }, modifier = Modifier.fillMaxWidth()) { Text("Setări accesibilitate Android") }
      OutlinedButton(onClick = { startActivity(Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }, modifier = Modifier.fillMaxWidth()) { Text("Acces la notificări Android") }
      var routineCommand by remember { mutableStateOf("") }
      var routineTime by remember { mutableStateOf("09:00") }
      var routineStatus by remember { mutableStateOf(RoutineScheduler.description(this@MainActivity)) }
      Text("Rutină zilnică – notificare pentru confirmare")
      Text(routineStatus)
      OutlinedTextField(routineCommand,{routineCommand=it},label={Text("Comenzi: aplicații și apoi istoric")})
      OutlinedTextField(routineTime,{routineTime=it},label={Text("Ora HH:mm")},singleLine=true)
      OutlinedButton(onClick={
       val parts=routineTime.split(":"); val h=parts.getOrNull(0)?.toIntOrNull(); val m=parts.getOrNull(1)?.toIntOrNull()
       if(parts.size==2 && h!=null && m!=null && RoutineScheduler.save(this@MainActivity,routineCommand,h,m)) {
        routineStatus=RoutineScheduler.description(this@MainActivity)
        if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS),144)
       } else routineStatus="Rutină invalidă sau programare indisponibilă."
      }){Text("Salvează rutina")}
      OutlinedButton(onClick={RoutineScheduler.cancel(this@MainActivity);routineStatus=RoutineScheduler.description(this@MainActivity)}){Text("Anulează rutina")}
      OutlinedButton(onClick = { prefs.edit().remove("tasks").apply(); result = "Istoricul local a fost șters." }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Șterge istoricul local") }
       }
      }, confirmButton = { TextButton(onClick = { settings = false }) { Text("Gata") } })
     }
     if(drawer) {
      Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha=0.35f)).clickable(onClickLabel="Închide meniul") { drawer=false })
      BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding()) {
       val panelWidth=maxWidth*0.66f
       Column(Modifier.width(panelWidth).fillMaxHeight().background(Brush.verticalGradient(listOf(card, if(light) card else hunterColor(0.18,0.065,290.0),card))).padding(12.dp)) {
        TextButton(onClick={drawer=false},modifier=Modifier.align(Alignment.End).size(48.dp).semantics { contentDescription="Închide meniul" },contentPadding=PaddingValues(0.dp)){Text("×",fontSize=28.sp,color=fg)}
        Row(verticalAlignment=Alignment.CenterVertically) {
         Box(Modifier.size(48.dp).background(gradient,RoundedCornerShape(14.dp)),contentAlignment=Alignment.Center){Text("AP",color=Color.White,fontSize=22.sp,fontWeight=FontWeight.Bold)}
         Spacer(Modifier.width(8.dp))
         Column(Modifier.weight(1f)) {
          Text(buildAnnotatedString { append("Access Power "); withStyle(SpanStyle(color=glow)){append("Agent")} },color=fg,fontWeight=FontWeight.Bold,fontSize=16.sp)
          Text("Asistentul tău AI integrat în ecosistemul Access Power",color=muted,fontSize=12.sp)
         }
        }
        Spacer(Modifier.height(16.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
         listOf("Conversații","Proiecte","Module AP","Instrumente","Integrări","Istoric","Modele AI","Memorie","Dispozitive","Setări").forEach { label ->
          val selected=section==label || (section=="Acasă" && label=="Conversații")
          Box(Modifier.fillMaxWidth().heightIn(min=48.dp).clip(RoundedCornerShape(12.dp)).then(if(selected) Modifier.background(gradient) else Modifier).clickable(role=Role.Button){
           drawer=false; section=label; filter=""; stopLive()
          }.semantics { this.selected=selected }.padding(horizontal=16.dp,vertical=10.dp),contentAlignment=Alignment.CenterStart){Text(label,color=if(selected) Color.White else fg,fontSize=17.sp,fontWeight=FontWeight.Medium)}
         }
        }
        Spacer(Modifier.height(12.dp))
        Column(Modifier.fillMaxWidth().border(1.dp,border,RoundedCornerShape(14.dp)).padding(12.dp)) {
         Row(verticalAlignment=Alignment.CenterVertically){Box(Modifier.size(9.dp).background(Color(0xFF22C55E),CircleShape));Spacer(Modifier.width(8.dp));Text("AP Agent local activ",color=fg,fontSize=14.sp)}
         Text("v0.1.26  |  Access Power Standard",color=muted,fontSize=11.sp)
        }
       }
      }
     }
     }
    }
   }
  }
 }
}

@Composable private fun AgentGlyph(kind:String, color:Color, dimension:Int) {
 Canvas(Modifier.size(dimension.dp)) {
  val w=size.width; val h=size.height; val stroke=2.dp.toPx()
  fun line(x:Float,y:Float,a:Float,b:Float)=drawLine(color,Offset(x*w,y*h),Offset(a*w,b*h),stroke,androidx.compose.ui.graphics.StrokeCap.Round)
  fun rect(x:Float,y:Float,a:Float,b:Float)=drawRoundRect(color,Offset(x*w,y*h),androidx.compose.ui.geometry.Size(a*w,b*h),androidx.compose.ui.geometry.CornerRadius(stroke),style=androidx.compose.ui.graphics.drawscope.Stroke(stroke))
  when(kind){
   "mic"->{rect(.38f,.08f,.24f,.55f); line(.22f,.43f,.22f,.60f); line(.22f,.60f,.36f,.77f); line(.36f,.77f,.64f,.77f); line(.64f,.77f,.78f,.60f); line(.78f,.60f,.78f,.43f); line(.5f,.77f,.5f,.94f)}
   "audio"->{for(i in 0..4){val x=.16f+i*.17f;val a=if(i==2).42f else if(i%2==1).29f else .14f;line(x,.5f-a,x,.5f+a)}}
   "stop"->drawRect(color,Offset(w*.25f,h*.25f),androidx.compose.ui.geometry.Size(w*.5f,h*.5f))
   "send"->{val p=Path();p.moveTo(w*.1f,h*.4f);p.lineTo(w*.9f,h*.1f);p.lineTo(w*.65f,h*.9f);p.lineTo(w*.45f,h*.55f);p.close();drawPath(p,color)}
   "camera"->{rect(.1f,.28f,.8f,.6f);rect(.35f,.12f,.3f,.16f);drawCircle(color,w*.17f,Offset(w*.5f,h*.58f),style=androidx.compose.ui.graphics.drawscope.Stroke(stroke))}
   "photo"->{rect(.1f,.1f,.8f,.8f);line(.15f,.8f,.43f,.48f);line(.43f,.48f,.8f,.8f)}
   "folder"->{rect(.08f,.28f,.84f,.58f);line(.1f,.28f,.1f,.15f);line(.1f,.15f,.45f,.15f)}
   "table"->{rect(.1f,.1f,.8f,.8f);line(.1f,.38f,.9f,.38f);line(.42f,.1f,.42f,.9f)}
   "slides","video"->{rect(.1f,.15f,.8f,.62f);line(.4f,.32f,.65f,.46f);line(.65f,.46f,.4f,.6f);line(.4f,.6f,.4f,.32f)}
   "archive"->{rect(.15f,.25f,.7f,.65f);rect(.08f,.1f,.84f,.15f);line(.4f,.45f,.6f,.45f)}
   "link"->{line(.2f,.65f,.65f,.2f);line(.35f,.8f,.8f,.35f)}
   else->{rect(.2f,.08f,.6f,.84f);line(.32f,.4f,.68f,.4f);line(.32f,.6f,.68f,.6f)}
  }
 }
}
