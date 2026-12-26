# Техническое задание и архитектурный манифест v2.1
**Проект:** English Fluency Builder (Android pet project)
**Стек:** Kotlin, Android SDK, Jetpack Compose, Room, Hilt, Coroutines/Flow, FSRS-6

## 1. Научный базис и методология

Приложение не является очередным клоном Anki. Оно опирается на три подтвержденных исследованиями принципа, адаптированных под мобильный формат:

1) **Осмысленный входной материал (Input Processing):** Усвоение происходит только через понимание смысла в контексте. Простое заучивание без контекста не создает устойчивых связей.
2) **Активное воспроизведение (Output Hypothesis):** Понимания недостаточно для беглости. Пользователь должен формулировать фразы сам, чтобы заметить пробелы в знаниях и проверить свои гипотезы о языке.
3) **Обучение через задачи (TBLT):** Эффективность зависит от качества задачи. Упражнения должны быть ориентированы на результат (например, "ответь на вопрос в диалоге"), а не на механическую подстановку слов.

### Баланс типов сессий
Правило "70% активного воспроизведения" применяется гибко, в зависимости от этапа изучения фразы:
1) **Введение:** 80% восприятие / 20% направляемое воспроизведение. Цель: понять смысл.
2) **Практика:** 30% восприятие / 70% активное воспроизведение. Цель: автоматизация.
3) **Перенос:** 100% активное воспроизведение в новом контексте. Цель: проверка реального владения.

Алгоритм интервального повторения (SRS) решает, **когда** повторить фразу. **Какое** задание дать, решает этап: он сдвигается на один шаг после каждого успешно выполненного задания. За одну сессию фраза может дойти до Воспроизведения, расписание от этого не меняется. Перенос дается не раньше следующего планового повторения: иначе фразу можно было бы «выучить» за один день, пока она свежа в памяти.

### Типы учебных задач
Вместо абстрактных "карточек" используется прогрессия из четырех типов задач с нарастающей сложностью:
1) **Распознавание:** Выбор правильной фразы из вариантов в диалоге. (Низкая нагрузка, этап введения).
2) **Сборка:** Составление фразы из блоков после прослушивания. (Средняя нагрузка, закрепление формы).
3) **Воспроизведение:** Самостоятельное произнесение или ввод фразы в заданном контексте. (Высокая нагрузка, автоматизация).
4) **Перенос:** Использование фразы в новом, непредвиденном сценарии. (Критерий полного усвоения).

Фраза считается выученной только после успешного прохождения задачи типа "Перенос". Это правило защищает доменная модель (раздел 3.2).

---

## 2. Инженерные принципы (адаптировано для пет-проекта)

Чтобы пет-проект не превратился в неподдерживаемый монолит, соблюдаются строгие, но разумные правила:

1) **TDD в домене:** Тесты пишутся до кода для бизнес-логики. Это компас: если тест написать сложно, архитектура переусложнена.
2) **Чистая архитектура:** Строгое разделение слоев. Domain-слой не знает об Android, Room или Hilt.
3) **Модульность вместо раздутого DDD:** Вместо тяжелых "ограниченных контекстов" (Bounded Contexts) используются два четких логических модуля в домене: Лингвистический и Педагогический. Это предотвращает смешивание данных о языке и данных о прогрессе пользователя.
4) **Интерфейсы (порты) минимальны:** Инфраструктура (TTS, STT, хранилище) подключается через узкие интерфейсы, что позволяет легко писать фейки для тестов. Чистым функциям (FSRS, проверка ответа) интерфейс не нужен.

---

## 3. Архитектура домена (два логических модуля)

### 3.1. Лингвистический модуль
Отвечает за язык как систему. Меняется только при обновлении контента или правил языка.

```kotlin
@JvmInline value class PhraseCanonical(val value: String)
@JvmInline value class UnitId(val value: UUID)
@JvmInline value class ContextId(val value: UUID)

enum class Register { FORMAL, INFORMAL, NEUTRAL }
enum class FrequencyBand { TOP_100, TOP_500, TOP_1000, RARE }
enum class ContextPurpose { LEARNING, TRANSFER }

data class LinguisticUnit(
    val id: UnitId,
    val canonical: PhraseCanonical,
    val frequencyBand: FrequencyBand,
    val register: Register
)

data class UsageContext(
    val id: ContextId,
    val unitId: UnitId,
    val purpose: ContextPurpose,
    val scenarioDescription: String,
    val exampleUtterance: PhraseCanonical,
    val sourceReference: String // например, "Friends S01E03" или "COCA"
)

class PhraseContexts(private val contexts: List<UsageContext>) {
    init {
        require(contexts.count { it.purpose == ContextPurpose.LEARNING } >= MIN_LEARNING) {
            "Нужно минимум $MIN_LEARNING учебных контекста"
        }
        require(contexts.any { it.purpose == ContextPurpose.TRANSFER }) { "Нужен контекст для Переноса" }
    }

    // Сначала неиспользованный контекст, затем использованный раньше остальных
    fun next(purpose: ContextPurpose, used: List<ContextId>): UsageContext =
        contexts.filter { it.purpose == purpose }.minBy { used.lastIndexOf(it.id) }

    private companion object { const val MIN_LEARNING = 3 }
}
```

