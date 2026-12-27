# Техническое задание и архитектурный манифест v2.2
**Проект:** English Fluency Builder (Android pet project)
**Приложение:** PhraseScene, пакет `com.decilya.phrasescene`
**Стек:** Kotlin, Android SDK, Jetpack Compose, Room, Hilt, Coroutines/Flow, FSRS-6

## 1. Научный базис и методология

Приложение не является очередным клоном Anki. Ниже разделено, что подтверждено исследованиями, что остается гипотезой, а что — наше проектное решение.

### Что подтверждено
1) **Интервалы.** Повторения, разнесенные во времени, дают лучшее запоминание, чем подряд [1]. Для второго языка эффект средний или большой, при этом равные и растущие интервалы статистически не различались [2]. Поэтому важнее повторять в срок, чем подбирать идеальное расписание.
2) **Извлечение из памяти.** Вспоминать полезнее, чем перечитывать [3][4]. Повторное извлечение помогает и применять знание в новых вопросах [5]. Поэтому каждое задание требует ответа, а не просмотра.
3) **Время между сессиями.** Новые слова встраиваются в словарный запас не сразу, а после сна [6]. Поэтому успехи внутри одной сессии не считаются усвоением.
4) **Фразы целиком.** Устойчивые выражения читаются быстрее, чем обычные сочетания слов [7]. Поэтому единица обучения — фраза, а не отдельное слово.

### На что опираемся с оговорками
1) **Осмысленный входной материал (Input Processing)** необходим, но его одного мало: нужны еще активный выход и задачи.
2) **Активное воспроизведение (Output Hypothesis):** формулируя фразу сам, пользователь замечает пробелы в знаниях [8]. Это гипотеза с частичной поддержкой, а не закон.
3) **Обучение через задачи (TBLT):** эффект положительный, но его размер спорен: d = 0.93 в одном метаанализе [9] и g = 0.61 при пересчете [10]. Упражнения ориентированы на результат (например, "ответь на вопрос в диалоге"), а не на механическую подстановку слов.
4) **Произнесение вслух** помогает запомнить слова [11], но не улучшает понимание текста [12]. Это прием для запоминания формы, смысл он не учит.

### Чего приложение не обещает
1) Статус «выучена» означает, что фраза прошла Перенос. Это не беглость: скорость ответа приложение не измеряет.
2) Перенос в готовом сценарии — только приближение к живому разговору.

### Этапы изучения фразы
Это проектное решение. Точных долей восприятия и воспроизведения исследования не дают, поэтому они не задаются.
1) **Введение:** в основном восприятие. Цель: понять смысл.
2) **Практика:** в основном воспроизведение. Цель: вспоминать фразу без подсказки.
3) **Перенос:** только воспроизведение, в новом контексте. Цель: проверить, что фраза не привязана к знакомой сцене.

Алгоритм интервального повторения (SRS) решает, **когда** повторить фразу. **Какое** задание дать, решает этап: он сдвигается на один шаг после каждого успешно выполненного задания. За одну сессию фраза может дойти до Воспроизведения, расписание от этого не меняется. Перенос дается, только когда стабильность памяти достигла 7 дней: иначе фразу можно было бы «выучить», пока она свежа в памяти. Без ошибок это 13-й день, после одной ранней ошибки — 26-й.

### Типы учебных задач
Вместо абстрактных "карточек" используется прогрессия из четырех типов задач с нарастающей сложностью:
1) **Распознавание:** Выбор правильной фразы из вариантов в диалоге. (Низкая нагрузка, этап введения).
2) **Сборка:** Составление фразы из блоков после прослушивания. (Средняя нагрузка, закрепление формы).
3) **Воспроизведение:** Самостоятельное произнесение или ввод фразы в заданном контексте. (Высокая нагрузка, извлечение из памяти).
4) **Перенос:** Использование фразы в новом, непредвиденном сценарии. (Условие статуса «выучена»).

Фраза считается выученной только после успешного прохождения задачи типа "Перенос". Это правило защищает доменная модель (раздел 3.2).

