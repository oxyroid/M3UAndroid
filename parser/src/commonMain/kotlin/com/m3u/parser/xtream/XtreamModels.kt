package com.m3u.parser.xtream

import com.m3u.core.model.ChannelModel
import com.m3u.core.model.EpisodeModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class XtreamCategory(
    @SerialName("category_id")
    val categoryId: Int? = null,
    @SerialName("category_name")
    val categoryName: String? = null,
    @SerialName("parent_id")
    val parentId: Int? = null,
)

@Serializable
data class XtreamInfo(
    @SerialName("server_info")
    val serverInfo: ServerInfo = ServerInfo(),
    @SerialName("user_info")
    val userInfo: UserInfo = UserInfo(),
) {
    @Serializable
    data class ServerInfo(
        @SerialName("https_port")
        val httpsPort: String? = null,
        @SerialName("port")
        val port: String? = null,
        @SerialName("server_protocol")
        val serverProtocol: String? = null,
    )

    @Serializable
    data class UserInfo(
        @SerialName("active_cons")
        val activeCons: String? = null,
        @SerialName("allowed_output_formats")
        val allowedOutputFormats: List<String> = emptyList(),
        @SerialName("created_at")
        val createdAt: String? = null,
        @SerialName("is_trial")
        val isTrial: String? = null,
        @SerialName("max_connections")
        val maxConnections: String? = null,
        @SerialName("status")
        val status: String? = null,
        @SerialName("username")
        val username: String? = null,
    )
}

sealed interface XtreamStreamItem

@Serializable
data class XtreamLive(
    @SerialName("category_id")
    val categoryId: Int? = null,
    @SerialName("epg_channel_id")
    val epgChannelId: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("stream_icon")
    val streamIcon: String? = null,
    @SerialName("stream_id")
    val streamId: Int? = null,
    @SerialName("stream_type")
    val streamType: String? = null,
) : XtreamStreamItem {
    fun toChannelModel(
        basicUrl: String,
        username: String,
        password: String,
        playlistUrl: String,
        categoryName: String,
        containerExtension: String = "ts",
    ): ChannelModel = ChannelModel(
        url = "${basicUrl.trimEnd('/')}/live/$username/$password/$streamId.$containerExtension",
        category = categoryName,
        title = name.orEmpty(),
        cover = streamIcon?.ifBlank { null },
        playlistUrl = playlistUrl,
        relationId = epgChannelId?.ifBlank { null },
    )
}

@Serializable
data class XtreamVod(
    @SerialName("category_id")
    val categoryId: Int? = null,
    @SerialName("container_extension")
    val containerExtension: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("stream_icon")
    val streamIcon: String? = null,
    @SerialName("stream_id")
    val streamId: Int? = null,
    @SerialName("stream_type")
    val streamType: String? = null,
) : XtreamStreamItem {
    fun toChannelModel(
        basicUrl: String,
        username: String,
        password: String,
        playlistUrl: String,
        categoryName: String,
    ): ChannelModel {
        val ext = containerExtension?.ifBlank { null } ?: "mp4"
        return ChannelModel(
            url = "${basicUrl.trimEnd('/')}/movie/$username/$password/$streamId.$ext",
            category = categoryName,
            title = name.orEmpty(),
            cover = streamIcon?.ifBlank { null },
            playlistUrl = playlistUrl,
            relationId = streamId?.toString(),
        )
    }
}

@Serializable
data class XtreamSerial(
    @SerialName("category_id")
    val categoryId: Int? = null,
    @SerialName("cover")
    val cover: String? = null,
    @SerialName("name")
    val name: String? = null,
    @SerialName("series_id")
    val seriesId: Int? = null,
) : XtreamStreamItem {
    fun toChannelModel(
        basicUrl: String,
        username: String,
        password: String,
        playlistUrl: String,
        categoryName: String,
    ): ChannelModel = ChannelModel(
        url = "${basicUrl.trimEnd('/')}/series/$username/$password/$seriesId",
        category = categoryName,
        title = name.orEmpty(),
        cover = cover?.ifBlank { null },
        playlistUrl = playlistUrl,
        relationId = seriesId?.toString(),
    )
}

@Serializable
data class XtreamChannelInfo(
    @SerialName("episodes")
    val episodes: Map<String, List<Episode>> = emptyMap(),
) {
    @Serializable
    data class Episode(
        @SerialName("container_extension")
        val containerExtension: String? = null,
        @SerialName("episode_num")
        val episodeNum: String? = null,
        @SerialName("id")
        val id: String? = null,
        @SerialName("title")
        val title: String? = null,
    ) {
        fun toEpisodeModel(
            seriesId: Int,
            season: String,
            basicUrl: String,
            username: String,
            password: String,
        ): EpisodeModel {
            val ext = containerExtension?.ifBlank { null } ?: "mp4"
            return EpisodeModel(
                id = id?.toIntOrNull() ?: 0,
                title = title.orEmpty(),
                seriesId = seriesId,
                season = season,
                number = episodeNum?.toIntOrNull() ?: 0,
                url = "${basicUrl.trimEnd('/')}/series/$username/$password/$id.$ext",
            )
        }
    }
}

@Serializable
data class XtreamOutput(
    val liveCategories: List<XtreamCategory> = emptyList(),
    val vodCategories: List<XtreamCategory> = emptyList(),
    val serialCategories: List<XtreamCategory> = emptyList(),
    val allowedOutputFormats: List<String> = emptyList(),
    val serverProtocol: String = "http",
    val port: Int? = null,
)