Контексты с пометкой `TRANSFER` показываются только в задании «Перенос», поэтому при первом Переносе сценарий для пользователя действительно новый.

### 3.2. Педагогический модуль
Отвечает за процесс обучения и прогресс пользователя.

**Один навык на фразу.** В MVP расписание ведется по `UnitId`: узнавание и произнесение не повторяются отдельно. Если позже понадобится разделить навыки, ключом расписания станет пара «фраза + навык».

#### Этап обучения и память
Этап (`LearningStage`) отвечает на вопрос «какое задание дать», память (`MemoryState`) — «когда повторить». Они хранятся раздельно, а меняет их вместе агрегат `PhraseProgress`.

```kotlin
enum class TaskType { RECOGNITION, RECONSTRUCTION, PRODUCTION, TRANSFER }
enum class PracticeTask { RECONSTRUCTION, PRODUCTION }

// Факт успешного Переноса. Без него нельзя создать этап Learned
data class PassedTransfer(val contextId: ContextId, val passedAt: Instant)

sealed interface LearningStage {
    data object Introduction : LearningStage                      // Распознавание
    data class Practice(val task: PracticeTask) : LearningStage   // Сборка, затем Воспроизведение
    data object Transfer : LearningStage                          // Перенос
    data class Learned(val transfer: PassedTransfer) : LearningStage

    val taskType: TaskType
        get() = when (this) {
            Introduction -> TaskType.RECOGNITION
            is Practice -> when (task) {
                PracticeTask.RECONSTRUCTION -> TaskType.RECONSTRUCTION
                PracticeTask.PRODUCTION -> TaskType.PRODUCTION
            }
            Transfer, is Learned -> TaskType.TRANSFER
        }

    fun afterSuccess(contextId: ContextId, at: Instant): LearningStage = when (this) {
        Introduction -> Practice(PracticeTask.RECONSTRUCTION)
        is Practice -> when (task) {
            PracticeTask.RECONSTRUCTION -> Practice(PracticeTask.PRODUCTION)
            PracticeTask.PRODUCTION -> Transfer
        }
        Transfer -> Learned(PassedTransfer(contextId, at))
        is Learned -> this
    }
}

class PhraseProgress private constructor(
    val unitId: UnitId,
    val stage: LearningStage,
    val startedAt: Instant?, // null — фразу еще не начали
    val memory: MemoryState? // null — фразу еще ни разу не повторяли
) {
    init {
        require(memory != null || stage == LearningStage.Introduction) {
            "Фраза без повторений может быть только на этапе введения"
        }
        require((startedAt == null) == (memory == null)) { "У начатой фразы должны быть и дата начала, и память" }
    }

    fun afterAnswer(
        task: LearningTask.Exercise,
        verdict: AnswerVerdict,
        isFirstInSession: Boolean,
        now: ZonedDateTime,
        scheduler: FsrsScheduler
    ): PhraseProgress {
        require(task.unitId == unitId && task.type == stage.taskType) { "Задание не соответствует фразе или ее этапу" }
        val nextStage = when (verdict) {
            is AnswerVerdict.Accepted -> stage.afterSuccess(task.contextId, now.toInstant())
            AnswerVerdict.Rejected, AnswerVerdict.Forgotten, AnswerVerdict.NotAssessed -> stage
        }
        val rating = if (isFirstInSession) verdict.toRating() else null
        val nextMemory = if (rating == null) memory else scheduler.schedule(memory, rating, now)
        val nextStartedAt = startedAt ?: nextMemory?.lastReviewAt
        return PhraseProgress(unitId, nextStage, nextStartedAt, nextMemory)
    }

    companion object {
        fun notStarted(unitId: UnitId) = PhraseProgress(unitId, LearningStage.Introduction, startedAt = null, memory = null)

        // Для загрузки из хранилища
        fun restore(unitId: UnitId, stage: LearningStage, startedAt: Instant?, memory: MemoryState?) =
            PhraseProgress(unitId, stage, startedAt, memory)
    }
}
```

