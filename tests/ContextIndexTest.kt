package ai.accesspower.mobile
fun main(){check(ContextIndex.score("accesibilitate română","Romana accesibilitate")==2);check(ContextIndex.score("pisică","proiect")==0);check(ContextIndex.score("proiect proiect","proiect")==1);println("3/3 context tests passed")}
