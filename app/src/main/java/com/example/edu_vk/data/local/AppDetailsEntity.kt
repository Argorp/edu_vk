package com.example.edu_vk.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_details")
data class AppDetailsEntity (
    @PrimaryKey val id: String,
    val name: String,
    val developer: String,
    val shortDescription: String,
    val fullDescription: String,
    val category: String,
    val ageRating: Int,
    val size: Float,
    val iconUrl: String,
    val isInWishlist: Boolean = false
)