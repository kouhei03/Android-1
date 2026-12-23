package com.example.simpletodo

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray

class TodoViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences =
        application.getSharedPreferences("simple_todo", Context.MODE_PRIVATE)
    private val keyTodos = "todos"

    private val _todos = MutableStateFlow(loadTodos())
    val todos: StateFlow<List<Todo>> = _todos.asStateFlow()

    fun add(title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return

        _todos.update { current ->
            val nextId = (current.maxOfOrNull { it.id } ?: 0L) + 1L
            (current + Todo(id = nextId, title = trimmed)).also(::saveTodos)
        }
    }

    fun toggle(id: Long) {
        _todos.update { current ->
            current.map { todo ->
                if (todo.id == id) todo.copy(completed = !todo.completed) else todo
            }.also(::saveTodos)
        }
    }

    fun delete(id: Long) {
        _todos.update { current ->
            current.filterNot { it.id == id }.also(::saveTodos)
        }
    }

    private fun loadTodos(): List<Todo> {
        val saved = preferences.getString(keyTodos, null) ?: return emptyList()
        return try {
            val array = JSONArray(saved)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.getJSONObject(index)
                    add(
                        Todo(
                            id = item.getLong("id"),
                            title = item.getString("title"),
                            completed = item.optBoolean("completed", false)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveTodos(todos: List<Todo>) {
        val array = JSONArray()
        todos.forEach { todo ->
            array.put(
                org.json.JSONObject()
                    .put("id", todo.id)
                    .put("title", todo.title)
                    .put("completed", todo.completed)
            )
        }
        preferences.edit().putString(keyTodos, array.toString()).apply()
    }
}