В базе «выучено» не хранится отдельным флагом: этап `Learned` восстанавливается только вместе с данными о пройденном Переносе. Ошибка этап не понижает, в том числе у выученной фразы: ее учитывает расписание.

#### Планировщик FSRS-6
Чистая функция в домене: без интерфейса, часов и ввода-вывода.

```kotlin
@JvmInline value class Stability(val days: Double) {
    init { require(days.isFinite() && days > 0.0) { "Стабильность должна быть больше 0" } }
}

@JvmInline value class Difficulty(val value: Double) {
    init { require(value in 1.0..10.0) { "Сложность должна быть от 1 до 10" } }
}

data class MemoryState(
    val stability: Stability,
    val difficulty: Difficulty,
    val lastReviewAt: Instant,
    val dueAt: Instant
)

enum class ReviewRating { AGAIN, GOOD }

// Сигнатура FsrsScheduler:
// fun schedule(state: MemoryState?, rating: ReviewRating, now: ZonedDateTime): MemoryState
```

1) **Оценки:** верный ответ — `GOOD`, неверный ответ или явное «не помню» — `AGAIN`. `HARD` и `EASY` в MVP не используются: опечатка или неточность распознавания не говорит о том, насколько трудно было вспомнить.
2) **«Сегодня»** считается по часовому поясу устройства, поэтому `now` передается вместе с поясом. Интервал — целое число календарных дней, не меньше одного. `dueAt` — начало дня, на который выпал срок: фраза, повторенная вечером, доступна в нужный день уже с утра.
3) **Прошедшее время** между повторениями — разница календарных дней, не меньше одного, даже если пользователь сменил часовой пояс.
4) **Реализация своя,** по формулам эталонной `py-fsrs` (MIT) со стандартными параметрами. Корректность подтверждают тесты на эталонных значениях, полученных из `py-fsrs`. Подбор параметров под пользователя в MVP не входит.

#### Проверка ответа
Распознаватель речи часто сам исправляет ошибки, поэтому по его тексту нельзя судить о произношении. Приложение проверяет, **что** сказано, а не **как**.

```kotlin
@JvmInline value class AnswerText(val value: String)

sealed interface UserResponse {
    data class Chosen(val phrase: PhraseCanonical) : UserResponse
    data class Assembled(val phrase: PhraseCanonical) : UserResponse
    data class Typed(val text: AnswerText) : UserResponse
    data class Spoken(val transcript: RawTranscript) : UserResponse
    data object Forgotten : UserResponse       // «Не помню»
    data object ReplayRequested : UserResponse // «Не расслышал»
}

enum class MatchQuality { EXACT, CLOSE } // только для подсказки пользователю

sealed interface AnswerVerdict {
    data class Accepted(val match: MatchQuality) : AnswerVerdict
    data object Rejected : AnswerVerdict
    data object Forgotten : AnswerVerdict
    data object NotAssessed : AnswerVerdict // оценки нет, задание повторяется

    fun toRating(): ReviewRating? = when (this) {
        is Accepted -> ReviewRating.GOOD
        Rejected, Forgotten -> ReviewRating.AGAIN
        NotAssessed -> null
    }
}

@JvmInline value class AcceptanceThreshold(val value: Float) {
    init { require(value in 0.0f..1.0f) { "Порог должен быть от 0 до 1" } }
}

// Сигнатура AnswerChecker (пороги сходства и уверенности передаются в конструктор):
// fun check(response: UserResponse, expected: PhraseCanonical): AnswerVerdict
```

`AnswerChecker` — обычный класс домена без интерфейса. Допуски (например, «разрешена 1 ошибка в окончании») и сравнение строк — чистый код. `NotAssessed` возвращается в двух случаях: пользователь попросил прослушать еще раз или распознаватель не уверен в результате.

#### Сессия
```kotlin
data class PlannedRepetition(val unitId: UnitId, val usedContexts: List<ContextId> = emptyList())

class LearningSession(
    val queue: List<PlannedRepetition>,
    private val ratedUnits: Set<UnitId> = emptySet()
) {
    fun isFirstAnswer(unitId: UnitId): Boolean = unitId !in ratedUnits

    fun afterAnswer(task: LearningTask.Exercise, verdict: AnswerVerdict): LearningSession = when (verdict) {
        is AnswerVerdict.Accepted -> when (task.type) {
            TaskType.RECOGNITION, TaskType.RECONSTRUCTION -> returnToQueue(task)
            // Перенос дается не раньше следующего планового повторения
            TaskType.PRODUCTION, TaskType.TRANSFER ->
                LearningSession(queue.drop(1), ratedUnits + task.unitId)
        }
        AnswerVerdict.Rejected, AnswerVerdict.Forgotten -> returnToQueue(task)
        AnswerVerdict.NotAssessed -> this
    }

    private fun returnToQueue(task: LearningTask.Exercise): LearningSession {
        val current = queue.first()
        val next = current.copy(usedContexts = current.usedContexts + task.contextId)
        return LearningSession(queue.drop(1) + next, ratedUnits + task.unitId)
    }
}
```

