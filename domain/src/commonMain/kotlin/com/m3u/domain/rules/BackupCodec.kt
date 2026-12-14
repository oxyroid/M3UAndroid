package com.m3u.domain.rules

import com.m3u.core.model.ChannelModel
import com.m3u.core.model.PlaylistModel
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class BackupSnapshot(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val createdAtMillis: Long = 0L,
    val playlists: List<PlaylistModel> = emptyList(),
    val channels: List<ChannelModel> = emptyList(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION: Int = 2
    }
}

object BackupCodec {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
        prettyPrint = false
    }

    fun encode(snapshot: BackupSnapshot): String = json.encodeToString(snapshot)

    fun decode(payload: String): BackupSnapshot {
        val snapshot = json.decodeFromString<BackupSnapshot>(payload)
        require(snapshot.schemaVersion in 1..BackupSnapshot.CURRENT_SCHEMA_VERSION) {
            "Unsupported backup schemaVersion: ${snapshot.schemaVersion}"
        }
        return snapshot
    }
}
