package com.uth.taskmanager.logic

import com.uth.taskmanager.data.Priority
import com.uth.taskmanager.data.Status
import com.uth.taskmanager.data.Task
import java.io.Serializable

// status, priority để null nghĩa là lấy tất cả
data class TaskFilter(
    val status: Status? = null,
    val priority: Priority? = null,
    val nearestFirst: Boolean = true
) : Serializable {

    val isActive: Boolean
        get() = status != null || priority != null

    fun applyTo(tasks: List<Task>): List<Task> {
        val matched = tasks.filter {
            (status == null || it.status == status) &&
                (priority == null || it.priority == priority)
        }
        return if (nearestFirst) matched.sortedBy { it.dueAt }
        else matched.sortedByDescending { it.dueAt }
    }
}
