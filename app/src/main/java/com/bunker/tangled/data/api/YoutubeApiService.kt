package com.bunker.tangled.data.api

import com.bunker.tangled.data.model.ChannelListResponse
import com.bunker.tangled.data.model.SearchResponse
import com.bunker.tangled.data.model.VideoListResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface YoutubeApiService {

    /**
     * Search for videos or channels by keyword.
     * 100 quota units per call.
     */
    @GET("search")
    suspend fun search(
        @Query("part") part: String = "snippet",
        @Query("q") query: String,
        @Query("type") type: String = "video",       // "video", "channel", "playlist"
        @Query("maxResults") maxResults: Int = 20,
        @Query("order") order: String = "relevance",  // "date", "rating", "relevance", "viewCount"
        @Query("eventType") eventType: String? = null, // "live", "completed", "upcoming"
        @Query("pageToken") pageToken: String? = null,
        @Query("key") apiKey: String
    ): SearchResponse

    /**
     * Get live streams for a specific channel.
     */
    @GET("search")
    suspend fun searchChannelLive(
        @Query("part") part: String = "snippet",
        @Query("channelId") channelId: String,
        @Query("type") type: String = "video",
        @Query("eventType") eventType: String = "live",
        @Query("maxResults") maxResults: Int = 5,
        @Query("key") apiKey: String
    ): SearchResponse

    /**
     * Get video details (statistics, live streaming details).
     * 1 quota unit per call.
     */
    @GET("videos")
    suspend fun getVideoDetails(
        @Query("part") part: String = "snippet,statistics,liveStreamingDetails",
        @Query("id") videoIds: String,
        @Query("key") apiKey: String
    ): VideoListResponse

    /**
     * Get channel details.
     * 1 quota unit per call.
     */
    @GET("channels")
    suspend fun getChannelDetails(
        @Query("part") part: String = "snippet,statistics",
        @Query("id") channelIds: String,
        @Query("key") apiKey: String
    ): ChannelListResponse
}
