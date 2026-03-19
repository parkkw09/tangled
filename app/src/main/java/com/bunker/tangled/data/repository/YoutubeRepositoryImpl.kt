package com.bunker.tangled.data.repository

import com.bunker.tangled.BuildConfig
import com.bunker.tangled.data.api.YoutubeApiService
import com.bunker.tangled.data.db.FavoriteDao
import com.bunker.tangled.data.db.FavoriteEntity
import com.bunker.tangled.data.model.bestUrl
import com.bunker.tangled.domain.model.VideoItem
import com.bunker.tangled.domain.repository.YoutubeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class YoutubeRepositoryImpl @Inject constructor(
    private val apiService: YoutubeApiService,
    private val favoriteDao: FavoriteDao
) : YoutubeRepository {

    private val apiKey = BuildConfig.YOUTUBE_API_KEY

    override suspend fun searchVideos(
        query: String,
        type: String,
        eventType: String?,
        pageToken: String?
    ): Result<List<VideoItem>> = runCatching {
        val response = apiService.search(
            query = query,
            type = type,
            eventType = eventType,
            pageToken = pageToken,
            apiKey = apiKey
        )
        val favoriteIds = favoriteDao.getAllFavoriteIds()
        response.items.mapNotNull { item ->
            val videoId = item.id.videoId ?: return@mapNotNull null
            VideoItem(
                videoId = videoId,
                title = item.snippet.title,
                channelId = item.snippet.channelId,
                channelTitle = item.snippet.channelTitle,
                thumbnailUrl = item.snippet.thumbnails.bestUrl(),
                description = item.snippet.description,
                publishedAt = item.snippet.publishedAt,
                isLive = item.snippet.liveBroadcastContent == "live",
                isUpcoming = item.snippet.liveBroadcastContent == "upcoming",
                isFavorite = videoId in favoriteIds
            )
        }
    }

    override suspend fun getVideoDetails(videoIds: List<String>): Result<List<VideoItem>> = runCatching {
        val response = apiService.getVideoDetails(
            videoIds = videoIds.joinToString(","),
            apiKey = apiKey
        )
        val favoriteIds = favoriteDao.getAllFavoriteIds()
        response.items.map { item ->
            VideoItem(
                videoId = item.id,
                title = item.snippet.title,
                channelId = item.snippet.channelId,
                channelTitle = item.snippet.channelTitle,
                thumbnailUrl = item.snippet.thumbnails.bestUrl(),
                description = item.snippet.description,
                publishedAt = "",
                viewCount = item.statistics?.viewCount ?: "0",
                isLive = item.snippet.liveBroadcastContent == "live",
                isUpcoming = item.snippet.liveBroadcastContent == "upcoming",
                concurrentViewers = item.liveStreamingDetails?.concurrentViewers,
                isFavorite = item.id in favoriteIds
            )
        }
    }

    override suspend fun searchChannelLive(channelId: String): Result<List<VideoItem>> = runCatching {
        val response = apiService.searchChannelLive(channelId = channelId, apiKey = apiKey)
        val favoriteIds = favoriteDao.getAllFavoriteIds()
        response.items.mapNotNull { item ->
            val videoId = item.id.videoId ?: return@mapNotNull null
            VideoItem(
                videoId = videoId,
                title = item.snippet.title,
                channelId = item.snippet.channelId,
                channelTitle = item.snippet.channelTitle,
                thumbnailUrl = item.snippet.thumbnails.bestUrl(),
                description = item.snippet.description,
                publishedAt = item.snippet.publishedAt,
                isLive = true,
                isFavorite = videoId in favoriteIds
            )
        }
    }

    override fun getFavorites(): Flow<List<VideoItem>> {
        return favoriteDao.getAllFavorites().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun isFavorite(videoId: String): Flow<Boolean> {
        return favoriteDao.isFavorite(videoId)
    }

    override suspend fun addFavorite(video: VideoItem) {
        favoriteDao.insertFavorite(video.toEntity())
    }

    override suspend fun removeFavorite(videoId: String) {
        favoriteDao.deleteFavoriteById(videoId)
    }
}

private fun FavoriteEntity.toDomain(): VideoItem = VideoItem(
    videoId = videoId,
    title = title,
    channelId = channelId,
    channelTitle = channelTitle,
    thumbnailUrl = thumbnailUrl,
    description = description,
    publishedAt = publishedAt,
    isFavorite = true
)

private fun VideoItem.toEntity(): FavoriteEntity = FavoriteEntity(
    videoId = videoId,
    title = title,
    channelId = channelId,
    channelTitle = channelTitle,
    thumbnailUrl = thumbnailUrl,
    description = description,
    publishedAt = publishedAt
)
