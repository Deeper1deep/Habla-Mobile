package com.deeper.habla.core.content

import android.content.Context
import com.deeper.habla.core.database.AudioAssetEntity
import com.deeper.habla.core.database.ContentItemEntity
import com.deeper.habla.core.database.ExerciseEntity
import com.deeper.habla.core.database.LessonEntity
import org.json.JSONArray
import org.json.JSONObject

/**
 * Everything the seeder needs to fill the database: lessons, their items,
 * the audio assets those items point at, and the generated exercises.
 */
interface CourseSource {
    val contentVersion: Int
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

    private val seeds: List<LessonSeed> by lazy { parseAll() }

    override val contentVersion: Int by lazy {
        seeds.map { it.lesson.contentVersion }.maxOrNull() ?: 1
    }

    private val byId: Map<String, LessonSeed> by lazy { seeds.associateBy { it.lesson.id } }

    override fun lessons(): List<LessonEntity> = seeds.map { it.lesson }

    override fun dialogue(lessonId: String): List<DialogueTurn> =
        byId[lessonId]?.dialogue.orEmpty().map { DialogueTurn(it.speaker, it.es, it.ar) }

    override fun comprehension(lessonId: String): Comprehension? = byId[lessonId]?.comprehension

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
                id = "audio-${v.id}", filename = PLACEHOLDER_FILE,
                spanishText = v.spanish, languageTag = "es", accent = ACCENT,
                voiceId = VOICE_ID, source = "PLACEHOLDER",
                durationMs = 400, format = "mp3",
                contentVersion = seed.lesson.contentVersion,
                checksum = "placeholder", reviewStatus = "PLACEHOLDER_UNREVIEWED",
            )
        }
    }

    override fun exercises(): List<ExerciseEntity> = seeds.flatMap { seed ->
        val list = mutableListOf<ExerciseEntity>()
        var order = 0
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
            val options = (distractors + v.arabic).sorted()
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
            if (index < 3) {
                list += ExerciseEntity(
                    id = "${v.id}-recall", lessonId = seed.lesson.id, itemId = v.id,
                    exerciseType = ExerciseTypes.RECALL, sortOrder = order++,
                    promptAr = "اكتبها بالإسباني: ${v.arabic}", spanishPrompt = "",
                    expectedAnswer = v.spanish,
                    acceptedAnswers = v.spanish.replace("á", "a").replace("í", "i")
                        .replace("ó", "o").replace("¿", "").replace("?", ""),
                    options = "",
                    explanationAr = "الصح هو ${v.spanish}. ${v.note}",
                    audioAssetId = "audio-${v.id}",
                )
            }
        }
        val first = seed.vocab.firstOrNull()
        if (first != null) {
            list += ExerciseEntity(
                id = "${seed.lesson.id}-production", lessonId = seed.lesson.id,
                itemId = first.id, exerciseType = ExerciseTypes.PRODUCTION,
                sortOrder = order++, promptAr = seed.productionPromptAr,
                spanishPrompt = "", expectedAnswer = seed.productionAnswer,
                acceptedAnswers = seed.productionAccepted.joinToString("|"),
                options = "", explanationAr = seed.productionExplanationAr,
                audioAssetId = "audio-${first.id}",
            )
            list += ExerciseEntity(
                id = "${seed.lesson.id}-speaking", lessonId = seed.lesson.id,
                itemId = first.id, exerciseType = ExerciseTypes.SPEAKING,
                sortOrder = order, promptAr = "قولها بصوت عالي، وبعدين قيّم نفسك",
                spanishPrompt = first.exampleEs, expectedAnswer = first.exampleEs,
                acceptedAnswers = "", options = "",
                explanationAr = first.exampleAr,
                audioAssetId = "audio-${first.id}",
            )
        }
        list
    }

    private fun parseAll(): List<LessonSeed> {
        val files = context.assets.list(COURSE_DIR)?.filter { it.endsWith(".json") }?.sorted()
            ?: emptyList()
        return files.flatMap { parseFile("$COURSE_DIR/$it") }
    }

    private fun parseFile(path: String): List<LessonSeed> {
        val raw = context.assets.open(path).bufferedReader().use { it.readText() }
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
        val lesson = LessonEntity(
            id = id, level = level,
            unitIndex = obj.optInt("unit", 1), lessonIndex = obj.optInt("index", 1),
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
        const val PLACEHOLDER_FILE = "placeholder-tone"
        const val ACCENT = "es-419"
        const val VOICE_ID = "achird-calm-male-pending"
    }
}
