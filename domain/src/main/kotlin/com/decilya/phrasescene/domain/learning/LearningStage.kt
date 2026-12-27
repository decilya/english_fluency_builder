package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.language.ContextId
import java.time.Instant

/** Задание, которое фраза проходит на этапе практики. */
enum class PracticeTask { RECONSTRUCTION, PRODUCTION }

/** Факт успешного Переноса. Без него нельзя создать этап [LearningStage.Learned]. */
data class PassedTransfer(val contextId: ContextId, val passedAt: Instant)

/** Этап обучения фразе: какое задание дать следующим. */
sealed interface LearningStage {
    /** Знакомство с фразой. */
    data object Introduction : LearningStage

    /** Практика: сначала Сборка, затем Воспроизведение. */
    data class Practice(val task: PracticeTask) : LearningStage

    /** Фраза готовится к Переносу. */
    data object Transfer : LearningStage

    /** Фраза выучена: Перенос пройден. */
    data class Learned(val transfer: PassedTransfer) : LearningStage

    /** Этап после успешного задания [type] в контексте [contextId]. */
    fun afterSuccess(type: TaskType, contextId: ContextId, at: Instant): LearningStage = when (this) {
        Introduction -> Practice(PracticeTask.RECONSTRUCTION)

        is Practice -> when (task) {
            PracticeTask.RECONSTRUCTION -> Practice(PracticeTask.PRODUCTION)
            PracticeTask.PRODUCTION -> Transfer
        }

        Transfer -> if (type == TaskType.TRANSFER) Learned(PassedTransfer(contextId, at)) else this

        is Learned -> this
    }
}
