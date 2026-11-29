import ai.accesspower.mobile.LocalBackend
fun main() {
 val cases = listOf("Deschide aplicația Gmail" to "open_app", "Deschide site example.com" to "website", "Caută accesibilitate" to "search", "Aplicații AI" to "ai_apps", "istoric" to "history", "resurse" to "resources", "recomandă editor" to "recommend", "deschide documentul din Gmail" to "unavailable", "" to "invalid", "x".repeat(10001) to "invalid", "scrie un articol" to "unavailable", "aplicații" to "apps")
 cases.forEach { (input, expected) -> check(LocalBackend.parse(input).action == expected) { input.take(50) } }
 check(LocalBackend.parse("Deschide aplicația Gmail").argument == "Gmail")
 check(LocalBackend.parse("Caută Știință").argument == "Știință")
 println("14 checks passed")
}
