package com.deeper.habla.core.content

import android.content.Context
import com.deeper.habla.core.common.AnswerChecker
import com.deeper.habla.core.database.AudioAssetEntity
import com.deeper.habla.core.database.ContentItemEntity
import com.deeper.habla.core.database.ExerciseEntity
import com.deeper.habla.core.database.LessonEntity
import java.security.MessageDigest
import org.json.JSONArray
import org.json.JSONObject

/**
 * Everything the seeder needs to fill the database: lessons, their items,
 * the audio assets those items point at, and the generated exercises.
 */
interface CourseSource {
    val contentVersion: Int
    /** Changes whenever the bundled content changes, even without a version bump. */
    val contentChecksum: String get() = "v$contentVersion"
    fun lessons(): List<LessonEntity>
    fun items(): List<ContentItemEntity>
    fun audioAssets(): List<AudioAssetEntity>
    fun exercises(): List<ExerciseEntity>

    /** Spoken turns of a lesson's dialogue. A single turn is a reading text, not a chat. */
    fun dialogue(lessonId: String): List<DialogueTurn> = emptyList()

    /** Optional comprehension check attached to a lesson's dialogue or text. */
    fun comprehension(lessonId: String): Comprehension? = null
}

/** One spoken turn. speaker is null for narrative text and for single-text lessons. */
data class DialogueTurn(val speaker: String?, val spanish: String, val arabic: String)

/** A multiple-choice question about the dialogue or text the learner just read. */
data class Comprehension(
    val questionAr: String,
    val options: List<String>,
    val answerAr: String,
    val explanationAr: String,
)

/** All the reader material for a lesson, shown before its practice exercises. */
data class LessonReaderContent(
    val titleAr: String,
    val grammarNoteAr: String,
    val turns: List<DialogueTurn>,
    val comprehension: Comprehension?,
)

/**
 * Course content loaded from the bundled JSON in assets/course, one file per
 * level (a1.json, a2.json, ...). Nothing is fetched at runtime.
 */
class AssetCourse(private val context: Context) : CourseSource {

    private data class Vocab(
        val id: String,
        val spanish: String,
        val arabic: String,
        val hint: String,
        val exampleEs: String,
        val exampleAr: String,
        val note: String,
    )

    private data class DialogueLine(val speaker: String?, val es: String, val ar: String)

    private data class LessonSeed(
        val lesson: LessonEntity,
        val vocab: List<Vocab>,
        val dialogue: List<DialogueLine>,
        val productionPromptAr: String,
        val productionAnswer: String,
        val productionAccepted: List<String>,
        val productionExplanationAr: String,
        val comprehension: Comprehension?,
    )

    private val rawFiles: List<Pair<String, String>> by lazy {
        val files = context.assets.list(COURSE_DIR)
            ?.filter { it.endsWith(".json") }
            ?.sorted()
            .orEmpty()
        files.map { name ->
            name to context.assets.open("$COURSE_DIR/$name").bufferedReader().use { it.readText() }
        }
    }

    override val contentChecksum: String by lazy {
        val digest = MessageDigest.getInstance("SHA-256")
        rawFiles.forEach { (name, raw) ->
            digest.update(name.toByteArray())
            digest.update(raw.toByteArray())
        }
        digest.digest().joinToString("") { "%02x".format(it) }
    }

    /** Clip ids present in assets/audio_index.tsv; used to avoid silent buttons. */
    private val clipIds: Set<String> by lazy {
        runCatching {
            context.assets.open(AUDIO_INDEX).bufferedReader().useLines { lines ->
                lines.mapNotNull { line -> line.substringBefore('\t').takeIf { it.isNotBlank() } }.toSet()
            }
        }.getOrDefault(emptySet())
    }

    private val seeds: List<LessonSeed> by lazy {
        rawFiles.flatMap { (name, raw) -> parseFile("$COURSE_DIR/$name", raw) }
    }

    override val contentVersion: Int by lazy {
        seeds.map { it.lesson.contentVersion }.maxOrNull() ?: 1
    }

