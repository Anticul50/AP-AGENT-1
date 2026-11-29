package com.phoneuse.routine
import java.time.DayOfWeek
// Minimal adapter for original NextRun; execution remains in AP TaskSequence.
sealed interface Trigger {
 data class Time(val hour:Int,val minute:Int,val days:Set<DayOfWeek> = emptySet()):Trigger
}
data class Conditions(val days:Set<DayOfWeek>? = null)
data class Routine(val trigger:Trigger,val enabled:Boolean=true,val conditions:Conditions=Conditions())
