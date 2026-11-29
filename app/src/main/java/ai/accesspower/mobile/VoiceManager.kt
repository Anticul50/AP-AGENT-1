package ai.accesspower.mobile
object VoiceManager {
 // Only explicitly requested, read-only local commands may execute immediately after dictation.
 fun canAutoExecute(command: String): Boolean = TaskRouter.normalize(command.trim()) in setOf("resurse", "dispozitiv", "aplicatii", "aplicatii ai", "istoric") || TaskRouter.normalize(command.trim()).let { it.startsWith("ce stii despre ") || it.startsWith("context ") || it.startsWith("aminteste ") }
}
