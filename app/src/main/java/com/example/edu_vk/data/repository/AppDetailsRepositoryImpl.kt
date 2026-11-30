package com.example.edu_vk.data.repository

import com.example.edu_vk.data.local.dao.AppDetailsDao
import com.example.edu_vk.data.mapper.toDomain
import com.example.edu_vk.data.mapper.toEntity
import com.example.edu_vk.domain.model.App
import com.example.edu_vk.domain.repository.AppDetailsRepository
import kotlinx.coroutines.flow.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppDetailsRepositoryImpl @Inject constructor(
    private val appDetailsDao: AppDetailsDao
) : AppDetailsRepository {
    override fun observeAppDetails(id: String): Flow<App> {
        return appDetailsDao.getAppDetails(id).map { it.toDomain() }
    }

    override suspend fun toggleWishlist(id: String) {
        val curEntity = appDetailsDao.getAppDetails(id).first()
        // problem ?
        curEntity.let {
            appDetailsDao.updateWishlistStatus(id, it.isInWishlist)
        }
    }

    override suspend fun syncAppDetails(app: App) {
        appDetailsDao.insertAppDetails(app.toEntity())
    }

}