package com.uth.taskmanager.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Priority { LOW, MEDIUM, HIGH }

enum class Status { TODO, DOING, DONE }

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueAt: Long,
    val priority: Priority = Priority.MEDIUM,
    val status: Status = Status.TODO,
    // số phút nhắc trước hạn, null là không nhắc
    val remindBefore: Int? = null
) {
    val remindAt: Long?
        get() = remindBefore?.let { dueAt - it * 60_000L }

    fun isOverdue(now: Long): Boolean = status != Status.DONE && dueAt < now
}
