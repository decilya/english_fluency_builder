package com.decilya.phrasescene.domain.language

import java.util.UUID

/** Идентификатор фразы. Не меняется при обновлении контента: к нему привязан прогресс. */
@JvmInline
value class UnitId(val value: UUID)

/** Идентификатор контекста, в котором используется фраза. Не меняется при обновлении контента. */
@JvmInline
value class ContextId(val value: UUID)
