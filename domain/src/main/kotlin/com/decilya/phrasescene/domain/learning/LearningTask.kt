package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.language.ContextAnswers
import com.decilya.phrasescene.domain.language.ContextId
import com.decilya.phrasescene.domain.language.UnitId
import com.decilya.phrasescene.domain.language.UsageContext

/** Номер попытки внутри сессии. По нему отличают повторное нажатие от нового ответа. */
@JvmInline
value class AttemptNumber(val value: Int) {
    fun next(): AttemptNumber = AttemptNumber(value + 1)
}

/** Что показать пользователю дальше. */
sealed interface LearningTask {
    /** Задание по одной фразе. */
    data class Exercise(
        val context: UsageContext,
        val type: TaskType,
        val attempt: AttemptNumber,
        val format: AnswerFormat,
    ) : LearningTask {
        init {
            require((type == TaskType.TRANSFER) == (context.answers is ContextAnswers.Transfer)) {
                "Контекст Переноса и задание «Перенос» идут только вместе"
            }
        }

        val unitId: UnitId get() = context.unitId
        val contextId: ContextId get() = context.id
    }

    /** Занятие не начато, например после перезапуска приложения. */
    data object SessionNotStarted : LearningTask

    /** Занятие закончено. */
    data object SessionComplete : LearningTask
}
