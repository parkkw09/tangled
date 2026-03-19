package com.bunker.tangled.domain.model

/**
 * Domain model for a video / broadcast item shown in the UI.
 */
data class VideoItem(
    val videoId: String,
    val title: String,
    val channelId: String,
    val channelTitle: String,
    val thumbnailUrl: String,
    val description: String,
    val publishedAt: String,
    val viewCount: String = "0",
    val isLive: Boolean = false,
    val isUpcoming: Boolean = false,
    val concurrentViewers: String? = null,
    val isFavorite: Boolean = false
)

fun VideoItem.liveStatusText(): String = when {
    isLive -> "🔴 LIVE"
    isUpcoming -> "⏰ 예정"
    else -> ""
}

fun String.formatViewCount(): String {
    val num = this.toLongOrNull() ?: return this
    return when {
        num >= 1_000_000 -> "%.1f만".format(num / 10_000.0)
        num >= 10_000 -> "${num / 10_000}만"
        num >= 1_000 -> "%.1f천".format(num / 1_000.0)
        else -> this
    }
}
