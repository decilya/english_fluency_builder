package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.language.UnitId
import com.decilya.phrasescene.domain.memory.Difficulty
import com.decilya.phrasescene.domain.memory.MemoryState
import com.decilya.phrasescene.domain.memory.Stability
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import java.time.Instant
import kotlin.test.assertEquals

class SessionComposerTest {
    private val composer = SessionComposer()

    @ParameterizedTest
    @CsvSource(
        "0, 50, 0, 0, 5",
        "8, 50, 0, 8, 5",
        "17, 50, 0, 17, 3",
        "20, 50, 0, 20, 0",
        "60, 50, 0, 20, 0",
        "8, 50, 3, 8, 2",
        "8, 50, 5, 8, 0",
        "8, 50, 9, 8, 0",
        "8, 1, 0, 8, 1",
        "0, 0, 0, 0, 0",
    )
    fun `session has up to 20 phrases and up to 5 new ones a day`(
        due: Int,
        notStarted: Int,
        startedToday: Int,
        expectedRepeats: Int,
        expectedNew: Int,
    ) {
        val units = composer.compose(duePhrases(due), newPhrases(notStarted), startedToday).units()

        assertEquals(expectedRepeats, units.count { it in duePhrases(due).map(PhraseProgress::unitId) })
        assertEquals(expectedNew, units.count { it in newPhrases(notStarted).map(PhraseProgress::unitId) })
    }

    @Test
    fun `most overdue phrases go first and new ones last in the author's order`() {
        val due = listOf(1 to 1, 2 to 9, 3 to 4).map { (number, daysOverdue) -> due(number, daysOverdue) }

        val units = composer.compose(due, newPhrases(2), startedToday = 0).units()

        assertEquals(listOf(unitId(2), unitId(3), unitId(1), unitId(1001), unitId(1002)), units)
    }

    private fun duePhrases(count: Int) = (1..count).map { due(number = it, daysOverdue = it) }

    private fun newPhrases(count: Int) = (1..count).map { PhraseProgress.notStarted(unitId(1000 + it)) }

    private fun due(number: Int, daysOverdue: Int): PhraseProgress {
        val dueAt = TODAY.minusSeconds(SECONDS_IN_DAY * daysOverdue)
        val lastReviewAt = dueAt.minusSeconds(SECONDS_IN_DAY)
        val memory = MemoryState(Stability(1.0), Difficulty(5.0), lastReviewAt, dueAt)
        return PhraseProgress.restore(unitId(number), LearningStage.Transfer, lastReviewAt, memory, emptyList())
    }

    private fun LearningSession.units(): List<UnitId> = generateSequence(this) { session ->
        session.currentUnit?.let { unit ->
            session.afterAnswer(exercise(TaskType.PRODUCTION, unit, attempt = session.attempt), AnswerVerdict.Accepted)
        }
    }.mapNotNull { it.currentUnit }.toList()

    private companion object {
        val TODAY: Instant = Instant.parse("2026-03-01T00:00:00Z")
        const val SECONDS_IN_DAY = 86_400L
    }
}
