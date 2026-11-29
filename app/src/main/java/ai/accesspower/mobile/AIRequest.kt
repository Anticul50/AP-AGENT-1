package ai.accesspower.mobile
data class AIRequest(val packageName: String, val prompt: String) {
 companion object {
  fun parse(command: String): AIRequest? {
   val parts = command.trim().split(':', limit=2)
   if(parts.size != 2 || parts[1].isBlank() || parts[1].length > 12000) return null
   val pkg = when(TaskRouter.normalize(parts[0]).trim()) {
    "intreaba chatgpt" -> "com.openai.chatgpt"
    "intreaba claude" -> "com.anthropic.claude"
    "intreaba gemini" -> "com.google.android.apps.bard"
    "intreaba perplexity" -> "ai.perplexity.app.android"
    else -> return null
   }
   return AIRequest(pkg, parts[1].trim())
  }
 }
}
