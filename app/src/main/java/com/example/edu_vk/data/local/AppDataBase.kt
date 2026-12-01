package com.example.edu_vk.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.edu_vk.data.local.dao.AppDetailsDao

@Database(entities = [AppDetailsEntity::class], version = 1)
abstract class AppDataBase: RoomDatabase() {
    abstract fun appDetailsDao(): AppDetailsDao
}