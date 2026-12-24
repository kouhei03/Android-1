package com.example.simpletodo.data

import kotlinx.coroutines.flow.Flow

class TodoRepository(private val dao: TodoDao) {
    val todos: Flow<List<Todo>> = dao.getTodos()

    suspend fun add(title: String) {
        dao.insert(Todo(title = title.trim()))
    }

    suspend fun update(todo: Todo) {
        dao.update(todo)
    }

    suspend fun toggle(todo: Todo) {
        dao.update(todo.copy(isCompleted = !todo.isCompleted))
    }

    suspend fun delete(todo: Todo) {
        dao.delete(todo)
    }
}
