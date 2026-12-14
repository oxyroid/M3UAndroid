package com.m3u.data.parser.epg

import com.m3u.parser.epg.DefaultEpgParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.InputStream
import javax.inject.Inject

internal class EpgParserImpl @Inject constructor() : EpgParser {
    private val delegate = DefaultEpgParser()

    override fun readProgrammes(input: InputStream): Flow<EpgProgramme> = flow {
        val xml = input.bufferedReader().use { it.readText() }
        val programmes = delegate.parse(xml)
        for (programme in programmes) {
            emit(
                EpgProgramme(
                    channel = programme.channel,
                    start = programme.start,
                    stop = programme.stop,
                    title = programme.title,
                    desc = programme.description,
                    icon = programme.icon,
                    categories = programme.categories,
                ),
            )
        }
    }
        .flowOn(Dispatchers.Default)
}
