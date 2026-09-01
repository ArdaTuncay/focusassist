package com.ardatuncay.focusassist.data.repository

import com.ardatuncay.focusassist.data.local.dao.TaskDao
import com.ardatuncay.focusassist.data.local.entity.toDomain
import com.ardatuncay.focusassist.data.local.entity.toEntity
import com.ardatuncay.focusassist.domain.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepository(private val taskDao: TaskDao) {

    fun observeTasks(): Flow<List<Task>> =
        taskDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    suspend fun addTask(title: String) {
        taskDao.upsert(Task(title = title).toEntity())
    }

    suspend fun setDone(task: Task, isDone: Boolean) {
        taskDao.update(task.copy(isDone = isDone).toEntity())
    }

    suspend fun deleteTask(task: Task) {
        taskDao.delete(task.toEntity())
    }
}
