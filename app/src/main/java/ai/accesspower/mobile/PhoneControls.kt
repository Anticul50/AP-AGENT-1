package ai.accesspower.mobile

import android.content.Context
import com.phoneuse.phone.AndroidControlsSource
import com.phoneuse.phone.TorchResult

/** Explicit local commands only; no model-driven device changes. */
class PhoneControls(context: Context) {
 private val source = AndroidControlsSource(context)
 fun execute(action: String): String = try {
  when(action) {
   "phone_status" -> {
    val battery = source.battery()
    val charge = battery?.let { "${it.percent}%" + if(it.charging) " (alimentare conectată)" else "" } ?: "necunoscută"
    "Baterie: $charge\nRețea: ${source.network()}\nSpațiu liber: ${source.freeStorageBytes()/1048576} MiB"
   }
   "torch_on", "torch_off" -> when(source.torch(action == "torch_on")) {
    TorchResult.DONE -> if(action == "torch_on") "Lanterna pornită." else "Lanterna oprită."
    TorchResult.NO_FLASH -> "Lanterna nu este disponibilă."
    TorchResult.IN_USE -> "Camera este ocupată."
    TorchResult.FAILED -> "Comanda nu a reușit."
   }
   else -> "Comandă necunoscută."
  }
 } catch(e: Exception) { "Control indisponibil: ${e.javaClass.simpleName}." }
}
