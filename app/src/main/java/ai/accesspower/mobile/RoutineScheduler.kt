package ai.accesspower.mobile

import android.app.*
import android.content.*
import android.os.Build
import java.time.ZonedDateTime

/** One persistent daily routine. Alarm delivers a reminder, never an unattended UI action. */
object RoutineScheduler {
 private fun prefs(c: Context) = c.getSharedPreferences("scheduled_routine", Context.MODE_PRIVATE)
 private fun alarm(c: Context) = c.getSystemService(AlarmManager::class.java)
 private fun pending(c: Context) = PendingIntent.getBroadcast(c, 144, Intent(c, RoutineReceiver::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
 fun description(c: Context): String = prefs(c).let { if(it.contains("command")) "%02d:%02d — %s".format(it.getInt("hour",0),it.getInt("minute",0),it.getString("command","")) else "Nicio rutină salvată" }
 fun save(c: Context, command: String, hour: Int, minute: Int): Boolean {
  if(RoutineSchedule.preview(command,hour,minute,emptySet(),ZonedDateTime.now()) == null) return false
  if(!prefs(c).edit().putString("command",command).putInt("hour",hour).putInt("minute",minute).commit()) return false
  return restore(c)
 }
 fun restore(c: Context): Boolean {
  val p=prefs(c); val command=p.getString("command",null) ?: return false
  val next=RoutineSchedule.preview(command,p.getInt("hour",-1),p.getInt("minute",-1),emptySet(),ZonedDateTime.now())?.next ?: return false
  return runCatching { alarm(c).setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.toInstant().toEpochMilli(),pending(c)); true }.getOrDefault(false)
 }
 fun cancel(c: Context) { prefs(c).edit().clear().commit(); alarm(c).cancel(pending(c)); c.getSystemService(NotificationManager::class.java).cancel(144) }
 fun notifyDue(c: Context) {
  val command=prefs(c).getString("command",null) ?: return
  restore(c)
  val nm=c.getSystemService(NotificationManager::class.java)
  nm.createNotificationChannel(NotificationChannel("routines","Rutine AP AGENT",NotificationManager.IMPORTANCE_DEFAULT))
  if(!nm.areNotificationsEnabled()) return
  val open=PendingIntent.getActivity(c,144,Intent(c,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP),PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
  nm.notify(144,Notification.Builder(c,"routines").setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("Rutină AP AGENT").setContentText("Deschide aplicația pentru confirmare.").setContentIntent(open).setAutoCancel(true).setVisibility(Notification.VISIBILITY_PRIVATE).build())
 }
}
class RoutineReceiver: BroadcastReceiver() {
 override fun onReceive(context: Context, intent: Intent) {
  when(intent.action) {
   Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> RoutineScheduler.restore(context)
   null -> RoutineScheduler.notifyDue(context)
  }
 }
}