    private val byId: Map<String, LessonSeed> by lazy { seeds.associateBy { it.lesson.id } }

    override fun lessons(): List<LessonEntity> = seeds.map { it.lesson }

    override fun dialogue(lessonId: String): List<DialogueTurn> =
        byId[lessonId]?.dialogue.orEmpty().map { DialogueTurn(it.speaker, it.es, it.ar) }

    override fun comprehension(lessonId: String): Comprehension? = byId[lessonId]?.comprehension

    fun reader(lessonId: String): LessonReaderContent? = byId[lessonId]?.let { seed ->
        LessonReaderContent(
            titleAr = seed.lesson.titleAr,
            grammarNoteAr = seed.lesson.grammarNoteAr,
            turns = seed.dialogue.map { DialogueTurn(it.speaker, it.es, it.ar) },
            comprehension = seed.comprehension,
        )
    }

    override fun items(): List<ContentItemEntity> = seeds.flatMap { seed ->
        seed.vocab.map { v ->
            ContentItemEntity(
                id = v.id, lessonId = seed.lesson.id, itemType = "VOCABULARY",
                spanishText = v.spanish, arabicMeaning = v.arabic,
                pronunciationHintAr = v.hint, exampleSpanish = v.exampleEs,
                exampleArabic = v.exampleAr, notesAr = v.note,
                contentVersion = seed.lesson.contentVersion, status = "PUBLISHED",
            )
        }
    }

    override fun audioAssets(): List<AudioAssetEntity> = seeds.flatMap { seed ->
        seed.vocab.map { v ->
            AudioAssetEntity(
                id = "audio-${v.id}", filename = "audio-${seed.lesson.level.lowercase()}.zip",
                spanishText = v.spanish, languageTag = "es", accent = ACCENT,
                voiceId = "bundled", source = "BUNDLED",
                durationMs = 0, format = "ogg",
                contentVersion = seed.lesson.contentVersion,
                checksum = "bundled", reviewStatus = "BUNDLED",
            )
        }
    }