### Источники
1. Cepeda et al., 2006 — [Distributed practice in verbal recall tasks](https://doi.org/10.1037/0033-2909.132.3.354)
2. Kim, Webb, 2022 — [The Effects of Spaced Practice on Second Language Learning](https://doi.org/10.1111/lang.12479)
3. Karpicke, Roediger, 2008 — [The critical importance of retrieval for learning](https://doi.org/10.1126/science.1152408)
4. Adesope et al., 2017 — [Rethinking the Use of Tests](https://doi.org/10.3102/0034654316689306)
5. Butler, 2010 — [Repeated testing produces superior transfer of learning](https://doi.org/10.1037/a0019902)
6. Dumay, Gaskell, 2007 — [Sleep-associated changes in the mental representation of spoken words](https://doi.org/10.1111/j.1467-9280.2007.01845.x)
7. Conklin, Schmitt, 2008 — [Formulaic Sequences](https://doi.org/10.1093/applin/amm022)
8. Swain, Lapkin, 1995 — [Problems in Output and the Cognitive Processes They Generate](https://doi.org/10.1093/applin/16.3.371)
9. Bryfonski, McKay, 2019 — [TBLT implementation and evaluation](https://doi.org/10.1177/1362168817744389)
10. Xuan et al., 2022 — [How effective is task-based language teaching](https://doi.org/10.1177/13621688221131127)
11. MacLeod et al., 2010 — [The production effect](https://doi.org/10.1037/a0018785)
12. Roberts et al., 2024 — [Reading text aloud benefits memory but not comprehension](https://doi.org/10.3758/s13421-023-01442-2)

---

## 2. Инженерные принципы (адаптировано для пет-проекта)

Чтобы пет-проект не превратился в неподдерживаемый монолит, соблюдаются строгие, но разумные правила:

1) **TDD в домене:** Тесты пишутся до кода для бизнес-логики. Это компас: если тест написать сложно, архитектура переусложнена.
2) **Чистая архитектура:** Строгое разделение слоев. Domain-слой не знает об Android, Room или Hilt.
3) **Модульность вместо раздутого DDD:** Вместо тяжелых "ограниченных контекстов" (Bounded Contexts) используются два четких логических модуля в домене: Лингвистический и Педагогический. Это предотвращает смешивание данных о языке и данных о прогрессе пользователя.
4) **Интерфейсы (порты) минимальны:** Инфраструктура (TTS, STT, хранилище) подключается через узкие интерфейсы, что позволяет легко писать фейки для тестов. Чистым функциям (FSRS, проверка ответа) интерфейс не нужен.

### Платформа и инструменты

| Что | Решение | Почему |
| :--- | :--- | :--- |
| Имя пакета | `com.decilya.phrasescene` | после публикации его нельзя сменить |
| minSdk | 26 (Android 8) | `java.time` работает без дополнительных библиотек |
| targetSdk | 36 | требование Google Play к новым приложениям |
| compileSdk | 37.2 | версия, с которой собираем; Compose 1.13 требует не ниже 37.1; на список телефонов не влияет |
| Тесты | JUnit 5 в домене, JUnit 4 на устройстве | табличные тесты для расписания и ответов; тесты AndroidX написаны под JUnit 4 |
| Стиль кода | правила ktlint внутри detekt | одна команда проверки: `./gradlew test detekt`. Взят detekt 2.0 (альфа): стабильный 1.23 не рассчитан на Kotlin 2.4 |

### Как собрать

1) Нужны JDK 17 и Android SDK с платформой 37.2. Gradle ставить не нужно: его скачает `gradlew`.
2) Путь к SDK указать в `local.properties` (`sdk.dir=...`). Android Studio создает этот файл сама, в репозиторий он не попадает.
3) Кэш Gradle занимает несколько гигабайт. Если на системном диске мало места, до первой сборки задать переменную среды `GRADLE_USER_HOME`, например `F:\.gradle`, и перезапустить Android Studio.
4) Сборка: `./gradlew assembleDebug`. Установка на подключенный телефон или эмулятор: `./gradlew installDebug`.
5) Проверка перед коммитом: `./gradlew test detekt`. Она запускает тесты и ищет нарушения правил из [CLAUDE.md](CLAUDE.md), отчеты лежат в `build/reports/detekt` каждого модуля.
6) После каждой отправки GitHub сам запускает то же самое и Android Lint: [checks.yml](.github/workflows/checks.yml). Запустить Lint у себя: `./gradlew lint`.

| Модуль | Что внутри | От чего зависит |
| :--- | :--- | :--- |
| `:domain` | правила языка и обучения, сценарии, порты; чистый Kotlin | ни от чего |
| `:data` | Room, речь, загрузка контента | `:domain` |
| `:app` | экраны и сборка зависимостей | `:domain`, `:data` |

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

data class LinguisticUnit(
    val id: UnitId,
    val canonical: PhraseCanonical,
    val frequencyBand: FrequencyBand,
    val register: Register
)

@JvmInline value class AnswerText(val value: String) {
    // Регистр, пунктуация, вид апострофа и запись диакритики не влияют на ответ
    fun normalized() = AnswerText(
        Normalizer.normalize(value, Normalizer.Form.NFC).lowercase()
            .replace(APOSTROPHES, "'").replace(SEPARATORS, " ").trim()
    )

    private companion object {
        val APOSTROPHES = Regex("[’‘ʼ`´′]")
        // Апостроф внутри слова — часть слова (don't), а на его краю — кавычка
        val SEPARATORS = Regex("""(?:[^\p{L}\p{N}']|(?<![\p{L}\p{N}])'|'(?![\p{L}\p{N}]))+""")
    }
}

class AcceptedAnswers(variants: List<AnswerText>) {
    private val variants = variants.toList() // список снаружи могут изменить

    init {
        require(this.variants.isNotEmpty()) { "Нужен хотя бы один допустимый ответ" }
        require(this.variants.none { it.normalized().value.isEmpty() }) { "Допустимый ответ не может быть пустым" }
    }

    val primary: AnswerText // его показываем после ошибки
        get() = variants.first()

    fun accepts(answer: AnswerText): Boolean =
        variants.any { it.normalized() == answer.normalized() }
}

// Что происходит и как фраза звучит в этой ситуации
data class Scene(val description: String, val example: PhraseCanonical)

sealed interface ContextAnswers {
    val accepted: AcceptedAnswers

    data class Learning(
        override val accepted: AcceptedAnswers,
        val wrongOptions: List<AnswerText> // для Распознавания
    ) : ContextAnswers {
        init {
            require(wrongOptions.size in WRONG_OPTIONS_COUNT) { "Нужно 2 или 3 неверных варианта" }
            require(wrongOptions.none { it.normalized().value.isEmpty() }) { "Неверный вариант не может быть пустым" }
            require(wrongOptions.none { accepted.accepts(it) }) { "Неверный вариант совпал с допустимым ответом" }
            require(wrongOptions.distinctBy { it.normalized() }.size == wrongOptions.size) { "Неверные варианты повторяются" }
            require(ordersOf(primaryWords()).any { !isAcceptedOrder(it) }) { "Для Сборки нужен хотя бы один неверный порядок слов" }
        }

        fun shuffledOptions(random: Random): List<AnswerText> = (wrongOptions + accepted.primary).shuffled(random)

        // Верный порядок слов был бы подсказкой, поэтому его не показываем. Верных порядков бывает несколько:
        // turn off the TV и turn the TV off
        fun shuffledWords(random: Random): List<AnswerText> {
            val words = primaryWords()
            return generateSequence { words.shuffled(random) }.first { !isAcceptedOrder(it) }
        }

        private fun primaryWords(): List<AnswerText> =
            accepted.primary.value.trim().split(WHITESPACE).map(::AnswerText)

        // Последовательность ленивая: проверка останавливается на первом неверном порядке
        private fun ordersOf(words: List<AnswerText>): Sequence<List<AnswerText>> {
            if (words.size <= 1) return sequenceOf(words)
            return words.indices.asSequence().flatMap { first ->
                val others = words.filterIndexed { index, _ -> index != first }
                ordersOf(others).map { listOf(words[first]) + it }
            }
        }

        private fun isAcceptedOrder(words: List<AnswerText>): Boolean =
            accepted.accepts(AnswerText(words.joinToString(" ") { it.value }))

        private companion object {
            val WRONG_OPTIONS_COUNT = 2..3
            val WHITESPACE = Regex("\\s+")
        }
    }

    // В Переносе ответ всегда свободный, поэтому неверных вариантов нет
    data class Transfer(override val accepted: AcceptedAnswers) : ContextAnswers
}

data class UsageContext(
    val id: ContextId,
    val unitId: UnitId,
    val scene: Scene,
    val answers: ContextAnswers,
    val sourceReference: String // например, "COCA" или модель и дата генерации
)

class PhraseContexts(contexts: List<UsageContext>) {
    private val learning = contexts.filter { it.answers is ContextAnswers.Learning }
    private val transfer = contexts.filter { it.answers is ContextAnswers.Transfer }

    init {
        require(contexts.distinctBy { it.id }.size == contexts.size) { "Контексты повторяются" }
        require(contexts.distinctBy { it.unitId }.size == 1) { "Контексты относятся не к одной фразе" }
        require(learning.size >= MIN_LEARNING) { "Нужно минимум $MIN_LEARNING учебных контекста" }
        require(transfer.isNotEmpty()) { "Нужен контекст для Переноса" }
    }

    fun nextLearning(used: List<ContextId>): UsageContext = longestUnused(learning, used)

    fun nextTransfer(used: List<ContextId>): UsageContext = longestUnused(transfer, used)

    // Сначала неиспользованный контекст, затем использованный раньше остальных
    private fun longestUnused(contexts: List<UsageContext>, used: List<ContextId>): UsageContext =
        contexts.minBy { used.lastIndexOf(it.id) }

    private companion object { const val MIN_LEARNING = 3 }
}
```

Допустимые ответы хранятся в контексте, а не общим списком у фразы: верная форма зависит от ситуации. Там, где нужно «took off», ответ «take off» — ошибка.

Контексты с ответами `ContextAnswers.Transfer` показываются только в задании «Перенос», поэтому при первом Переносе сценарий для пользователя действительно новый. Если такой контекст один, следующая попытка после ошибки пройдет в нем же.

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

    fun afterSuccess(type: TaskType, contextId: ContextId, at: Instant): LearningStage = when (this) {
        Introduction -> Practice(PracticeTask.RECONSTRUCTION)
        is Practice -> when (task) {
            PracticeTask.RECONSTRUCTION -> Practice(PracticeTask.PRODUCTION)
            PracticeTask.PRODUCTION -> Transfer
        }
        Transfer -> if (type == TaskType.TRANSFER) Learned(PassedTransfer(contextId, at)) else this
        is Learned -> this
    }
}

class PhraseProgress private constructor(
    val unitId: UnitId,
    val stage: LearningStage,
    val startedAt: Instant?, // null — фразу еще не начали
    val memory: MemoryState?, // null — фразу еще ни разу не повторяли
    val usedContexts: List<ContextId> // от давно показанных к недавним, без повторов
) {
    init {
        require(memory != null || stage == LearningStage.Introduction) {
            "Фраза без повторений может быть только на этапе введения"
        }
        require((startedAt == null) == (memory == null)) { "У начатой фразы должны быть и дата начала, и память" }
        require(usedContexts.distinct().size == usedContexts.size) { "Контексты в истории повторяются" }
    }

    fun nextTask(isFirstInSession: Boolean): TaskType = when (stage) {
        LearningStage.Introduction -> TaskType.RECOGNITION
        is LearningStage.Practice -> when (stage.task) {
            PracticeTask.RECONSTRUCTION -> TaskType.RECONSTRUCTION
            PracticeTask.PRODUCTION -> TaskType.PRODUCTION
        }
        LearningStage.Transfer ->
            if (isFirstInSession && isReadyForTransfer()) TaskType.TRANSFER else TaskType.PRODUCTION
        is LearningStage.Learned -> TaskType.PRODUCTION
    }

    fun afterAnswer(
        task: LearningTask.Exercise,
        verdict: AnswerVerdict,
        isFirstInSession: Boolean,
        now: ZonedDateTime,
        scheduler: FsrsScheduler
    ): PhraseProgress {
        require(task.unitId == unitId && task.type == nextTask(isFirstInSession)) {
            "Задание не соответствует фразе или ее этапу"
        }
        if (verdict == AnswerVerdict.NotAssessed) return this

        val nextStage = when (verdict) {
            AnswerVerdict.Accepted -> stage.afterSuccess(task.type, task.contextId, now.toInstant())
            AnswerVerdict.Rejected, AnswerVerdict.Forgotten, AnswerVerdict.NotAssessed -> stage
        }
        val rating = if (isFirstInSession) verdict.toRating() else null
        val nextMemory = if (rating == null) memory else scheduler.schedule(memory, rating, now)
        val nextStartedAt = startedAt ?: nextMemory?.lastReviewAt
        val nextUsedContexts = usedContexts - task.contextId + task.contextId
        return PhraseProgress(unitId, nextStage, nextStartedAt, nextMemory, nextUsedContexts)
    }

    private fun isReadyForTransfer(): Boolean =
        memory != null && memory.stability.days >= MIN_TRANSFER_STABILITY_DAYS

    companion object {
        private const val MIN_TRANSFER_STABILITY_DAYS = 7.0

        fun notStarted(unitId: UnitId) =
            PhraseProgress(unitId, LearningStage.Introduction, startedAt = null, memory = null, usedContexts = emptyList())

        // Для загрузки из хранилища
        fun restore(
            unitId: UnitId,
            stage: LearningStage,
            startedAt: Instant?,
            memory: MemoryState?,
            usedContexts: List<ContextId>
        ) = PhraseProgress(unitId, stage, startedAt, memory, usedContexts)
    }
}
```

В базе «выучено» не хранится отдельным флагом: этап `Learned` восстанавливается только вместе с данными о пройденном Переносе. Ошибка этап не понижает, в том числе у выученной фразы: ее учитывает расписание.

1) **Перенос — только первым заданием сессии.** Засчитать его со второй попытки, сразу после подсказки, нельзя. После ошибки в Переносе фраза в этой сессии повторяется как Воспроизведение, а новый Перенос возможен, когда стабильность снова достигнет 7 дней.
2) **Пока порог не достигнут,** на этапе Переноса дается Воспроизведение.
3) **Выученная фраза** повторяется как Воспроизведение в учебных контекстах.
4) **История контекстов хранится вместе с прогрессом,** поэтому новая сессия продолжает чередование, а не начинает с первого контекста.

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
) {
    init { require(dueAt > lastReviewAt) { "Срок должен быть позже повторения" } }
}

