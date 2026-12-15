package xyz.hyderhadi.shedlha.domain.model

data class HabitDetailsModel(
    val id: Long,
    val name: String,
    val schedule: List<Int>,
    val trigger: String,
    val completions: List<Long>,
    val streak: Int,
    val isDone: Boolean,
    val isScheduled: Boolean,
    val isHaptic: Boolean
)