package com.example.edu_vk.domain.repository

import com.example.edu_vk.domain.model.App
import kotlinx.coroutines.flow.Flow

interface AppDetailsRepository {
    fun observeAppDetails(id: String): Flow<App>
    suspend fun toggleWishlist(id: String)
    suspend fun syncAppDetails(app: App)
}