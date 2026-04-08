package com.istre3.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.istre3.app.data.local.dao.TaskDao
import com.istre3.app.data.local.entity.TaskEntity

@Database(entities = [TaskEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
}
