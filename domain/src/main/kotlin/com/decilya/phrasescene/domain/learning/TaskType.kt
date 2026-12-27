package com.decilya.phrasescene.domain.learning

/** Вид задания, от легкого к трудному. */
enum class TaskType {
    /** Распознавание: выбрать верный вариант. */
    RECOGNITION,

    /** Сборка: расставить слова по порядку. */
    RECONSTRUCTION,

    /** Воспроизведение: сказать или написать фразу самому. */
    PRODUCTION,

    /** Перенос: использовать фразу в новой ситуации. */
    TRANSFER,
}
