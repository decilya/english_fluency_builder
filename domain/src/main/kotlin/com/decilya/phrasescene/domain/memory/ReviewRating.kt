package com.decilya.phrasescene.domain.memory

/** Оценка ответа для расчета следующего повторения. */
enum class ReviewRating {
    /** Неверный ответ или «не помню». */
    AGAIN,

    /** Верный ответ. */
    GOOD,
}
