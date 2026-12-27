package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.language.AnswerText
import com.decilya.phrasescene.domain.memory.ReviewRating
import com.decilya.phrasescene.domain.speech.RawTranscript
import com.decilya.phrasescene.domain.speech.RecognitionConfidence
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class AnswerCheckerTest {
    private val checker = AnswerChecker(minConfidence = RecognitionConfidence(0.5f))

    @Test
    fun `accepted text is accepted however it was given`() {
        val text = AnswerText("Turn it off!")
        val responses = listOf(UserResponse.Chosen(text), UserResponse.Assembled(text), UserResponse.Typed(text))

        responses.forEach { assertEquals(AnswerVerdict.Accepted, check(it), "$it") }
    }

    @Test
    fun `wrong text is rejected however it was given`() {
        val text = AnswerText("turn off")
        val responses = listOf(
            UserResponse.Chosen(text),
            UserResponse.Assembled(text),
            UserResponse.Typed(text),
            spoken("turn off", confidence = 0.9f),
        )

        responses.forEach { assertEquals(AnswerVerdict.Rejected, check(it), "$it") }
    }

    @Test
    fun `speech is assessed from the confidence threshold`() {
        assertEquals(AnswerVerdict.Accepted, check(spoken("turn it off", confidence = 0.5f)))
    }

    @ParameterizedTest
    @ValueSource(strings = ["turn it off", "turn off"])
    fun `unreliable speech is not assessed`(transcript: String) {
        assertEquals(AnswerVerdict.NotAssessed, check(spoken(transcript, confidence = 0.49f)))
    }

    @Test
    fun `speech without confidence is trusted`() {
        assertEquals(AnswerVerdict.Accepted, check(spoken("turn it off", confidence = null)))
    }

    @Test
    fun `forgotten phrase is not a wrong answer`() {
        assertEquals(AnswerVerdict.Forgotten, check(UserResponse.Forgotten))
    }

    @Test
    fun `request to listen again is not assessed`() {
        assertEquals(AnswerVerdict.NotAssessed, check(UserResponse.ReplayRequested))
    }

    @Test
    fun `verdict defines the rating`() {
        assertEquals(ReviewRating.GOOD, AnswerVerdict.Accepted.toRating())
        assertEquals(ReviewRating.AGAIN, AnswerVerdict.Rejected.toRating())
        assertEquals(ReviewRating.AGAIN, AnswerVerdict.Forgotten.toRating())
        assertNull(AnswerVerdict.NotAssessed.toRating())
    }

    @ParameterizedTest
    @ValueSource(floats = [-0.01f, 1.01f, Float.NaN])
    fun `confidence outside 0 to 1 is rejected`(value: Float) {
        assertFailsWith<IllegalArgumentException> { RecognitionConfidence(value) }
    }

    private fun check(response: UserResponse) = checker.check(response, acceptedAnswers("turn it off", "switch it off"))

    private fun spoken(text: String, confidence: Float?) =
        UserResponse.Spoken(RawTranscript(AnswerText(text), confidence?.let(::RecognitionConfidence)))
}
