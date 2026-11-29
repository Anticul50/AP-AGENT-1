package ai.accesspower.mobile

class AppAnalyzer(private val bridge: DeviceBridge) {
 fun inventory() = bridge.apps().map { AppProfile(it.name, it.packageName, CapabilityRegistry.profiles[it.packageName].orEmpty()) }
}
