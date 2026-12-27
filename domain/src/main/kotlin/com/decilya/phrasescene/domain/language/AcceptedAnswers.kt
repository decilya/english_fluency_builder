package com.decilya.phrasescene.domain.language

/** Ответы, которые считаются верными в одном контексте. */
class AcceptedAnswers(variants: List<AnswerText>) {
    private val variants: List<AnswerText> = variants.toList()

    init {
        require(this.variants.isNotEmpty()) { "Нужен хотя бы один допустимый ответ" }
        require(this.variants.none { it.normalized().value.isEmpty() }) { "Допустимый ответ не может быть пустым" }
    }

    /** Основной ответ: его показываем после ошибки. */
    val primary: AnswerText
        get() = variants.first()

    /** Совпадает ли [answer] с одним из допустимых ответов целиком. */
    fun accepts(answer: AnswerText): Boolean = variants.any { it.normalized() == answer.normalized() }
}
