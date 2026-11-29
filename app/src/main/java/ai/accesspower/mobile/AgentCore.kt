package ai.accesspower.mobile

import java.util.Locale

data class AgentTask(val id: String, val command: String, val status: String, val result: String)
enum class Resource { LOCAL, BROWSER, REMOTE, AI }
data class Route(val resource: Resource, val action: String)
object AgentCore {
 fun route(command: String): Route {
  val s = command.trim().lowercase(Locale.ROOT)
  return when {
   s == "aplicații ai" || s == "aplicatii ai" -> Route(Resource.LOCAL, "ai_apps")
   s.startsWith("recomandă ") || s.startsWith("recomanda ") -> Route(Resource.LOCAL, "recommend")
   s == "aplicații" || s == "aplicatii" -> Route(Resource.LOCAL, "apps")
   s.startsWith("deschide site ") -> Route(Resource.BROWSER, "website")
   s.startsWith("deschide ") -> Route(Resource.LOCAL, "open_app")
   s.startsWith("caută ") || s.startsWith("cauta ") -> Route(Resource.BROWSER, "search")
   s == "resurse" || s == "dispozitiv" -> Route(Resource.LOCAL, "resources")
   s == "istoric" -> Route(Resource.LOCAL, "history")
   else -> Route(Resource.AI, "unavailable")
  }
 }
}
