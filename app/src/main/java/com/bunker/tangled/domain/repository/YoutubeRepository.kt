package com.bunker.tangled.domain.repository

import com.bunker.tangled.domain.model.VideoItem
import kotlinx.coroutines.flow.Flow

interface YoutubeRepository {
    suspend fun searchVideos(
        query: String,
        type: String = "video",
        eventType: String? = null,
        pageToken: String? = null
    ): Result<List<VideoItem>>

    suspend fun getVideoDetails(videoIds: List<String>): Result<List<VideoItem>>

    suspend fun searchChannelLive(channelId: String): Result<List<VideoItem>>

    fun getFavorites(): Flow<List<VideoItem>>

    fun isFavorite(videoId: String): Flow<Boolean>

    suspend fun addFavorite(video: VideoItem)

    suspend fun removeFavorite(videoId: String)
}
