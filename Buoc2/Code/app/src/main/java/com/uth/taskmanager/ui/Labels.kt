package com.uth.taskmanager.ui

import androidx.annotation.StringRes
import com.uth.taskmanager.R
import com.uth.taskmanager.data.Priority
import com.uth.taskmanager.data.Status
import com.uth.taskmanager.logic.FormError
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val dateFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy")
private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")
private val dateTimeFormat = DateTimeFormatter.ofPattern("HH:mm, dd/MM/yyyy")

fun formatDate(date: LocalDate): String = date.format(dateFormat)

fun formatTime(time: LocalTime): String = time.format(timeFormat)

fun formatDateTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(dateTimeFormat)

@get:StringRes
val Priority.label: Int
    get() = when (this) {
        Priority.LOW -> R.string.priority_low
        Priority.MEDIUM -> R.string.priority_medium
        Priority.HIGH -> R.string.priority_high
    }

@get:StringRes
val Status.label: Int
    get() = when (this) {
        Status.TODO -> R.string.status_todo
        Status.DOING -> R.string.status_doing
        Status.DONE -> R.string.status_done
    }

@get:StringRes
val FormError.label: Int
    get() = when (this) {
        FormError.TITLE_EMPTY -> R.string.error_title_empty
        FormError.TITLE_TOO_LONG -> R.string.error_title_long
        FormError.DATE_EMPTY -> R.string.error_date_empty
        FormError.TIME_EMPTY -> R.string.error_time_empty
        FormError.DUE_IN_PAST -> R.string.error_due_past
        FormError.REMINDER_IN_PAST -> R.string.error_reminder_past
    }

// số phút trước hạn và chữ hiện trong danh sách chọn
val reminderOptions = listOf(
    0 to R.string.remind_on_time,
    5 to R.string.remind_5_min,
    10 to R.string.remind_10_min,
    30 to R.string.remind_30_min,
    60 to R.string.remind_1_hour,
    1440 to R.string.remind_1_day
)