enum class ReviewRating { AGAIN, GOOD }

// Сигнатура FsrsScheduler:
// fun schedule(state: MemoryState?, rating: ReviewRating, now: ZonedDateTime): MemoryState
```

1) **Оценки:** верный ответ — `GOOD`, неверный ответ или явное «не помню» — `AGAIN`. `HARD` и `EASY` в MVP не используются: опечатка или неточность распознавания не говорит о том, насколько трудно было вспомнить.
2) **«Сегодня»** считается по часовому поясу устройства, поэтому `now` передается вместе с поясом. Интервал — целое число календарных дней, не меньше одного. `dueAt` — начало дня, на который выпал срок: фраза, повторенная вечером, доступна в нужный день уже с утра.
3) **Прошедшее время** между повторениями — разница календарных дней, не меньше одного, даже если пользователь сменил часовой пояс.
4) **Реализация своя,** по формулам эталонной `py-fsrs` (MIT). Готовая `java-fsrs` 1.0.0 не подошла: тянет Jackson, ее параметры по умолчанию старше эталонных, а новых версий не было с июля 2025. Подбор параметров под пользователя в MVP не входит.

**Эталон для тестов.** Значения снимаются с `py-fsrs` 6.3.4 (коммит `cb8b14e5157d14e7f8e448be2e5cbb933197ff6c`) и хранятся в репозитории вместе со скриптом, который их создал: `domain/src/test/resources/fsrs/reference.csv` и `tools/fsrs-reference/generate.py`. Смена версии или параметров — отдельное решение: сохраненные стабильность и сложность рассчитаны на старых.

| Настройка | Значение |
| :--- | :--- |
| Удержание (`desired_retention`) | 0.9 |
| Шаги (`learning_steps`, `relearning_steps`) | пустые |
| Случайный сдвиг (`enable_fuzzing`) | выключен |
| Максимальный интервал | 36500 дней |
| Параметры w0–w20 | 0.212, 1.2931, 2.3065, 8.2956, 6.4133, 0.8334, 3.0194, 0.001, 1.8722, 0.1666, 0.796, 1.4835, 0.0614, 0.2629, 1.6483, 0.6014, 1.8729, 0.5425, 0.0912, 0.0658, 0.1542 |

Контрольный пример: четыре ответа `GOOD` в срок приходятся на дни 0, 2, 13 и 59, стабильность после них — 2.31, 10.96, 46.28 и 162.86.

#### Состав задания
Что показать на экране, зависит от типа задания:

```kotlin
sealed interface AnswerFormat {
    data class Options(val variants: List<AnswerText>) : AnswerFormat // выбрать один вариант
    data class Blocks(val words: List<AnswerText>) : AnswerFormat     // расставить слова по порядку
    data object FreeInput : AnswerFormat                              // сказать или ввести самому
}

