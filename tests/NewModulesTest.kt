package ai.accesspower.mobile
fun main() {
 check(AIRequest.parse("Întreabă ChatGPT: Salut")?.prompt == "Salut")
 check(AIRequest.parse("Întreabă Claude: ") == null)
 check(AIRequest.parse("Întreabă necunoscut: test") == null)
 check(VoiceManager.canAutoExecute("Aplicații AI"))
 check(!VoiceManager.canAutoExecute("șterge memoria"))
 check(!VoiceManager.canAutoExecute("Întreabă Gemini: test"))
 println("6/6 checks passed")
}
