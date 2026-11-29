package com.example.edu_vk.di

import android.content.Context
import androidx.room.Room
import com.example.edu_vk.data.local.AppDataBase
import com.example.edu_vk.data.local.dao.AppDetailsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlin.jvm.java

@Module
@InstallIn(SingletonComponent::class)
object DataBaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDataBase {
        return Room.databaseBuilder(
            context,
            AppDataBase::class.java,
            "edu_vk_db"
        ).build()
    }

    @Provides
    fun provideAppDetailsDao(db: AppDataBase): AppDetailsDao = db.appDetailsDao()
}