1) **Одна оценка на фразу за сессию** — по первому ответу, который удалось оценить. Остальные ответы расписание не меняют.
2) **Этапы внутри сессии:** после успешного задания фраза возвращается в конец очереди с заданием следующего этапа и другим контекстом. После успешного Воспроизведения или Переноса она уходит из сессии. Если сессию прервать, достигнутый этап сохраняется, а фраза продолжит с него на следующем плановом повторении.
3) **«Не расслышал»** не меняет ничего: пользователь слушает и отвечает на то же задание.
4) **Ошибка или «не помню»** при первом ответе меняет и расписание (`AGAIN`), и контекст: фраза возвращается в конец очереди с тем же типом задания, но с другим контекстом. При следующих ответах меняется только контекст. Когда неиспользованные контексты того же назначения кончились, они идут по кругу. Если контекст для Переноса один, повтор после ошибки идет в нем же.
5) **Источник повторений один:** репозиторий отдает фразы со сроком `dueAt <= now`. Состав и порядок сессии определяет доменный `SessionComposer`.
6) **Новые фразы:** не больше 5 в день на все сессии. `SessionComposer` вычитает из лимита фразы, уже начатые сегодня.

---

## 4. Слой приложения (Use Cases)

Координирует работу двух модулей домена. Правила обучения остаются в домене, время берется только из `Clock`. Реализация `Clock` каждый раз читает текущий часовой пояс устройства, чтобы его смена не требовала перезапуска.

```kotlin
sealed interface LearningTask {
    data class Exercise(
        val unitId: UnitId,
        val contextId: ContextId,
        val type: TaskType,
        val expected: PhraseCanonical
    ) : LearningTask

    data object SessionComplete : LearningTask
}

interface PhraseProgressRepository {
    suspend fun findDue(now: Instant): List<PhraseProgress>  // dueAt <= now
    suspend fun findNotStarted(): List<PhraseProgress>       // новые фразы, срока у них нет
    suspend fun countStartedSince(dayStart: Instant): Int    // startedAt >= dayStart
    suspend fun get(unitId: UnitId): PhraseProgress
    suspend fun save(progress: PhraseProgress)
}

class StartSessionUseCase @Inject constructor(
    private val progressRepository: PhraseProgressRepository,
    private val sessionComposer: SessionComposer,
    private val clock: Clock
) {
    suspend operator fun invoke(sessionType: SessionType): Result<LearningSession> {
        val now = ZonedDateTime.now(clock)
        val dayStart = now.toLocalDate().atStartOfDay(now.zone).toInstant()
        val due = progressRepository.findDue(now.toInstant())
        val notStarted = progressRepository.findNotStarted()
        val startedToday = progressRepository.countStartedSince(dayStart)
        return Result.success(sessionComposer.compose(sessionType, due, notStarted, startedToday))
    }
}

class GetNextLearningTaskUseCase @Inject constructor(
    private val sequenceGenerator: ExerciseSequenceGenerator,
    private val linguisticRepository: LinguisticRepository,
    private val progressRepository: PhraseProgressRepository
) {
    suspend operator fun invoke(session: LearningSession): Result<LearningTask> {
        val planned = session.queue.firstOrNull()
            ?: return Result.success(LearningTask.SessionComplete)
        val progress = progressRepository.get(planned.unitId)
        val contexts = linguisticRepository.getContextsFor(planned.unitId)

        return Result.success(
            sequenceGenerator.nextTaskFor(progress, contexts, planned.usedContexts)
        )
    }
}

class ProcessUserResponseUseCase @Inject constructor(
    private val answerChecker: AnswerChecker,
    private val progressRepository: PhraseProgressRepository,
    private val scheduler: FsrsScheduler,
    private val clock: Clock
) {
    suspend operator fun invoke(
        session: LearningSession,
        task: LearningTask.Exercise,
        response: UserResponse
    ): Result<ProcessingResult> {
        // 1. Проверка ответа по правилам домена
        val verdict = answerChecker.check(response, task.expected)

        // 2. Этап меняет любой успешный ответ, расписание — только первый за сессию
        val isFirst = session.isFirstAnswer(task.unitId)
        val now = ZonedDateTime.now(clock)
        val progress = progressRepository.get(task.unitId)
        progressRepository.save(progress.afterAnswer(task, verdict, isFirst, now, scheduler))

        // 3. Очередь сессии: фраза вернется со следующим этапом или, при ошибке, с другим контекстом
        return Result.success(ProcessingResult(verdict, session.afterAnswer(task, verdict)))
    }
}
```

