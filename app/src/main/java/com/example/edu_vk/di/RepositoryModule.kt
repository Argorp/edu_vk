package com.example.edu_vk.di

import com.example.edu_vk.data.repository.AppDetailsRepositoryImpl
import com.example.edu_vk.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindAppRepository (
        impl: AppRepositoryImpl
    ): AppRepository

    @Binds
    @Singleton
    abstract fun bindAppDetailsRepository (
        impl: AppDetailsRepositoryImpl
    ): AppDetailsRepository
}