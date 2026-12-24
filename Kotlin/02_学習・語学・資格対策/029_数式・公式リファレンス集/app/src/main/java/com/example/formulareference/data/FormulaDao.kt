package com.example.formulareference.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FormulaDao {
    @Query("SELECT * FROM formulas ORDER BY category, title")
    fun getFormulas(): Flow<List<Formula>>
    @Query("SELECT COUNT(*) FROM formulas")
    suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(formulas: List<Formula>)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(formula: Formula): Long
    @Update
    suspend fun update(formula: Formula)
    @Delete
    suspend fun delete(formula: Formula)
}
