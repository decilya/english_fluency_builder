package com.decilya.phrasescene.domain.memory

import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class MemoryStateTest {
    @ParameterizedTest
    @ValueSource(doubles = [0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY])
    fun `stability must be a positive finite number`(days: Double) {
        assertFailsWith<IllegalArgumentException> { Stability(days) }
    }

    @ParameterizedTest
    @ValueSource(doubles = [0.99, 10.01, Double.NaN])
    fun `difficulty outside 1 to 10 is rejected`(value: Double) {
        assertFailsWith<IllegalArgumentException> { Difficulty(value) }
    }

    @ParameterizedTest
    @ValueSource(doubles = [1.0, 10.0])
    fun `difficulty accepts both bounds`(value: Double) {
        assertEquals(value, Difficulty(value).value)
    }

    @ParameterizedTest
    @ValueSource(longs = [0, -1])
    fun `next review must be later than the last one`(secondsUntilDue: Long) {
        assertFailsWith<IllegalArgumentException> { memoryDueIn(secondsUntilDue) }
    }

    @Test
    fun `memory keeps the date of the next review`() {
        assertEquals(REVIEWED_AT.plusSeconds(1), memoryDueIn(seconds = 1).dueAt)
    }

    private fun memoryDueIn(seconds: Long) = MemoryState(
        stability = Stability(1.0),
        difficulty = Difficulty(5.0),
        lastReviewAt = REVIEWED_AT,
        dueAt = REVIEWED_AT.plusSeconds(seconds),
    )

    private companion object {
        val REVIEWED_AT: Instant = Instant.parse("2026-01-01T10:00:00Z")
    }
}
