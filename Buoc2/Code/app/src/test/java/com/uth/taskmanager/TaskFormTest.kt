package com.uth.taskmanager

import com.uth.taskmanager.data.Priority
import com.uth.taskmanager.data.Status
import com.uth.taskmanager.logic.FormError
import com.uth.taskmanager.logic.FormErrors
import com.uth.taskmanager.logic.TaskForm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class TaskFormTest {

    private val zone = ZoneId.of("Asia/Ho_Chi_Minh")
    private val today = LocalDate.of(2026, 12, 25)
    private val now = today.atTime(9, 0).atZone(zone).toInstant().toEpochMilli()

    private val validForm = TaskForm(
        title = "Nộp báo cáo",
        date = today,
        time = LocalTime.of(10, 0)
    )

    private fun TaskForm.check(old: TaskForm? = null) = validate(now, old?.toTask(1, zone), zone)

    @Test
    fun `nhap du thi khong co loi`() {
        assertTrue(validForm.check().isEmpty)
    }

    @Test
    fun `bo trong ten ngay gio thi bao loi tung o`() {
        val errors = TaskForm(title = "   ").check()
        assertEquals(
            FormErrors(
                title = FormError.TITLE_EMPTY,
                date = FormError.DATE_EMPTY,
                time = FormError.TIME_EMPTY
            ),
            errors
        )
    }

    @Test
    fun `ten dai 100 ky tu thi duoc 101 thi loi`() {
        assertTrue(validForm.copy(title = "a".repeat(100)).check().isEmpty)
        assertEquals(FormError.TITLE_TOO_LONG, validForm.copy(title = "a".repeat(101)).check().title)
    }

    @Test
    fun `han da qua thi bao loi`() {
        assertEquals(FormError.DUE_IN_PAST, validForm.copy(time = LocalTime.of(8, 59)).check().time)
        assertEquals(FormError.DUE_IN_PAST, validForm.copy(time = LocalTime.of(9, 0)).check().time)
    }

    @Test
    fun `viec qua han van sua duoc neu giu nguyen han`() {
        val old = validForm.copy(time = LocalTime.of(8, 0))
        assertTrue(old.copy(description = "ghi thêm").check(old).isEmpty)
        assertEquals(FormError.DUE_IN_PAST, old.copy(time = LocalTime.of(8, 30)).check(old).time)
    }

    @Test
    fun `gio nhac da qua thi bao loi`() {
        // hạn 10:00, bây giờ 9:00
        assertTrue(validForm.copy(remindBefore = 30).check().isEmpty)
        assertEquals(FormError.REMINDER_IN_PAST, validForm.copy(remindBefore = 60).check().reminder)
        assertEquals(FormError.REMINDER_IN_PAST, validForm.copy(remindBefore = 1440).check().reminder)
    }

    @Test
    fun `viec da xong thi khong xet gio nhac`() {
        val form = validForm.copy(remindBefore = 1440, status = Status.DONE)
        assertTrue(form.check().isEmpty)
    }

    @Test
    fun `doi sang Task roi doi nguoc lai khong mat du lieu`() {
        val form = validForm.copy(
            description = "Gửi thầy",
            priority = Priority.HIGH,
            status = Status.DOING,
            remindBefore = 10
        )
        assertEquals(form, TaskForm.from(form.toTask(5, zone), zone))
    }

    @Test
    fun `qua han chi tinh viec chua xong`() {
        val task = validForm.toTask(1, zone)
        assertFalse(task.isOverdue(task.dueAt))
        assertTrue(task.isOverdue(task.dueAt + 1))
        assertFalse(task.copy(status = Status.DONE).isOverdue(task.dueAt + 1))
    }
}
