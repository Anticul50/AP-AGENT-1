import ai.accesspower.mobile.ContextEngine
fun main(){
 val r=ContextEngine.prepare("accesibilitate", "AP", listOf("accesibilitate: audit","pisica"),listOf("accesibilitate web"),listOf("1: accesibilitate"))
 check("audit" in r);check("pisica" !in r);check("web" in r);check("neexecutat" in r);check(ContextEngine.prepare("", "",emptyList(),emptyList(),emptyList())=="Nicio solicitare.");check(ContextEngine.prepare("test","",List(100){"test $it"+"x".repeat(1000)},emptyList(),emptyList()).length<=6500);println("6 checks passed")
}
