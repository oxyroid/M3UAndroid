package com.m3u.data.parser.m3u

import com.m3u.parser.m3u.DefaultM3uParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.InputStream
import javax.inject.Inject

internal class M3UParserImpl @Inject constructor() : M3UParser {
    private val delegate = DefaultM3uParser()

    override fun parse(input: InputStream): Flow<M3UData> = flow {
        val entries = input.bufferedReader().use { reader ->
            delegate.parse(reader.lineSequence())
        }
        for (entry in entries) {
            emit(
                M3UData(
                    id = entry.id,
                    name = entry.name,
                    cover = entry.cover,
                    group = entry.group,
                    title = entry.title,
                    url = entry.url,
                    duration = entry.duration,
                    licenseType = entry.licenseType,
                    licenseKey = entry.licenseKey,
                ),
            )
        }
    }
        .flowOn(Dispatchers.Default)
}
