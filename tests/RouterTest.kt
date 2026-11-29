package ai.accesspower.mobile
fun main() {
 val apps = listOf(AppProfile("ChatGPT", "com.openai.chatgpt", CapabilityRegistry.profiles.getValue("com.openai.chatgpt")), AppProfile("Gmail", "com.google.android.gm", setOf(Capability.EMAIL)))
 check(TaskRouter.plan("redactează", apps)?.candidates?.single()?.name == "ChatGPT")
 check(TaskRouter.plan("email", apps)?.candidates?.single()?.name == "Gmail")
 check(TaskRouter.plan("necunoscut", apps) == null)
 check(TaskRouter.plan("fișiere", apps)?.candidates?.isEmpty() == true)
 check(AIAppRegistry.installed(apps).size == 1)
 println("5 checks passed")
}
