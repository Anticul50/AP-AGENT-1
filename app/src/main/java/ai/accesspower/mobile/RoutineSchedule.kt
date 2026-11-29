package ai.accesspower.mobile
import com.phoneuse.routine.*
import java.time.*
/** Computes a preview only. No background execution or permission bypass. */
object RoutineSchedule {
 data class Preview(val plan:TaskSequence.Plan,val next:ZonedDateTime)
 fun preview(command:String,hour:Int,minute:Int,days:Set<DayOfWeek>,now:ZonedDateTime):Preview? {
  if(hour !in 0..23 || minute !in 0..59) return null
  val plan=TaskSequence.plan(command) ?: return null
  if(plan.error!=null) return null
  val next=NextRun.compute(Routine(Trigger.Time(hour,minute,days)),now) ?: return null
  return Preview(plan,next)
 }
}
