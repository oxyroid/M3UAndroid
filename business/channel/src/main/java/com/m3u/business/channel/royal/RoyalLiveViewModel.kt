package com.m3u.business.channel.royal

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import com.m3u.data.database.model.Channel
import com.m3u.data.database.model.Programme
import com.m3u.data.database.model.isSeries
import com.m3u.data.database.model.isVod
import com.m3u.data.repository.channel.ChannelRepository
import com.m3u.data.repository.playlist.PlaylistRepository
import com.m3u.data.repository.programme.ProgrammeRepository
import com.m3u.data.royal.RoyalPreferencesStore
import com.m3u.data.service.MediaCommand
import com.m3u.data.service.PlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RoyalLiveSortOption {
    DEFAULT,
    A_TO_Z,
    Z_TO_A,
    FAVORITES_FIRST,
}

enum class RoyalLiveViewMode {
    CATEGORIES_AND_CHANNELS,
    CHANNELS_ONLY,
    FULLSCREEN_PLAYER,
}

@Immutable
data class RoyalLiveCategory(
    val id: String,
    val title: String,
    val count: Int,
)

@Immutable
data class RoyalLiveUiState(
    val playlistTitle: String = "",
    val categories: List<RoyalLiveCategory> = emptyList(),
    val selectedCategoryId: String = CATEGORY_ALL,
    val channels: List<Channel> = emptyList(),
    val selectedChannel: Channel? = null,
    val currentProgramme: Programme? = null,
    val searchQuery: String = "",
    val sortOption: RoyalLiveSortOption = RoyalLiveSortOption.DEFAULT,
    val showSortDialog: Boolean = false,
    val mode: RoyalLiveViewMode = RoyalLiveViewMode.CATEGORIES_AND_CHANNELS,
    val isLoading: Boolean = true,
) {
    companion object {
        const val CATEGORY_ALL = "__ROYAL_ALL__"
        const val CATEGORY_FAVORITES = "__ROYAL_FAVORITES__"
        const val CATEGORY_RECENT = "__ROYAL_RECENT__"
    }
}

object RoyalLiveChannelFilter {
    fun buildCategories(channels: List<Channel>): List<RoyalLiveCategory> {
        val visible = channels.filterNot { it.hidden }
        val result = mutableListOf(
            RoyalLiveCategory(
                id = RoyalLiveUiState.CATEGORY_ALL,
                title = "All",
                count = visible.size,
            ),
            RoyalLiveCategory(
                id = RoyalLiveUiState.CATEGORY_FAVORITES,
                title = "Favorites",
                count = visible.count { it.favourite },
            ),
            RoyalLiveCategory(
                id = RoyalLiveUiState.CATEGORY_RECENT,
                title = "Recently Viewed",
                count = visible.count { it.seen > 0L },
            ),
        )
        val grouped = visible
            .groupBy { it.category.trim().ifBlank { "General" } }
            .entries
            .sortedBy { it.key.lowercase() }
        grouped.forEach { (categoryName, items) ->
            result += RoyalLiveCategory(
                id = categoryName,
                title = categoryName,
                count = items.size,
            )
        }
        return result
    }

