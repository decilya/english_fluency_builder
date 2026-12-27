package com.decilya.phrasescene.domain.memory

/** Строка эталона, снятого с py-fsrs скриптом `tools/fsrs-reference/generate.py`. */
data class ReferenceReview(
    val sequence: String,
    val step: Int,
    val day: Long,
    val rating: ReviewRating,
    val memory: ReferenceMemory,
) {
    companion object {
        private const val FILE = "/fsrs/reference.csv"

        fun loadAll(): List<ReferenceReview> {
            val file = requireNotNull(ReferenceReview::class.java.getResourceAsStream(FILE)) { "Нет файла $FILE" }
            return file.bufferedReader().useLines { lines -> lines.drop(1).map(::parse).toList() }
        }

        private fun parse(line: String): ReferenceReview {
            val (sequence, step, day, rating, stability) = line.split(",")
            val (difficulty, intervalDays) = line.split(",").takeLast(2)
            return ReferenceReview(
                sequence = sequence,
                step = step.toInt(),
                day = day.toLong(),
                rating = ReviewRating.valueOf(rating),
                memory = ReferenceMemory(stability.toDouble(), difficulty.toDouble(), intervalDays.toLong()),
            )
        }
    }
}

data class ReferenceMemory(val stability: Double, val difficulty: Double, val intervalDays: Long)
