import ai.accesspower.mobile.TaskSequence
fun main() {
 val p = TaskSequence.plan("resurse și apoi istoric")!!
 check(p.commands.size == 2)
 check(TaskSequence.plan("caută mere și pere") == null)
 check(TaskSequence.plan("deschide Gmail și caută documentul")!!.commands.size == 2)
 check(TaskSequence.run(p){TaskSequence.Outcome("ok",true)}.outcomes.size == 2)
 check(TaskSequence.run(p){TaskSequence.Outcome("eroare",false)}.outcomes.size == 1)
 check(TaskSequence.run(p){error("test")}.outcomes.size == 1)
 val h=TaskSequence.plan("deschide Gmail și caută documentul")!!
 check(TaskSequence.run(h){TaskSequence.Outcome("transfer",true)}.outcomes.size == 1)
 check(TaskSequence.run(h){TaskSequence.Outcome("transfer",false)}.render().contains("1 pași neexecutați"))
 check(TaskSequence.plan(List(9){"resurse"}.joinToString(" apoi "))!!.error != null)
 println("9 checks passed")
}
