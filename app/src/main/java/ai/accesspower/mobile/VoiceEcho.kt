package ai.accesspower.mobile
object VoiceEcho {
 fun words(text:String):List<String> = java.text.Normalizer.normalize(text.lowercase(java.util.Locale.ROOT),java.text.Normalizer.Form.NFD).replace(Regex("\\p{M}+"),"").split(Regex("[^\\p{L}\\p{N}]+")).filter { it.isNotBlank() }
 fun isStop(text:String)=words(text).joinToString(" ") in setOf("stop","opreste","opreste conversatia")
 fun isEcho(heard:String,spoken:String):Boolean {
  val a=words(heard); val b=words(spoken)
  if(a.isEmpty() || b.isEmpty()) return false
  if(a.size<=b.size && b.windowed(a.size).any { it==a }) return true
  return a.size>=4 && a.count { it in b }.toDouble()/a.size>=0.9 && a.size<=b.size
 }
}
