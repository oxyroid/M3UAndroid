package com.m3u.business.channel.royal

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.Player
import com.m3u.core.foundation.royal.RoyalResumePoint
import com.m3u.core.foundation.royal.RoyalSettingsState
import com.m3u.data.database.model.Channel
import com.m3u.data.database.model.isSeries
import com.m3u.data.database.model.isVod
import com.m3u.data.parser.xtream.XtreamEpisodeInfo
import com.m3u.data.repository.channel.ChannelRepository
import com.m3u.data.repository.playlist.PlaylistRepository
import com.m3u.data.royal.RoyalPreferencesStore
import com.m3u.data.service.MediaCommand
import com.m3u.data.service.PlayerManager
import com.m3u.data.service.PlayerTrack
import com.m3u.data.service.tracks
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class RoyalVodKind {
    MOVIE,
    SERIES,
}

enum class RoyalVodStage {
    BROWSE,
    INFO,
    SEASONS,
    PLAYER,
}

@Immutable
data class RoyalVodTrackOption(
    val id: String,
    val label: String,
    val track: PlayerTrack,
)

@Immutable
data class RoyalMediaUiState(
    val kind: RoyalVodKind = RoyalVodKind.MOVIE,
    val stage: RoyalVodStage = RoyalVodStage.BROWSE,
    val categories: List<RoyalLiveCategory> = emptyList(),
    val selectedCategoryId: String = RoyalLiveUiState.CATEGORY_ALL,
    val items: List<Channel> = emptyList(),
    val searchQuery: String = "",
    val sortOption: RoyalLiveSortOption = RoyalLiveSortOption.DEFAULT,
    val selectedItem: Channel? = null,
    val resumePositionMs: Long = 0L,
    val episodes: List<XtreamEpisodeInfo> = emptyList(),
    val activeEpisode: XtreamEpisodeInfo? = null,
    val isLoadingEpisodes: Boolean = false,
    val episodesError: String? = null,
    val audioTracks: List<RoyalVodTrackOption> = emptyList(),
    val subtitleTracks: List<RoyalVodTrackOption> = emptyList(),
    val playbackSpeed: Float = 1.0f,
    val showTrackDialog: Boolean = false,
    val settings: RoyalSettingsState = RoyalSettingsState(),
    val isLoading: Boolean = true,
)

object RoyalMediaCatalogFilter {
    fun filterItems(
        items: List<Channel>,
        selectedCategoryId: String,
        query: String,
        sortOption: RoyalLiveSortOption,
    ): List<Channel> = RoyalLiveChannelFilter.filterAndSort(
        channels = items,
        selectedCategoryId = selectedCategoryId,
        query = query,
        sortOption = sortOption,
    )

