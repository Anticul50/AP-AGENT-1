package ai.accesspower.mobile

enum class Capability { AI, RESEARCH, WRITING, EMAIL, MESSAGING, FILES, BROWSING }
object CapabilityRegistry {
 val profiles = mapOf(
 "com.openai.chatgpt" to setOf(Capability.AI, Capability.WRITING, Capability.RESEARCH),
 "com.anthropic.claude" to setOf(Capability.AI, Capability.WRITING),
 "com.google.android.apps.bard" to setOf(Capability.AI, Capability.WRITING, Capability.RESEARCH),
 "ai.perplexity.app.android" to setOf(Capability.AI, Capability.RESEARCH),
 "com.google.android.gm" to setOf(Capability.EMAIL),
 "com.whatsapp" to setOf(Capability.MESSAGING),
 "com.google.android.apps.docs" to setOf(Capability.FILES),
 "com.sec.android.app.myfiles" to setOf(Capability.FILES),
 "com.android.chrome" to setOf(Capability.BROWSING),
 "com.sec.android.app.sbrowser" to setOf(Capability.BROWSING))
}
