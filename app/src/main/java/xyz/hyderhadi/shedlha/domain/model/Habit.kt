package xyz.hyderhadi.shedlha.domain.model

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation


@Entity(tableName = "habits_table")
data class Habit(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val habitName: String,
    val habitTrigger: String = "",
    val createdAt: Long
)

@Entity(
    tableName = "habit_schedule_entity",
    primaryKeys = ["habit_id", "day_of_week"],
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habit_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["habit_id"])]
)
data class HabitScheduleEntity(
    @ColumnInfo(name = "habit_id") val habitId: Long,
    @ColumnInfo(name = "day_of_week") val dayOfWeek: Long
)

@Entity(
    tableName = "habit_completion_entity",
    primaryKeys = ["habit_id", "completion_day"],
    foreignKeys = [
        ForeignKey(
            entity = Habit::class,
            parentColumns = ["id"],
            childColumns = ["habit_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["habit_id"])]
)
data class HabitCompletionEntity(
    @ColumnInfo(name = "habit_id") val habitId: Long,
    @ColumnInfo(name = "completion_day") val completionDayTime: Long
)

data class HabitWithSchedule(
    @Embedded val habit: Habit,
    @Relation(
        parentColumn = "id",
        entityColumn = "habit_id"
    ) val schedule: List<HabitScheduleEntity>
)

data class HabitWithCompletionsAndSchedule(
    @Embedded val habit: Habit,
    @Relation(
        parentColumn = "id",
        entityColumn = "habit_id"
    ) val completions: List<HabitCompletionEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "habit_id"
    ) val schedule: List<HabitScheduleEntity>
)