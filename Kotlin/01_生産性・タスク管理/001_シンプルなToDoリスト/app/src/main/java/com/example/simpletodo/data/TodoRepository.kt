/*
 * ファイル概要: DAOを呼び出してデータアクセスを一元化します。
 * 使用方法: ViewModelから記録の取得・追加・削除に使用します。
 * 起動方法: Android Studioで対象モジュールを開き、Runを実行します。
 * ビルド方法: プロジェクト直下で ./gradlew assembleDebug を実行します。
 */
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
