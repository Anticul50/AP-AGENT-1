import com.phoneuse.routine.*
import java.time.*
fun main(){
 val now=ZonedDateTime.parse("2026-11-28T22:00:00+02:00[Europe/Bucharest]")
 check(NextRun.compute(Routine(Trigger.Time(23,0)),now)==now.plusHours(1))
 check(NextRun.compute(Routine(Trigger.Time(22,0)),now)==now.plusDays(1))
 check(NextRun.compute(Routine(Trigger.Time(9,0,setOf(DayOfWeek.MONDAY))),now)?.dayOfWeek==DayOfWeek.MONDAY)
 check(NextRun.compute(Routine(Trigger.Time(9,0),false),now)==null)
 check(NextRun.compute(Routine(Trigger.Time(9,0,setOf(DayOfWeek.MONDAY)),conditions=Conditions(setOf(DayOfWeek.TUESDAY))),now)==null)
 println("5/5")
}