    override fun exercises(): List<ExerciseEntity> = seeds.flatMap { seed ->
        val list = mutableListOf<ExerciseEntity>()
        var order = 0
        val first = seed.vocab.firstOrNull()
        if (first != null && seed.dialogue.isNotEmpty()) {
            val readerAudio = "$READER_PREFIX${seed.lesson.id}"
            list += ExerciseEntity(
                id = readerAudio, lessonId = seed.lesson.id, itemId = first.id,
                exerciseType = ExerciseTypes.READER, sortOrder = order++,
                promptAr = "اقرا الحوار وافهمه، وبعدين كمّل الدرس",
                spanishPrompt = "", expectedAnswer = "",
                acceptedAnswers = "", options = "",
                explanationAr = seed.lesson.grammarNoteAr,
                audioAssetId = null,
            )
        }
        seed.vocab.forEach { v ->
            list += ExerciseEntity(
                id = "${v.id}-intro", lessonId = seed.lesson.id, itemId = v.id,
                exerciseType = ExerciseTypes.INTRO, sortOrder = order++,
                promptAr = "كلمة جديدة", spanishPrompt = v.spanish,
                expectedAnswer = v.arabic, acceptedAnswers = "",
                options = "", explanationAr = v.note,
                audioAssetId = "audio-${v.id}",
            )
        }
        seed.vocab.forEachIndexed { index, v ->
            val distractors = seed.vocab.filter { it.id != v.id }.map { it.arabic }.take(3)
            val options = (distractors + v.arabic).distinct().sorted()
            list += ExerciseEntity(
                id = "${v.id}-recognition", lessonId = seed.lesson.id, itemId = v.id,
                exerciseType = ExerciseTypes.RECOGNITION, sortOrder = order++,
                promptAr = "اختار الإجابة الصح", spanishPrompt = v.spanish,
                expectedAnswer = v.arabic, acceptedAnswers = "",
                options = options.joinToString("|"),
                explanationAr = "معنى ${v.spanish} هو ${v.arabic}. ${v.note}",
                audioAssetId = "audio-${v.id}",
            )
            if (index < 2) {
                list += ExerciseEntity(
                    id = "${v.id}-listening", lessonId = seed.lesson.id, itemId = v.id,
                    exerciseType = ExerciseTypes.LISTENING, sortOrder = order++,
                    promptAr = "اسمع واختار المعنى الصح", spanishPrompt = v.spanish,
                    expectedAnswer = v.arabic, acceptedAnswers = "",
                    options = options.joinToString("|"),
                    explanationAr = "اللي سمعته هو ${v.spanish} ومعناه ${v.arabic}",
                    audioAssetId = "audio-${v.id}",
                )
            }
            if (index < 2) {
                list += ExerciseEntity(
                    id = "${v.id}-recall", lessonId = seed.lesson.id, itemId = v.id,
                    exerciseType = ExerciseTypes.RECALL, sortOrder = order++,
                    promptAr = "اكتبها بالإسباني: ${v.arabic}", spanishPrompt = "",
                    expectedAnswer = v.spanish,
                    acceptedAnswers = AnswerChecker.vocabularyVariants(v.spanish).joinToString("|"),
                    options = "",
                    explanationAr = "الصح هو ${v.spanish}. ${v.note}",
                    audioAssetId = "audio-${v.id}",
                )
            }
        }
        if (first != null) {
            val target = productionTarget(seed)
            list += ExerciseEntity(
                id = "${seed.lesson.id}-production", lessonId = seed.lesson.id,
                itemId = target.id, exerciseType = ExerciseTypes.PRODUCTION,
                sortOrder = order++, promptAr = seed.productionPromptAr,
                spanishPrompt = "", expectedAnswer = seed.productionAnswer,
                acceptedAnswers = AnswerChecker.sentenceVariants(
                    seed.productionAnswer, seed.productionAccepted,
                ).joinToString("|"),
                options = "", explanationAr = seed.productionExplanationAr,
                audioAssetId = "audio-${target.id}",
            )
            val hasExample = clipIds.contains("${first.id}-ex")
            list += ExerciseEntity(
                id = "${seed.lesson.id}-speaking", lessonId = seed.lesson.id,
                itemId = first.id, exerciseType = ExerciseTypes.SPEAKING,
                sortOrder = order,
                promptAr = "اسمع وكرّر بصوت عالي، وبعدين قيّم نفسك",
                spanishPrompt = if (hasExample) first.exampleEs else first.spanish,
                expectedAnswer = if (hasExample) first.exampleEs else first.spanish,
                acceptedAnswers = "", options = "",
                explanationAr = if (hasExample) {
                    "${first.exampleEs}\n${first.exampleAr}"
                } else {
                    "${first.spanish}\n${first.arabic}"
                },
                audioAssetId = "audio-${first.id}" + if (hasExample) "-ex" else "",
            )
        }
        list
    }

    /**
     * Picks the taught expression the production sentence practises. Full-phrase
     * matches win; otherwise the item sharing the most content words with the
     * sentence or its own example is chosen, so the SRS update lands on the word
     * the learner actually produced instead of blindly on the first item.
     */
    private fun productionTarget(seed: LessonSeed): Vocab {
        val answer = AnswerChecker.fold(seed.productionAnswer)
        val answerTokens = contentTokens(answer)
        fun overlap(text: String): Int = contentTokens(AnswerChecker.fold(text)).count { it in answerTokens }
        var best: Vocab? = null
        var bestScore = 0
        seed.vocab.forEach { v ->
            val phraseMatch = AnswerChecker.vocabularyVariants(v.spanish).any { variant ->
                val folded = AnswerChecker.fold(variant)
                folded.isNotBlank() && answer.contains(folded)
            }
            val score = (if (phraseMatch) 10 else 0) +
                overlap(v.spanish) * 3 +
                overlap(v.exampleEs)
            if (score > bestScore) {
                best = v
                bestScore = score
            }
        }
        return best ?: seed.vocab.first()
    }

