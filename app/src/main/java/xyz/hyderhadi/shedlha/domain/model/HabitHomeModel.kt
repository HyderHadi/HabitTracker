package xyz.hyderhadi.shedlha.domain.model

data class HabitHomeModel(
    val id: Long,
    val habitName: String,
    val habitTrigger: String,
    val isDone: Boolean
)