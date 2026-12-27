package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.memory.ReviewRating

/** Итог проверки ответа. */
sealed interface AnswerVerdict {
    data object Accepted : AnswerVerdict

    data object Rejected : AnswerVerdict

    data object Forgotten : AnswerVerdict

    /** Оценки нет, задание повторяется. */
    data object NotAssessed : AnswerVerdict

    /** Оценка для расписания или `null`, если ответ оценить не удалось. */
    fun toRating(): ReviewRating? = when (this) {
        Accepted -> ReviewRating.GOOD
        Rejected, Forgotten -> ReviewRating.AGAIN
        NotAssessed -> null
    }
}
