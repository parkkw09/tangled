package com.bunker.tangled.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bunker.tangled.domain.model.VideoItem
import com.bunker.tangled.domain.repository.YoutubeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SearchUiState(
    val query: String = "",
    val videos: List<VideoItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedType: SearchType = SearchType.VIDEO
)

enum class SearchType(val label: String, val apiValue: String) {
    VIDEO("영상", "video"),
    LIVE("라이브", "video"),
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: YoutubeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _uiState.value = _uiState.value.copy(query = query)
    }

    fun onTypeSelect(type: SearchType) {
        _uiState.value = _uiState.value.copy(selectedType = type)
        if (_uiState.value.query.isNotBlank()) {
            search()
        }
    }

    fun search() {
        val query = _uiState.value.query.trim()
        if (query.isBlank()) return

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val type = _uiState.value.selectedType
            val eventType = if (type == SearchType.LIVE) "live" else null
            val result = repository.searchVideos(
                query = query,
                type = type.apiValue,
                eventType = eventType
            )
            result.fold(
                onSuccess = { videos ->
                    _uiState.value = _uiState.value.copy(
                        videos = videos,
                        isLoading = false
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = e.message ?: "검색 중 오류가 발생했습니다"
                    )
                }
            )
        }
    }

    fun toggleFavorite(video: VideoItem) {
        viewModelScope.launch {
            if (video.isFavorite) {
                repository.removeFavorite(video.videoId)
            } else {
                repository.addFavorite(video)
            }
            // Update list item favorite state
            val updated = _uiState.value.videos.map {
                if (it.videoId == video.videoId) it.copy(isFavorite = !it.isFavorite) else it
            }
            _uiState.value = _uiState.value.copy(videos = updated)
        }
    }
}
