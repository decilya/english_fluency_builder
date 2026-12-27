package com.decilya.phrasescene.domain.learning

import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class LearningSessionTest {
    private val session = LearningSession(listOf(unitId(1), unitId(2)))

    @ParameterizedTest
    @EnumSource(TaskType::class, names = ["PRODUCTION", "TRANSFER"])
    fun `phrase leaves the session after a successful free answer`(type: TaskType) {
        val next = session.answer(type, AnswerVerdict.Accepted)

        assertEquals(listOf(unitId(2)), next.remainingUnits())
    }

    @ParameterizedTest
    @EnumSource(TaskType::class, names = ["RECOGNITION", "RECONSTRUCTION"])
    fun `phrase returns to the end for the next stage`(type: TaskType) {
        val next = session.answer(type, AnswerVerdict.Accepted)

        assertEquals(listOf(unitId(2), unitId(1)), next.remainingUnits())
    }

    @Test
    fun `phrase returns to the end after a mistake`() {
        listOf(AnswerVerdict.Rejected, AnswerVerdict.Forgotten).forEach { verdict ->
            val next = session.answer(TaskType.PRODUCTION, verdict)

            assertEquals(listOf(unitId(2), unitId(1)), next.remainingUnits(), "$verdict")
        }
    }

    @Test
    fun `only the first assessed answer is the first one`() {
        val next = session.answer(TaskType.PRODUCTION, AnswerVerdict.Rejected)

        assertTrue(session.isFirstAnswer(unitId(1)))
        assertFalse(next.isFirstAnswer(unitId(1)))
        assertTrue(next.isFirstAnswer(unitId(2)))
    }

    @Test
    fun `answer without a verdict leaves the same task`() {
        assertSame(session, session.answer(TaskType.PRODUCTION, AnswerVerdict.NotAssessed))
    }

    @Test
    fun `outdated answer is rejected`() {
        val single = LearningSession(listOf(unitId(1)))
        val outdated = exercise(TaskType.PRODUCTION)
        val next = single.afterAnswer(outdated, AnswerVerdict.Rejected)

        assertFalse(next.isCurrent(outdated))
        assertFailsWith<IllegalArgumentException> { next.afterAnswer(outdated, AnswerVerdict.Accepted) }
    }

    @Test
    fun `task of another phrase is not current`() {
        assertFalse(session.isCurrent(exercise(TaskType.PRODUCTION, unit = unitId(2))))
    }

    @Test
    fun `session without phrases is finished`() {
        assertNull(LearningSession(emptyList()).currentUnit)
    }

    @Test
    fun `phrase cannot be queued twice`() {
        assertFailsWith<IllegalArgumentException> { LearningSession(listOf(unitId(1), unitId(1))) }
    }

    private fun LearningSession.answer(type: TaskType, verdict: AnswerVerdict): LearningSession {
        val unit = requireNotNull(currentUnit)
        return afterAnswer(exercise(type, unit = unit, attempt = attempt), verdict)
    }

    private fun LearningSession.remainingUnits() =
        generateSequence(this) { it.answer(TaskType.PRODUCTION, AnswerVerdict.Accepted) }
            .map { it.currentUnit }
            .takeWhile { it != null }
            .toList()
}