fun ContextAnswers.formatFor(type: TaskType, random: Random): AnswerFormat = when (this) {
    is ContextAnswers.Learning -> when (type) {
        TaskType.RECOGNITION -> AnswerFormat.Options(shuffledOptions(random))
        TaskType.RECONSTRUCTION -> AnswerFormat.Blocks(shuffledWords(random))
        TaskType.PRODUCTION, TaskType.TRANSFER -> AnswerFormat.FreeInput
    }
    is ContextAnswers.Transfer -> AnswerFormat.FreeInput
}
```

Пример для контекста «Ты уходишь из комнаты, а свет горит»:

| Задание | На экране |
| :--- | :--- |
| Распознавание | Turn it off / Turn it up / Take it off |
| Сборка | блоки `off`, `turn`, `it` |
| Воспроизведение | поле ввода и микрофон |

1) **Неверные варианты** хранятся в каждом учебном контексте. Случайные фразы из базы не подходят: их слишком легко отбросить.
2) **Блоки** отдельно не хранятся: это слова основного ответа в перемешанном порядке.
3) **Произнесение вслух** предлагается после верной Сборки, рядом есть кнопка «Пропустить». Оно не распознается и не оценивается, а этап и расписание от него не зависят.
4) **Источник случайности** передается снаружи, поэтому тесты повторяемы.

#### Проверка ответа
Распознаватель речи часто сам исправляет ошибки, поэтому по его тексту нельзя судить о произношении. Приложение проверяет, **что** сказано, а не **как**.

```kotlin
sealed interface UserResponse {
    data class Chosen(val text: AnswerText) : UserResponse
    data class Assembled(val text: AnswerText) : UserResponse
    data class Typed(val text: AnswerText) : UserResponse
    data class Spoken(val transcript: RawTranscript) : UserResponse
    data object Forgotten : UserResponse       // «Не помню»
    data object ReplayRequested : UserResponse // «Не расслышал»
}