    fun filterAndSort(
        channels: List<Channel>,
        selectedCategoryId: String,
        query: String,
        sortOption: RoyalLiveSortOption,
    ): List<Channel> {
        val visible = channels.filterNot { it.hidden }
        val byCategory = when (selectedCategoryId) {
            RoyalLiveUiState.CATEGORY_ALL -> visible
            RoyalLiveUiState.CATEGORY_FAVORITES -> visible.filter { it.favourite }
            RoyalLiveUiState.CATEGORY_RECENT -> visible.filter { it.seen > 0L }.sortedByDescending { it.seen }
            else -> visible.filter { it.category.trim().ifBlank { "General" } == selectedCategoryId }
        }
        val trimmedQuery = query.trim()
        val searched = if (trimmedQuery.isEmpty()) {
            byCategory
        } else {
            byCategory.filter {
                it.title.contains(trimmedQuery, ignoreCase = true) ||
                    it.category.contains(trimmedQuery, ignoreCase = true)
            }
        }
        return when (sortOption) {
            RoyalLiveSortOption.DEFAULT -> searched
            RoyalLiveSortOption.A_TO_Z -> searched.sortedBy { it.title.lowercase() }
            RoyalLiveSortOption.Z_TO_A -> searched.sortedByDescending { it.title.lowercase() }
            RoyalLiveSortOption.FAVORITES_FIRST -> searched.sortedWith(
                compareByDescending<Channel> { it.favourite }.thenBy { it.title.lowercase() },
            )
        }
    }
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class RoyalLiveViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val channelRepository: ChannelRepository,
    private val programmeRepository: ProgrammeRepository,
    private val playerManager: PlayerManager,
    private val preferencesStore: RoyalPreferencesStore,
) : ViewModel() {

    private val _state = MutableStateFlow(RoyalLiveUiState())
    val state: StateFlow<RoyalLiveUiState> = _state.asStateFlow()

    val player: StateFlow<Player?> = playerManager.player
    val isPlaying: StateFlow<Boolean> = playerManager.isPlaying
    val playbackState: StateFlow<Int> = playerManager.playbackState

    private var allChannels: List<Channel> = emptyList()
    private var epgJob: Job? = null

    init {
        viewModelScope.launch {
            playlistRepository.observeAll()
                .map { playlists ->
                    val livePlaylists = playlists.filter { !it.isVod && !it.isSeries }
                    val candidates = livePlaylists.ifEmpty { playlists }
                    val selectedIndex = preferencesStore.getSelectedPlaylistIndex()
                    candidates.getOrNull(selectedIndex) ?: candidates.firstOrNull()
                }
                .flatMapLatest { playlist ->
                    if (playlist == null) {
                        flowOf(Pair("", emptyList<Channel>()))
                    } else {
                        channelRepository.observeAllByPlaylistUrl(playlist.url)
                            .map { channels -> Pair(playlist.title, channels) }
                    }
                }
                .collect { (playlistTitle, channels) ->
                    allChannels = channels
                    val categories = RoyalLiveChannelFilter.buildCategories(channels)
                    _state.update { current ->
                        val resolvedCategory = categories
                            .firstOrNull { it.id == current.selectedCategoryId }
                            ?.id
                            ?: RoyalLiveUiState.CATEGORY_ALL
                        val filtered = RoyalLiveChannelFilter.filterAndSort(
                            channels = channels,
                            selectedCategoryId = resolvedCategory,
                            query = current.searchQuery,
                            sortOption = current.sortOption,
                        )
                        val refreshedSelected = current.selectedChannel?.let { prev ->
                            filtered.firstOrNull { it.id == prev.id }
                                ?: channels.firstOrNull { it.id == prev.id }
                        } ?: filtered.firstOrNull()
                        current.copy(
                            playlistTitle = playlistTitle,
                            categories = categories,
                            selectedCategoryId = resolvedCategory,
                            channels = filtered,
                            selectedChannel = refreshedSelected,
                            isLoading = false,
                        )
                    }
                }
        }
    }

    fun selectCategory(categoryId: String) {
        _state.update { current ->
            val filtered = RoyalLiveChannelFilter.filterAndSort(
                channels = allChannels,
                selectedCategoryId = categoryId,
                query = current.searchQuery,
                sortOption = current.sortOption,
            )
            current.copy(
                selectedCategoryId = categoryId,
                channels = filtered,
                selectedChannel = filtered.firstOrNull() ?: current.selectedChannel,
            )
        }
    }

    fun selectChannel(channel: Channel) {
        val alreadySelectedAndPlaying = _state.value.selectedChannel?.id == channel.id &&
            playerManager.channel.value?.id == channel.id
        if (alreadySelectedAndPlaying) {
            enterFullscreen()
            return
        }
        _state.update { it.copy(selectedChannel = channel) }
        playChannel(channel)
    }

    fun playSelectedChannel() {
        val target = _state.value.selectedChannel ?: _state.value.channels.firstOrNull() ?: return
        _state.update { it.copy(selectedChannel = target) }
        playChannel(target)
    }

    fun enterFullscreen() {
        val target = _state.value.selectedChannel ?: _state.value.channels.firstOrNull() ?: return
        if (playerManager.channel.value?.id != target.id) {
            playChannel(target)
        }
        _state.update { it.copy(mode = RoyalLiveViewMode.FULLSCREEN_PLAYER) }
    }

    fun exitFullscreen() {
        _state.update { it.copy(mode = RoyalLiveViewMode.CATEGORIES_AND_CHANNELS) }
    }

    fun toggleChannelsOnlyMode() {
        _state.update { current ->
            val nextMode = when (current.mode) {
                RoyalLiveViewMode.CATEGORIES_AND_CHANNELS -> RoyalLiveViewMode.CHANNELS_ONLY
                RoyalLiveViewMode.CHANNELS_ONLY -> RoyalLiveViewMode.CATEGORIES_AND_CHANNELS
                RoyalLiveViewMode.FULLSCREEN_PLAYER -> RoyalLiveViewMode.CHANNELS_ONLY
            }
            current.copy(mode = nextMode)
        }
    }

    fun playNextChannel() {
        val list = _state.value.channels
        if (list.isEmpty()) return
        val currentId = _state.value.selectedChannel?.id
        val currentIndex = list.indexOfFirst { it.id == currentId }
        val next = list[(currentIndex + 1).mod(list.size)]
        _state.update { it.copy(selectedChannel = next) }
        playChannel(next)
    }

    fun playPreviousChannel() {
        val list = _state.value.channels
        if (list.isEmpty()) return
        val currentId = _state.value.selectedChannel?.id
        val currentIndex = list.indexOfFirst { it.id == currentId }
        val prev = list[(if (currentIndex <= 0) list.lastIndex else currentIndex - 1)]
        _state.update { it.copy(selectedChannel = prev) }
        playChannel(prev)
    }

    fun togglePlayPause() {
        val currentPlayer = playerManager.player.value ?: return
        if (currentPlayer.isPlaying) {
            currentPlayer.pause()
        } else {
            currentPlayer.play()
        }
    }

    fun seekBy(deltaMs: Long) {
        val currentPlayer = playerManager.player.value ?: return
        val target = (currentPlayer.currentPosition + deltaMs).coerceAtLeast(0L)
        currentPlayer.seekTo(target)
    }

    fun toggleFavorite(channel: Channel?) {
        val target = channel ?: _state.value.selectedChannel ?: return
        viewModelScope.launch {
            runCatching { channelRepository.favouriteOrUnfavourite(target.id) }
        }
    }

    fun updateSearchQuery(query: String) {
        _state.update { current ->
            val filtered = RoyalLiveChannelFilter.filterAndSort(
                channels = allChannels,
                selectedCategoryId = current.selectedCategoryId,
                query = query,
                sortOption = current.sortOption,
            )
            current.copy(
                searchQuery = query,
                channels = filtered,
            )
        }
    }

    fun openSortDialog() {
        _state.update { it.copy(showSortDialog = true) }
    }

    fun dismissSortDialog() {
        _state.update { it.copy(showSortDialog = false) }
    }

    fun applySort(option: RoyalLiveSortOption) {
        _state.update { current ->
            val filtered = RoyalLiveChannelFilter.filterAndSort(
                channels = allChannels,
                selectedCategoryId = current.selectedCategoryId,
                query = current.searchQuery,
                sortOption = option,
            )
            current.copy(
                sortOption = option,
                showSortDialog = false,
                channels = filtered,
            )
        }
    }

    fun releasePlayer() {
        playerManager.release()
    }

    override fun onCleared() {
        super.onCleared()
        playerManager.release()
    }

    private fun playChannel(channel: Channel) {
        viewModelScope.launch {
            runCatching { channelRepository.reportPlayed(channel.id) }
            runCatching { playerManager.play(MediaCommand.Common(channel.id)) }
        }
        epgJob?.cancel()
        epgJob = viewModelScope.launch {
            val programme = runCatching {
                programmeRepository.getProgrammeCurrently(channel.id)
            }.getOrNull()
            _state.update { it.copy(currentProgramme = programme) }
        }
    }
}