---

## 5. Инфраструктурный слой

Адаптеры к внешним системам: TTS и STT. Порты и их типы объявлены в домене. FSRS и сравнение строк — чистый код домена, порты им не нужны.

```kotlin
// Порт для синтеза речи
interface SpeechSynthesizer {
    suspend fun speak(text: PhraseCanonical, language: Language): Result<Unit>
    suspend fun stop(): Result<Unit>
}

// Порт для распознавания речи (возвращает сырой текст, не оценивает его)
interface SpeechRecognizer {
    suspend fun recognize(language: Language): Result<RawTranscript>
}

@JvmInline value class RecognitionConfidence(val value: Float) {
    init { require(value in 0.0f..1.0f) { "Уверенность должна быть от 0 до 1" } }
}

data class RawTranscript(
    val text: AnswerText,
    val confidence: RecognitionConfidence? // null — распознаватель не сообщил уверенность
)
```

---

## 6. Контентная стратегия

1) **Источники:** Топ-200 коллокаций, топ-50 живых идиом, топ-80 фразовых глаголов (по данным корпусов COCA/BNC).
2) **Структура карточки (обязательные поля):**
   1) Целевая фраза (`canonical`).
   2) Частотность и регистр использования.
   3) Минимум 4 разных `UsageContext` для одной фразы: не меньше 3 учебных (для вариативности) и не меньше 1 только для Переноса.
   4) Ссылка на источник контекста.
3) **Запрещено:** Изолированные слова без контекста, устаревшие идиомы, грамматические правила в виде текста, фразы с единственным примером использования.

---

## 7. Этапы разработки (Roadmap для соло-разработчика)

1) **Фаза 0: Фундамент (Недели 1-2).** Настройка модулей Gradle, CI (lint, detekt, тесты), базовые value-классы, планировщик FSRS-6 с тестами на эталонных значениях.
2) **Фаза 1: Ядро домена (Недели 3-5).** Генератор последовательностей задач, проверка ответа, Use Cases. Покрытие домена тестами. Создание Fake-реализаций портов.
3) **Фаза 2: Данные и инфраструктура (Недели 6-8).** Схема Room, маппинг, адаптеры Android TTS/STT, загрузчик начальных данных из JSON с валидацией.
4) **Фаза 3: Интерфейс MVP (Недели 9-12).** Навигация Compose, экраны для 4 типов задач, ежедневный поток занятий.
5) **Фаза 4: Валидация (Недели 13-15).** Тестирование на реальных пользователях, настройка порогов распознавания речи, профилирование производительности.

---

## 8. Риски и способы их снижения

| Риск | Влияние | Способ снижения |
| :--- | :--- | :--- |
| Излишняя сложность (overengineering) | Критическое | TDD как компас. Если тест пишется тяжело, архитектура переусложнена. Фокус на MVP. |
| Плохая работа СТТ (распознавания) | Высокое | Настраиваемый порог уверенности. Fallback на текстовый ввод. Прогресс не должен блокироваться. |
| Сборка фраз деградирует в угадывание | Высокое | Обязательное произнесение вслух после сборки. Динамические варианты ответов. |
| Выгорание при разработке в одиночку | Критическое | Жесткие рамки по времени для каждой фазы. Никакого разрастания функционала (feature creep) до релиза MVP. |

---

## 9. Критерии готовности

Для каждого модуля:
1) Тесты написаны до продакшн-кода (TDD).
2) Покрытие ветвлений (branch coverage) в домене не менее 90%.
3) В модулях Domain нет импортов из `android.*`.
4) Все публичные API документированы через KDoc.
5) Код проходит проверку Detekt и Ktlint без предупреждений.
6) Используются Value Objects вместо примитивов (например, `PhraseCanonical` вместо `String`).
7) Обработка ошибок через тип `Result`.
8) Контрактные тесты для всех портов инфраструктуры проходят успешно.
9) Соблюдено разделение на лингвистический и педагогический модули.
