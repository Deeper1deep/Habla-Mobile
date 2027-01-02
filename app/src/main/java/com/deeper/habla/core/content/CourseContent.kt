package com.deeper.habla.core.content

import com.deeper.habla.core.database.AudioAssetEntity
import com.deeper.habla.core.database.ContentItemEntity
import com.deeper.habla.core.database.ExerciseEntity
import com.deeper.habla.core.database.LessonEntity

object ExerciseTypes {
    const val INTRO = "INTRO"
    const val RECOGNITION = "RECOGNITION"
    const val LISTENING = "LISTENING"
    const val RECALL = "RECALL"
    const val PRODUCTION = "PRODUCTION"
    const val SPEAKING = "SPEAKING"
    const val REVIEW = "REVIEW"
    const val READER = "READER"
}

private data class Vocab(
    val id: String,
    val spanish: String,
    val arabic: String,
    val hint: String,
    val exampleEs: String,
    val exampleAr: String,
    val note: String,
)

private data class LessonSeed(
    val lesson: LessonEntity,
    val vocab: List<Vocab>,
    val productionPromptAr: String,
    val productionAnswer: String,
    val productionAccepted: List<String>,
    val productionExplanationAr: String,
)

/**
 * Authored course content, lessons 1-2 (brief section 8.3).
 * Audio assets are neutral placeholders: real recordings in the owner's
 * chosen voice (calm male, Latin American Spanish) are a later milestone
 * and must pass human review before being treated as correct.
 */
object CourseContent : CourseSource {
    const val CONTENT_VERSION = 1

    override val contentVersion: Int get() = CONTENT_VERSION
    const val PLACEHOLDER_FILE = "placeholder-tone"
    const val ACCENT = "es-419"
    const val VOICE_ID = "achird-calm-male-pending"

    private val lesson1 = LessonSeed(
        lesson = LessonEntity(
            id = "a1-u1-l1", level = "A1", unitIndex = 1, lessonIndex = 1,
            titleAr = "التحيات",
            objectiveAr = "تفهم وتستخدم التحيات الأساسية",
            grammarNoteAr = "في الإسباني علامة الاستفهام والتعجب بتتكتب في أول الجملة وآخرها، زي ¿Qué tal? و ¡Hola!",
            estimatedMinutes = 10, contentVersion = CONTENT_VERSION,
        ),
        vocab = listOf(
            Vocab("l1-hola", "hola", "أهلاً", "أولا", "¡Hola! ¿Qué tal?", "أهلاً! عامل إيه؟", "تحية عامة تنفع في أي وقت"),
            Vocab("l1-buenos-dias", "buenos días", "صباح الخير", "بوينوس دياس", "Buenos días, señora.", "صباح الخير يا مدام.", "بتتقال الصبح لحد الضهر تقريبًا"),
            Vocab("l1-adios", "adiós", "مع السلامة", "أديوس", "Adiós, hasta mañana.", "مع السلامة، أشوفك بكرة.", "للوداع"),
            Vocab("l1-gracias", "gracias", "شكرًا", "غراسياس", "Muchas gracias.", "شكرًا جدًا.", "كلمة الشكر الأساسية"),
            Vocab("l1-por-favor", "por favor", "من فضلك", "بور فابور", "Agua, por favor.", "مية، من فضلك.", "بتخلي أي طلب ألطف"),
        ),
        productionPromptAr = "اكتب تحية الصبح بالإسباني",
        productionAnswer = "buenos días",
        productionAccepted = listOf("buenos dias"),
        productionExplanationAr = "تحية الصبح هي buenos días، وكلمة días عليها علامة على حرف i",
    )

    private val lesson2 = LessonSeed(
        lesson = LessonEntity(
            id = "a1-u1-l2", level = "A1", unitIndex = 1, lessonIndex = 2,
            titleAr = "تعريف النفس",
            objectiveAr = "تقول اسمك وتسأل عن اسم اللي قدامك",
            grammarNoteAr = "تركيبة Me llamo + الاسم معناها اسمي كذا، والإسباني غالبًا بيحذف الضمير لأن الفعل نفسه بيبين الفاعل",
            estimatedMinutes = 10, contentVersion = CONTENT_VERSION,
        ),
        vocab = listOf(
            Vocab("l2-me-llamo", "me llamo", "اسمي", "مي يامو", "Me llamo Ahmed.", "اسمي أحمد.", "بتتقال قبل اسمك على طول"),
            Vocab("l2-nombre", "el nombre", "الاسم", "إل نومبري", "¿Cuál es tu nombre?", "إيه اسمك؟", "كلمة مذكرة، عشان كده el nombre"),
            Vocab("l2-como", "¿cómo?", "إزاي؟", "كومو", "¿Cómo te llamas?", "اسمك إيه؟", "أداة سؤال، وعليها علامة على حرف o"),
            Vocab("l2-mucho-gusto", "mucho gusto", "تشرفت بمعرفتك", "موتشو غوستو", "Mucho gusto, Ana.", "تشرفت بمعرفتك يا آنا.", "بتتقال أول ما تتعرف على حد"),
            Vocab("l2-soy", "soy", "أنا", "سوي", "Soy de Egipto.", "أنا من مصر.", "صيغة فعل ser مع الضمير yo"),
        ),
        productionPromptAr = "اكتب بالإسباني: اسمي أحمد",
        productionAnswer = "me llamo ahmed",
        productionAccepted = listOf("yo me llamo ahmed"),
        productionExplanationAr = "بنقول Me llamo وبعدها الاسم على طول، من غير ما نحتاج ضمير",
    )

    private val seeds = listOf(lesson1, lesson2)

    override fun lessons(): List<LessonEntity> = seeds.map { it.lesson }

    override fun items(): List<ContentItemEntity> = seeds.flatMap { seed ->
        seed.vocab.map { v ->
            ContentItemEntity(
                id = v.id, lessonId = seed.lesson.id, itemType = "VOCABULARY",
                spanishText = v.spanish, arabicMeaning = v.arabic,
                pronunciationHintAr = v.hint, exampleSpanish = v.exampleEs,
                exampleArabic = v.exampleAr, notesAr = v.note,
                contentVersion = CONTENT_VERSION, status = "PUBLISHED",
            )
        }
    }

    override fun audioAssets(): List<AudioAssetEntity> = seeds.flatMap { seed ->
        seed.vocab.map { v ->
            AudioAssetEntity(
                id = "audio-${v.id}", filename = PLACEHOLDER_FILE,
                spanishText = v.spanish, languageTag = "es", accent = ACCENT,
                voiceId = VOICE_ID, source = "PLACEHOLDER",
                durationMs = 400, format = "mp3", contentVersion = CONTENT_VERSION,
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
            val distractors = seed.vocab.filter { it.id != v.id }
                .map { it.arabic }.take(3)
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
        val first = seed.vocab.first()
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
        list
    }
}
