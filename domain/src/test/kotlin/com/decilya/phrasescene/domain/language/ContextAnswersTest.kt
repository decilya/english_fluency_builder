package com.decilya.phrasescene.domain.language

import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class ContextAnswersTest {
    @ParameterizedTest
    @ValueSource(
        strings = [
            "turn it up",
            "turn it up|take it off|turn it in|turn it down",
            "turn it up|Turn it off!",
            "turn it up|switch it off",
            "turn it up|Turn it up.",
            "turn it up|?!",
        ],
    )
    fun `wrong options must be two or three different and really wrong answers`(wrongOptions: String) {
        assertFailsWith<IllegalArgumentException> { learning("turn it off|switch it off", wrongOptions) }
    }

    @ParameterizedTest
    @ValueSource(strings = ["stop", "No no", "  stop  ", "come on|on come"])
    fun `at least one order of words must be wrong`(accepted: String) {
        assertFailsWith<IllegalArgumentException> { learning(accepted, "go|run") }
    }

    @Test
    fun `options are the wrong ones and the primary answer`() {
        val options = learning("turn it off|switch it off", "turn it up|take it off").shuffledOptions(Random(1))

        assertEquals(setOf("turn it off", "turn it up", "take it off"), options.map { it.value }.toSet())
    }

    @Test
    fun `correct option does not always stand in the same place`() {
        val answers = learning("turn it off", "turn it up|take it off")

        val places = (1..50).map { answers.shuffledOptions(Random(it)).indexOf(AnswerText("turn it off")) }

        assertEquals(setOf(0, 1, 2), places.toSet())
    }

    @ParameterizedTest
    @ValueSource(strings = ["turn off", "turn it off", "No no way", "turn off the TV|turn the TV off|the TV turn off"])
    fun `words are never shown in an accepted order`(accepted: String) {
        val answers = learning(accepted, "go on|run out")

        repeat(100) { seed ->
            val shuffled = answers.shuffledWords(Random(seed)).joinToString(" ") { it.value }
            assertFalse(answers.accepted.accepts(AnswerText(shuffled)), shuffled)
        }
    }

    @Test
    fun `blocks are exactly the words of the primary answer`() {
        val words = learning(" don't  give up ", "go on|run out").shuffledWords(Random(1))

        assertEquals(listOf("don't", "give", "up"), words.map { it.value }.sorted())
    }

    private fun learning(accepted: String, wrongOptions: String) = ContextAnswers.Learning(
        accepted = AcceptedAnswers(accepted.split("|").map(::AnswerText)),
        wrongOptions = wrongOptions.split("|").map(::AnswerText),
    )
}