sealed interface AnswerVerdict {
    data object Accepted : AnswerVerdict
    data object Rejected : AnswerVerdict
    data object Forgotten : AnswerVerdict
    data object NotAssessed : AnswerVerdict // оценки нет, задание повторяется

    fun toRating(): ReviewRating? = when (this) {
        Accepted -> ReviewRating.GOOD
        Rejected, Forgotten -> ReviewRating.AGAIN
        NotAssessed -> null
    }
}

class AnswerChecker(private val minConfidence: RecognitionConfidence) {
    fun check(response: UserResponse, accepted: AcceptedAnswers): AnswerVerdict = when (response) {
        is UserResponse.Chosen -> compare(response.text, accepted)
        is UserResponse.Assembled -> compare(response.text, accepted)
        is UserResponse.Typed -> compare(response.text, accepted)
        is UserResponse.Spoken ->
            if (isReliable(response.transcript)) compare(response.transcript.text, accepted) else AnswerVerdict.NotAssessed
        UserResponse.Forgotten -> AnswerVerdict.Forgotten
        UserResponse.ReplayRequested -> AnswerVerdict.NotAssessed
    }

    private fun compare(answer: AnswerText, accepted: AcceptedAnswers): AnswerVerdict =
        if (accepted.accepts(answer)) AnswerVerdict.Accepted else AnswerVerdict.Rejected

    // Не все распознаватели сообщают уверенность: без нее доверяем тексту
    private fun isReliable(transcript: RawTranscript): Boolean =
        transcript.confidence == null || transcript.confidence.value >= minConfidence.value
}
```

`AnswerChecker` — обычный класс домена без интерфейса. Ответ приводится к одному виду и сравнивается со списком целиком. Нечеткого сравнения нет: разница в одну-две буквы часто меняет смысл или время. `NotAssessed` возвращается в двух случаях: пользователь попросил прослушать еще раз или распознаватель не уверен в результате.

| Ситуация | Допустимые ответы | Ответ | Результат |
| :--- | :--- | :--- | :--- |
| Самолет вылетел час назад | took off | Took off! | верно: регистр и пунктуация не важны |
| Самолет вылетел час назад | took off | take off | ошибка: не то время |
| Телевизор уже упомянут, попроси выключить | turn it off, switch it off | switch it off | верно: ответ есть в списке |
| Телевизор уже упомянут, попроси выключить | turn it off, switch it off | turn off | ошибка: пропущено it |
| Попроси не сдаваться | don't give up, do not give up | don’t give up | верно: вид апострофа не важен |

Опечатка при вводе считается ошибкой. Перед отправкой пользователь видит свой ответ и может его исправить.

#### Сессия
```kotlin
@JvmInline value class AttemptNumber(val value: Int) {
    fun next() = AttemptNumber(value + 1)
}

