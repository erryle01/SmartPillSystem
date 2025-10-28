package com.example.smartpillsystem.ui.utils

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.smartpillsystem.ui.data.model.ReminderEntity

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY date, time")
    suspend fun getAll(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reminders: List<ReminderEntity>)

    @Query("DELETE FROM reminders")
    suspend fun clearAll()
}
