package com.decilya.phrasescene.domain.learning

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Единственное место, где живет текущее занятие. Ответы обрабатываются строго по одному. */
class ActiveSession {
    private val mutex = Mutex()
    private val session = MutableStateFlow<LearningSession?>(null)

    /** Текущее занятие или `null`, если оно не начато. */
    fun current(): LearningSession? = session.value

    /** Начинает занятие вместо текущего. */
    suspend fun start(newSession: LearningSession) = mutex.withLock {
        session.value = session.value?.let(newSession::startingAfter) ?: newSession
    }

    /**
     * Меняет занятие и возвращает итог действия или `null`, если занятие не начато.
     *
     * Второй вызов ждет первый и видит уже обновленное занятие.
     */
    suspend fun <T : Any> change(action: suspend (LearningSession) -> Pair<LearningSession, T>): T? = mutex.withLock {
        val current = session.value ?: return@withLock null
        // Отмена между сохранением прогресса и заменой сессии засчитала бы следующий ответ второй раз
        withContext(NonCancellable) {
            val (nextSession, outcome) = action(current)
            session.value = nextSession
            outcome
        }
    }
}
