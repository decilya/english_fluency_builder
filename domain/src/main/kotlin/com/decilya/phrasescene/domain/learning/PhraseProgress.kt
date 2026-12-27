package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.language.ContextId
import com.decilya.phrasescene.domain.language.UnitId
import com.decilya.phrasescene.domain.memory.FsrsScheduler
import com.decilya.phrasescene.domain.memory.MemoryState
import java.time.Instant
import java.time.ZonedDateTime

/** Прогресс по одной фразе: этап обучения, расписание и история контекстов меняются только вместе. */
class PhraseProgress private constructor(
    val unitId: UnitId,
    val stage: LearningStage,
    /** `null`, если фразу еще не начали. */
    val startedAt: Instant?,
    /** `null`, если фразу еще ни разу не повторяли. */
    val memory: MemoryState?,
    /** От давно показанных к недавним, без повторов. */
    val usedContexts: List<ContextId>,
) {
    init {
        require(memory != null || stage == LearningStage.Introduction) {
            "Фраза без повторений может быть только на этапе введения"
        }
        require((startedAt == null) == (memory == null)) { "У начатой фразы должны быть и дата начала, и память" }
        require(usedContexts.distinct().size == usedContexts.size) { "Контексты в истории повторяются" }
    }

    /** Следующее задание. Перенос дается только первым в сессии: сразу после подсказки он ничего не доказывает. */
    fun nextTask(isFirstInSession: Boolean): TaskType = when (stage) {
        LearningStage.Introduction -> TaskType.RECOGNITION

        is LearningStage.Practice -> when (stage.task) {
            PracticeTask.RECONSTRUCTION -> TaskType.RECONSTRUCTION
            PracticeTask.PRODUCTION -> TaskType.PRODUCTION
        }

        LearningStage.Transfer ->
            if (isFirstInSession && isReadyForTransfer()) TaskType.TRANSFER else TaskType.PRODUCTION

        is LearningStage.Learned -> TaskType.PRODUCTION
    }

    /** Прогресс после ответа. Этап меняет любой успешный ответ, расписание — только первый за сессию. */
    fun afterAnswer(
        task: LearningTask.Exercise,
        verdict: AnswerVerdict,
        isFirstInSession: Boolean,
        now: ZonedDateTime,
        scheduler: FsrsScheduler,
    ): PhraseProgress {
        require(task.unitId == unitId && task.type == nextTask(isFirstInSession)) {
            "Задание не соответствует фразе или ее этапу"
        }
        val nextStage = when (verdict) {
            AnswerVerdict.NotAssessed -> return this
            AnswerVerdict.Accepted -> stage.afterSuccess(task.type, task.contextId, now.toInstant())
            AnswerVerdict.Rejected, AnswerVerdict.Forgotten -> stage
        }
        val rating = if (isFirstInSession) verdict.toRating() else null
        val nextMemory = if (rating == null) memory else scheduler.schedule(memory, rating, now)
        return PhraseProgress(
            unitId = unitId,
            stage = nextStage,
            startedAt = startedAt ?: nextMemory?.lastReviewAt,
            memory = nextMemory,
            usedContexts = usedContexts - task.contextId + task.contextId,
        )
    }

    private fun isReadyForTransfer(): Boolean = memory != null && memory.stability.days >= MIN_TRANSFER_STABILITY_DAYS

    companion object {
        private const val MIN_TRANSFER_STABILITY_DAYS = 7.0

        /** Прогресс новой фразы. */
        fun notStarted(unitId: UnitId): PhraseProgress = PhraseProgress(
            unitId = unitId,
            stage = LearningStage.Introduction,
            startedAt = null,
            memory = null,
            usedContexts = emptyList(),
        )

        /** Прогресс, прочитанный из хранилища. */
        fun restore(
            unitId: UnitId,
            stage: LearningStage,
            startedAt: Instant?,
            memory: MemoryState?,
            usedContexts: List<ContextId>,
        ): PhraseProgress = PhraseProgress(unitId, stage, startedAt, memory, usedContexts.toList())
    }
}
