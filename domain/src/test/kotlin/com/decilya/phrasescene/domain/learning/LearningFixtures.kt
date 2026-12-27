package com.decilya.phrasescene.domain.learning

import com.decilya.phrasescene.domain.language.AcceptedAnswers
import com.decilya.phrasescene.domain.language.AnswerText
import com.decilya.phrasescene.domain.language.ContextId
import com.decilya.phrasescene.domain.language.UnitId
import java.util.UUID

fun unitId(number: Int) = UnitId(UUID(1, number.toLong()))

fun contextId(number: Int) = ContextId(UUID(2, number.toLong()))

fun acceptedAnswers(vararg variants: String) = AcceptedAnswers(variants.map(::AnswerText))