    private fun contentTokens(folded: String): Set<String> =
        folded.split(' ').filter { it.length > 2 && it !in STOP_WORDS }.toSet()

    private fun parseFile(path: String, raw: String): List<LessonSeed> {
        val root = JSONObject(raw)
        val level = root.optString("level", "A1")
        val version = root.optInt("version", 1)
        val lessons = root.optJSONArray("lessons") ?: JSONArray()
        return (0 until lessons.length()).map { i ->
            parseLesson(lessons.getJSONObject(i), level, version)
        }
    }

    private fun parseLesson(obj: JSONObject, level: String, version: Int): LessonSeed {
        val id = obj.getString("id")
        val unitIndex = obj.optInt("unit", 1)
        val rawIndex = obj.optInt("index", 1)
        // The A1 file numbers lessons 1..20 across four units while the other
        // levels restart at 1 in each unit. Show a within-unit position everywhere.
        val lessonIndex = if (rawIndex > LESSONS_PER_UNIT) ((rawIndex - 1) % LESSONS_PER_UNIT) + 1 else rawIndex
        val lesson = LessonEntity(
            id = id, level = level,
            unitIndex = unitIndex, lessonIndex = lessonIndex,
            titleAr = obj.optString("titleAr"),
            objectiveAr = obj.optString("objectiveAr"),
            grammarNoteAr = obj.optString("grammarNoteAr"),
            estimatedMinutes = obj.optInt("minutes", 10),
            contentVersion = version,
        )
        val vocabJson = obj.optJSONArray("vocab") ?: JSONArray()
        val vocab = (0 until vocabJson.length()).map { i ->
            val v = vocabJson.getJSONObject(i)
            Vocab(
                id = v.getString("id"),
                spanish = v.getString("es"),
                arabic = v.getString("ar"),
                hint = v.optString("hint"),
                exampleEs = v.optString("exampleEs"),
                exampleAr = v.optString("exampleAr"),
                note = v.optString("note"),
            )
        }
        val dialogueJson = obj.optJSONArray("dialogue") ?: JSONArray()
        val dialogue = (0 until dialogueJson.length()).map { i ->
            val d = dialogueJson.getJSONObject(i)
            DialogueLine(
                speaker = d.optString("speaker").takeIf { it.isNotBlank() },
                es = d.optString("es"),
                ar = d.optString("ar"),
            )
        }
        val comprehension = obj.optJSONObject("comprehension")?.let { c ->
            val optsJson = c.optJSONArray("options") ?: JSONArray()
            Comprehension(
                questionAr = c.optString("questionAr"),
                options = (0 until optsJson.length()).map { optsJson.getString(it) },
                answerAr = c.optString("answerAr"),
                explanationAr = c.optString("explanationAr"),
            )
        }
        val production = obj.optJSONObject("production") ?: JSONObject()
        val acceptedJson = production.optJSONArray("accepted") ?: JSONArray()
        val accepted = (0 until acceptedJson.length()).map { acceptedJson.getString(it) }
        return LessonSeed(
            lesson = lesson,
            vocab = vocab,
            dialogue = dialogue,
            productionPromptAr = production.optString("promptAr"),
            productionAnswer = production.optString("answer"),
            productionAccepted = accepted,
            productionExplanationAr = production.optString("explanationAr"),
            comprehension = comprehension,
        )
    }

    companion object {
        const val COURSE_DIR = "course"
        const val AUDIO_INDEX = "audio_index.tsv"
        const val ACCENT = "es-419"
        const val READER_PREFIX = "reader-"
        private const val LESSONS_PER_UNIT = 5
        private val STOP_WORDS = setOf(
            "que", "con", "por", "para", "los", "las", "del", "una", "unos", "unas",
            "como", "más", "mas", "muy", "pero", "esta", "este", "esto", "son", "soy",
        )
    }
}
