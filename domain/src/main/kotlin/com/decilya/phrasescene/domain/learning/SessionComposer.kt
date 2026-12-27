package com.decilya.phrasescene.domain.learning

/** Решает, какие фразы и в каком порядке войдут в занятие. */
class SessionComposer {
    /**
     * Сначала повторения [due] от самых просроченных, затем новые фразы [notStarted] в порядке автора.
     *
     * [startedToday] — сколько новых фраз уже начато сегодня: они вычитаются из дневного лимита.
     */
    fun compose(due: List<PhraseProgress>, notStarted: List<PhraseProgress>, startedToday: Int): LearningSession {
        val repeats = due.sortedBy { it.memory?.dueAt }.take(MAX_PHRASES)
        val newLimit = minOf(MAX_NEW_PER_DAY - startedToday, MAX_PHRASES - repeats.size).coerceAtLeast(0)
        return LearningSession((repeats + notStarted.take(newLimit)).map { it.unitId })
    }

    private companion object {
        const val MAX_PHRASES = 20
        const val MAX_NEW_PER_DAY = 5
    }
}
