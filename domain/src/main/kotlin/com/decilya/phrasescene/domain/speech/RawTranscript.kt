package com.decilya.phrasescene.domain.speech

import com.decilya.phrasescene.domain.language.AnswerText

/** Насколько распознаватель уверен в тексте: от 0 до 1. */
@JvmInline
value class RecognitionConfidence(val value: Float) {
    init {
        require(value in 0.0f..1.0f) { "Уверенность должна быть от 0 до 1, получено $value" }
    }
}

/** Текст, который услышал распознаватель. [confidence] равна `null`, если он не сообщил уверенность. */
data class RawTranscript(val text: AnswerText, val confidence: RecognitionConfidence?)
