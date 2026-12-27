package com.decilya.phrasescene.domain.language

import org.junit.jupiter.api.Test
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class PhraseContextsTest {
    private val learning = (1..3).map { learningContext(it) }
    private val transfer = transferContext(9)
    private val contexts = PhraseContexts(learning + transfer)

    @Test
    fun `phrase needs three learning contexts`() {
        assertFailsWith<IllegalArgumentException> { PhraseContexts(learning.take(2) + transfer) }
    }

    @Test
    fun `phrase needs a transfer context`() {
        assertFailsWith<IllegalArgumentException> { PhraseContexts(learning) }
    }

    @Test
    fun `the same context cannot be counted twice`() {
        assertFailsWith<IllegalArgumentException> { PhraseContexts(learning.take(2) + learning.first() + transfer) }
    }

    @Test
    fun `contexts of another phrase are rejected`() {
        val foreign = learningContext(4).copy(unitId = UnitId(uuid(200)))

        assertFailsWith<IllegalArgumentException> { PhraseContexts(learning + foreign + transfer) }
    }

    @Test
    fun `learning contexts go round in the author's order`() {
        val shown = generateSequence(emptyList<ContextId>()) { used ->
            val next = contexts.nextLearning(used).id
            used - next + next
        }.drop(1).take(6).map { it.last() }.toList()

        assertEquals((learning + learning).map { it.id }, shown)
    }

    @Test
    fun `context that was not shown goes before the shown ones`() {
        val used = listOf(learning[0].id, learning[2].id)

        assertEquals(learning[1], contexts.nextLearning(used))
    }

    @Test
    fun `transfer context is chosen only for a transfer`() {
        assertEquals(transfer, contexts.nextTransfer(used = emptyList()))
    }

    @Test
    fun `the only transfer context is used again`() {
        assertEquals(transfer, contexts.nextTransfer(used = listOf(transfer.id)))
    }

    private fun learningContext(number: Int) = context(
        number,
        ContextAnswers.Learning(accepted(), listOf(AnswerText("turn it up"), AnswerText("take it off"))),
    )

    private fun transferContext(number: Int) = context(number, ContextAnswers.Transfer(accepted()))

    private fun accepted() = AcceptedAnswers(listOf(AnswerText("turn it off")))

    private fun context(number: Int, answers: ContextAnswers) = UsageContext(
        id = ContextId(uuid(number)),
        unitId = UnitId(uuid(100)),
        scene = Scene("Свет горит, а ты уходишь", PhraseCanonical("Turn it off, please.")),
        answers = answers,
        sourceReference = "тест",
    )

    private fun uuid(number: Int) = UUID(0, number.toLong())
}
