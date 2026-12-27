package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.language.AnswerText
import com.decilya.phrasescene.domain.language.ContextAnswers
import kotlin.random.Random

/** Что показать на экране, чтобы пользователь ответил. */
sealed interface AnswerFormat {
    /** Выбрать один вариант. */
    data class Options(val variants: List<AnswerText>) : AnswerFormat

    /** Расставить слова по порядку. */
    data class Blocks(val words: List<AnswerText>) : AnswerFormat

    /** Сказать или написать самому. */
    data object FreeInput : AnswerFormat
}

/** Формат ответа для задания [type]. */
fun ContextAnswers.formatFor(type: TaskType, random: Random): AnswerFormat = when (this) {
    is ContextAnswers.Learning -> when (type) {
        TaskType.RECOGNITION -> AnswerFormat.Options(shuffledOptions(random))
        TaskType.RECONSTRUCTION -> AnswerFormat.Blocks(shuffledWords(random))
        TaskType.PRODUCTION, TaskType.TRANSFER -> AnswerFormat.FreeInput
    }

    is ContextAnswers.Transfer -> AnswerFormat.FreeInput
}
