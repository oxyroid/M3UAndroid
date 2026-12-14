package com.m3u.core.common

import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class CoreCommonTest {

    @Test
    fun `asResource emits Loading then Success and maps values`() = runTest {
        val emissions = flow {
            emit(2)
            emit(5)
        }
            .asResource()
            .mapResource { it * 10 }
            .toList()

        assertEquals(
            listOf(
                Resource.Loading,
                Resource.Success(20),
                Resource.Success(50),
            ),
            emissions,
        )
    }

    @Test
    fun `resource helper emits Failure on exception`() = runTest {
        val emissions = resource<Int> {
            error("boom")
        }.toList()

        assertEquals(2, emissions.size)
        assertEquals(Resource.Loading, emissions[0])
        val failure = assertIs<Resource.Failure<Int>>(emissions[1])
        assertEquals("boom", failure.message)
    }

    @Test
    fun `string and collection helpers behave consistently`() {
        assertTrue("HTTPS://example.com".startsWithAny("http://", "https://", ignoreCase = true))
        assertFalse("HTTPS://example.com".startsWithAny("http://", "https://", ignoreCase = false))
        assertEquals("abc!", "abc".letIf(true) { "$it!" })
        assertEquals("abc", "abc".letIf(false) { "$it!" })

        val collected = mutableListOf<Int>()
        listOf(1, null, 2, null, 3).forEachNotNull { collected += it }
        assertEquals(listOf(1, 2, 3), collected)
    }
}
