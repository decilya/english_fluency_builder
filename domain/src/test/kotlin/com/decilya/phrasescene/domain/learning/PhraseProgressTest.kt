package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.language.ContextId
import com.decilya.phrasescene.domain.memory.Difficulty
import com.decilya.phrasescene.domain.memory.FsrsScheduler
import com.decilya.phrasescene.domain.memory.MemoryState
import com.decilya.phrasescene.domain.memory.ReviewRating
import com.decilya.phrasescene.domain.memory.Stability
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.Instant
import java.time.ZonedDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertSame

class PhraseProgressTest {
    private val scheduler = FsrsScheduler()

    @Test
    fun `stage defines the task`() {
        assertEquals(TaskType.RECOGNITION, PhraseProgress.notStarted(unitId(1)).nextTask(isFirstInSession = true))
        assertEquals(TaskType.RECONSTRUCTION, startedOn(RECONSTRUCTION).nextTask(isFirstInSession = true))
        assertEquals(TaskType.PRODUCTION, startedOn(PRODUCTION).nextTask(isFirstInSession = true))
        assertEquals(TaskType.PRODUCTION, startedOn(LEARNED, stabilityDays = 60.0).nextTask(isFirstInSession = true))
    }

    @ParameterizedTest
    @CsvSource("7.0, true, TRANSFER", "6.99, true, PRODUCTION", "7.0, false, PRODUCTION")
    fun `transfer comes first in a session and after seven days of stability`(
        stabilityDays: Double,
        isFirstInSession: Boolean,
        expected: TaskType,
    ) {
        assertEquals(expected, startedOn(LearningStage.Transfer, stabilityDays).nextTask(isFirstInSession))
    }

    @Test
    fun `first answer starts the phrase`() {
        val progress = PhraseProgress.notStarted(unitId(1)).answer(TaskType.RECOGNITION, AnswerVerdict.Accepted)

        assertEquals(RECONSTRUCTION, progress.stage)
        assertEquals(NOW.toInstant(), progress.startedAt)
        assertEquals(scheduler.schedule(null, ReviewRating.GOOD, NOW), progress.memory)
    }

    @ParameterizedTest
    @CsvSource("RECONSTRUCTION", "PRODUCTION")
    fun `mistake keeps the stage and lowers the memory`(practice: PracticeTask) {
        val before = startedOn(LearningStage.Practice(practice))

        val after = before.answer(before.nextTask(isFirstInSession = true), AnswerVerdict.Rejected)

        assertEquals(before.stage, after.stage)
        assertEquals(scheduler.schedule(before.memory, ReviewRating.AGAIN, NOW), after.memory)
    }

    @Test
    fun `forgotten learned phrase stays learned`() {
        val after = startedOn(LEARNED).answer(TaskType.PRODUCTION, AnswerVerdict.Forgotten)

        assertEquals(LEARNED, after.stage)
    }

    @Test
    fun `passed transfer is remembered with its context and time`() {
        val after = startedOn(LearningStage.Transfer).answer(TaskType.TRANSFER, AnswerVerdict.Accepted)

        assertEquals(LearningStage.Learned(PassedTransfer(contextId(1), NOW.toInstant())), after.stage)
    }

    @Test
    fun `next answers of a session move the stage but not the schedule`() {
        val before = startedOn(RECONSTRUCTION)

        val after = before.answer(TaskType.RECONSTRUCTION, AnswerVerdict.Accepted, isFirstInSession = false)

        assertEquals(PRODUCTION, after.stage)
        assertEquals(before.memory, after.memory)
        assertEquals(before.startedAt, after.startedAt)
    }

    @Test
    fun `later repetition keeps the start date`() {
        val after = startedOn(PRODUCTION).answer(TaskType.PRODUCTION, AnswerVerdict.Accepted)

        assertEquals(STARTED.toInstant(), after.startedAt)
    }

    @Test
    fun `answer without a verdict changes nothing`() {
        val before = startedOn(PRODUCTION)

        assertSame(before, before.answer(TaskType.PRODUCTION, AnswerVerdict.NotAssessed))
    }

    @Test
    fun `shown context moves to the end of the history`() {
        val before = startedOn(PRODUCTION, usedContexts = listOf(contextId(1), contextId(2)))

        val after = before.answer(TaskType.PRODUCTION, AnswerVerdict.Rejected)

        assertEquals(listOf(contextId(2), contextId(1)), after.usedContexts)
    }

    @Test
    fun `task of another phrase or stage is rejected`() {
        val progress = startedOn(PRODUCTION)

        assertFailsWith<IllegalArgumentException> { progress.answer(TaskType.RECOGNITION, AnswerVerdict.Accepted) }
        assertFailsWith<IllegalArgumentException> {
            val foreign = exercise(TaskType.PRODUCTION, unit = unitId(2))
            progress.afterAnswer(foreign, AnswerVerdict.Accepted, isFirstInSession = true, NOW, scheduler)
        }
    }

    @Test
    fun `new phrase has neither start nor memory`() {
        val progress = PhraseProgress.notStarted(unitId(1))

        assertNull(progress.startedAt)
        assertNull(progress.memory)
    }

    @Test
    fun `phrase without memory can only be at the introduction`() {
        assertFailsWith<IllegalArgumentException> { restore(PRODUCTION, startedAt = null, memory = null) }
    }

    @Test
    fun `start date and memory exist only together`() {
        val memory = memory(stabilityDays = 2.0)
        val start = STARTED.toInstant()

        assertFailsWith<IllegalArgumentException> { restore(PRODUCTION, startedAt = null, memory = memory) }
        assertFailsWith<IllegalArgumentException> {
            restore(LearningStage.Introduction, startedAt = start, memory = null)
        }
    }

    @Test
    fun `context cannot repeat in the history`() {
        assertFailsWith<IllegalArgumentException> {
            startedOn(PRODUCTION, usedContexts = listOf(contextId(1), contextId(1)))
        }
    }

    private fun restore(stage: LearningStage, startedAt: Instant?, memory: MemoryState?) =
        PhraseProgress.restore(unitId(1), stage, startedAt, memory, usedContexts = emptyList())

    private fun PhraseProgress.answer(type: TaskType, verdict: AnswerVerdict, isFirstInSession: Boolean = true) =
        afterAnswer(exercise(type), verdict, isFirstInSession, NOW, scheduler)

    private fun startedOn(
        stage: LearningStage,
        stabilityDays: Double = 10.0,
        usedContexts: List<ContextId> = emptyList(),
    ) = PhraseProgress.restore(unitId(1), stage, STARTED.toInstant(), memory(stabilityDays), usedContexts)

    private fun memory(stabilityDays: Double) = MemoryState(
        stability = Stability(stabilityDays),
        difficulty = Difficulty(5.0),
        lastReviewAt = STARTED.toInstant(),
        dueAt = NOW.toInstant(),
    )

    private companion object {
        val STARTED: ZonedDateTime = ZonedDateTime.parse("2026-01-01T10:00:00Z[UTC]")
        val NOW: ZonedDateTime = STARTED.plusDays(10)
        val RECONSTRUCTION = LearningStage.Practice(PracticeTask.RECONSTRUCTION)
        val PRODUCTION = LearningStage.Practice(PracticeTask.PRODUCTION)
        val LEARNED = LearningStage.Learned(PassedTransfer(contextId(9), STARTED.toInstant()))
    }
}
