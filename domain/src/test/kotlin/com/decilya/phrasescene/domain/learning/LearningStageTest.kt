package com.decilya.phrasescene.domain.learning

import org.junit.jupiter.api.Test
import java.time.Instant
import kotlin.test.assertEquals

class LearningStageTest {
    @Test
    fun `success moves the phrase one stage forward`() {
        val reconstruction = LearningStage.Practice(PracticeTask.RECONSTRUCTION)
        val production = LearningStage.Practice(PracticeTask.PRODUCTION)

        assertEquals(reconstruction, LearningStage.Introduction.afterSuccess(TaskType.RECOGNITION))
        assertEquals(production, reconstruction.afterSuccess(TaskType.RECONSTRUCTION))
        assertEquals(LearningStage.Transfer, production.afterSuccess(TaskType.PRODUCTION))
    }

    @Test
    fun `passed transfer makes the phrase learned`() {
        val expected = LearningStage.Learned(PassedTransfer(contextId(7), PASSED_AT))

        assertEquals(expected, LearningStage.Transfer.afterSuccess(TaskType.TRANSFER))
    }

    @Test
    fun `production does not replace the transfer`() {
        assertEquals(LearningStage.Transfer, LearningStage.Transfer.afterSuccess(TaskType.PRODUCTION))
    }

    @Test
    fun `learned phrase keeps its first transfer`() {
        val learned = LearningStage.Learned(PassedTransfer(contextId(1), PASSED_AT.minusSeconds(60)))

        assertEquals(learned, learned.afterSuccess(TaskType.PRODUCTION))
    }

    private fun LearningStage.afterSuccess(type: TaskType) = afterSuccess(type, contextId(7), PASSED_AT)

    private companion object {
        val PASSED_AT: Instant = Instant.parse("2026-01-14T10:00:00Z")
    }
}
