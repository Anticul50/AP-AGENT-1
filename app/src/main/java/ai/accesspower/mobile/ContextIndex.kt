package ai.accesspower.mobile
object ContextIndex {
 fun tokens(text:String):Set<String> = java.text.Normalizer.normalize(text.lowercase(java.util.Locale.ROOT),java.text.Normalizer.Form.NFD).replace(Regex("\\p{M}+"),"").split(Regex("[^\\p{L}\\p{N}]+")).filter { it.length>=3 }.toSet()
 fun score(query:String,text:String):Int = tokens(query).intersect(tokens(text)).size
}
