package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.language.AnswerText
import com.decilya.phrasescene.domain.speech.RawTranscript

/** Что пользователь сделал в ответ на задание. */
sealed interface UserResponse {
    /** Выбрал вариант. */
    data class Chosen(val text: AnswerText) : UserResponse

    /** Собрал фразу из слов. */
    data class Assembled(val text: AnswerText) : UserResponse

    /** Написал фразу. */
    data class Typed(val text: AnswerText) : UserResponse

    /** Сказал фразу вслух. */
    data class Spoken(val transcript: RawTranscript) : UserResponse

    /** Нажал «Не помню». */
    data object Forgotten : UserResponse

    /** Нажал «Не расслышал». */
    data object ReplayRequested : UserResponse
}
