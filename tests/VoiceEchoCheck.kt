package ai.accesspower.mobile
fun main(){check(VoiceEcho.isEcho("vocea română", "Vocea romana este disponibila"));check(!VoiceEcho.isEcho("deschide gmail", "Vocea romana este disponibila"));check(VoiceEcho.isStop("Oprește!"));check(!VoiceEcho.isEcho("", "test"));println("4 checks passed")}
