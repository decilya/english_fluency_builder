package com.decilya.phrasescene.domain.memory

import kotlin.math.exp
import kotlin.math.pow

/**
 * Формулы FSRS-6 из `py-fsrs` 6.3.4 со стандартными параметрами.
 *
 * Номера `W0`–`W20` те же, что в описании алгоритма: по ним код сверяют с эталоном.
 */
internal object FsrsFormulas {
    private const val W0 = 0.212
    private const val W2 = 2.3065
    private const val W4 = 6.4133
    private const val W5 = 0.8334
    private const val W6 = 3.0194
    private const val W7 = 0.001
    private const val W8 = 1.8722
    private const val W9 = 0.1666
    private const val W10 = 0.796
    private const val W11 = 1.4835
    private const val W12 = 0.0614
    private const val W13 = 0.2629
    private const val W14 = 1.6483
    private const val W17 = 0.5425
    private const val W18 = 0.0912
    private const val W20 = 0.1542

    private const val TARGET_RETENTION = 0.9
    private const val MIN_STABILITY = 0.001
    private const val MIN_DIFFICULTY = 1.0
    private const val MAX_DIFFICULTY = 10.0

    // Оценки в FSRS: AGAIN = 1, HARD = 2, GOOD = 3, EASY = 4. Здесь — расстояние от AGAIN
    private const val GOOD_STEPS = 2
    private const val EASY_STEPS = 3

    private val forgettingFactor = TARGET_RETENTION.pow(-1 / W20) - 1

    fun initialStability(rating: ReviewRating): Stability = when (rating) {
        ReviewRating.AGAIN -> Stability(W0)
        ReviewRating.GOOD -> Stability(W2)
    }

    fun initialDifficulty(rating: ReviewRating): Difficulty = boundedDifficulty(rawInitialDifficulty(stepsOf(rating)))

    fun nextStability(memory: MemoryState, rating: ReviewRating, elapsedDays: Long): Stability {
        val forgotten = 1 - retrievability(memory.stability, elapsedDays)
        val days = when (rating) {
            ReviewRating.AGAIN -> stabilityAfterLapse(memory, forgotten)
            ReviewRating.GOOD -> stabilityAfterRecall(memory, forgotten)
        }
        return Stability(days.coerceAtLeast(MIN_STABILITY))
    }

    fun nextDifficulty(difficulty: Difficulty, rating: ReviewRating): Difficulty {
        val change = W6 * (GOOD_STEPS - stepsOf(rating))
        // Чем ближе к 10, тем меньше прибавка
        val damped = difficulty.value + (MAX_DIFFICULTY - difficulty.value) * change / (MAX_DIFFICULTY - MIN_DIFFICULTY)
        return boundedDifficulty(W7 * rawInitialDifficulty(EASY_STEPS) + (1 - W7) * damped)
    }

    /** Вероятность вспомнить фразу через [elapsedDays] дней. */
    private fun retrievability(stability: Stability, elapsedDays: Long): Double =
        (1 + forgettingFactor * elapsedDays / stability.days).pow(-W20)

    private fun stabilityAfterRecall(memory: MemoryState, forgotten: Double): Double {
        val days = memory.stability.days
        val ease = MAX_DIFFICULTY + 1 - memory.difficulty.value
        return days * (1 + exp(W8) * ease * days.pow(-W9) * (exp(forgotten * W10) - 1))
    }

    private fun stabilityAfterLapse(memory: MemoryState, forgotten: Double): Double {
        val days = memory.stability.days
        val relearned = W11 * memory.difficulty.value.pow(-W12) * ((days + 1).pow(W13) - 1) * exp(forgotten * W14)
        // Ошибка не может сделать память прочнее
        return minOf(relearned, days / exp(W17 * W18))
    }

    private fun rawInitialDifficulty(steps: Int): Double = W4 - exp(W5 * steps) + 1

    private fun boundedDifficulty(value: Double) = Difficulty(value.coerceIn(MIN_DIFFICULTY, MAX_DIFFICULTY))

    private fun stepsOf(rating: ReviewRating): Int = when (rating) {
        ReviewRating.AGAIN -> 0
        ReviewRating.GOOD -> GOOD_STEPS
    }
}
