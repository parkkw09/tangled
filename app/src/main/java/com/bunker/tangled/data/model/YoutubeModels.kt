package com.bunker.tangled.data.model

import com.google.gson.annotations.SerializedName

// YouTube Search Response
data class SearchResponse(
    @SerializedName("kind") val kind: String = "",
    @SerializedName("etag") val etag: String = "",
    @SerializedName("nextPageToken") val nextPageToken: String? = null,
    @SerializedName("prevPageToken") val prevPageToken: String? = null,
    @SerializedName("pageInfo") val pageInfo: PageInfo = PageInfo(),
    @SerializedName("items") val items: List<SearchItem> = emptyList()
)

data class PageInfo(
    @SerializedName("totalResults") val totalResults: Int = 0,
    @SerializedName("resultsPerPage") val resultsPerPage: Int = 0
)

data class SearchItem(
    @SerializedName("kind") val kind: String = "",
    @SerializedName("etag") val etag: String = "",
    @SerializedName("id") val id: SearchItemId = SearchItemId(),
    @SerializedName("snippet") val snippet: SearchSnippet = SearchSnippet()
)

data class SearchItemId(
    @SerializedName("kind") val kind: String = "",
    @SerializedName("videoId") val videoId: String? = null,
    @SerializedName("channelId") val channelId: String? = null,
    @SerializedName("playlistId") val playlistId: String? = null
)

data class SearchSnippet(
    @SerializedName("publishedAt") val publishedAt: String = "",
    @SerializedName("channelId") val channelId: String = "",
    @SerializedName("title") val title: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("thumbnails") val thumbnails: Thumbnails = Thumbnails(),
    @SerializedName("channelTitle") val channelTitle: String = "",
    @SerializedName("liveBroadcastContent") val liveBroadcastContent: String = "none" // "live", "upcoming", "none"
)

data class Thumbnails(
    @SerializedName("default") val default: ThumbnailItem? = null,
    @SerializedName("medium") val medium: ThumbnailItem? = null,
    @SerializedName("high") val high: ThumbnailItem? = null,
    @SerializedName("standard") val standard: ThumbnailItem? = null,
    @SerializedName("maxres") val maxres: ThumbnailItem? = null
)

data class ThumbnailItem(
    @SerializedName("url") val url: String = "",
    @SerializedName("width") val width: Int = 0,
    @SerializedName("height") val height: Int = 0
)

fun Thumbnails.bestUrl(): String {
    return (maxres ?: standard ?: high ?: medium ?: default)?.url ?: ""
}

// Video Details Response
data class VideoListResponse(
    @SerializedName("items") val items: List<VideoItem> = emptyList()
)

data class VideoItem(
    @SerializedName("id") val id: String = "",
    @SerializedName("snippet") val snippet: VideoSnippet = VideoSnippet(),
    @SerializedName("statistics") val statistics: VideoStatistics? = null,
    @SerializedName("liveStreamingDetails") val liveStreamingDetails: LiveStreamingDetails? = null
)

data class VideoSnippet(
    @SerializedName("title") val title: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("channelId") val channelId: String = "",
    @SerializedName("channelTitle") val channelTitle: String = "",
    @SerializedName("thumbnails") val thumbnails: Thumbnails = Thumbnails(),
    @SerializedName("liveBroadcastContent") val liveBroadcastContent: String = "none"
)

data class VideoStatistics(
    @SerializedName("viewCount") val viewCount: String = "0",
    @SerializedName("likeCount") val likeCount: String = "0",
    @SerializedName("commentCount") val commentCount: String = "0",
    @SerializedName("favoriteCount") val favoriteCount: String? = null
)

data class LiveStreamingDetails(
    @SerializedName("actualStartTime") val actualStartTime: String? = null,
    @SerializedName("scheduledStartTime") val scheduledStartTime: String? = null,
    @SerializedName("concurrentViewers") val concurrentViewers: String? = null
)

// Channel Details Response
data class ChannelListResponse(
    @SerializedName("items") val items: List<ChannelItem> = emptyList()
)

data class ChannelItem(
    @SerializedName("id") val id: String = "",
    @SerializedName("snippet") val snippet: ChannelSnippet = ChannelSnippet(),
    @SerializedName("statistics") val statistics: ChannelStatistics? = null
)

data class ChannelSnippet(
    @SerializedName("title") val title: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("thumbnails") val thumbnails: Thumbnails = Thumbnails()
)

data class ChannelStatistics(
    @SerializedName("subscriberCount") val subscriberCount: String = "0",
    @SerializedName("videoCount") val videoCount: String = "0"
)
