package ai.accesspower.mobile

data class ExecutionStep(val packageName: String, val description: String)
data class ExecutionPlan(val capability: Capability, val candidates: List<AppProfile>, val steps: List<ExecutionStep> = emptyList())