    fun extractSeasonLabels(episodes: List<XtreamEpisodeInfo>): List<String> {
        if (episodes.isEmpty()) return emptyList()
        return listOf("Season 1")
    }
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class RoyalMediaViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val channelRepository: ChannelRepository,
    private val playerManager: PlayerManager,
    private val preferencesStore: RoyalPreferencesStore,
) : ViewModel() {

    private val _state = MutableStateFlow(
        RoyalMediaUiState(settings = preferencesStore.readSettingsState()),
    )
    val state: StateFlow<RoyalMediaUiState> = _state.asStateFlow()

    val player: StateFlow<Player?> = playerManager.player
    val isPlaying: StateFlow<Boolean> = playerManager.isPlaying

    private val kindFlow = MutableStateFlow(RoyalVodKind.MOVIE)
    private var allItems: List<Channel> = emptyList()

    init {
        viewModelScope.launch {
            preferencesStore.settingsFlow.collect { settings ->
                _state.update { it.copy(settings = settings) }
            }
        }

        viewModelScope.launch {
            playerManager.tracks.collect { trackMap ->
                val audio = trackMap[C.TRACK_TYPE_AUDIO].orEmpty().mapIndexed { idx, track ->
                    val lang = track.format.language?.uppercase().orEmpty()
                    val label = listOfNotNull(
                        track.format.label?.takeIf(String::isNotBlank),
                        lang.takeIf(String::isNotBlank),
                    ).joinToString(" • ").ifBlank { "Audio #${idx + 1}" }
                    RoyalVodTrackOption(
                        id = "audio_$idx",
                        label = label,
                        track = track,
                    )
                }
                val subs = trackMap[C.TRACK_TYPE_TEXT].orEmpty().mapIndexed { idx, track ->
                    val lang = track.format.language?.uppercase().orEmpty()
                    val label = listOfNotNull(
                        track.format.label?.takeIf(String::isNotBlank),
                        lang.takeIf(String::isNotBlank),
                    ).joinToString(" • ").ifBlank { "Subtitle #${idx + 1}" }
                    RoyalVodTrackOption(
                        id = "sub_$idx",
                        label = label,
                        track = track,
                    )
                }
                _state.update { it.copy(audioTracks = audio, subtitleTracks = subs) }
            }
        }

        viewModelScope.launch {
            kindFlow.flatMapLatest { kind ->
                playlistRepository.observeAll()
                    .map { playlists ->
                        val matching = when (kind) {
                            RoyalVodKind.MOVIE -> playlists.filter { it.isVod }
                            RoyalVodKind.SERIES -> playlists.filter { it.isSeries }
                        }
                        matching.firstOrNull()
                    }
                    .flatMapLatest { playlist ->
                        if (playlist == null) {
                            flowOf(emptyList<Channel>())
                        } else {
                            channelRepository.observeAllByPlaylistUrl(playlist.url)
                        }
                    }
            }.collect { channels ->
                allItems = channels
                val categories = RoyalLiveChannelFilter.buildCategories(channels)
                _state.update { current ->
                    val resolvedCategory = categories
                        .firstOrNull { it.id == current.selectedCategoryId }
                        ?.id
                        ?: RoyalLiveUiState.CATEGORY_ALL
                    val filtered = RoyalMediaCatalogFilter.filterItems(
                        items = channels,
                        selectedCategoryId = resolvedCategory,
                        query = current.searchQuery,
                        sortOption = current.sortOption,
                    )
                    val refreshedSelected = current.selectedItem?.let { prev ->
                        channels.firstOrNull { it.id == prev.id } ?: prev
                    }
                    current.copy(
                        categories = categories,
                        selectedCategoryId = resolvedCategory,
                        items = filtered,
                        selectedItem = refreshedSelected,
                        isLoading = false,
                    )
                }
            }
        }
    }

    fun openCatalog(kind: RoyalVodKind) {
        kindFlow.value = kind
        _state.update {
            it.copy(
                kind = kind,
                stage = RoyalVodStage.BROWSE,
                selectedCategoryId = RoyalLiveUiState.CATEGORY_ALL,
                searchQuery = "",
                selectedItem = null,
                episodes = emptyList(),
                activeEpisode = null,
                episodesError = null,
            )
        }
    }

    fun openItemDirectly(item: Channel, kind: RoyalVodKind) {
        kindFlow.value = kind
        val resumeMs = preferencesStore.readResumePoint(item.url)?.positionMs ?: 0L
        _state.update {
            it.copy(
                kind = kind,
                selectedItem = item,
                resumePositionMs = resumeMs,
                episodes = emptyList(),
                activeEpisode = null,
                episodesError = null,
                stage = RoyalVodStage.INFO,
            )
        }
        if (kind == RoyalVodKind.SERIES) {
            loadSeriesEpisodes(item)
        }
    }

    fun selectCategory(categoryId: String) {
        _state.update { current ->
            current.copy(
                selectedCategoryId = categoryId,
                items = RoyalMediaCatalogFilter.filterItems(
                    items = allItems,
                    selectedCategoryId = categoryId,
                    query = current.searchQuery,
                    sortOption = current.sortOption,
                ),
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _state.update { current ->
            current.copy(
                searchQuery = query,
                items = RoyalMediaCatalogFilter.filterItems(
                    items = allItems,
                    selectedCategoryId = current.selectedCategoryId,
                    query = query,
                    sortOption = current.sortOption,
                ),
            )
        }
    }

    fun cycleSort() {
        val options = RoyalLiveSortOption.entries
        _state.update { current ->
            val next = options[(options.indexOf(current.sortOption) + 1) % options.size]
            current.copy(
                sortOption = next,
                items = RoyalMediaCatalogFilter.filterItems(
                    items = allItems,
                    selectedCategoryId = current.selectedCategoryId,
                    query = current.searchQuery,
                    sortOption = next,
                ),
            )
        }
    }

    fun openInfo(item: Channel) {
        val resumeMs = preferencesStore.readResumePoint(item.url)?.positionMs ?: 0L
        _state.update {
            it.copy(
                selectedItem = item,
                resumePositionMs = resumeMs,
                episodes = emptyList(),
                activeEpisode = null,
                episodesError = null,
                stage = RoyalVodStage.INFO,
            )
        }
        if (_state.value.kind == RoyalVodKind.SERIES) {
            loadSeriesEpisodes(item)
        }
    }

    fun openSeasons() {
        val item = _state.value.selectedItem ?: return
        _state.update { it.copy(stage = RoyalVodStage.SEASONS) }
        if (_state.value.episodes.isEmpty() && !_state.value.isLoadingEpisodes) {
            loadSeriesEpisodes(item)
        }
    }

    private fun loadSeriesEpisodes(series: Channel) {
        viewModelScope.launch {
            _state.update { it.copy(isLoadingEpisodes = true, episodesError = null) }
            val result = runCatching { playlistRepository.readEpisodesOrThrow(series) }
            result.onSuccess { list ->
                _state.update {
                    it.copy(
                        episodes = list,
                        isLoadingEpisodes = false,
                        episodesError = null,
                    )
                }
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        episodes = emptyList(),
                        isLoadingEpisodes = false,
                        episodesError = err.message ?: "Unable to load episodes",
                    )
                }
            }
        }
    }

    fun playSelectedMovie(resume: Boolean) {
        val movie = _state.value.selectedItem ?: return
        _state.update { it.copy(stage = RoyalVodStage.PLAYER, activeEpisode = null) }
        viewModelScope.launch {
            runCatching { channelRepository.reportPlayed(movie.id) }
            runCatching {
                playerManager.play(
                    command = MediaCommand.Common(movie.id),
                    applyContinueWatching = resume,
                )
            }
            if (resume) {
                val savedMs = preferencesStore.readResumePoint(movie.url)?.positionMs ?: 0L
                if (savedMs > 5_000L) {
                    playerManager.player.value?.seekTo(savedMs)
                }
            } else {
                runCatching { playerManager.onResetPlayback(movie.url) }
            }
        }
    }

    fun playEpisode(episode: XtreamEpisodeInfo) {
        val series = _state.value.selectedItem ?: return
        _state.update { it.copy(stage = RoyalVodStage.PLAYER, activeEpisode = episode) }
        viewModelScope.launch {
            runCatching { channelRepository.reportPlayed(series.id) }
            runCatching {
                playerManager.play(
                    command = MediaCommand.XtreamEpisode(
                        channelId = series.id,
                        episode = episode,
                    ),
                    applyContinueWatching = true,
                )
            }
        }
    }

    fun playNextEpisode() {
        val list = _state.value.episodes
        val active = _state.value.activeEpisode ?: return
        val idx = list.indexOfFirst { it.id == active.id }
        if (idx >= 0 && idx + 1 < list.size) {
            playEpisode(list[idx + 1])
        }
    }

    fun playPreviousEpisode() {
        val list = _state.value.episodes
        val active = _state.value.activeEpisode ?: return
        val idx = list.indexOfFirst { it.id == active.id }
        if (idx > 0) {
            playEpisode(list[idx - 1])
        }
    }

    fun togglePlayPause() {
        val p = playerManager.player.value ?: return
        if (p.isPlaying) p.pause() else p.play()
    }

    fun seekBy(deltaMs: Long) {
        val p = playerManager.player.value ?: return
        val target = (p.currentPosition + deltaMs).coerceAtLeast(0L)
        p.seekTo(target)
    }

    fun cycleSpeed() {
        val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
        val next = speeds[(speeds.indexOf(_state.value.playbackSpeed) + 1) % speeds.size]
        playerManager.updateSpeed(next)
        _state.update { it.copy(playbackSpeed = next) }
    }

    fun openTrackDialog() {
        _state.update { it.copy(showTrackDialog = true) }
    }

    fun dismissTrackDialog() {
        _state.update { it.copy(showTrackDialog = false) }
    }

    fun selectTrack(option: RoyalVodTrackOption) {
        playerManager.chooseTrack(option.track.group, option.track.index)
        _state.update { it.copy(showTrackDialog = false) }
    }

    fun disableSubtitles() {
        playerManager.clearTrack(C.TRACK_TYPE_TEXT)
        _state.update { it.copy(showTrackDialog = false) }
    }

    fun toggleFavorite() {
        val target = _state.value.selectedItem ?: return
        viewModelScope.launch {
            runCatching { channelRepository.favouriteOrUnfavourite(target.id) }
        }
    }

    fun navigateBackStage(): Boolean {
        val current = _state.value
        if (current.showTrackDialog) {
            dismissTrackDialog()
            return true
        }
        return when (current.stage) {
            RoyalVodStage.PLAYER -> {
                saveCurrentResumePoint()
                playerManager.release()
                val targetStage = if (current.kind == RoyalVodKind.SERIES) {
                    RoyalVodStage.SEASONS
                } else {
                    RoyalVodStage.INFO
                }
                _state.update { it.copy(stage = targetStage) }
                true
            }

            RoyalVodStage.SEASONS -> {
                _state.update { it.copy(stage = RoyalVodStage.INFO) }
                true
            }

            RoyalVodStage.INFO -> {
                _state.update { it.copy(stage = RoyalVodStage.BROWSE) }
                true
            }

            RoyalVodStage.BROWSE -> false
        }
    }

    fun saveCurrentResumePoint() {
        val item = _state.value.selectedItem ?: return
        val pos = playerManager.player.value?.currentPosition ?: 0L
        if (pos > 5_000L) {
            preferencesStore.saveResumePoint(
                RoyalResumePoint(
                    mediaKey = item.url,
                    positionMs = pos,
                ),
            )
            _state.update { it.copy(resumePositionMs = pos) }
        }
    }

    fun releasePlayer() {
        saveCurrentResumePoint()
        playerManager.release()
    }

    override fun onCleared() {
        super.onCleared()
        saveCurrentResumePoint()
        playerManager.release()
    }
}
