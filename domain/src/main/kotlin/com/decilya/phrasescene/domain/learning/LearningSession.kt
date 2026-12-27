package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.language.UnitId

/** Занятие: очередь фраз и те из них, что уже получили оценку. */
class LearningSession private constructor(
    private val queue: List<UnitId>,
    private val ratedUnits: Set<UnitId>,
    val attempt: AttemptNumber,
) {
    /** Новое занятие с фразами [units] в порядке показа. */
    constructor(units: List<UnitId>) : this(units.toList(), emptySet(), AttemptNumber(1))

    init {
        require(queue.distinct().size == queue.size) { "Фраза стоит в очереди дважды" }
    }

    /** Фраза, по которой сейчас дается задание, или `null`, если занятие закончено. */
    val currentUnit: UnitId?
        get() = queue.firstOrNull()

    /** Будет ли ответ на фразу первым за занятие. Только он меняет расписание. */
    fun isFirstAnswer(unitId: UnitId): Boolean = unitId !in ratedUnits

    /** Относится ли задание к текущей попытке. Повторное нажатие приходит с номером прошлой. */
    fun isCurrent(task: LearningTask.Exercise): Boolean = task.attempt == attempt && task.unitId == currentUnit

    /** То же занятие, но с номерами попыток после [previous]: ответ из прошлого занятия не примут за текущий. */
    fun startingAfter(previous: LearningSession): LearningSession =
        LearningSession(queue, ratedUnits, previous.attempt.next())

    /** Занятие после ответа на текущее задание. */
    fun afterAnswer(task: LearningTask.Exercise, verdict: AnswerVerdict): LearningSession {
        require(isCurrent(task)) { "Ответ относится не к текущему заданию" }
        val rest = queue.drop(1)
        return when (verdict) {
            AnswerVerdict.Accepted -> when (task.type) {
                TaskType.RECOGNITION, TaskType.RECONSTRUCTION -> answered(task, rest + task.unitId)
                TaskType.PRODUCTION, TaskType.TRANSFER -> answered(task, rest)
            }

            AnswerVerdict.Rejected, AnswerVerdict.Forgotten -> answered(task, rest + task.unitId)

            AnswerVerdict.NotAssessed -> this
        }
    }

    private fun answered(task: LearningTask.Exercise, nextQueue: List<UnitId>) =
        LearningSession(nextQueue, ratedUnits + task.unitId, attempt.next())
}
