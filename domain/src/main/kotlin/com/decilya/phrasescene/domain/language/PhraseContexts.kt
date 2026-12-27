package com.decilya.phrasescene.domain.language

/** Все контексты одной фразы: учебные и те, что приберегли для Переноса. */
class PhraseContexts(contexts: List<UsageContext>) {
    private val learning = contexts.filter { it.answers is ContextAnswers.Learning }
    private val transfer = contexts.filter { it.answers is ContextAnswers.Transfer }

    init {
        require(contexts.distinctBy { it.id }.size == contexts.size) { "Контексты повторяются" }
        require(contexts.distinctBy { it.unitId }.size == 1) { "Контексты относятся не к одной фразе" }
        require(learning.size >= MIN_LEARNING) { "Нужно минимум $MIN_LEARNING учебных контекста" }
        require(transfer.isNotEmpty()) { "Нужен контекст для Переноса" }
    }

    /** Следующий учебный контекст. [used] идут от давно показанных к недавним. */
    fun nextLearning(used: List<ContextId>): UsageContext = longestUnused(learning, used)

    /** Следующий контекст для Переноса. [used] идут от давно показанных к недавним. */
    fun nextTransfer(used: List<ContextId>): UsageContext = longestUnused(transfer, used)

    // У непоказанного контекста индекс -1, поэтому он идет первым
    private fun longestUnused(contexts: List<UsageContext>, used: List<ContextId>): UsageContext =
        contexts.minBy { used.lastIndexOf(it.id) }

    private companion object {
        const val MIN_LEARNING = 3
    }
}
