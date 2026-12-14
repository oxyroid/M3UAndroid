package com.m3u.core.model

import kotlinx.serialization.Serializable

@Serializable
enum class SortOption {
    UNSPECIFIED,
    ASC,
    DESC,
    RECENTLY,
    MIXED,
}

@Serializable
enum class ClipModeOption(val rawValue: Int) {
    ADAPTIVE(0),
    CLIP(1),
    STRETCHED(2);

    companion object {
        fun fromRawValue(value: Int): ClipModeOption =
            entries.firstOrNull { it.rawValue == value } ?: ADAPTIVE
    }
}

@Serializable
enum class PlaylistStrategyOption(val rawValue: Int) {
    ALL(0),
    KEEP(1);

    companion object {
        fun fromRawValue(value: Int): PlaylistStrategyOption =
            entries.firstOrNull { it.rawValue == value } ?: ALL
    }
}

@Serializable
enum class ReconnectModeOption(val rawValue: Int) {
    NO(0),
    RETRY(1),
    RECONNECT(2);

    companion object {
        fun fromRawValue(value: Int): ReconnectModeOption =
            entries.firstOrNull { it.rawValue == value } ?: NO
    }
}

object PreferenceDefaults {
    const val CONNECT_TIMEOUT_SHORT_MS = 8_000L
    const val CONNECT_TIMEOUT_LONG_MS = 20_000L
}
