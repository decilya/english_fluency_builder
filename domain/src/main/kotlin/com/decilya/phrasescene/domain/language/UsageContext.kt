package com.decilya.phrasescene.domain.language

/** Фраза или предложение на английском так, как их записал автор контента. */
@JvmInline
value class PhraseCanonical(val value: String)

/** Что происходит и как фраза звучит в этой ситуации. */
data class Scene(val description: String, val example: PhraseCanonical)

/** Ситуация, в которой уместна фраза [unitId]. */
data class UsageContext(
    val id: ContextId,
    val unitId: UnitId,
    val scene: Scene,
    val answers: ContextAnswers,
    /** Откуда взят контекст: например, модель и дата генерации. */
    val sourceReference: String,
)
