import ai.accesspower.mobile.*
fun main() {
 val p = TaskSequence.androidPlan("citește ecranul; derulează jos; acasă")!!
 check(p.size == 3)
 check(TaskSequence.androidPlan("citește ecranul; invalid") == null)
 check(TaskSequence.androidPlan("acasă") == null)
 check(TaskSequence.runAndroid(p,{true}) { TaskSequence.Outcome("ok",true) }.outcomes.size == 2)
 check(TaskSequence.runAndroid(p,{false}) { error("must not run") }.outcomes.isEmpty())
 check(TaskSequence.runAndroid(p,{true}) { TaskSequence.Outcome("fail",false) }.outcomes.size == 1)
 println("6 checks passed")
}
