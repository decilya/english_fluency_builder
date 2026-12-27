package com.decilya.phrasescene.domain.language

import kotlin.random.Random

/** Ответы контекста: какие считаются верными и чем их можно перепутать. */
sealed interface ContextAnswers {
    val accepted: AcceptedAnswers

    /** Ответы учебного контекста. [wrongOptions] показываются в Распознавании рядом с основным ответом. */
    data class Learning(override val accepted: AcceptedAnswers, val wrongOptions: List<AnswerText>) : ContextAnswers {
        init {
            require(wrongOptions.size in WRONG_OPTIONS_COUNT) { "Нужно 2 или 3 неверных варианта" }
            require(wrongOptions.none { it.normalized().value.isEmpty() }) { "Неверный вариант не может быть пустым" }
            require(wrongOptions.none { accepted.accepts(it) }) { "Неверный вариант совпал с допустимым ответом" }
            require(wrongOptions.distinctBy { it.normalized() }.size == wrongOptions.size) {
                "Неверные варианты повторяются"
            }
            require(ordersOf(primaryWords()).any { !isAcceptedOrder(it) }) {
                "Для Сборки нужен хотя бы один неверный порядок слов"
            }
        }

        /** Варианты для Распознавания в случайном порядке. */
        fun shuffledOptions(random: Random): List<AnswerText> = (wrongOptions + accepted.primary).shuffled(random)

        /** Слова основного ответа для Сборки. Верный порядок был бы подсказкой, поэтому его здесь не бывает. */
        fun shuffledWords(random: Random): List<AnswerText> {
            val words = primaryWords()
            return generateSequence { words.shuffled(random) }.first { !isAcceptedOrder(it) }
        }

        private fun primaryWords(): List<AnswerText> = accepted.primary.value.trim().split(WHITESPACE).map(::AnswerText)

        // Последовательность ленивая: проверка останавливается на первом неверном порядке
        private fun ordersOf(words: List<AnswerText>): Sequence<List<AnswerText>> {
            if (words.size <= 1) return sequenceOf(words)
            return words.indices.asSequence().flatMap { first ->
                val others = words.filterIndexed { index, _ -> index != first }
                ordersOf(others).map { listOf(words[first]) + it }
            }
        }

        private fun isAcceptedOrder(words: List<AnswerText>): Boolean =
            accepted.accepts(AnswerText(words.joinToString(" ") { it.value }))

        private companion object {
            val WRONG_OPTIONS_COUNT = 2..3
            val WHITESPACE = Regex("""\s+""")
        }
    }

    /** Ответы контекста для Переноса. Здесь ответ всегда свободный, поэтому неверных вариантов нет. */
    data class Transfer(override val accepted: AcceptedAnswers) : ContextAnswers
}
