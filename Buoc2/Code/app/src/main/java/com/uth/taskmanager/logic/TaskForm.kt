package com.uth.taskmanager.logic

import com.uth.taskmanager.data.Priority
import com.uth.taskmanager.data.Status
import com.uth.taskmanager.data.Task
import java.io.Serializable
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

const val MAX_TITLE = 100

enum class FormError {
    TITLE_EMPTY, TITLE_TOO_LONG,
    DATE_EMPTY, TIME_EMPTY, DUE_IN_PAST,
    REMINDER_IN_PAST
}

data class FormErrors(
    val title: FormError? = null,
    val date: FormError? = null,
    val time: FormError? = null,
    val reminder: FormError? = null
) {
    val isEmpty: Boolean
        get() = title == null && date == null && time == null && reminder == null
}

// Dữ liệu đang nhập trên màn hình thêm / sửa
data class TaskForm(
    val title: String = "",
    val description: String = "",
    val date: LocalDate? = null,
    val time: LocalTime? = null,
    val priority: Priority = Priority.MEDIUM,
    val status: Status = Status.TODO,
    val remindBefore: Int? = null
) : Serializable {

    fun dueAt(zone: ZoneId = ZoneId.systemDefault()): Long? {
        if (date == null || time == null) return null
        return date.atTime(time).atZone(zone).toInstant().toEpochMilli()
    }

    fun toTask(id: Long, zone: ZoneId = ZoneId.systemDefault()): Task = Task(
        id = id,
        title = title.trim(),
        description = description.trim(),
        dueAt = requireNotNull(dueAt(zone)),
        priority = priority,
        status = status,
        remindBefore = remindBefore
    )

    // old là công việc trước khi sửa. Hạn cũ đã qua mà không đổi thì vẫn cho lưu,
    // để người dùng còn sửa được mô tả hay trạng thái của việc quá hạn.
    fun validate(now: Long, old: Task? = null, zone: ZoneId = ZoneId.systemDefault()): FormErrors {
        val titleError = when {
            title.isBlank() -> FormError.TITLE_EMPTY
            title.trim().length > MAX_TITLE -> FormError.TITLE_TOO_LONG
            else -> null
        }

        val due = dueAt(zone)
        val dueChanged = old == null || due != old.dueAt
        val duePast = due != null && dueChanged && due <= now

        val dateError = if (date == null) FormError.DATE_EMPTY else null
        val timeError = when {
            time == null -> FormError.TIME_EMPTY
            duePast -> FormError.DUE_IN_PAST
            else -> null
        }

        val reminderChanged = dueChanged || remindBefore != old?.remindBefore
        val reminderPast = due != null && remindBefore != null && !duePast &&
            status != Status.DONE && reminderChanged && due - remindBefore * 60_000L <= now

        return FormErrors(
            title = titleError,
            date = dateError,
            time = timeError,
            reminder = if (reminderPast) FormError.REMINDER_IN_PAST else null
        )
    }

    companion object {
        fun from(task: Task, zone: ZoneId = ZoneId.systemDefault()): TaskForm {
            val due = Instant.ofEpochMilli(task.dueAt).atZone(zone)
            return TaskForm(
                title = task.title,
                description = task.description,
                date = due.toLocalDate(),
                time = due.toLocalTime(),
                priority = task.priority,
                status = task.status,
                remindBefore = task.remindBefore
            )
        }
    }
}