class LearningSession private constructor(
    private val queue: List<UnitId>,
    private val ratedUnits: Set<UnitId>,
    val attempt: AttemptNumber
) {
    constructor(units: List<UnitId>) : this(units.toList(), emptySet(), AttemptNumber(1))

    init { require(queue.distinct().size == queue.size) { "Фраза стоит в очереди дважды" } }

    val currentUnit: UnitId? // null — сессия закончена
        get() = queue.firstOrNull()

    fun isFirstAnswer(unitId: UnitId): Boolean = unitId !in ratedUnits

    fun isCurrent(task: LearningTask.Exercise): Boolean =
        task.attempt == attempt && task.unitId == currentUnit

    fun startingAfter(previous: LearningSession): LearningSession =
        LearningSession(queue, ratedUnits, previous.attempt.next())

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

class SessionComposer {
    fun compose(due: List<PhraseProgress>, notStarted: List<PhraseProgress>, startedToday: Int): LearningSession {
        val repeats = due.sortedBy { it.memory?.dueAt }.take(MAX_PHRASES)
        val newLimit = minOf(MAX_NEW_PER_DAY - startedToday, MAX_PHRASES - repeats.size).coerceAtLeast(0)
        return LearningSession((repeats + notStarted.take(newLimit)).map { it.unitId })
    }

    private companion object {
        const val MAX_PHRASES = 20
        const val MAX_NEW_PER_DAY = 5
    }
}
```

1) **Одна оценка на фразу за сессию** — по первому ответу, который удалось оценить. Остальные ответы расписание не меняют.
2) **Этапы внутри сессии:** после успешного задания фраза возвращается в конец очереди с заданием следующего этапа и другим контекстом. После успешного Воспроизведения или Переноса она уходит из сессии. Если сессию прервать, достигнутый этап сохраняется, а фраза продолжит с него на следующем плановом повторении.
3) **«Не расслышал»** не меняет ничего: пользователь слушает и отвечает на то же задание.
4) **Ошибка или «не помню»** при первом ответе меняет и расписание (`AGAIN`), и контекст: фраза возвращается в конец очереди с другим контекстом. Тип задания тот же, кроме Переноса: после него дается Воспроизведение. При следующих ответах меняется только контекст. Когда неиспользованные контексты кончились, они идут по кругу.
5) **Источник повторений один:** репозиторий отдает фразы со сроком `dueAt <= now`. Состав и порядок сессии определяет доменный `SessionComposer`.
6) **Порядок:** сначала повторения, начиная с самых просроченных, затем новые фразы в том порядке, в котором их расположил автор.
7) **Размер:** не больше 20 фраз в сессии. Заданий может быть больше: новая фраза проходит несколько этапов. Не вошедшие повторения остаются на следующую сессию, в том числе в тот же день. Число 20 — проектное решение, его проверим на пользователях в Фазе 4.
8) **Новые фразы:** не больше 5 в день на все сессии, уже начатые сегодня вычитаются из лимита. Если повторений набралось 20, новых в этой сессии нет: сначала разбираем долг.
9) **Повторное нажатие** ничего не меняет: у каждого задания есть номер попытки, и ответ на уже закрытую попытку отбрасывается. Новое занятие продолжает нумерацию прошлого, поэтому ответ из прошлого занятия тоже отбрасывается.

---

## 4. Слой приложения (Use Cases)

Координирует работу двух модулей домена. Правила обучения остаются в домене, время берется только из `Clock`. Реализация `Clock` каждый раз читает текущий часовой пояс устройства, чтобы его смена не требовала перезапуска.

Текущую сессию хранит только `ActiveSession`. Ответы обрабатываются строго по одному, поэтому два быстрых нажатия не могут дважды изменить расписание. Начатый ответ всегда доводится до конца, даже если пользователь ушел с экрана: иначе прогресс сохранился бы, а сессия нет, и следующий ответ засчитался бы второй раз.

Сессия живет только в памяти. После перезапуска приложения ее нет, и это не то же самое, что законченная сессия: на `SessionNotStarted` экран запускает `StartSessionUseCase` и снова запрашивает задание, на `SessionComplete` — показывает итог. Прогресс при этом не теряется: он сохраняется после каждого ответа.

Сбой хранилища — исключение, а ожидаемый исход «ответ устарел» — вариант `AnswerOutcome`.

```kotlin
sealed interface LearningTask {
    data class Exercise(
        val context: UsageContext,
        val type: TaskType,
        val attempt: AttemptNumber,
        val format: AnswerFormat
    ) : LearningTask {
        init {
            require((type == TaskType.TRANSFER) == (context.answers is ContextAnswers.Transfer)) {
                "Контекст Переноса и задание «Перенос» идут только вместе"
            }
        }

        val unitId: UnitId get() = context.unitId
        val contextId: ContextId get() = context.id
    }

    data object SessionNotStarted : LearningTask // например, после перезапуска приложения
    data object SessionComplete : LearningTask
}

interface PhraseProgressRepository {
    suspend fun findDue(now: Instant): List<PhraseProgress>  // dueAt <= now
    suspend fun findNotStarted(): List<PhraseProgress>       // новые фразы в порядке автора, срока у них нет
    suspend fun countStartedSince(dayStart: Instant): Int    // startedAt >= dayStart
    suspend fun get(unitId: UnitId): PhraseProgress
    suspend fun save(progress: PhraseProgress)
}

class ActiveSession {
    private val mutex = Mutex()
    private val session = MutableStateFlow<LearningSession?>(null)

    fun current(): LearningSession? = session.value // null — сессия не начата

    // Номера попыток продолжаются, чтобы ответ из прошлого занятия не приняли за текущий
    suspend fun start(newSession: LearningSession) = mutex.withLock {
        session.value = session.value?.let(newSession::startingAfter) ?: newSession
    }

    // Второй вызов ждет первый и видит уже обновленную сессию. Возвращает null, если сессия не начата
    suspend fun <T : Any> change(action: suspend (LearningSession) -> Pair<LearningSession, T>): T? =
        mutex.withLock {
            val current = session.value ?: return@withLock null
            // Отмена между сохранением прогресса и заменой сессии засчитала бы следующий ответ второй раз
            withContext(NonCancellable) {
                val (nextSession, outcome) = action(current)
                session.value = nextSession
                outcome
            }
        }
}

class StartSessionUseCase @Inject constructor(
    private val progressRepository: PhraseProgressRepository,
    private val sessionComposer: SessionComposer,
    private val activeSession: ActiveSession,
    private val clock: Clock
) {
    suspend operator fun invoke() {
        val now = ZonedDateTime.now(clock)
        val dayStart = now.toLocalDate().atStartOfDay(now.zone).toInstant()
        val due = progressRepository.findDue(now.toInstant())
        val notStarted = progressRepository.findNotStarted()
        val startedToday = progressRepository.countStartedSince(dayStart)
        activeSession.start(sessionComposer.compose(due, notStarted, startedToday))
    }
}

class GetNextLearningTaskUseCase @Inject constructor(
    private val sequenceGenerator: ExerciseSequenceGenerator,
    private val linguisticRepository: LinguisticRepository,
    private val progressRepository: PhraseProgressRepository,
    private val activeSession: ActiveSession
) {
    suspend operator fun invoke(): LearningTask {
        val session = activeSession.current() ?: return LearningTask.SessionNotStarted
        val unitId = session.currentUnit ?: return LearningTask.SessionComplete
        val progress = progressRepository.get(unitId)
        val contexts = linguisticRepository.getContextsFor(unitId)

        return sequenceGenerator.nextTaskFor(progress, contexts, session)
    }
}

sealed interface AnswerOutcome {
    data class Processed(val verdict: AnswerVerdict) : AnswerOutcome
    data object Outdated : AnswerOutcome // повторное нажатие или задание прошлой сессии, ничего не изменилось
}

class ProcessUserResponseUseCase @Inject constructor(
    private val answerChecker: AnswerChecker,
    private val progressRepository: PhraseProgressRepository,
    private val activeSession: ActiveSession,
    private val scheduler: FsrsScheduler,
    private val clock: Clock
) {
    suspend operator fun invoke(task: LearningTask.Exercise, response: UserResponse): AnswerOutcome =
        activeSession.change { session ->
            if (session.isCurrent(task)) process(session, task, response) else session to AnswerOutcome.Outdated
        } ?: AnswerOutcome.Outdated

    private suspend fun process(
        session: LearningSession,
        task: LearningTask.Exercise,
        response: UserResponse
    ): Pair<LearningSession, AnswerOutcome> {
        val verdict = answerChecker.check(response, task.context.answers.accepted)

        // Этап меняет любой успешный ответ, расписание — только первый за сессию
        val isFirst = session.isFirstAnswer(task.unitId)
        val progress = progressRepository.get(task.unitId)
        progressRepository.save(progress.afterAnswer(task, verdict, isFirst, ZonedDateTime.now(clock), scheduler))

        return session.afterAnswer(task, verdict) to AnswerOutcome.Processed(verdict)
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
    suspend fun recognize(language: Language): RecognitionResult
}

sealed interface RecognitionResult {
    data class Heard(val transcript: RawTranscript) : RecognitionResult
    data class Failed(val reason: RecognitionFailure) : RecognitionResult
}

enum class RecognitionFailure { NO_PERMISSION, NO_NETWORK, NOTHING_HEARD, LANGUAGE_UNAVAILABLE, RECOGNIZER_UNAVAILABLE }

@JvmInline value class RecognitionConfidence(val value: Float) {
    init { require(value in 0.0f..1.0f) { "Уверенность должна быть от 0 до 1" } }
}

data class RawTranscript(
    val text: AnswerText,
    val confidence: RecognitionConfidence? // null — распознаватель не сообщил уверенность
)
```

Неудачное распознавание — ожидаемый исход, а не ошибка в ответе: оценки нет, расписание не меняется, задание остается на экране. Ввести ответ текстом можно всегда.

| Причина | Что случилось | Что видит пользователь |
| :--- | :--- | :--- |
| `NO_PERMISSION` | нет доступа к микрофону | «Нет доступа к микрофону», кнопка «Разрешить» и поле ввода |
| `NO_NETWORK` | распознавателю нужен интернет, а его нет | «Для распознавания нужен интернет», поле ввода |
| `NOTHING_HEARD` | тишина или неразборчивая речь | «Ничего не слышно», кнопка «Повторить» и поле ввода |
| `LANGUAGE_UNAVAILABLE` | нет английского языка | «Телефон не распознает английский», поле ввода |
| `RECOGNIZER_UNAVAILABLE` | распознавателя нет, он занят или сломан | «Распознавание сейчас недоступно», кнопка «Повторить» и поле ввода |

---

## 6. Контентная стратегия

1) **Источники:** Топ-200 коллокаций, топ-50 живых идиом, топ-80 фразовых глаголов (по данным корпусов COCA/BNC).
2) **Структура карточки (обязательные поля):**
   1) Целевая фраза (`canonical`).
   2) Частотность и регистр использования.
   3) Минимум 4 разных `UsageContext` для одной фразы: не меньше 3 учебных (для вариативности) и не меньше 1 только для Переноса.
   4) Допустимые ответы для каждого контекста, основной — первым.
   5) 2–3 неверных варианта для каждого учебного контекста.
   6) Источник контекста. Для сгенерированного — модель и дата: выдавать его за цитату из фильма или корпуса нельзя.
3) **Запрещено:** Изолированные слова без контекста, устаревшие идиомы, грамматические правила в виде текста, фразы с единственным примером использования.
4) **Генерация до выпуска.** Контексты, допустимые ответы и неверные варианты готовит нейросеть, но не в приложении, а на компьютере разработчика:
   1) Автор дает список фраз.
   2) Скрипт запрашивает у нейросети черновики и сохраняет их в JSON.
   3) Скрипт отбрасывает черновики, нарушающие правила из раздела 3.1.
   4) Автор читает каждый черновик и исправляет его. Главное — убедиться, что неверный вариант действительно не подходит к ситуации: иначе верный ответ станет ошибкой и собьет расписание.
   5) В приложение попадает только проверенное.
5) **Единый вид вариантов.** Основной ответ и неверные варианты пишутся одинаково: без точки в конце, заглавные буквы только там, где они обязательны. Иначе верный вариант выдаст оформление.
6) **Без сети.** Все задания лежат внутри приложения. В MVP оно не обращается к нейросети, поэтому занятия не зависят от интернета и страны пользователя. Ключ доступа к нейросети хранится только у разработчика: ни в репозиторий, ни в приложение он не попадает.
7) **После MVP** приложение сможет в фоне получать новые контексты через свой сервер. Встроенные задания останутся основой, и сессия никогда не будет ждать сеть.

---

## 7. Этапы разработки (Roadmap для соло-разработчика)

1) **Фаза 0: Фундамент (Недели 1-2).** Настройка модулей Gradle, CI (lint, detekt, тесты), базовые value-классы, планировщик FSRS-6 с тестами на эталонных значениях.
2) **Фаза 1: Ядро домена (Недели 3-5).** Генератор последовательностей задач, проверка ответа, Use Cases. Покрытие домена тестами. Создание Fake-реализаций портов.
3) **Фаза 2: Данные и инфраструктура (Недели 6-8).** Схема Room, маппинг, адаптеры Android TTS/STT, скрипт генерации контекстов и их проверка автором, загрузчик начальных данных из JSON с валидацией.
4) **Фаза 3: Интерфейс MVP (Недели 9-12).** Навигация Compose, экраны для 4 типов задач, ежедневный поток занятий.
5) **Фаза 4: Валидация (Недели 13-15).** Тестирование на реальных пользователях, настройка порогов распознавания речи и размера сессии, профилирование производительности.

---

## 8. Риски и способы их снижения

| Риск | Влияние | Способ снижения |
| :--- | :--- | :--- |
| Излишняя сложность (overengineering) | Критическое | TDD как компас. Если тест пишется тяжело, архитектура переусложнена. Фокус на MVP. |
| Плохая работа СТТ (распознавания) | Высокое | Настраиваемый порог уверенности. Fallback на текстовый ввод. Прогресс не должен блокироваться. |
| Сборка фраз деградирует в угадывание | Высокое | Слова никогда не показываются в готовом порядке. После Сборки следует Воспроизведение без подсказок, поэтому угадать и пройти дальше нельзя. |
| Нейросеть ошиблась в ответах или вариантах | Высокое | Автоматическая проверка правил и чтение каждого черновика автором до выпуска. |
| Выгорание при разработке в одиночку | Критическое | Жесткие рамки по времени для каждой фазы. Никакого разрастания функционала (feature creep) до релиза MVP. |

---

## 9. Критерии готовности

Для каждого модуля:
1) Тесты написаны до продакшн-кода (TDD).
2) Покрытие ветвлений (branch coverage) в домене не менее 90%.
3) В модулях Domain нет импортов из `android.*`.
4) Все публичные API документированы через KDoc.
5) Код проходит проверку Detekt с правилами Ktlint без предупреждений.
6) Используются Value Objects вместо примитивов (например, `PhraseCanonical` вместо `String`).
7) Ожидаемые ошибки — через `Result` или sealed-тип, исключения — только для сбоев.
8) Контрактные тесты для всех портов инфраструктуры проходят успешно.
9) Соблюдено разделение на лингвистический и педагогический модули.
