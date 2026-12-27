package com.decilya.phrasescene.domain.language

import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AcceptedAnswersTest {
    @ParameterizedTest
    @CsvSource(
        delimiter = ';',
        quoteCharacter = '"',
        value = [
            "took off; Took off!; true",
            "took off; take off; false",
            "took off; took; false",
            "turn it off|switch it off; switch it off; true",
            "turn it off|switch it off; turn off; false",
            "turn it off|switch it off; \"\"; false",
            "don't give up|do not give up; don’t give up; true",
            "don't give up|do not give up; Do not give up.; true",
        ],
    )
    fun `answer is compared with every accepted variant`(variants: String, answer: String, isAccepted: Boolean) {
        assertEquals(isAccepted, acceptedAnswers(variants).accepts(AnswerText(answer)))
    }

    @Test
    fun `first variant is the primary one and keeps its spelling`() {
        assertEquals(AnswerText("Don’t give up!"), acceptedAnswers("Don’t give up!|do not give up").primary)
    }

    @Test
    fun `empty list is rejected`() {
        assertFailsWith<IllegalArgumentException> { AcceptedAnswers(emptyList()) }
    }

    @Test
    fun `variant without words is rejected`() {
        assertFailsWith<IllegalArgumentException> { acceptedAnswers("took off|?!") }
    }

    @Test
    fun `later changes of the source list do not affect the answers`() {
        val source = mutableListOf(AnswerText("took off"))
        val accepted = AcceptedAnswers(source)

        source.clear()

        assertEquals(AnswerText("took off"), accepted.primary)
    }

    private fun acceptedAnswers(variants: String) = AcceptedAnswers(variants.split("|").map(::AnswerText))
}
