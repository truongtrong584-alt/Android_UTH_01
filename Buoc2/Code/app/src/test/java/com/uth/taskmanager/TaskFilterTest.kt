package com.uth.taskmanager

import com.uth.taskmanager.data.Priority
import com.uth.taskmanager.data.Status
import com.uth.taskmanager.data.Task
import com.uth.taskmanager.logic.TaskFilter
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskFilterTest {

    private val tasks = listOf(
        Task(id = 1, title = "Học bài", dueAt = 300, priority = Priority.HIGH, status = Status.TODO),
        Task(id = 2, title = "Đi chợ", dueAt = 100, priority = Priority.LOW, status = Status.DONE),
        Task(id = 3, title = "Làm đồ án", dueAt = 200, priority = Priority.HIGH, status = Status.DOING),
        Task(id = 4, title = "Gọi điện", dueAt = 400, priority = Priority.MEDIUM, status = Status.TODO)
    )

    private fun ids(filter: TaskFilter) = filter.applyTo(tasks).map { it.id }

    @Test
    fun `khong loc thi hien het va xep theo han gan truoc`() {
        assertEquals(listOf(2L, 3L, 1L, 4L), ids(TaskFilter()))
    }

    @Test
    fun `xep han xa truoc`() {
        assertEquals(listOf(4L, 1L, 3L, 2L), ids(TaskFilter(nearestFirst = false)))
    }

    @Test
    fun `loc theo trang thai`() {
        assertEquals(listOf(1L, 4L), ids(TaskFilter(status = Status.TODO)))
        assertEquals(listOf(2L), ids(TaskFilter(status = Status.DONE)))
    }

    @Test
    fun `loc theo muc uu tien`() {
        assertEquals(listOf(3L, 1L), ids(TaskFilter(priority = Priority.HIGH)))
    }

    @Test
    fun `loc ca hai`() {
        assertEquals(listOf(1L), ids(TaskFilter(status = Status.TODO, priority = Priority.HIGH)))
        assertEquals(emptyList<Long>(), ids(TaskFilter(status = Status.DONE, priority = Priority.HIGH)))
    }
}
