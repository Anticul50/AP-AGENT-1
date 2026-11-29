package ai.accesspower.mobile
object AIAppRegistry {
 fun installed(apps: List<AppProfile>) = apps.filter { Capability.AI in it.capabilities }
}
