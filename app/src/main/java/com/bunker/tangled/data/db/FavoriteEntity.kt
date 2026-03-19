package com.bunker.tangled.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val videoId: String,
    val title: String,
    val channelId: String,
    val channelTitle: String,
    val thumbnailUrl: String,
    val description: String,
    val publishedAt: String,
    val addedAt: Long = System.currentTimeMillis()
)
