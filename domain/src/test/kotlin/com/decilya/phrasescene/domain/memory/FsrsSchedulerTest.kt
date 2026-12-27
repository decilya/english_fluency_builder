package com.decilya.phrasescene.domain.memory

import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FsrsSchedulerTest {
    private val scheduler = FsrsScheduler()

    @ParameterizedTest
    @ValueSource(
        strings = [
            "only_correct",
            "first_wrong",
            "wrong_after_success",
            "late_answers",
            "only_wrong",
            "wrong_after_long_break",
        ],
    )
    fun `every review of a sequence matches the reference`(sequence: String) {
        val reviews = ReferenceReview.loadAll().filter { it.sequence == sequence }

        assertTrue(reviews.isNotEmpty())
        reviews.fold(null as MemoryState?) { memory, expected ->
            val now = START.plusDays(expected.day)
            scheduler.schedule(memory, expected.rating, now).also { assertMatches(expected, it, now) }
        }
    }

    @Test
    fun `review remembers when the answer was given`() {
        assertEquals(START.toInstant(), scheduler.schedule(null, ReviewRating.GOOD, START).lastReviewAt)
    }

    @Test
    fun `difficulty of the easiest phrase does not drop below 1`() {
        val easiest = memoryReviewedAt(START).copy(difficulty = Difficulty(1.0))

        val next = scheduler.schedule(easiest, ReviewRating.GOOD, START.plusDays(1))

        assertEquals(Difficulty(1.0), next.difficulty)
    }

    @Test
    fun `stability of the weakest phrase does not drop below the minimum`() {
        val weakest = memoryReviewedAt(START).copy(stability = Stability(0.001))

        val next = scheduler.schedule(weakest, ReviewRating.AGAIN, START.plusDays(1))

        assertEquals(Stability(0.001), next.stability)
    }

    @Test
    fun `interval is never longer than 36500 days`() {
        val memory = memoryReviewedAt(START).copy(stability = Stability(100_000.0))

        val next = scheduler.schedule(memory, ReviewRating.GOOD, START.plusDays(1))

        assertEquals(36_500, intervalDays(next, START.plusDays(1)))
    }

    @Test
    fun `random answers keep the interval within bounds`() {
        val random = Random(seed = 20_261_227)
        repeat(500) {
            var now = START
            var memory: MemoryState? = null
            repeat(40) {
                val rating = ReviewRating.entries.random(random)
                memory = scheduler.schedule(memory, rating, now).also { next ->
                    assertTrue(intervalDays(next, now) in 1..36_500)
                }
                now = now.plusDays(random.nextLong(0, 400))
            }
        }
    }

    private fun assertMatches(expected: ReferenceReview, memory: MemoryState, now: ZonedDateTime) {
        val step = "шаг ${expected.step}"
        assertEquals(expected.memory.stability, memory.stability.days, TOLERANCE, step)
        assertEquals(expected.memory.difficulty, memory.difficulty.value, TOLERANCE, step)
        assertEquals(expected.memory.intervalDays, intervalDays(memory, now), step)
    }

    private fun memoryReviewedAt(time: ZonedDateTime) = scheduler.schedule(null, ReviewRating.GOOD, time)

    private fun intervalDays(memory: MemoryState, now: ZonedDateTime): Long =
        ChronoUnit.DAYS.between(now.toLocalDate(), memory.dueAt.atZone(now.zone).toLocalDate())

    private companion object {
        const val TOLERANCE = 1e-9
        val START: ZonedDateTime = ZonedDateTime.parse("2026-01-01T22:30:00+03:00[Europe/Moscow]")
    }
}
