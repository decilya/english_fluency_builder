package com.decilya.phrasescene.domain.learning

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame

class ActiveSessionTest {
    private val activeSession = ActiveSession()
    private val task = exercise(TaskType.PRODUCTION)

    @Test
    fun `session is absent until it is started`() = runTest {
        assertNull(activeSession.current())
        assertNull(activeSession.change { it to "ответ" })
    }

    @Test
    fun `two quick taps give one rating`() = runTest {
        activeSession.start(newSession())
        var ratings = 0

        List(2) { async { answer { ratings++ } } }.awaitAll()

        assertEquals(1, ratings)
    }

    @Test
    fun `cancellation while saving does not lose the answer`() = runTest {
        activeSession.start(newSession())
        val saving = CompletableDeferred<Unit>()
        val tap = launch { answer { saving.await() } }
        runCurrent()

        tap.cancel()
        saving.complete(Unit)
        tap.join()

        assertEquals(false, activeSession.current()?.isCurrent(task))
    }

    @Test
    fun `failed saving leaves the same task`() = runTest {
        val session = newSession()
        activeSession.start(session)

        assertFailsWith<IllegalStateException> { answer { error("Диск переполнен") } }

        assertSame(session, activeSession.current())
    }

    @Test
    fun `answer from the previous session is outdated in the new one`() = runTest {
        activeSession.start(newSession())
        activeSession.start(newSession())

        assertFalse(requireNotNull(activeSession.current()).isCurrent(task))
    }

    private fun newSession() = LearningSession(listOf(unitId(1)))

    private suspend fun answer(save: suspend () -> Unit) = activeSession.change { session ->
        if (session.isCurrent(task)) {
            yield()
            save()
            session.afterAnswer(task, AnswerVerdict.Rejected) to true
        } else {
            session to false
        }
    }
}
