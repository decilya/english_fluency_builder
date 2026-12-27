package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.language.AnswerText
import com.decilya.phrasescene.domain.language.ContextAnswers
import com.decilya.phrasescene.domain.language.ContextId
import com.decilya.phrasescene.domain.language.PhraseCanonical
import com.decilya.phrasescene.domain.language.Scene
import com.decilya.phrasescene.domain.language.UnitId
import com.decilya.phrasescene.domain.language.UsageContext

fun learningAnswers() = ContextAnswers.Learning(
    accepted = acceptedAnswers("turn it off"),
    wrongOptions = listOf(AnswerText("turn it up"), AnswerText("take it off")),
)

fun exercise(
    type: TaskType,
    unit: UnitId = unitId(1),
    context: ContextId = contextId(1),
    attempt: AttemptNumber = AttemptNumber(1),
): LearningTask.Exercise {
    val answers = when (type) {
        TaskType.TRANSFER -> ContextAnswers.Transfer(acceptedAnswers("turn it off"))
        TaskType.RECOGNITION, TaskType.RECONSTRUCTION, TaskType.PRODUCTION -> learningAnswers()
    }
    val scene = Scene("Свет горит, а ты уходишь", PhraseCanonical("Turn it off, please."))
    val usageContext = UsageContext(context, unit, scene, answers, sourceReference = "тест")
    return LearningTask.Exercise(usageContext, type, attempt, AnswerFormat.FreeInput)
}
