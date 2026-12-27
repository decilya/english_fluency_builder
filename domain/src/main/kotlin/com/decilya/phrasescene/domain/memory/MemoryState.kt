package com.decilya.phrasescene.domain.memory

import java.time.Instant

/** Через сколько дней вероятность вспомнить фразу снизится до 90%. */
@JvmInline
value class Stability(val days: Double) {
    init {
        require(days.isFinite() && days > 0.0) { "Стабильность должна быть больше 0, получено $days" }
    }
}

/** Насколько трудно запомнить фразу: от 1 (легко) до 10 (трудно). */
@JvmInline
value class Difficulty(val value: Double) {
    init {
        require(value in MIN..MAX) { "Сложность должна быть от 1 до 10, получено $value" }
    }

    private companion object {
        const val MIN = 1.0
        const val MAX = 10.0
    }
}

/** Память о фразе: насколько прочно она усвоена и когда ее повторить. */
data class MemoryState(
    val stability: Stability,
    val difficulty: Difficulty,
    val lastReviewAt: Instant,
    val dueAt: Instant,
) {
    init {
        require(dueAt > lastReviewAt) { "Срок $dueAt должен быть позже повторения $lastReviewAt" }
    }
}
