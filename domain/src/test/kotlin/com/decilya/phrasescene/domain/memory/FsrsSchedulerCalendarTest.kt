package com.decilya.phrasescene.domain.memory

import org.junit.jupiter.api.Test
import java.time.ZonedDateTime
import kotlin.test.assertEquals

class FsrsSchedulerCalendarTest {
    private val scheduler = FsrsScheduler()

    @Test
    fun `evening review becomes due at the start of the day`() {
        assertDue("2026-01-03T00:00+03:00[Europe/Moscow]", reviewedAt = "2026-01-01T22:30+03:00[Europe/Moscow]")
    }

    @Test
    fun `review becomes due at one o'clock when the clock change skips midnight`() {
        assertDue(
            "2018-11-04T01:00-02:00[America/Sao_Paulo]",
            reviewedAt = "2018-11-02T12:00-03:00[America/Sao_Paulo]",
        )
    }

    @Test
    fun `days are counted by midnights and not by hours`() {
        assertElapsed(2, from = "2026-01-01T23:30+03:00[Europe/Moscow]", to = "2026-01-03T00:30+03:00[Europe/Moscow]")
    }

    @Test
    fun `shorter day of the clock change counts as a whole day`() {
        assertElapsed(2, from = "2026-03-28T12:00+01:00[Europe/Berlin]", to = "2026-03-30T12:00+02:00[Europe/Berlin]")
    }

    @Test
    fun `days are counted in the current time zone after a move`() {
        assertElapsed(2, from = "2026-01-10T12:00Z[UTC]", to = "2026-01-13T14:00+13:00[Pacific/Auckland]")
    }

    @Test
    fun `second review on the same day counts as one day`() {
        assertElapsed(1, from = "2026-01-01T09:00Z[UTC]", to = "2026-01-01T21:00Z[UTC]")
    }

    @Test
    fun `clock moved back counts as one day`() {
        assertElapsed(1, from = "2026-01-10T09:00Z[UTC]", to = "2026-01-05T09:00Z[UTC]")
    }

    private fun assertDue(expected: String, reviewedAt: String) {
        val memory = scheduler.schedule(null, ReviewRating.GOOD, ZonedDateTime.parse(reviewedAt))
        assertEquals(ZonedDateTime.parse(expected).toInstant(), memory.dueAt)
    }

    private fun assertElapsed(days: Long, from: String, to: String) {
        val noon = ZonedDateTime.parse("2026-06-01T12:00Z[UTC]")
        val expected = stabilityAfterSecondReview(noon, noon.plusDays(days))
        assertEquals(expected, stabilityAfterSecondReview(ZonedDateTime.parse(from), ZonedDateTime.parse(to)))
    }

    private fun stabilityAfterSecondReview(first: ZonedDateTime, second: ZonedDateTime): Stability {
        val memory = scheduler.schedule(null, ReviewRating.GOOD, first)
        return scheduler.schedule(memory, ReviewRating.GOOD, second).stability
    }
}
