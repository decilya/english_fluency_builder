package com.decilya.phrasescene.domain.language

import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.util.Locale
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class AnswerTextTest {
    @ParameterizedTest
    @ValueSource(
        strings = ["Took Off", "took off!", "  took   off  ", "took-off", "took\noff", "“took off”", "'took off'"],
    )
    fun `case, punctuation and spaces do not matter`(answer: String) {
        assertEquals(AnswerText("took off"), AnswerText(answer).normalized())
    }

    @ParameterizedTest
    @ValueSource(strings = ["don't", "don’t", "don‘t", "donʼt", "don`t", "don´t", "don′t"])
    fun `kind of apostrophe does not matter`(answer: String) {
        assertEquals(AnswerText("don't"), AnswerText(answer).normalized())
    }

    @Test
    fun `missing apostrophe is a different word`() {
        assertNotEquals(AnswerText("we're").normalized(), AnswerText("were").normalized())
    }

    @Test
    fun `way of writing an accent does not matter`() {
        assertEquals(AnswerText("caf\u00E9 now"), AnswerText("cafe\u0301 now").normalized())
    }

    @Test
    fun `digits are kept`() {
        assertEquals(AnswerText("at 7 30"), AnswerText("At 7:30.").normalized())
    }

    @Test
    fun `text without words becomes empty`() {
        assertEquals(AnswerText(""), AnswerText(" '?!' ").normalized())
    }

    @Test
    fun `system language does not matter`() {
        val systemLocale = Locale.getDefault()
        try {
            Locale.setDefault(Locale.forLanguageTag("tr"))
            assertEquals(AnswerText("give it up"), AnswerText("GIVE IT UP").normalized())
        } finally {
            Locale.setDefault(systemLocale)
        }
    }
}
