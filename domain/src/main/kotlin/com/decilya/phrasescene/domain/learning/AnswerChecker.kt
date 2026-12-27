package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.language.AcceptedAnswers
import com.decilya.phrasescene.domain.language.AnswerText
import com.decilya.phrasescene.domain.speech.RawTranscript
import com.decilya.phrasescene.domain.speech.RecognitionConfidence

/** Проверяет, что сказал пользователь. Речь с уверенностью ниже [minConfidence] не оценивается. */
class AnswerChecker(private val minConfidence: RecognitionConfidence) {
    fun check(response: UserResponse, accepted: AcceptedAnswers): AnswerVerdict = when (response) {
        is UserResponse.Chosen -> compare(response.text, accepted)
        is UserResponse.Assembled -> compare(response.text, accepted)
        is UserResponse.Typed -> compare(response.text, accepted)
        is UserResponse.Spoken -> checkSpeech(response.transcript, accepted)
        UserResponse.Forgotten -> AnswerVerdict.Forgotten
        UserResponse.ReplayRequested -> AnswerVerdict.NotAssessed
    }

    private fun checkSpeech(transcript: RawTranscript, accepted: AcceptedAnswers): AnswerVerdict =
        if (isReliable(transcript)) compare(transcript.text, accepted) else AnswerVerdict.NotAssessed

    private fun compare(answer: AnswerText, accepted: AcceptedAnswers): AnswerVerdict =
        if (accepted.accepts(answer)) AnswerVerdict.Accepted else AnswerVerdict.Rejected

    // Не все распознаватели сообщают уверенность: без нее доверяем тексту
    private fun isReliable(transcript: RawTranscript): Boolean =
        transcript.confidence == null || transcript.confidence.value >= minConfidence.value
}
