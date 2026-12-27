package com.decilya.phrasescene.domain.language

import java.text.Normalizer

/** Текст ответа в том виде, в котором его написал автор контента или ввел пользователь. */
@JvmInline
value class AnswerText(val value: String) {
    /** Вид для сравнения: регистр, пунктуация, вид апострофа и запись диакритики не влияют на ответ. */
    fun normalized(): AnswerText = AnswerText(
        Normalizer.normalize(value, Normalizer.Form.NFC)
            .lowercase()
            .replace(APOSTROPHES, "'")
            .replace(SEPARATORS, " ")
            .trim(),
    )

    private companion object {
        val APOSTROPHES = Regex("[’‘ʼ`´′]")

        // Апостроф внутри слова — часть слова (don't), а на его краю — кавычка
        val SEPARATORS = Regex("""(?:[^\p{L}\p{N}']|(?<![\p{L}\p{N}])'|'(?![\p{L}\p{N}]))+""")
    }
}
