package com.m3u.business.channel.royal

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.m3u.core.foundation.royal.ROYAL_DEFAULT_SPORT_URL
import com.m3u.data.database.model.Channel
import com.m3u.data.database.model.Programme
import com.m3u.data.database.model.isSeries
import com.m3u.data.database.model.isVod
import com.m3u.data.repository.channel.ChannelRepository
import com.m3u.data.repository.playlist.PlaylistRepository
import com.m3u.data.repository.programme.ProgrammeRepository
import com.m3u.data.royal.RoyalPreferencesStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class RoyalSearchUiState(
    val query: String = "",
    val liveResults: List<Channel> = emptyList(),
    val movieResults: List<Channel> = emptyList(),
    val seriesResults: List<Channel> = emptyList(),
    val isLoading: Boolean = false,
)

@Immutable
data class RoyalCatchUpUiState(
    val channel: Channel? = null,
    val currentProgramme: Programme? = null,
    val isLoading: Boolean = false,
)

@Immutable
data class RoyalSportAndCategoryState(
    val sportUrl: String = ROYAL_DEFAULT_SPORT_URL,
    val liveCategories: List<RoyalLiveCategory> = emptyList(),
    val movieCategories: List<RoyalLiveCategory> = emptyList(),
    val seriesCategories: List<RoyalLiveCategory> = emptyList(),
)

object RoyalUnifiedSearchMatcher {
    fun filterByQuery(channels: List<Channel>, query: String, limit: Int = 60): List<Channel> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        return channels.asSequence()
            .filterNot { it.hidden }
            .filter {
                it.title.contains(trimmed, ignoreCase = true) ||
                    it.category.contains(trimmed, ignoreCase = true)
            }
            .take(limit)
            .toList()
    }
}

@HiltViewModel
class RoyalSearchAndExtrasViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val channelRepository: ChannelRepository,
    private val programmeRepository: ProgrammeRepository,
    private val preferencesStore: RoyalPreferencesStore,
) : ViewModel() {

    private val _searchState = MutableStateFlow(RoyalSearchUiState())
    val searchState: StateFlow<RoyalSearchUiState> = _searchState.asStateFlow()

    private val _catchUpState = MutableStateFlow(RoyalCatchUpUiState())
    val catchUpState: StateFlow<RoyalCatchUpUiState> = _catchUpState.asStateFlow()

    private val _extrasState = MutableStateFlow(
        RoyalSportAndCategoryState(
            sportUrl = preferencesStore.readSettingsState().sportUrl,
        ),
    )
    val extrasState: StateFlow<RoyalSportAndCategoryState> = _extrasState.asStateFlow()

    private var cachedLive: List<Channel> = emptyList()
    private var cachedMovies: List<Channel> = emptyList()
    private var cachedSeries: List<Channel> = emptyList()

    init {
        refreshCatalogIndex()
    }

    fun refreshCatalogIndex() {
        viewModelScope.launch {
            _searchState.update { it.copy(isLoading = true) }
            val playlists = runCatching { playlistRepository.getAll() }.getOrDefault(emptyList())
            val live = mutableListOf<Channel>()
            val movies = mutableListOf<Channel>()
            val series = mutableListOf<Channel>()
            playlists.forEach { playlist ->
                val items = runCatching {
                    channelRepository.getByPlaylistUrl(playlist.url)
                }.getOrDefault(emptyList())
                when {
                    playlist.isSeries -> series += items
                    playlist.isVod -> movies += items
                    else -> live += items
                }
            }
            cachedLive = live
            cachedMovies = movies
            cachedSeries = series
            _extrasState.update {
                it.copy(
                    sportUrl = preferencesStore.readSettingsState().sportUrl,
                    liveCategories = RoyalLiveChannelFilter.buildCategories(live),
                    movieCategories = RoyalLiveChannelFilter.buildCategories(movies),
                    seriesCategories = RoyalLiveChannelFilter.buildCategories(series),
                )
            }
            val currentQuery = _searchState.value.query
            _searchState.update {
                it.copy(
                    isLoading = false,
                    liveResults = RoyalUnifiedSearchMatcher.filterByQuery(live, currentQuery),
                    movieResults = RoyalUnifiedSearchMatcher.filterByQuery(movies, currentQuery),
                    seriesResults = RoyalUnifiedSearchMatcher.filterByQuery(series, currentQuery),
                )
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _searchState.update {
            it.copy(
                query = query,
                liveResults = RoyalUnifiedSearchMatcher.filterByQuery(cachedLive, query),
                movieResults = RoyalUnifiedSearchMatcher.filterByQuery(cachedMovies, query),
                seriesResults = RoyalUnifiedSearchMatcher.filterByQuery(cachedSeries, query),
            )
        }
    }

    fun loadCatchUpForChannel(channel: Channel?) {
        if (channel == null) {
            _catchUpState.value = RoyalCatchUpUiState()
            return
        }
        viewModelScope.launch {
            _catchUpState.value = RoyalCatchUpUiState(channel = channel, isLoading = true)
            val current = runCatching {
                programmeRepository.getProgrammeCurrently(channel.id)
            }.getOrNull()
            _catchUpState.value = RoyalCatchUpUiState(
                channel = channel,
                currentProgramme = current,
                isLoading = false,
            )
        }
    }
}
