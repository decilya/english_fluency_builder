package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.language.ContextAnswers
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.EnumSource
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class LearningTaskTest {
    @Test
    fun `recognition offers options`() {
        val format = assertIs<AnswerFormat.Options>(formatFor(TaskType.RECOGNITION))

        assertEquals(setOf("turn it off", "turn it up", "take it off"), format.variants.map { it.value }.toSet())
    }

    @Test
    fun `reconstruction offers words of the answer`() {
        val format = assertIs<AnswerFormat.Blocks>(formatFor(TaskType.RECONSTRUCTION))

        assertEquals(setOf("turn", "it", "off"), format.words.map { it.value }.toSet())
    }

    @Test
    fun `production gives no hints`() {
        assertEquals(AnswerFormat.FreeInput, formatFor(TaskType.PRODUCTION))
    }

    @Test
    fun `transfer gives no hints`() {
        val answers = ContextAnswers.Transfer(acceptedAnswers("turn it off"))

        assertEquals(AnswerFormat.FreeInput, answers.formatFor(TaskType.TRANSFER, Random(1)))
    }

    @ParameterizedTest
    @EnumSource(TaskType::class, names = ["TRANSFER"], mode = EnumSource.Mode.EXCLUDE)
    fun `transfer context is not spent on other tasks`(type: TaskType) {
        assertFailsWith<IllegalArgumentException> { exercise(TaskType.TRANSFER).copy(type = type) }
    }

    @Test
    fun `transfer is not given in a familiar context`() {
        assertFailsWith<IllegalArgumentException> { exercise(TaskType.PRODUCTION).copy(type = TaskType.TRANSFER) }
    }

    private fun formatFor(type: TaskType) = learningAnswers().formatFor(type, Random(1))
}
