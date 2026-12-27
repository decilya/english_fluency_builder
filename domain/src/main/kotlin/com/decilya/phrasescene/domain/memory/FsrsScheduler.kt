package com.decilya.phrasescene.domain.memory

import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlin.math.round

/** Решает по алгоритму FSRS-6, когда повторить фразу. */
class FsrsScheduler {
    /**
     * Память после ответа, данного в момент [now] по местному времени пользователя.
     *
     * [state] равен `null`, если фразу еще ни разу не повторяли.
     */
    fun schedule(state: MemoryState?, rating: ReviewRating, now: ZonedDateTime): MemoryState {
        val stability = when (state) {
            null -> FsrsFormulas.initialStability(rating)
            else -> FsrsFormulas.nextStability(state, rating, elapsedDays(state, now))
        }
        val difficulty = when (state) {
            null -> FsrsFormulas.initialDifficulty(rating)
            else -> FsrsFormulas.nextDifficulty(state.difficulty, rating)
        }
        return MemoryState(
            stability = stability,
            difficulty = difficulty,
            lastReviewAt = now.toInstant(),
            dueAt = now.toLocalDate().plusDays(intervalDays(stability)).atStartOfDay(now.zone).toInstant(),
        )
    }

    // Меньше одного дня бывает при повторе в тот же день или когда часы перевели назад
    private fun elapsedDays(state: MemoryState, now: ZonedDateTime): Long {
        val lastReviewDate = state.lastReviewAt.atZone(now.zone).toLocalDate()
        return ChronoUnit.DAYS.between(lastReviewDate, now.toLocalDate()).coerceAtLeast(MIN_INTERVAL_DAYS)
    }

    // Стабильность уже равна интервалу, при котором вероятность вспомнить равна нужным нам 90%
    private fun intervalDays(stability: Stability): Long =
        round(stability.days).toLong().coerceIn(MIN_INTERVAL_DAYS, MAX_INTERVAL_DAYS)

    private companion object {
        const val MIN_INTERVAL_DAYS = 1L
        const val MAX_INTERVAL_DAYS = 36_500L
    }
}
