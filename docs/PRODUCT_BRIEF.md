# Spanish Learning App — Product & Engineering Brief

_Written by ChatGPT in the تطبيقات project on 31 December 2026 for an offline-first Android Spanish course aimed at one Egyptian Arabic-speaking beginner. It is written to be read by the engineer alone, together with the mandatory `AI_SOFTWARE_DEVELOPMENT_STANDARD_EN.md` in the project root._

---

PART 1 OF 3 Product specification

Project: Offline-first Spanish learning for an Egyptian Arabic speaker
Platform: Android
Technology: Kotlin, Jetpack Compose
Audience: One adult beginner, learning independently
Daily target: 10 minutes
Connectivity: Fully offline; optional free connectivity only
Commercial constraints: No subscriptions, paid APIs, advertising, analytics, accounts, or backend.

1. Product frame
1.1 Product definition

Build a personal Spanish-learning application that takes one Egyptian Arabic-speaking beginner from zero Spanish knowledge towards practical B1-level Spanish through short, structured daily lessons.

The application is not a dictionary, phrasebook, translation wrapper, or collection of vocabulary flashcards.

It is a structured language course with:

A defined curriculum from A1 through B1.

Arabic explanations and translations.

Spanish listening exercises.

Vocabulary acquisition and spaced repetition.

Grammar instruction with practical examples.

Reading and listening comprehension.

Guided writing and speaking practice.

Measurable assessments.

Offline audio and learning content.

Persistent local learning progress.

All essential learning materials must be included in the APK.

One-sentence promise:

Learn practical Spanish from zero through ten minutes of structured daily practice, with explanations in Egyptian Arabic and everything essential available offline.

1.2 Target learner

The product is designed around these constraints:


| Attribute | Requirement |
|---|---|
| Native language | Egyptian Arabic |
| Spanish level | Absolute beginner, A0 |
| English proficiency | Must not be required |
| Available device | One Android phone |
| Computer access | None assumed |
| Internet | Weak or unavailable |
| Daily study time | 10 minutes |
| Budget | Zero |
| Learning environment | Independent, without a teacher |


All instructions, grammar explanations, exercise instructions, and error feedback must be understandable without English.

Spanish remains the target language. Egyptian Arabic is the teaching language.

Use clear, natural Egyptian Arabic rather than formal Arabic where appropriate.

For example:

Formal: اختر الإجابة الصحيحة.

Preferred: اختار الإجابة الصح.

Use Arabic for explanations, but do not translate every Spanish sentence immediately. The learner must gradually become comfortable understanding Spanish without depending on Arabic.

1.3 What professional means

Professional does not mean having many screens, animations, badges, or features.

For this application, professional means the following measurable characteristics:


| Area | Requirement |
|---|---|
| Learning structure | Defined A1–B1 curriculum |
| Daily workload | Approximately 10 minutes |
| Offline support | 100% of essential content |
| Progress tracking | Based on demonstrated ability |
| Audio | Available without internet |
| Grammar | Introduced in a deliberate sequence |
| Vocabulary | Scheduled for repeated retrieval |
| Exercise quality | Recognition, recall, production |
| Error handling | Specific correction and retry |
| Reliability | Progress survives application restarts |
| Accessibility | Readable Arabic and Spanish text |
| Performance | No unnecessary network dependency |


The application must not require the learner to configure complicated study settings before beginning.

The home screen should immediately communicate:

What level the learner is working on.

What today's lesson contains.

How long it should take.

What remains to review.

1.4 Product principles

These principles take priority when implementation decisions conflict.

1. Honest progress

Do not report a word as mastered simply because the learner selected its correct translation once.

Distinguish between:

Introduced: the learner has seen it.

Learning: the learner has practised it.

Developing: the learner has recalled it correctly more than once.

Established: the learner has demonstrated successful recall across spaced reviews.

2. No gamified padding

No artificial activities designed solely to increase screen time.

Points, coins, meaningless rewards, and unnecessary animations are excluded.

3. No streak guilt

Do not punish missed days.

No lost levels, broken streak warnings, negative messages, or artificial deadlines.

Missing a week should simply result in a sensible review queue.

4. No fake fluency

Completing a unit does not prove CEFR proficiency.

The application must distinguish curriculum completion from demonstrated language ability.

5. Offline-first

No lesson may depend on downloading content.

Internet access must never be necessary to start, finish, or review a lesson.

6. Learning before decoration

Prioritize good examples, correct audio, retrieval practice, and clear explanations over visual effects.

7. Small daily consistency

A ten-minute session must be useful on its own. It must not feel like an incomplete fragment of a much longer lesson.

2. Learning model
2.1 Learning methodology

Use a combination of:

Comprehensible input.

Spaced repetition.

Active recall.

Retrieval practice.

Interleaved practice.

Listening before reading.

Gradual sentence production.

The learner should repeatedly move through this sequence:

1. Understand

Hear and understand a new Spanish expression.

2. Recognize

Identify its meaning when presented with choices.

3. Recall

Produce the Spanish expression without seeing it.

4. Use

Apply it in a new sentence or practical situation.

5. Retain

Review it later using spaced repetition.

Each new vocabulary item should eventually pass through all five stages.

2.2 Introducing new material

Each daily session introduces:

5 new vocabulary items.

1 useful sentence pattern.

1 small grammar concept, when appropriate.

Do not introduce a new grammar concept every day if it would overload the learner. Some lessons should reinforce existing grammar.

Five vocabulary items is the normal maximum, not a mandatory minimum.

New material must be selected based on the curriculum sequence and the learner's existing review workload.

Vocabulary introduction format

Every vocabulary item should contain:

Spanish word or expression.

Egyptian Arabic meaning.

Audio pronunciation.

One contextual Spanish example.

Egyptian Arabic translation of the example.

Optional grammatical information.

Example:


| Field | Example |
|---|---|
| Spanish | Agua |
| Arabic | مية |
| Pronunciation guide | آغوا |
| Example | Quiero agua. |
| Meaning | أنا عايز مية. |
| Category | Noun |


For nouns, include the article whenever appropriate.

Teach el libro and la casa, not just libro and casa.

This helps establish grammatical gender from the beginning.

For pronunciation, use natural Spanish recordings or bundled speech assets rather than treating Arabic transliteration as an accurate pronunciation system.

Arabic phonetic hints are supplementary only.

2.3 Practice types

The application must support three distinct learning operations.

A. Recognition

The learner sees or hears Spanish and identifies its meaning.

Examples:

Spanish word → choose Arabic meaning.

Spanish audio → choose the matching word.

Spanish sentence → choose the correct interpretation.

Recognition is important for initial understanding but does not establish independent speaking ability.

B. Recall

The learner receives an Arabic prompt and must retrieve the Spanish expression.

Examples:

أنا عايز مية → Quiero agua.

صباح الخير → Buenos días.

Allow multiple accepted answers where Spanish naturally permits alternatives.

C. Production

The learner constructs or speaks a Spanish expression.

Examples:

Arrange words into a sentence.

Complete a missing verb.

Type a short Spanish answer.

Read an expression aloud.

Answer a simple question using Spanish.

Do not make production entirely multiple-choice.

A correct answer obtained through guessing must not be counted as independent recall.

2.4 Listening before reading

Listening must be introduced from the first lesson.

The learner should hear a Spanish expression before seeing its written form whenever the exercise is intended to teach listening.

Recommended sequence:

Play Spanish audio.

Allow the learner to select or identify the meaning.

Display the Spanish text.

Display the Egyptian Arabic explanation.

Replay the audio.

Ask the learner to recognize it in a different context.

This prevents the application from becoming a reading-only course.

Do not hide text permanently. The purpose is to develop an association between Spanish sounds and meaning.

Audio requirements

Spanish pronunciation must be recorded or generated before release.

Audio must be bundled locally.

Standardize the primary course accent to broadly understandable European Spanish or Latin American Spanish; choose one and use it consistently.

Explain major differences when they become relevant.

Do not silently mix accents within a single lesson.

Provide replay controls.

Audio must not require an internet connection.

For the first release, use prerecorded audio assets.

Android TextToSpeech may be offered as an optional fallback, but it is not a guaranteed offline resource. Voice availability and quality depend on the installed engine and language data.

The course must not depend on it.

2.5 New versus review material

A normal ten-minute session should contain approximately:


| Activity | Quantity |
|---|---|
| Due vocabulary reviews | 8–12 |
| New vocabulary | 5 |
| Grammar reinforcement | 1 concept |
| Listening exercises | 2–3 |
| Sentence construction | 2 |
| Active recall exercises | 3–5 |
| Production exercise | 1–2 |


Some exercises can combine multiple objectives.

For example, an audio sentence followed by a sentence-completion question can count as both listening and production practice.

The application should avoid displaying ten nearly identical exercises in a row.

Interleaving

Mix old and new material.

For example:

One new word.

Two previously learned words.

One listening question.

Another new word.

One sentence using older grammar.

One recall exercise.

Avoid completing all vocabulary reviews before doing any other activity.

Interleaving forces the learner to identify what knowledge is needed rather than simply repeating the same operation.

2.6 Handling errors

An incorrect answer must provide useful feedback.

Required behaviour:

Identify that the answer is incorrect.

Show the correct answer.

Explain the mistake briefly in Egyptian Arabic.

Play the correct Spanish audio when relevant.

Allow one retry.

Record the original mistake for scheduling and progress.

Do not immediately mark an item as mastered after the retry.

The retry demonstrates correction, not long-term retention.

For grammar mistakes, identify the underlying rule.

Example:

Learner writes:

Yo es estudiante.

Correction:

Yo soy estudiante.

Explanation:

مع الضمير Yo بنستخدم soy، مش es. الفعل Ser بيتغير حسب الضمير.

Do not overload the learner with an entire grammar chapter after one mistake.

2.7 Spaced repetition algorithm
Selected algorithm: Simplified SM-2

Use a simplified SM-2 scheduler rather than implementing full FSRS.

Reasons:

Straightforward to implement locally.

Deterministic and testable.

No server or machine-learning dependency.

Easy to explain to the owner.

Appropriate for a single-user application.

Allows predictable review queues.

FSRS is a more sophisticated alternative, but its additional scheduling complexity is not necessary for the initial product.

Per-item stored state

Every vocabulary or sentence item should maintain:


| Field | Purpose |
|---|---|
| itemId | Stable content identifier |
| repetitions | Successful review count |
| intervalDays | Current review interval |
| easeFactor | Difficulty adjustment |
| dueAt | Next review timestamp |
| lapses | Number of failed reviews |
| lastReviewedAt | Previous review |
| learningState | New, learning, established |
| lastResult | Correct, incorrect, skipped |


All timestamps and progress are stored locally.

Initial scheduling

A new item enters the learning state.

Its initial schedule:


| Event | Next review |
|---|---|
| First successful recall | 10 minutes |
| Second successful recall | 1 day |
| Third successful recall | 3 days |
| Fourth successful recall | 6 days |
| Fifth successful recall | 12 days |


These are learning steps followed by a simplified SM-2 progression.

After entering the established state, use the SM-2 interval calculation.

Ease factor

Initial ease factor:

2.5

Minimum:

1.3

Maximum:

3.0

Use four learner ratings:


| Rating | Meaning | Effect |
|---|---|---|
| Again | Wrong or unable to recall | Reset learning |
| Hard | Correct but required significant effort | Small interval increase |
| Good | Correct with normal effort | Standard interval increase |
| Easy | Immediate, confident recall | Larger interval increase |


Suggested ease adjustments:


| Rating | Ease adjustment |
|---|---|
| Again | -0.20 |
| Hard | -0.15 |
| Good | 0 |
| Easy | +0.15 |


For established items:

Hard: next interval = previous interval × 1.2.

Good: next interval = previous interval × ease factor.

Easy: next interval = previous interval × ease factor × 1.3.

Round to whole days.

Minimum established interval: 1 day.

Maximum interval: 180 days.

Lapses and wrong answers

When an established item is answered incorrectly:

Increment lapses.

Reduce ease factor by 0.20.

Set its state to learning.

Schedule a retry after 10 minutes.

On successful recall, schedule the next review for one day.

Continue the learning steps before returning to the established schedule.

A failed answer must never increase the interval.

A skipped answer is not an incorrect answer. It remains due and does not receive a new interval.

For multiple-choice exercises, a correct answer should count as recognition, not necessarily successful recall.

The scheduler should receive a learning-quality rating based on the exercise type.

2.8 Review queue after missed days

The application must never punish the learner for missing days.

Assume the learner has missed three days and returns with:

18 due vocabulary items.

4 due sentence patterns.

5 new vocabulary items scheduled by the curriculum.

Do not attempt to complete all 27 items in one session.

Instead:


| Priority | Activity | Daily limit |
|---|---|---|
| 1 | Overdue items | 8 |
| 2 | Weak items from recent mistakes | 2 |
| 3 | Due sentence patterns | 1 |
| 4 | New vocabulary | 0–3 |


The number of new items decreases automatically when the review queue grows.

The application should prioritize the oldest overdue items, while reserving some capacity for items the learner has repeatedly failed.

Do not allow the overdue queue to expand into an impossible daily assignment.

Queue limits

For the ten-minute session:

Maximum 12 scheduled review items.

Maximum 5 new vocabulary items.

Maximum 2 production exercises.

Maximum 10 minutes of planned content.

If the learner has more overdue items than can be handled, keep the remainder due for future sessions.

Do not reset the schedule or discard overdue items.

The home screen should say something neutral, such as:

"عندك مراجعة متراكمة، هنراجع جزء منها النهارده."

Never say the learner has failed or fallen behind.

2.9 Learning progress and mastery

A word is not mastered because it has appeared in a lesson.

Use these criteria for an established vocabulary item:

At least three successful retrievals.

Successful recall without multiple-choice assistance.

Successful recall on at least two separate days.

No unresolved recent lapse.

Keep recognition and production proficiency separate.

For example, a learner may recognize comer but still struggle to produce it in a sentence.

The application must represent that distinction.

3. Learning path: A1 to B1
3.1 Overall curriculum structure

Build the course as three CEFR-aligned levels.

A1 — Beginner

Foundation
24 units

Basic communication and familiar situations.

A2 — Elementary

Expansion
24 units

Everyday conversations and simple connected descriptions.

B1 — Intermediate

Independent use
24 units

Handling familiar situations and expressing opinions with connected language.

Total curriculum:

72 units.

5 lessons per unit.

360 lessons.

5 vocabulary items per normal lesson.

Approximately 1,800 initial vocabulary teaching slots, with duplicates and inflections tracked separately.

A lesson is a learning-content module, not necessarily a complete ten-minute session.

A unit should take approximately one to two weeks depending on review performance.

Do not force a unit completion deadline.

3.2 A1 — Beginner

24 units, 120 lessons.

Learning outcome

At the end of A1, the learner should be able to:

Introduce himself.

Give basic personal information.

Understand familiar expressions.

Ask and answer simple questions.

Order food and drinks.

Discuss family and daily activities.

Describe simple places and objects.

Understand slow, clear speech about familiar subjects.

Read short, simple messages.

Example expected production:

Hola, me llamo Ahmed. Soy de Egipto. Vivo en El Cairo. Estoy aprendiendo español.

The learner should understand the basic structure of the sentence rather than simply memorize it.

Vocabulary coverage

Target approximately 600 distinct lexical items.


| Topic | Approximate items |
|---|---|
| Greetings and introductions | 50 |
| Numbers, dates, time | 60 |
| Family and people | 55 |
| Food and drinks | 65 |
| Home and objects | 60 |
| Daily routines | 70 |
| Places and directions | 65 |
| Common verbs | 85 |
| Adjectives and descriptions | 50 |
| Basic expressions | 40 |
| Total | 600 |


These numbers refer to distinct teachable vocabulary items, not every grammatical inflection.

Grammar sequence

| Order | Grammar | Reason |
|---|---|---|
| 1 | Subject pronouns | Establish sentence subjects |
| 2 | Ser | Identity and basic descriptions |
| 3 | Articles and noun gender | Build correct noun phrases |
| 4 | Singular and plural | Describe people and things |
| 5 | Present tense regular verbs | Express basic actions |
| 6 | Tener and common irregular verbs | Personal information and needs |
| 7 | Estar | Locations and temporary states |
| 8 | Basic adjectives | Describe objects and people |
| 9 | Negation and questions | Create meaningful exchanges |
| 10 | Gustar | Express preferences |
| 11 | Basic prepositions | Explain locations and relationships |
| 12 | Ir a + infinitive | Express near-future intentions |


Introduce irregular verbs through useful examples, not large conjugation tables.

Skill weighting

A1 learning-time allocation.

Listening
Reading
Speaking
Writing
Listening: 35
Speaking: 25
Reading: 25
Writing: 15

Listening and speaking receive priority because the learner starts without an established Spanish sound system.

3.3 A2 — Elementary

24 units, 120 lessons.

Learning outcome

At the end of A2, the learner should be able to:

Handle common everyday interactions.

Talk about past experiences in simple language.

Describe plans and intentions.

Understand short conversations about familiar topics.

Explain basic needs and preferences.

Write simple connected paragraphs.

Describe people, places, and routines in more detail.

Understand common everyday announcements and messages.

Example expected production:

Ayer fui al mercado con mi familia. Compramos comida y después volvimos a casa.

The learner should begin connecting sentences rather than producing isolated expressions.

Vocabulary coverage

Target approximately 1,000 additional distinct lexical items.


| Topic | Approximate items |
|---|---|
| Shopping and services | 100 |
| Travel and transport | 100 |
| Health and body | 90 |
| Work and education | 100 |
| Weather and environment | 70 |
| Leisure and hobbies | 100 |
| Social relationships | 90 |
| Common actions and irregular verbs | 150 |
| Descriptive language | 100 |
| Connectors and everyday expressions | 100 |
| Total | 1,000 |


Cumulative target: approximately 1,600 items.

Grammar sequence

| Order | Grammar |
|---|---|
| 1 | Present tense consolidation |
| 2 | Reflexive verbs |
| 3 | Stem-changing verbs |
| 4 | Direct object pronouns |
| 5 | Indirect object pronouns |
| 6 | Preterite tense |
| 7 | Imperfect tense introduction |
| 8 | Preterite versus imperfect |
| 9 | Future with ir a |
| 10 | Comparatives and superlatives |
| 11 | Common modal constructions |
| 12 | Basic commands |
| 13 | Expanded connectors |
| 14 | More complex questions and negatives |


The preterite should be introduced before a detailed treatment of the imperfect.

The learner needs to communicate completed past events before learning how to contrast background and habitual past actions.

Skill weighting

A2 learning-time allocation.

Listening
Reading
Speaking
Writing
Listening: 30
Speaking: 30
Reading: 22
Writing: 18

Speaking and listening remain central, while reading and writing receive more attention than in A1.

3.4 B1 — Intermediate

24 units, 120 lessons.

Learning outcome

At the end of B1, the learner should be able to:

Understand the main points of clear speech about familiar subjects.

Participate in conversations about everyday life.

Describe experiences and events.

Explain plans and opinions.

Give reasons for preferences.

Describe problems and possible solutions.

Write connected text about familiar topics.

Handle many common situations while travelling.

Follow simple explanations and discussions.

Example expected production:

Me gusta aprender español porque quiero comunicarme con más personas. Al principio era difícil entender las conversaciones, pero ahora puedo comprender muchas frases.

This demonstrates connected language, past and present references, and a basic explanation of an opinion.

Vocabulary coverage

Target approximately 1,400 additional distinct lexical items.


| Topic | Approximate items |
|---|---|
| Opinions and arguments | 150 |
| Society and everyday issues | 150 |
| Work and professional life | 150 |
| Culture and media | 150 |
| Travel and experiences | 130 |
| Emotions and relationships | 130 |
| Health and lifestyle | 120 |
| Abstract and descriptive language | 150 |
| Connectors and discourse expressions | 120 |
| Common phrasal expressions and collocations | 200 |
| Total | 1,400 |


Cumulative target: approximately 3,000 distinct lexical items.

This is a curriculum target, not a claim that knowing 3,000 words automatically establishes B1 proficiency.

Grammar sequence

| Order | Grammar |
|---|---|
| 1 | Present-tense consolidation |
| 2 | Preterite and imperfect mastery |
| 3 | Future simple |
| 4 | Conditional introduction |
| 5 | Present perfect |
| 6 | Imperative forms |
| 7 | Expanded object pronouns |
| 8 | Relative pronouns |
| 9 | Subordinate clauses |
| 10 | Basic present subjunctive |
| 11 | Opinion and recommendation structures |
| 12 | Cause, consequence and contrast |
| 13 | Common conditional constructions |
| 14 | Complex sentence formation |


Do not teach the subjunctive as an abstract conjugation table.

Introduce it through practical structures such as expressing wishes, recommendations, and uncertainty.

Skill weighting

B1 learning-time allocation.

Listening
Reading
Speaking
Writing
Listening: 30
Speaking: 30
Reading: 20
Writing: 20

At B1, the learner should be able to use all four skills with reasonable independence.

3.5 What B1 means for this learner

B1 means the learner can use Spanish independently in many familiar, practical situations.

For this particular learner, the target is:

Have a basic conversation with a Spanish speaker.

Explain who he is and what he does.

Talk about his day, past experiences, and future plans.

Ask for clarification.

Understand clear everyday conversations.

Express simple opinions and explain why.

Read ordinary messages and straightforward texts.

Write understandable connected paragraphs.

B1 does not mean:

Native-like pronunciation.

Perfect grammar.

Understanding every Spanish accent.

Understanding fast conversations between native speakers.

Understanding every movie without subtitles.

Professional translation ability.

Academic-level Spanish.

Guaranteed success in a formal CEFR examination.

Important implementation distinction: The application can report that the learner completed the B1 curriculum. It must not automatically claim certified B1 proficiency.

A B1-level assessment should separately test listening, speaking, reading, and writing.

The assessment should identify areas of weakness rather than generating one misleading overall score.

4. Single daily session
4.1 Session objective

The default session lasts ten minutes.

Its purpose is to:

Retrieve previously learned material.

Introduce a small amount of new Spanish.

Practise comprehension.

Produce Spanish independently.

Record learning results.

The session must not become longer simply because the learner has missed previous days.

4.2 Ten-minute anatomy

Daily learning session

10:00

00:00–01:30 — Review

1:30

4–5 due vocabulary items and one quick recall exercise.

01:30–03:30 — New vocabulary

2:00

Introduce 3–5 words with Spanish audio and Arabic explanations.

03:30–05:00 — Listening

1:30

2–3 short listening and comprehension exercises.

05:00–07:00 — Grammar

2:00

One short explanation and 2 practical exercises.

07:00–09:00 — Production

2:00

Build sentences, recall vocabulary, and speak aloud.

09:00–10:00 — Final review

1:00

Review mistakes, save progress, and show the session result.

4.3 Exercise inventory

A typical session should include:


| Exercise | Quantity |
|---|---|
| Vocabulary recognition | 3 |
| Active recall | 3 |
| New vocabulary introduction | 3–5 items |
| Listening comprehension | 2 |
| Grammar exercises | 2 |
| Sentence construction | 1 |
| Speaking practice | 1 |
| Final correction/review | 1 |


These quantities are targets, not an obligation to display every exercise if the session is running over time.

The session controller should prioritize completing useful learning activities within the ten-minute budget.

4.4 When audio plays

Audio is used in three situations:

New vocabulary

Play the Spanish word or phrase before revealing its written form in listening-first exercises.

Listening exercises

Play a complete Spanish expression or sentence.

Allow one replay by default, with a manual replay button.

Production

Play the correct answer after the learner has attempted it.

Audio should not automatically play over another audio clip.

Use clear playback controls and allow the learner to pause or replay.

4.5 When the learner speaks

Speaking begins early in the course.

At A1, speaking practice consists of:

Repeating individual words.

Repeating short expressions.

Reading simple sentences aloud.

Answering simple questions verbally.

Producing short sentences independently.

At A2, introduce more sentence-level answers.

At B1, introduce short connected responses and descriptions.

Android speech recognition limitation

Android speech recognition is not guaranteed to work offline.

The application must not assume that SpeechRecognizer or an installed recognition service provides offline Spanish recognition.

Therefore:

Speaking practice must work without speech recognition.

The learner can record or repeat speech without automatic scoring.

If local speech recognition is available on the device, it may be offered as an optional feature.

If recognition requires network access, it must not be silently activated.

Do not report pronunciation as correct merely because the learner pressed a completion button.

The offline baseline should use self-practice, model audio, and optional voice recording.

Voice recording must remain local and be deletable by the learner.

4.6 Session completion

At the end of the ten minutes, show a concise results screen.

Example:

خلصت جلسة النهارده

10:00

وقت التعلّم

5

كلمات جديدة

10

مراجعات

2

أخطاء اتصححت

3

جمل اتدربت عليها

محتاج تراجع تاني:

كلمة لم تثبت بعد.

استخدام فعل Ser.

جملة تحتاج تدريب إضافي.

التقدم محفوظ على الجهاز.

The numbers above are illustrative.

The real screen must use actual recorded results.

Do not report a percentage as a measure of fluency.

4.7 Shortest useful session: two minutes

The application must support a meaningful two-minute session.

This is for days when the learner has very little time.

Recommended structure:


| Time | Activity |
|---|---|
| 0:00–0:30 | Review 2 due items |
| 0:30–1:00 | Listen to 1 Spanish expression |
| 1:00–1:30 | Recall 1 word |
| 1:30–2:00 | Produce 1 short expression |


The two-minute session should prioritize review over introducing new material.

It counts as a completed practice session, but it does not count as completing a full curriculum lesson.

The application must not falsely represent two minutes of review as equivalent to ten minutes of full instruction.

4.8 Stopping halfway

The learner may close the application at any time.

Progress must be saved incrementally, not only when the session finishes.

Required behaviour:

Save every answered exercise.

Save successful and failed review attempts.

Save new vocabulary exposure.

Preserve the current session position.

Do not mark unattempted exercises as completed.

Do not penalize the learner for leaving.

Resume unfinished work on the next visit.

If the learner exits after four minutes, the application should resume from the next unfinished activity or offer to continue the incomplete session.

The review scheduler must not treat an abandoned exercise as a wrong answer.

A partially completed session must remain distinguishable from a completed session.

---

PART 2 OF 3 Product, interface & content specification

5. Listening and pronunciation
5.1 Audio architecture

Audio is a core learning dependency, not an optional decoration.

The application must provide Spanish listening exercises with zero internet connectivity, including on a device that has never downloaded a Spanish voice pack.

There are two possible audio sources:

Prerecorded or synthesized audio bundled with the application.

Android TextToSpeech using an installed Spanish voice.

The first is the required baseline. The second is an optional fallback.

Option A: Bundled audio

Use prerecorded human Spanish recordings for the course's vocabulary, example sentences, dialogues, and listening exercises.

Alternatively, audio can be synthesized during development using a suitable Spanish TTS engine, reviewed by a fluent Spanish speaker, and packaged as ordinary audio files.

Synthesis happens before the application is built, not on the learner's device.

Advantages:

Guaranteed availability offline.

Consistent pronunciation across devices.

Predictable accent and voice.

No dependency on Android voice installation.

No runtime TTS latency.

No network permission required for playback.

Disadvantages:

Audio increases APK size.

Correcting a recording requires shipping an application update.

Every distinct recorded expression requires an audio asset.

Human review is necessary to catch incorrect pronunciation and unnatural speech.

Requirement: All essential course audio must use this approach.

Option B: Android TextToSpeech

Android provides the TextToSpeech API.

The application can request a Spanish language voice using the platform's available engines.

However, the API does not guarantee that a Spanish voice is installed or available offline.

The following cases must be handled:


| Device state | Required behaviour |
|---|---|
| Spanish offline voice installed | Offer optional TTS playback |
| Spanish voice unavailable | Use bundled audio |
| TTS engine unavailable | Use bundled audio |
| Spanish voice requires network | Do not use it in offline mode |
| No internet and no Spanish voice | Bundled audio remains fully functional |


Do not assume that every Android phone ships with Spanish TTS data.

The application should query the engine's available languages and initialization status before offering TTS.

TTS is supplementary and must not replace the bundled audio library.

APK size comparison

Approximate engineering estimates:


| Audio approach | APK impact | Reliability |
|---|---|---|
| Bundled compressed recordings | 5–15 MB for a compact initial course | High |
| Larger full-course audio library | 20–60 MB | High |
| Android TTS | Near-zero bundled audio cost | Device-dependent |
| Hybrid | 5–15 MB plus optional TTS | High |


These are planning estimates, not guaranteed compression results. Actual size depends on recording duration, encoding, voice quality, and number of clips.

5.2 Audio budget

Set the initial audio budget at 12 MB maximum for the core course, excluding application code and images.

Recommended encoding:

Format: MP3 or AAC.

Bitrate: 48 kbps mono.

Sample rate: 24 kHz or a suitable source rate.

Mono audio.

Normalize loudness across recordings.

Avoid unnecessary silence.

Preserve enough quality for clear consonants and vowel distinctions.

For speech-learning content, mono at 48 kbps is a reasonable size/quality compromise. Do not use extremely low bitrates merely to reduce APK size.

At 48 kbps:

48
,
000
÷
8
=
6
,
000
 bytes/second
48,000÷8=6,000 bytes/second

A 5-second recording occupies approximately 30 KB before container and metadata overhead.

A 10-second recording occupies approximately 60 KB.

A 12 MB budget can therefore accommodate approximately:


| Average clip length | Approximate clip count |
|---|---|
| 3 seconds | 4,000 |
| 5 seconds | 2,400 |
| 8 seconds | 1,500 |
| 10 seconds | 1,200 |
| 15 seconds | 800 |
| 30 seconds | 400 |


These estimates use decimal megabytes and exclude small file overheads.

Recommended initial allocation

12 MB core audio budget

Vocabulary pronunciation

4 MB

Example sentences

3 MB

Dialogues

3 MB

Minimal pairs and listening tests

2 MB

This budget should cover the initial beginner course and the most important pronunciation contrasts.

The full A1–B1 course may need a larger budget. Measure the actual content before deciding the final APK distribution size.

Avoid generating a separate recording for every exercise when an existing clip can be reused safely.

5.3 Can listening be taught with bundled audio only?

Yes.

Listening comprehension does not require live speech generation or server connectivity.

A complete offline listening lesson can contain:

A recorded Spanish expression.

A comprehension question.

A choice of meanings or responses.

A replay option.

A transcript reveal.

An explanation in Egyptian Arabic.

A second recording in a different context.

For example:

Audio: ¿Dónde está la estación?

Question: What is the speaker asking?

The learner selects the correct Arabic meaning.

The application then displays the Spanish sentence and its meaning.

This is sufficient for genuine listening comprehension exercises.

The limitation is content coverage: the author must prepare the recordings in advance. Bundled audio cannot generate arbitrary new conversations.

5.4 Pronunciation practice and assessment

The application must distinguish between hearing a learner, helping a learner practise, and actually assessing pronunciation.

These are different capabilities.

Level 1: Listen and repeat
Fully offline

The learner:

Plays the model audio.

Repeats the expression aloud.

Replays the model.

Compares the two performances by listening.

The application can display instructions and record that the exercise was attempted.

It cannot determine whether the pronunciation is correct simply because the learner pressed a button.

Level 2: Self-assessment
Fully offline

After repeating an expression, the learner chooses:

I could say it.

I needed more practice.

I could not reproduce it.

In Egyptian Arabic:

قدرت أنطقها.

محتاج أتدرب عليها.

لسه صعبة عليا.

Use this information to schedule additional practice.

Self-assessment is useful but is not objective pronunciation scoring.

Level 3: Local recording and comparison
Fully offline

Allow the learner to record their own voice using Android's audio recording capabilities.

Requirements:

Request microphone permission only when the feature is first used.

Record locally.

Play back the learner's recording.

Allow comparison with the model audio.

Allow deletion at any time.

Do not upload recordings.

Do not retain recordings by default after the exercise unless the learner explicitly saves them.

The learner can hear their own pronunciation and identify differences.

The application cannot automatically determine whether those differences are correct without a suitable recognition or pronunciation-analysis system.

Level 4: On-device speech recognition
Optional and device-dependent

Android provides SpeechRecognizer, including an on-device recognition availability check on supported platform versions and services.

Use isOnDeviceRecognitionAvailable() where supported before offering this functionality.

Important limitations:

On-device recognition is not guaranteed across Android devices.

Available languages vary.

Spanish language recognition may not be installed.

Recognition quality varies by manufacturer and service.

Background noise affects recognition.

A beginner's Egyptian Arabic accent may lead to recognition errors.

Correctly recognized words do not necessarily imply correct pronunciation.

If unavailable, hide the feature or display a clear explanation.

Do not repeatedly request a network connection to make speech recognition work.

For a supported device, speech recognition may compare the recognized text against an expected phrase.

It can provide feedback such as:

Recognized correctly.

Some words were not recognized.

Try again more slowly.

It must not claim phonetic accuracy from text recognition alone.

What cannot honestly be assessed

Without a validated pronunciation-analysis engine, the application cannot reliably score:

Individual Spanish phonemes.

Tongue placement.

Vowel accuracy.

Rolling or tapped R quality.

Stress placement in every context.

Intonation accuracy.

Native-like pronunciation.

Overall pronunciation quality as a percentage.

Even successful speech recognition does not establish these qualities.

Hard requirement: Never display a pronunciation score such as 92% unless a real, validated pronunciation-assessment implementation exists and its limitations are documented.

For the first release, use model audio, self-assessment, and local recording.

5.5 Zero-data behaviour

With no mobile data and no Wi-Fi:

All course audio plays.

All listening exercises work.

All lessons remain accessible.

All progress is saved locally.

Recording and playback work where permission is granted.

Review scheduling works.

No network error blocks the learning flow.

No download is required to complete the course.

The application must not show a permanent connectivity warning.

Offline is the normal operating mode, not an error state.

5.6 Optional 5 MB download

The application may eventually offer a completely optional download of up to 5 MB.

It must not be necessary for A1–B1 progression.

A useful application would be a supplementary pack containing:

Additional natural-speed dialogues.

Alternative Spanish speakers.

Regional accent examples.

More minimal-pair listening exercises.

At 48 kbps, 5 MB can hold approximately 13.9 minutes of audio before overhead.

That is approximately:

80 recordings of 10 seconds, or

40 recordings of 20 seconds, or

27 recordings of 30 seconds.

The download must:

Be initiated by the learner.

Explain its size before starting.

Work over mobile data only with explicit consent.

Support cancellation.

Verify file integrity.

Resume safely where supported by the download implementation.

Never overwrite existing course content.

Remain optional.

If no free hosting solution is available, omit the download feature entirely.

Do not build a server dependency just to support a supplementary audio pack.

6. Arabic and Spanish in one interface
6.1 Language architecture

The application has two language roles:


| Role | Language | Direction |
|---|---|---|
| Application interface | Egyptian Arabic | RTL |
| Learning target | Spanish | LTR |


Arabic is the interface language.

Spanish is the learning language.

The two scripts must never be treated as interchangeable visual content.

A Spanish exercise must retain correct left-to-right reading even when displayed inside an Arabic interface.

6.2 Direction isolation

Every mixed-language text element must have an explicit direction.

Do not rely on Android's automatic bidirectional detection for important exercise content.

Use Android's BidiFormatter or equivalent direction-isolation techniques for dynamic mixed-language strings.

For Jetpack Compose:

Use LocalLayoutDirection to control the surrounding interface.

Use explicit TextDirection.ContentOrLtr or TextDirection.ContentOrRtl where appropriate.

Isolate inserted Spanish strings using appropriate Unicode directional isolation or a bidi formatter.

Keep Spanish answer fields LTR.

Keep Arabic instructions RTL.

Never reverse Spanish characters manually.

Example

Incorrect implementation:

ترجم Quiero agua صح

This may render inconsistently depending on punctuation and surrounding text.

Correct implementation:

Arabic instruction and Spanish expression rendered as separate direction-controlled text elements.

Prefer separate Compose components over concatenating both languages into one string.

For example:

Arabic prompt as an RTL text component.

Spanish target as an LTR text component.

Arabic explanation as another RTL component.

This is more predictable and easier to test.

6.3 Where Arabic appears

Arabic should appear in:

Navigation.

Buttons.

Exercise instructions.

Grammar explanations.

Vocabulary meanings.

Error explanations.

Hints.

Session summaries.

Settings.

Accessibility descriptions.

Arabic may appear as a supplementary pronunciation aid during the earliest beginner lessons.

6.4 Where Arabic must not appear

Arabic must not replace Spanish in:

Spanish audio transcripts.

Spanish reading passages.

Spanish example sentences.

Spanish answer targets.

Spanish vocabulary spelling.

Spanish listening transcripts.

A Spanish transcript must show Spanish orthography.

The Arabic translation should appear separately, ideally after the learner has attempted comprehension.

Do not display Arabic translation directly beside every Spanish word in every exercise.

This would encourage word-by-word translation instead of comprehension.

6.5 Transliteration policy

Arabic-script pronunciation hints are useful at the beginning but harmful when they become a permanent dependency.

Use them as a temporary scaffold.

Lessons 1–5

Show:

Spanish spelling.

Arabic meaning.

Short Arabic pronunciation approximation.

Model audio.

Example:

Hola

Meaning: أهلاً

Approximation: أولا

The learner is also shown the actual Latin spelling, but the interface does not assume that they can read it fluently yet.

Lessons 6–10

Reduce the visual prominence of Arabic pronunciation.

Continue showing it only for difficult sounds or words.

Introduce simple sound-letter relationships.

Lessons 11–20

Remove routine Arabic transliterations.

Retain audio and Spanish spelling.

Show a pronunciation hint only when a specific sound requires explanation.

Lessons 21–30

Spanish spelling and audio become the normal presentation.

Arabic transliteration should no longer be displayed for ordinary vocabulary.

After lesson 30

Do not use Arabic transliteration as the primary pronunciation teaching method.

The learner should be reading Spanish directly.

This gradual withdrawal is essential because Arabic letters cannot represent every Spanish sound accurately.

For example, Spanish j and r do not have perfectly equivalent Arabic representations.

Permanent transliteration can create incorrect pronunciation habits.

6.6 Introducing the Latin alphabet

Do not assume that the learner is comfortable reading Latin letters.

Introduce the Spanish alphabet in small groups.

Recommended sequence:


| Lessons | Content |
|---|---|
| 1–2 | Recognize common written forms in familiar words |
| 3–4 | Introduce vowels A, E, I, O, U |
| 5–6 | Connect vowel sounds to audio |
| 7–8 | Introduce common consonants |
| 9–10 | Build basic syllable recognition |
| 11–15 | Introduce common spelling and sound patterns |
| 16–20 | Read short familiar words and sentences |
| 21–30 | Read short paragraphs with familiar vocabulary |


Spanish uses the Latin alphabet, including ñ and accented vowels.

Teach the accented forms as part of normal Spanish spelling rather than treating them as optional decoration.

The first lessons should use audio and clear, large Spanish text.

Do not begin with a long alphabet memorization exercise.

The goal is reading usable Spanish, not passing an alphabet test.

6.7 Digits

Use Arabic-Indic digits in Arabic interface elements where appropriate.

Examples:

الوقت: ١٠ دقائق.

المراجعة: ٥ كلمات.

Use Western digits in Spanish content.

Examples:

Tengo 2 hermanos.

Son las 8.

For a mixed numerical expression, follow the direction of the surrounding language.

Do not convert numbers inside Spanish learning content into Arabic-Indic digits.

The settings may allow Western digits throughout the Arabic shell, but this is optional and must not affect Spanish text.

6.8 Punctuation

Follow each language's conventions.

Spanish:

¿Qué tal?

¡Hola!

¿Dónde está el baño?

Arabic:

إنت اسمك إيه؟

فين المحطة؟

Do not convert Spanish punctuation into Arabic punctuation.

Spanish question and exclamation marks must appear at the beginning and end of the appropriate sentence.

6.9 Capitalisation

Spanish vocabulary must use correct spelling and capitalization.

Examples:

Madrid

España

lunes

enero

hola

Do not capitalize every Spanish vocabulary word as an English-style title.

Preserve accents and diacritics.

Examples:

sí

está

también

español

6.10 Typing Spanish answers with an Arabic keyboard

The learner may have an Arabic keyboard as the default input method.

The application must not assume that the user has a Spanish keyboard installed.

For Spanish production exercises, provide:

A normal Android text input.

A clear explanation that Spanish uses Latin letters.

An optional in-app character assistance row.

Suggested character assistance:

Spanish characters

á
é
í
ó
ú
ñ
ü

Tap a character to insert it into the Spanish answer field.

The actual implementation must make these keys functional.

Do not implement a complete replacement keyboard.

The in-app row is a supplementary character inserter.

Allow Android's normal input method editor to handle the rest.

Answer validation

Support:

Uppercase and lowercase equivalence where appropriate.

Correct Spanish accents.

Alternative valid answers.

Basic punctuation tolerance where punctuation is not being assessed.

Do not silently strip accents from stored answers.

A missing accent can be accepted in early exercises if the exercise tests vocabulary rather than orthography, but it should still be identified when relevant.

For example:

esta and está are not always interchangeable.

The answer checker must distinguish them when the difference changes meaning.

6.11 Font pairing

Use separate typefaces for Arabic and Spanish.

Recommended pairing:

Noto Sans Arabic

Arabic interface and explanations.

Inter

Spanish text and Latin numerals.

Both fonts should be bundled locally to avoid differences between Android devices.

If licensing or file-size considerations require a different font, use a licensed Arabic typeface with good readability and a Latin companion with consistent proportions.

Do not use decorative Arabic calligraphy for learning instructions.

Do not use excessively thin Latin letterforms for Spanish vocabulary.

7. Design system
7.1 Design direction

The application should have its own visual identity.

Use a calm, focused, editorial learning interface.

The visual language should feel like a carefully designed educational tool, not a generic Material sample project.

Design priorities:

Legibility.

Clear language separation.

Strong exercise hierarchy.

Consistent feedback.

Predictable navigation.

Minimal distractions.

Accessibility.

Professional means the same interaction behaves consistently across every lesson and every screen.

It also means errors are communicated clearly, typography is correct in both scripts, and no decorative element interferes with learning.

7.2 Colour palette

Use an independent palette with semantic tokens.

Avoid relying on default Material color generation.

Light theme

| Token | Colour | Purpose |
|---|---|---|
| Background | #F6F5F1 | Main application background |
| Surface | #FFFFFF | Cards and panels |
| Surface elevated | #EEECE5 | Secondary surfaces |
| Primary | #245B52 | Main actions |
| Primary soft | #E2EEE9 | Selected and subtle states |
| Secondary | #B47C45 | Secondary emphasis |
| Text primary | #202724 | Main text |
| Text secondary | #66716B | Supporting text |
| Border | #DDE2DC | Dividers and outlines |
| Success | #24734F | Correct answer |
| Error | #B33B37 | Wrong answer |
| Warning | #A16B21 | Caution |

Dark theme

| Token | Colour | Purpose |
|---|---|---|
| Background | #141A18 | Main background |
| Surface | #1D2622 | Cards |
| Surface elevated | #27332D | Elevated panels |
| Primary | #91C5B1 | Main actions |
| Primary soft | #293F36 | Selected states |
| Secondary | #D2A66F | Secondary emphasis |
| Text primary | #F0F3EF | Main text |
| Text secondary | #A8B4AC | Supporting text |
| Border | #39453F | Dividers |
| Success | #8BD1A8 | Correct answer |
| Error | #F18C86 | Wrong answer |
| Warning | #E6B96C | Caution |


Colours must be implemented as named semantic tokens, not scattered hexadecimal literals.

Accessibility

Maintain at least 4.5:1 contrast for normal text.

Use at least 3:1 for large text and meaningful graphical boundaries where applicable.

Do not communicate correct or incorrect answers using colour alone.

Include icons, labels, or text descriptions.

7.3 Typography

Use Noto Sans Arabic for Arabic and Inter for Spanish.

Recommended scale:


| Role | Arabic size | Spanish size | Weight |
|---|---|---|---|
| Display | 32 sp | 32 sp | Bold |
| Screen title | 26 sp | 26 sp | Semibold |
| Section heading | 21 sp | 21 sp | Semibold |
| Exercise prompt | 20 sp | 22 sp | Medium |
| Vocabulary | 28 sp | 30 sp | Semibold |
| Body | 16 sp | 17 sp | Regular |
| Supporting text | 14 sp | 14 sp | Regular |
| Caption | 12 sp | 12 sp | Medium |
| Button | 15 sp | 15 sp | Semibold |


Arabic and Spanish should not be forced into identical optical sizing.

For example, Spanish vocabulary may need slightly more horizontal space.

Typography rules

Body line height: 1.5.

Heading line height: 1.25.

Avoid long paragraphs in exercise cards.

Limit most instructions to three lines.

Allow user font scaling.

Avoid text clipping at large accessibility settings.

Do not use uppercase transformations on Spanish sentences.

7.4 Spacing scale

Use a four-point base spacing system.


| Token | Size |
|---|---|
| XS | 4 dp |
| SM | 8 dp |
| MD | 12 dp |
| LG | 16 dp |
| XL | 24 dp |
| 2XL | 32 dp |
| 3XL | 40 dp |
| 4XL | 48 dp |


Recommended layout:

Screen horizontal padding: 20 dp.

Card internal padding: 16 dp.

Space between major sections: 24 dp.

Space between related text elements: 8 dp.

Touch target minimum: 48 × 48 dp.

Bottom navigation height: approximately 64–72 dp.

Use consistent spacing tokens rather than arbitrary values in individual screens.

7.5 Surfaces and elevation

Use three primary surface levels:

Background.

Standard card.

Elevated interaction surface.

Suggested elevation:


| Surface | Elevation |
|---|---|
| Background | 0 dp |
| Standard card | 0–1 dp |
| Floating audio controls | 2 dp |
| Modal surface | 6 dp |
| Dialog | 8 dp |


Prefer subtle borders over large shadows.

Avoid excessive shadow blur, glass effects, and decorative gradients.

Cards should have clear content hierarchy rather than relying on shadows to separate everything.

7.6 Corner radii

| Component | Radius |
|---|---|
| Small buttons | 10 dp |
| Option rows | 12 dp |
| Standard cards | 16 dp |
| Large prompt panels | 20 dp |
| Dialogs | 20 dp |
| Pills | Fully rounded |


Do not use rounded corners indiscriminately.

A text input, audio player, and large learning card should remain visually distinguishable.

7.7 Icon system

Use a consistent outline icon family, preferably Lucide-style icons.

Recommended sizes:

16 dp: inline indicators.

20 dp: small controls.

24 dp: primary interface icons.

28 dp: prominent exercise actions.

Use consistent stroke width.

Do not mix filled cartoon icons with thin outline icons.

Icons must have text labels where their meaning is not immediately obvious.

7.8 Motion

Motion must communicate state changes.

It must not become entertainment.


| Interaction | Duration |
|---|---|
| Button press | 100 ms |
| Option selection | 140 ms |
| Correct feedback | 180 ms |
| Wrong feedback | 220 ms |
| Answer reveal | 200 ms |
| Screen transition | 240 ms |
| Modal appearance | 200 ms |


Use smooth standard easing, with short ease-out transitions for appearing elements.

What animates

Selected answer background.

Correct and incorrect feedback.

Reveal of an answer or explanation.

Progress changes.

Screen transitions.

Audio playback state.

What must not animate

Every word independently.

Every vocabulary card on screen entry.

A permanently moving progress indicator.

Decorative backgrounds.

Continuous pulsing to demand attention.

Celebration animations after ordinary exercises.

Respect Android's reduced-motion and accessibility settings where possible.

RTL animation behaviour

Wrong-answer shake should move horizontally without implying a directional navigation action.

A reveal animation should preserve the reading direction of the content.

A card appearing from the side should enter from the appropriate layout direction.

Do not mirror every animation automatically. Some animations, such as a simple fade or scale, are direction-neutral.

7.9 Exercise components

All exercises should use reusable Compose components.

A. Prompt card

Displays:

Exercise type.

Arabic instruction.

Spanish question or audio prompt.

Optional contextual illustration.

Progress within the exercise.

It should be readable without scrolling on the standard phone screen.

B. Option row

Displays one selectable answer.

Requirements:

Minimum height: 56 dp.

Full-row tap target.

Clear selected state.

Correct and incorrect states.

Optional secondary Arabic explanation.

One selection at a time unless the exercise explicitly requires multiple selections.

C. Spanish answer field

Requirements:

Explicit LTR input direction.

Arabic instructions outside the input.

Support accented characters.

Character insertion row.

Clear error message.

No automatic destructive correction.

Preserve input when navigating away temporarily.

D. Reveal state

Used when an answer is hidden.

The reveal must show:

Correct Spanish answer.

Arabic meaning or explanation.

Model audio playback.

Relevant grammar note where applicable.

Do not reveal the answer before the learner has attempted the exercise unless the learner explicitly requests a hint.

E. Correct feedback

Show:

A check icon.

A short confirmation.

The correct answer when useful.

A brief explanation where necessary.

Do not automatically skip the feedback before it can be read.

F. Wrong feedback

Show:

An error icon.

The correct answer.

One concise Egyptian Arabic explanation.

Retry option when appropriate.

Never rely on red alone.

G. Audio player

Include:

Play/pause.

Replay.

Optional playback progress.

Short recording duration.

Clear loading/error state.

Playback must not require opening another screen.

H. Progress bar

Display lesson and course progress separately.

For example:

Lesson: 4 of 8 exercises.

Unit: 3 of 5 lessons.

Level: 7 of 24 units.

Do not confuse time elapsed with learning mastery.

I. Streak and daily goal

Streaks are optional and secondary.

The product must not create guilt.

A daily goal should show activity, not moral judgement.

Example:

"اتعلمت النهارده ١٠ دقايق"

If no activity happened:

"مفيش جلسة النهارده، تقدر تبدأ وقت ما تحب."

No red warnings or broken-streak penalties.

J. Session summary

Show:

Actual session duration.

New items introduced.

Items reviewed.

Incorrect answers corrected.

Exercises completed.

Remaining due reviews.

One suggested next activity.

Do not display a misleading overall fluency score.

7.10 Application states

Every primary screen must have defined empty, loading, and error states.


| State | Behaviour |
|---|---|
| Empty review queue | Show that no reviews are due |
| Empty search result | Explain that no matching item exists |
| Audio loading | Show a small playback indicator |
| Missing audio asset | Display text and report an internal content error |
| Invalid answer | Explain the issue and retain the answer |
| Session interrupted | Offer to resume |
| No network | Continue normally |
| Local database error | Show a recoverable message and avoid silent data loss |
| Permission denied | Explain the feature limitation without blocking lessons |
| No speech recognition | Hide or disable optional recognition clearly |

Empty states

Empty states must be useful and quiet.

Example:

"مفيش كلمات محتاجة مراجعة دلوقتي. ممكن تكمل الدرس الجديد."

Do not fill empty space with advertisements, decorative mascots, or artificial recommendations.

Loading states

Since course content is bundled, ordinary lesson navigation should not show prolonged loading screens.

Use loading indicators only for actual operations, such as reading larger local audio files or loading a database query.

Error states

Errors must explain what happened and what the learner can do.

Never show raw stack traces, database errors, or technical exception names to the learner.

Log technical details locally only where appropriate, without analytics or automatic uploads.

7.11 RTL implementation rules

These are implementation requirements, not visual suggestions.


| Element | Rule |
|---|---|
| Arabic text | RTL |
| Spanish text | LTR |
| Arabic navigation | RTL |
| Spanish answer input | LTR |
| Back navigation | Right-side placement in RTL shell |
| Forward chevron | Points left in RTL |
| Previous chevron | Points right in RTL |
| Progress bar | Fills from the right in RTL shell |
| Spanish reading progress | Follows LTR text direction |
| Audio timeline | LTR |
| Arabic option alignment | Right |
| Spanish vocabulary alignment | LTR |
| Mixed punctuation | Direction-isolated |
| Dialog layout | RTL unless containing Spanish-only content |


Use semantic start/end positioning rather than hardcoded left/right margins.

Back navigation should follow the platform's expected navigation behaviour while remaining visually consistent with RTL layout.

Do not mirror audio controls or playback timelines merely because the application is RTL.

7.12 Anti-patterns

The following are explicitly prohibited:

Confetti after every correct answer.

Cartoon mascots taking screen space.

Artificial urgency or countdown pressure.

Fake Material default screens with only recoloured buttons.

Different button styles for identical actions.

Colour-only correct/wrong feedback.

Random motivational quotations.

Constant notifications.

Excessive shadows.

Unnecessary gradients.

Excessive card nesting.

Tiny Spanish text.

Arabic transliteration permanently replacing Spanish spelling.

Misleading mastery percentages.

Decorative animations during listening exercises.

Multiple simultaneous audio clips.

Hidden answer submission rules.

Definition of professional: A user should be able to complete a lesson, understand every instruction, hear every essential example, identify mistakes, and recover from interruptions without needing technical knowledge or an internet connection.

8. First thirty lessons
8.1 Authoring standard

The first 30 lessons establish the learner's foundation.

They must be authored as a deliberate sequence rather than 30 independent vocabulary lists.

Each lesson contains:

A clear learning objective.

Approximately five new vocabulary items.

Previously learned review items.

One grammar objective or reinforcement objective.

At least one listening exercise.

At least one production exercise.

Bundled audio assets.

Correct answers and accepted alternatives.

Egyptian Arabic explanations.

A lesson completion criterion.

The lesson content must map to the ten-minute session structure defined in Part 1.

A lesson should not introduce five new items if the learner's overdue review queue is already too large.

In that case, the session controller reduces new content while retaining the curriculum position.

8.2 Lessons 1–30: topic sequence

Each lesson has a defined objective, new material and an output the learner should be able to produce.

Foundation: lessons 1–10

| Lesson | Topic | Learning outcome |
|---|---|---|
| 1 | Greetings | Understand and use basic greetings: Hola, Buenos días, Adiós. |
| 2 | Introducing yourself | Say your name and ask another person's name. |
| 3 | Countries and nationality | Say where you are from and identify nationalities. |
| 4 | Numbers 0–10 | Recognize and say basic numbers. |
| 5 | Personal information | Give your name, nationality, and simple personal details. |
| 6 | Subject pronouns | Recognize yo, tú, él, ella, nosotros, and ustedes. |
| 7 | The verb Ser | Describe identity and origin using basic conjugations. |
| 8 | Professions | Name common professions and describe what someone does. |
| 9 | Articles and gender | Use el, la, un, and una with common nouns. |
| 10 | Basic introductions | Combine greetings, identity, origin, and professions in a short dialogue. |

Everyday foundations: lessons 11–20

| Lesson | Topic | Learning outcome |
|---|---|---|
| 11 | Family | Identify immediate family members. |
| 12 | Possessives | Use mi, tu, and su. |
| 13 | Numbers 11–30 | Count beyond ten and understand basic quantities. |
| 14 | Age | Ask and answer questions about age using tener. |
| 15 | The verb Tener | Express possession and common needs. |
| 16 | Objects around you | Identify everyday objects and their articles. |
| 17 | Colours and descriptions | Describe familiar objects with basic adjectives. |
| 18 | Singular and plural | Form and recognize common plural nouns. |
| 19 | The verb Estar | Describe location and basic temporary states. |
| 20 | Where things are | Ask and answer where familiar objects and people are. |

Practical communication: lessons 21–30

| Lesson | Topic | Learning outcome |
|---|---|---|
| 21 | Food and drinks | Recognize and name common foods and beverages. |
| 22 | Ordering food | Request food and drinks politely. |
| 23 | Gustar | Express likes and dislikes. |
| 24 | Daily routines | Name common daily actions. |
| 25 | Present-tense verbs | Use common regular -ar verbs. |
| 26 | Regular -er and -ir verbs | Describe simple daily actions. |
| 27 | Days and time | Ask and answer basic questions about time. |
| 28 | Places in town | Identify common places and services. |
| 29 | Directions | Ask where a place is and understand simple directions. |
| 30 | Everyday conversation | Combine familiar grammar and vocabulary in a practical dialogue. |

8.3 Detailed authoring plan: lessons 1–10

The following specifications are sufficient to begin writing the actual lesson content and audio scripts.

Lesson 1 — Greetings

Objective: Recognize and use the most common greetings.

New vocabulary:


| Spanish | Egyptian Arabic |
|---|---|
| Hola | أهلاً |
| Adiós | مع السلامة |
| Gracias | شكراً |
| Por favor | من فضلك |
| Buenos días | صباح الخير |


Grammar:

Introduce Spanish expressions as complete communication units.

No formal conjugation lesson.

Explain that Spanish uses question and exclamation marks at both ends when relevant.

Listening:

Five isolated vocabulary recordings.

One short greeting exchange.

Speaking:

Repeat Hola.

Repeat Buenos días.

Produce a greeting in response to an audio prompt.

Example dialogue:

A: Hola.

B: Buenos días.

A: ¿Qué tal?

¿Qué tal? is introduced as a useful expression, not a required new vocabulary item if the five-item limit has already been reached.

Review:

None.

Audio assets:

Five vocabulary clips.

Two dialogue clips.

One model response clip.

Practical result: The learner can greet someone and say goodbye.

Lesson 2 — Introducing yourself

Objective: Say your name and ask for another person's name.

New vocabulary:


| Spanish | Egyptian Arabic |
|---|---|
| Me llamo | اسمي |
| Nombre | اسم |
| ¿Cómo? | إزاي / ماذا بحسب السياق |
| Mucho gusto | تشرفت بمعرفتك |
| Soy | أنا أكون / أنا |


Grammar:

Introduce the structure:

Me llamo + name

Example:

Me llamo Ahmed.

Explain that Spanish frequently omits the subject pronoun when the verb already indicates the subject.

Introduce:

¿Cómo te llamas?

This is a fixed expression initially. Do not introduce a full reflexive-verb lesson yet.

Listening:

Hear two people introduce themselves.

Identify which person gives their name.

Speaking:

Say your own name.

Respond to ¿Cómo te llamas?

Review:

- Greetings from lesson 1.

Audio assets:

Five vocabulary clips.

One two-person introduction dialogue.

One question-and-answer recording.

Practical result: The learner can exchange names.

Lesson 3 — Countries and nationality

Objective: Explain where you are from.

New vocabulary:


| Spanish | Egyptian Arabic |
|---|---|
| Egipto | مصر |
| España | إسبانيا |
| México | المكسيك |
| País | بلد |
| De | من |


Grammar:

Introduce:

Soy de + country

Examples:

Soy de Egipto.

Soy de España.

Explain the difference between the country name and the nationality only at an introductory level.

Do not introduce every nationality ending yet.

Listening:

Hear three people state their country.

Identify whether the person is from Egypt, Spain, or Mexico.

Speaking:

Answer ¿De dónde eres?

Say Soy de Egipto.

Review:

Name introduction from lesson 2.

Greeting from lesson 1.

Audio assets:

Five vocabulary recordings.

Three country statements.

One question-and-answer dialogue.

Practical result: The learner can say where he comes from.

Lesson 4 — Numbers 0–10

Objective: Recognize and say basic numbers.

New vocabulary:


| Spanish | Egyptian Arabic |
|---|---|
| Cero | صفر |
| Uno | واحد |
| Dos | اتنين |
| Tres | تلاتة |
| Cuatro | أربعة |


Grammar:

Introduce number agreement only where relevant.

Explain that uno changes form in some noun contexts, but postpone detailed rules.

Listening:

Random number recognition.

Identify a spoken number from displayed options.

Speaking:

Repeat each number.

Count from zero to four.

Review:

Basic greetings.

Country expressions.

Audio assets:

Five number recordings.

One count sequence.

Five randomized listening prompts.

Lesson 5 — Numbers 5–10 and personal information

Objective: Expand number recognition and use basic personal information.

New vocabulary:


| Spanish | Egyptian Arabic |
|---|---|
| Cinco | خمسة |
| Seis | ستة |
| Siete | سبعة |
| Ocho | تمانية |
| Diez | عشرة |


Grammar:

Introduce:

Basic use of numbers in personal information.

Simple question-and-answer patterns.

Examples:

¿Cuántos años tienes?

Tengo veinte años.

The age structure is introduced as a useful expression. Detailed conjugation comes in lesson 14.

Listening:

Identify spoken numbers.

Hear a short exchange involving age.

Speaking:

Count from zero to ten.

Answer a basic number question.

Review:

Numbers zero to four.

Name and country.

Audio assets:

Five new number recordings.

One number sequence.

One age question-and-answer recording.

Lesson 6 — Subject pronouns

Objective: Recognize Spanish subject pronouns.

New vocabulary:


| Spanish | Egyptian Arabic |
|---|---|
| Yo | أنا |
| Tú | أنت |
| Él | هو |
| Ella | هي |
| Nosotros | نحن |


Grammar:

Introduce subject pronouns.

Explain:

Yo = I.

Tú = you, informal singular.

Él = he.

Ella = she.

Nosotros = we.

Introduce Ustedes and Ellos as recognition-only forms within examples, then teach them fully later.

Explain that Spanish often omits the subject pronoun.

Examples:

Yo soy Ahmed.

Soy Ahmed.

Both can be correct.

Listening:

Identify which pronoun is used.

Hear short identity sentences.

Speaking:

Produce one sentence about yourself.

Identify a person using él or ella.

Review:

Introductions.

Countries.

Numbers.

Audio assets:

Five pronoun recordings.

Four short example sentences.

One mini dialogue.

Lesson 7 — Ser

Objective: Use Ser for identity and origin.

New vocabulary:


| Spanish | Egyptian Arabic |
|---|---|
| Ser | يكون |
| Es | هو/هي يكون |
| Eres | أنت تكون |
| Somos | نحن نكون |
| Son | هم/أنتم يكونون بحسب السياق |


Grammar:

Introduce the most useful forms of ser:


| Pronoun | Ser |
|---|---|
| Yo | soy |
| Tú | eres |
| Él / Ella | es |
| Nosotros | somos |
| Ustedes / Ellos | son |


Explain that these forms are not interchangeable.

Examples:

Soy de Egipto.

Eres estudiante.

Ella es española.

Introduce the subject omission rule again.

Listening:

Identify the correct Ser form in short sentences.

Distinguish soy from es.

Speaking:

Introduce yourself using soy.

Describe another person using es.

Review:

Pronouns from lesson 6.

Country phrases from lesson 3.

Audio assets:

Five vocabulary/form clips.

Five example sentences.

One short dialogue.

Lesson 8 — Professions

Objective: Name professions and describe someone's occupation.

New vocabulary:


| Spanish | Egyptian Arabic |
|---|---|
| Estudiante | طالب |
| Profesor | مدرس |
| Médico | دكتور |
| Ingeniero | مهندس |
| Trabajo | شغل / عمل |


Grammar:

Use:

Ser + profession

Examples:

Soy estudiante.

Él es médico.

Ella es profesora.

Explain that professions generally do not take an indefinite article in this basic construction.

Introduce gender changes in common profession names.

Listening:

Hear a person describe their occupation.

Select the matching profession.

Speaking:

Say your occupation.

Describe a second person.

Review:

Ser conjugations.

Subject pronouns.

Personal introduction.

Audio assets:

Five vocabulary recordings.

Five profession sentences.

One short introduction dialogue.

Lesson 9 — Articles and gender

Objective: Recognize masculine and feminine nouns and their articles.

New vocabulary:


| Spanish | Egyptian Arabic |
|---|---|
| Libro | كتاب |
| Casa | بيت |
| Mesa | ترابيزة |
| Coche | عربية |
| Puerta | باب |


Grammar:

Introduce:


| Masculine | Feminine |
|---|---|
| el libro | la casa |
| el coche | la mesa |
| el teléfono | la puerta |


Introduce indefinite articles:

un

una

Explain that Spanish noun gender must be learned with the noun.

Do not teach that all words ending in -o are masculine or all words ending in -a are feminine without exceptions.

Present these endings as useful tendencies, not absolute rules.

Listening:

Hear a noun and identify its article.

Distinguish el from la.

Speaking:

Name three objects using their articles.

Produce one simple noun phrase.

Review:

Professions.

Ser.

Pronouns.

Audio assets:

Five vocabulary recordings.

Six article-and-noun recordings.

One short listening exercise.

Lesson 10 — First complete introduction

Objective: Combine the previous nine lessons into one useful conversation.

New vocabulary:


| Spanish | Egyptian Arabic |
|---|---|
| Y | و |
| También | كمان |
| Amigo | صديق |
| Amiga | صديقة |
| Mucho | كثير |


Grammar:

Reinforce:

Subject pronouns.

Ser.

Me llamo.

Soy de.

Profession descriptions.

Basic conjunction y.

Example:

Hola, me llamo Ahmed. Soy de Egipto. Soy estudiante y también soy amigo de Carlos.

The author should provide simpler alternative sentences as well. Do not require a beginner to reproduce a long sentence from memory.

Listening:

A 15–25-second introduction dialogue.

Identify the speaker's name, country, and occupation.

Replay with the transcript hidden first.

Speaking:

The learner must produce a three-part introduction:

Name.

Country.

Profession or identity.

Review:

All essential vocabulary from lessons 1–9.

Priority to items previously answered incorrectly.

Audio assets:

Five new vocabulary clips.

One complete introduction dialogue.

Three isolated sentence clips.

One question-and-answer recording.

Milestone: Lesson 10

The learner can now introduce himself, exchange names, say where he is from, and describe a basic identity.

This is the first meaningful communication milestone, not an A1 certification.

8.4 Lessons 11–20: authoring plan

| Lesson | New vocabulary | Grammar | Listening and speaking |
|---|---|---|---|
| 11 | Padre, madre, hermano, hermana, familia | Family noun gender and possessive introduction | Identify family members and describe family |
| 12 | Mi, tu, su, nuestro, casa | Possessives | Describe whose object or family member it is |
| 13 | Números 11–30, diez, veinte, treinta | Number formation | Listen to and produce numbers |
| 14 | Edad, año, cumpleaños, tener, años | Tener for age | Ask and answer age questions |
| 15 | Tengo, tienes, tiene, tenemos, tienen | Tener conjugation | Describe possession and needs |
| 16 | Teléfono, mesa, silla, puerta, libro | Articles and noun review | Identify familiar objects |
| 17 | Rojo, azul, verde, grande, pequeño | Adjective agreement | Describe objects |
| 18 | Casas, libros, mesas, coches, amigos | Plural formation | Identify singular and plural forms |
| 19 | Estoy, estás, está, estamos, están | Estar | Describe simple states and locations |
| 20 | Aquí, allí, cerca, lejos, dónde | Estar + location | Ask and answer where something is |


For every lesson, reuse the same authoring schema as lessons 1–10.

Each lesson introduces approximately five new items, but previously learned words should appear in its listening and production tasks.

8.5 Lessons 21–30: authoring plan

| Lesson | New vocabulary | Grammar | Listening and speaking |
|---|---|---|---|
| 21 | Agua, café, pan, leche, comida | Food nouns and articles | Identify food and drink |
| 22 | Quiero, quiero pedir, cuenta, menú, por favor | Querer in practical requests | Order food in a restaurant |
| 23 | Me gusta, no me gusta, música, fútbol, leer | Gustar introduction | Express preferences |
| 24 | Levantarse, comer, beber, dormir, trabajar | Daily routine vocabulary | Describe a simple day |
| 25 | Hablar, estudiar, trabajar, caminar, escuchar | Regular -ar present conjugation | Describe daily actions |
| 26 | Comer, beber, vivir, escribir, aprender | Regular -er and -ir present conjugation | Describe activities |
| 27 | Hoy, mañana, lunes, hora, temprano | Basic time expressions | Ask and answer when |
| 28 | Banco, hospital, escuela, mercado, estación | Place nouns and articles | Identify places in town |
| 29 | Derecha, izquierda, recto, calle, cerca | Basic directions and location phrases | Ask for and understand directions |
| 30 | Porque, pero, después, entonces, conversación | Sentence linking and consolidation | Complete a practical multi-turn conversation |

8.6 Real-world milestones

Lesson 10

Basic introduction
The learner can introduce himself, exchange names, identify his country, and describe his identity.

Lesson 20

Personal information
The learner can describe family members, age, possession, familiar objects, and simple locations.

Lesson 30

Practical interaction
The learner can participate in a simple restaurant exchange, express preferences, describe daily activities, and ask for basic directions.

These are expected curriculum outcomes, not guaranteed individual results.

The application should verify each milestone through a short assessment rather than unlocking it merely because the learner opened the relevant lessons.

8.7 Content authoring and audio production rules

The first 30 lessons must be authored as structured data rather than hardcoded inside Compose screens.

Each lesson should have:

Stable lesson ID.

Level and unit ID.

Arabic title and description.

Spanish learning objective.

Vocabulary references.

Grammar references.

Exercise definitions.

Accepted answer variants.

Audio asset references.

Explanation text.

Estimated duration.

Prerequisite lesson IDs.

Completion criteria.

Each audio asset should have:

Stable asset ID.

Spanish text.

Language and accent.

Voice identifier.

Recording or synthesis source.

Audio filename.

Duration.

Review status.

Every Spanish recording must be reviewed for:

Correct Spanish pronunciation.

Correct stress.

Natural speech rhythm.

Correct vocabulary.

Consistency with the selected accent.

Appropriate speed for the intended CEFR level.

Do not use an automated translation or speech-generation result as final learning content without human review.

For the first 30 lessons, target:

Approximately 150 new vocabulary teaching slots.

Approximately 30 grammar lesson objectives.

At least 30 lesson-level listening activities.

At least 30 production activities.

Additional recordings for isolated vocabulary, example sentences, and dialogue variations.

The content system should reuse audio assets where possible without compromising context or natural delivery.

---

Part 3 of 3 — Progress, Local Data, Technical Architecture and Delivery
9. Progress, review and the daily loop
9.1 What the user sees when opening the app

The app opens to Today, not a course catalogue or a statistics dashboard. The first screen answers three questions:

What should I do now?

How long will it take?

What happens if I stop and come back later?

The Today screen contains:

A primary Start today's session action.

Estimated session duration, normally 10 minutes.

Due reviews, shown separately from new material.

Current course position: level, unit and lesson.

A small progress indicator for the current learning path.

A secondary option to continue an unfinished session.

A settings and backup entry point.

Example:


| Today screen element | Example |
|---|---|
| Main action | Start today's session |
| Estimated time | About 10 minutes |
| Reviews due | 8 cards |
| New material | 3 items |
| Course position | A1 · Unit 2 · Lesson 7 |
| Daily goal | 1 completed session |


Do not make the user decide between several competing study modes every time he opens the app. The default session should select the work for him using the review queue and the current course position.

If there are no reviews due, the session moves on to new material or a short consolidation activity. If the user has overdue reviews, the app prioritizes them and reduces new material rather than presenting an unmanageable queue.

9.2 Review queue

The review queue is generated from each card's local scheduling state.

Order:

Overdue cards, earliest due date first.

Cards due today.

Cards due during the current session only if the session crosses their due time.

New cards, subject to the daily new-card limit and session time budget.

Within the same due-date group, prioritize cards with more recent incorrect answers. This gives difficult material another opportunity without allowing one difficult card to monopolize every session.

A card is not permanently removed from the queue because it was answered incorrectly. It receives a shorter next interval according to the SRS rules defined in Part 1.

Queue controls:

The user can pause and resume.

The user can stop without losing completed answers.

The user can postpone a card only through a clearly named action, not by silently marking it learned.

The app must not generate an unlimited backlog of new cards to compensate for missed days.

If the due queue exceeds the ten-minute budget, show the actual remaining count and schedule the rest for later.

Do not promise that every overdue card will be completed in one session.

9.3 What counts as learned

Progress must distinguish exposure from demonstrated recall.

Use these states:


| State | Meaning |
|---|---|
| New | The user has not studied the card. |
| Seen | The user has encountered the item, but has not demonstrated reliable recall. |
| Learning | The user has attempted it and is still building recall. |
| Review | The item has been recalled successfully and is scheduled for spaced review. |
| Established | The item has been recalled successfully across multiple scheduled reviews. |
| Needs practice | Recent answers show that the item is not yet reliable. |


An item must never become Established merely because the user opened its lesson, listened to its audio, or saw its translation.

A correct answer during a first exposure is evidence of recognition, not long-term learning. A card should only move into the established state after successful scheduled reviews under the SRS rules.

Show separate counts for:

New items.

Seen items.

Items currently being learned.

Items established through review.

Items needing practice.

Avoid a single large number labelled “words learned” if it combines all these states.

9.4 Missed days, streaks and daily goals

A missed day is not a failure and must not reset learning progress.

Rules:

Reviews remain due according to their stored due dates.

The app does not mark missed sessions as failed.

No cards are automatically demoted solely because the user did not open the app.

New-card introduction is reduced when the overdue queue is large.

The user can resume with the next available session without a catch-up quiz.

A streak can be displayed as a secondary, optional indicator. It must not be the primary measure of progress.

A completed study session counts toward the streak.

A missed calendar day ends the current streak but does not affect course progress.

No warning, guilt message, red failure screen or loss of rewards.

Do not use notifications to pressure the user.

Daily goal:

Default: one completed session, approximately 10 minutes.

The goal is a guide, not a condition for retaining progress.

Allow the user to turn the goal off.

Do not treat an unfinished session as a completed goal.

Do not make the goal depend on an internet connection or a calendar service.

9.5 Useful statistics

Show statistics that can change what the user studies next.

Worth showing:

Sessions completed this week.

Approximate study time this week.

Cards due today.

Cards established through successful scheduled reviews.

Recent answer accuracy, with its sample size.

Items repeatedly answered incorrectly.

Current course position.

Listening activities completed.

Noise to omit from the first version:

A fabricated fluency percentage.

“You are 73% fluent.”

Predicted dates for becoming fluent.

Global rankings and leaderboards.

Comparisons with other learners.

Accuracy percentages without a visible number of attempts.

Large streak counters presented as proof of language ability.

Calories, points or other unrelated engagement metrics.

Accuracy must be described as recent exercise performance, not language proficiency. For example, “8 correct out of 10 recent review answers” is meaningful; “80% Spanish fluency” is not.

9.6 Session summary

At the end of a session, show:

Actual elapsed study time.

Reviews attempted and completed.

New items introduced.

Correct answers.

Incorrect answers that were corrected or scheduled for practice.

Listening activities completed.

Remaining reviews, if any.

The next lesson or activity.

Do not inflate the session summary with passive time spent on an open screen. Use active exercise time where practical; if the implementation measures only elapsed time, label it accurately.

The summary should have one primary action: Finish or Continue, depending on whether the session has reached its intended stopping point.

9.7 Review screen behaviour

Each review screen should show one exercise at a time.

Required behaviour:

Present the Spanish prompt without immediately revealing its Arabic meaning.

Allow the user to answer, select an option or play the relevant audio.

Check the answer against the authored accepted-answer rules.

Show the correct answer and a short Egyptian Arabic explanation.

Offer audio replay where the card has an audio asset.

Update the card's scheduling state.

Move to the next card.

If an answer is wrong, explain the distinction that matters. Do not merely display a red cross.

For listening cards, the transcript remains hidden until the user submits an answer or chooses to reveal it. Replay must not automatically reveal the answer.

The review interface must work without a network connection. A missing optional TTS engine must not prevent the user from reviewing a card that has bundled audio.

10. What is stored locally
10.1 Storage decision

Use Room over SQLite for structured application data.

Reasons:

Typed entities and queries.

Explicit schema versions and migrations.

Transaction support.

Reliable local persistence.

Straightforward repository integration with Kotlin coroutines and Flow.

Unit testing with an in-memory database.

Use DataStore for small application preferences. Do not put the review database, session history or course state in preferences.

The app must remain usable without creating an account or connecting to a server.

10.2 Data model

The following is the minimum logical data model. Names are illustrative; the implementation may use equivalent Kotlin and Room naming.


| Entity | Important fields | Purpose |
|---|---|---|
| ContentItem | id, lessonId, itemType, spanishText, arabicMeaning, notes, contentVersion, status | The authored Spanish learning item. |
| Sense | id, itemId, meaningAr, meaningContext, partOfSpeech, exampleId | Separates meanings when one Spanish form has multiple senses. |
| Card | id, itemId, senseId, cardType, prompt, expectedAnswer, audioAssetId, difficulty | A testable learning prompt. |
| ReviewState | cardId, state, dueAt, intervalDays, easeFactor, repetitions, lapses, lastReviewedAt, lastResult, updatedAt | Local SRS scheduling state. |
| SessionLog | id, startedAt, finishedAt, activeDurationSeconds, reviewsAttempted, reviewsCorrect, newItemsSeen, listeningCompleted, completed | Records completed and interrupted study sessions. |
| AnswerLog | id, sessionId, cardId, answeredAt, wasCorrect, answerType, responseDurationMs | Provides the evidence for review history and useful statistics. |
| LessonProgress | lessonId, status, startedAt, completedAt, lastActivityAt | Tracks course progression independently of card learning. |
| AudioAsset | id, filename, languageTag, accent, durationMs, format, contentVersion, checksum, reviewed | Indexes bundled and optional downloaded audio. |
| ContentVersion | version, schemaCompatibleFrom, installedAt, contentChecksum | Identifies the installed course content. |
| AppSettings | Stored through DataStore: dailyGoal, dailyGoalEnabled, theme, audioSpeed, audioAutoplay, transliterationLevel, digitPreference, notificationsEnabled | User preferences. |


Additional fields can be added when they support a defined requirement. Do not create a generic, untyped database structure simply to avoid designing the entities.

10.3 Review state fields

The review algorithm in Part 1 remains authoritative. Store the inputs and results required by that algorithm rather than recalculating history from session logs.

At minimum, persist:

Current learning state.

Next due timestamp.

Current interval.

Ease or difficulty parameter, if used by the chosen algorithm.

Successful review count.

Lapse count.

Last review timestamp.

Last answer result.

Algorithm version.

Persist timestamps as UTC epoch values. Render them using the device's local timezone. Do not use a date-only value for a review deadline because it can behave incorrectly across timezone changes.

Store an algorithm version so a future scheduling change can be handled deliberately rather than silently reinterpreting old review records.

10.4 Content and user data separation

Separate bundled course content from user-generated progress.

Course content is read-only after installation.

User progress is stored in Room.

Preferences are stored in DataStore.

Bundled audio is read from APK assets or packaged resources.

Optional downloaded audio, if implemented, is stored in app-private files and indexed in the database.

A course content update must not overwrite review history or user settings.

Use stable IDs for lessons, items, senses, cards and audio assets. Never use list position as a persistent identifier.

10.5 Migrations and content updates

Room schema migrations must be explicit and tested.

Rules:

Increment the database version for schema changes.

Provide a migration for each supported upgrade path.

Test migrations with representative previous-version databases.

Do not use destructive migration in production.

If a migration cannot safely preserve user data, stop and report the problem rather than silently deleting the database.

Content updates must also be versioned.

For an updated lesson:

Preserve stable IDs for unchanged items.

Add new items using new IDs.

Do not reset existing review intervals merely because explanatory text changed.

If an item is materially changed, record that change and decide whether its review state remains valid.

Verify the installed content checksum.

Keep the app's bundled baseline content available if an optional update fails.

The first version can ship all required lessons and audio inside the APK. An external content update mechanism is not required.

10.6 Export and import: the no-server safety net

Provide a local export and import facility.

Export should include:

User review state.

Lesson progress.

Session and answer history.

User settings.

Export format version.

Database/content compatibility information.

Do not include the bundled course or bundled audio in the backup; those are restored by reinstalling the same or a compatible app version.

Use a versioned JSON document, with a checksum or equivalent integrity check. Export through Android's Storage Access Framework so the user can choose a destination such as Downloads or a connected storage provider.

Import should:

Validate the file format and version.

Validate required fields and integrity.

Show the user what will be replaced or merged.

Require confirmation before changing existing progress.

Apply the import transactionally.

Reject unsupported or corrupt files without partially overwriting progress.

For the first release, prefer a clearly explained replace local progress import mode over an ambiguous merge algorithm. A later release can add merge support after conflict rules are designed and tested.

A backup reminder may be shown occasionally in settings, but must not interrupt lessons or imply that data is uploaded automatically.

10.7 What is deliberately not stored

Do not store:

Account credentials.

User identity or profile data unrelated to learning.

Server-side identifiers.

Location.

Contacts.

Advertising identifiers.

Analytics identifiers.

Raw microphone recordings by default.

Speech recordings uploaded to a service.

Unnecessary device information.

A history of unrelated app activity.

If the user chooses a local recording feature described in Part 2, recordings are saved only through an explicit user action, with a clear delete option. They are not included in normal learning statistics or sent anywhere.

10.8 Rough local storage budget

Targets for the first release:


| Data | Approximate size |
|---|---|
| Room database and indexes, initial course | 1–3 MB |
| DataStore preferences | Under 100 KB |
| Course text and metadata | Under 2 MB |
| Bundled audio | Target 12 MB |
| Optional user-saved recordings | User-controlled |
| Export backup | Usually under 2 MB, depending on history |


The initial app should not require a separate content download to access its first 30 lessons.

11. The technical shape
11.1 Architecture

Use a modular, layered Android architecture with a single application entry point.

Suggested modules:

Plain text
:app
:core:common
:core:designsystem
:core:database
:core:datastore
:core:audio
:core:content
:core:navigation
:feature:today
:feature:lesson
:feature:review
:feature:progress
:feature:settings
:feature:backup

Do not create modules merely to increase the module count. If the existing repository is small, some core packages can initially live in the app module and be separated when there is a concrete build or ownership benefit. Preserve clear package boundaries.

Suggested package structure:

Plain text
com.example.spanishapp
├── app
├── core
│   ├── common
│   ├── database
│   ├── datastore
│   ├── audio
│   ├── content
│   └── designsystem
└── feature
    ├── today
    ├── lesson
    ├── review
    ├── progress
    ├── settings
    └── backup

Replace the example package name with the project's actual application ID.

11.2 Compose and navigation

Use Jetpack Compose for all new application screens.

Use a single Activity unless a concrete Android requirement justifies another.

Use Navigation Compose for the main destinations.

Use ViewModels for screen state and business logic.

Use immutable UI state models.

Expose state through StateFlow.

Collect state lifecycle-aware.

Keep database and scheduling operations out of Composable functions.

Use repositories as the boundary between features and storage.

Keep lesson content separate from screen layout.

Main destinations:

Today.

Course.

Progress.

Settings.

Lesson and review screens are destinations within the learning flow, not competing top-level destinations.

Navigation must preserve unfinished session state through ordinary screen changes and configuration changes. Process death recovery should restore the last committed progress and offer to resume an interrupted session.

11.3 Storage and content loading

Room: course progress, review state, sessions and answer history.

DataStore: preferences.

APK assets or packaged resources: bundled course content and audio.

App-private storage: optional downloaded audio and explicitly saved recordings.

Storage Access Framework: backup export and import.

Load bundled course content in a deterministic, versioned process. Avoid parsing large content files on the main thread.

11.4 Audio playback

Use Android's supported media playback APIs, such as Media3, for bundled audio.

Requirements:

One active learning audio stream at a time.

Stop or release playback when leaving the relevant screen.

Handle audio focus and interruptions.

Provide replay and play/pause controls.

Avoid autoplaying multiple clips.

Make audio speed controls optional and consistent.

Do not make a lesson dependent on TTS if a bundled recording exists.

Report a missing or corrupt asset in a recoverable way.

The app must not claim that every Android device has an offline Spanish voice installed.

11.5 Optional TTS and speech recognition

TTS is supplementary. Check engine availability and the selected Spanish voice before offering it. If no suitable voice is available, use bundled audio.

Speech recognition is optional and must not be required to complete the course. Where supported, check whether on-device recognition is available and use it only with explicit user permission. Do not silently fall back to network recognition.

If neither a suitable local voice nor on-device speech recognition exists, the core course remains functional through bundled audio, written exercises and self-assessment.

11.6 Android SDK and compatibility

Recommended starting baseline:

minSdk: 26 (Android 8.0), subject to checking the project's existing device support requirement.

targetSdk: latest stable Android SDK required by Google Play and applicable Android distribution policy at release time.

compileSdk: matching the selected stable SDK.

Do not lower targetSdk to avoid platform behaviour or permission requirements. Confirm the actual installed phone's Android version and API level before finalizing minSdk.

Use current stable AndroidX and Kotlin versions compatible with the repository and CI environment. Pin plugin and dependency versions. Avoid dynamic dependency versions.

11.7 APK size budget

Initial release target:

Keep the installed download below approximately 35 MB, with a stretch target below 30 MB.


| Component | Budget |
|---|---|
| Application code and runtime overhead | 8–12 MB |
| Compose and AndroidX dependencies | Included above |
| Bundled audio | 12 MB |
| Text, metadata and fonts | 2–3 MB |
| Remaining allowance | 5–8 MB |


These are planning limits, not verified output sizes. Measure the actual release APK or app bundle after building.

Do not remove essential audio to hit an arbitrary number. If the first 30 lessons cannot fit the budget with reviewed recordings, document the measured size and propose a specific trade-off.

The course must not be split into mandatory online downloads merely to make the initial APK look smaller.

11.8 Internet permission

For the first version, the preferred implementation is no INTERNET permission.

The core requirements do not need networking:

Course content is bundled.

Audio is bundled.

Progress is local.

Reviews are local.

Backup uses Android's document picker.

No account, analytics or server exists.

If an optional download feature is later approved, the permission and its user-visible purpose must be documented. The app must still be usable with no network connection.

Do not add networking libraries or permission declarations speculatively.

11.9 GitHub Actions CI

CI should build and verify the project on every relevant push and pull request.

Required jobs:


| Job | Required checks |
|---|---|
| Build | Assemble debug build; assemble release build where signing configuration permits. |
| Unit tests | Run all local unit tests, including scheduling and answer-validation tests. |
| Lint | Run Android Lint and fail on configured errors. |
| Static checks | Run formatting or Kotlin static analysis if configured in the repository. |
| Instrumentation | Run a small Android test suite on an emulator where runner capacity allows. |
| Artifact upload | Upload the debug APK and test reports; upload a release artifact only when release conditions are satisfied. |


CI must:

Use a pinned JDK and Android SDK setup.

Cache Gradle dependencies safely.

Avoid storing signing secrets in the repository.

Never publish a release merely because a build passed.

Retain enough test output to diagnose failures.

Fail visibly when required checks fail.

If instrumentation tests are too expensive or unreliable on the selected runner, keep them as a separate optional job and document what they do not verify. Unit tests and build checks remain mandatory.

11.10 Versioning and signing

Use a consistent Android version scheme:

versionCode: monotonically increasing integer.

versionName: human-readable version, such as 0.1.0.

Increment versionCode for every distributable release.

Update versionName according to the project's release policy.

Record the release's content version separately from the app version.

For signing:

Debug builds use the standard debug signing configuration.

Release builds use a dedicated release key.

Never commit the release keystore or passwords.

Keep a secure backup of the release key and document who controls it.

If the owner distributes APKs directly, ensure future APKs use the same signing identity so Android can install them as updates.

Do not treat a successful debug build as proof that the signed release artifact is installable.

The owner must be told clearly if a signing key has not yet been configured. Do not claim a release is ready when it is only a debug APK.

11.11 Accessibility

Accessibility is part of implementation, not a final decoration pass.

Required:

TalkBack labels for meaningful controls.

Correct reading order for Arabic and Spanish.

At least 48dp touch targets.

Text scaling without clipped questions or answers.

Sufficient contrast in light and dark themes.

No colour-only correctness indication.

Content descriptions for meaningful icons.

Decorative icons excluded from accessibility traversal.

Clear focus behaviour for answer fields and dialogs.

Audio controls that can be operated without relying on visual progress alone.

Reduced-motion behaviour.

11.12 Performance and low-end phones

Targets:

Avoid disk reads and database queries on the main thread.

Avoid decoding audio until needed.

Load only the current exercise and the minimum surrounding content.

Paginate long histories.

Keep Compose recomposition scoped to the affected screen state.

Avoid large animated backgrounds and unnecessary image assets.

Release audio resources when no longer needed.

Use database indexes for card due dates and foreign-key lookups.

Keep app startup independent of network checks.

The app should remain responsive on an entry-level Android device with limited memory. Do not claim a specific frame rate or memory figure without measurement on a representative device.

11.13 Verification with one phone and no computer

The owner has one Android phone and no computer. The build process must therefore not depend on him running Android Studio or command-line tools locally.

Use GitHub Actions as the repeatable build environment.

The delivery flow:

The engineer pushes the change to the repository.

GitHub Actions builds the APK and runs the required checks.

The engineer inspects the build and test reports.

A debug APK is uploaded as a CI artifact for controlled testing.

The owner receives a direct, understandable installation route.

The owner tests the app on his phone and reports observed problems.

A signed release is produced only after the required checks and owner-facing verification.

The engineer must not state that the app was tested on the owner's phone unless it actually was.

If the owner cannot install a CI artifact through the available GitHub interface, provide a simple alternative delivery method that does not require a computer, such as a properly signed APK shared through an agreed file-delivery route. Do not introduce a paid hosting dependency.

The final report must distinguish:

CI build verification.

Automated test verification.

Emulator verification.

Physical-device verification.

Owner acceptance.

These are separate claims.

12. How this brief maps to the mandatory development standard

AI_SOFTWARE_DEVELOPMENT_STANDARD_EN.md is a mandatory project document. It must sit in the project root and be read in full before any change begins.

This brief does not replace that standard, summarize its rules or grant permission to bypass it.

The implementation must use the standard's section references as follows:


| This brief | Relevant standard sections |
|---|---|
| Sections 1–4: product scope, learning model, course path and session design | 2, 3, 4, 17, 19, 21, 22 |
| Section 5: audio and pronunciation | 5, 6, 8, 9, 10, 11, 12, 13, 19 |
| Section 6: Arabic/Spanish interface and input | 5, 6, 10, 11, 13, 19 |
| Section 7: visual system and interaction | 5, 6, 10, 11, 13, 19 |
| Section 8: authored lesson content | 2, 3, 4, 5, 11, 17, 19 |
| Section 9: progress, reviews and daily use | 3, 5, 6, 7, 10, 11, 19 |
| Section 10: local data, migration and backup | 4, 7, 9, 10, 11, 13, 17, 19 |
| Section 11: Android architecture and delivery | 4, 5, 7, 8, 9, 10, 11, 12, 13, 15, 16, 17, 19 |
| Section 12: standards traceability and reporting | 1, 3, 16, 17, 19, 20, 21, 22 |
| Section 13: scope exclusions | 3, 4, 19, 22 |
| Section 14: risks and open questions | 2, 3, 4, 9, 10, 11, 12, 13, 19, 22 |
| Section 15: user-visible decisions | 3, 4, 6, 19, 22 |


Mandatory application:

The standard's section 20 completion-report template must be used for every completion report: outcome, changes made, verification and tests, what was not verified, git and release status, and next step.

Requirements in this brief must be traced to verifiable acceptance criteria using the approach in section 3.

The standard's section 19 definition of done governs completion. A successful compile alone is not completion.

The standard's section 13 Android rules govern Android-specific implementation, compatibility, signing and versioning.

CI and release handling must follow section 16.

The standard's sections 1 and 22 govern mandatory rules and conflicts. No silent exceptions are permitted.

The AI agent must follow the ready-to-use instruction in section 21 in addition to this brief.

Where this brief describes a feature, it defines the intended product outcome. Where the standard defines how engineering work must be performed, the standard governs.

If a conflict is found, record it, identify the affected requirement and resolve it according to the standard's conflict-priority section. Do not silently choose whichever instruction is easier.

13. Out of scope for the first version

| Excluded feature | Reason |
|---|---|
| Accounts and sign-in | No account is needed for a single-user offline learning app. |
| Cloud sync | Adds server, privacy and maintenance requirements. |
| Social features, friends and leaderboards | No learning requirement justifies them. |
| Subscription, payment and advertising | No paid service or monetization dependency is permitted. |
| AI conversation partner | Requires a service or a substantial local model and is not needed for the first 30 lessons. |
| Automatic pronunciation scoring | No validated offline pronunciation engine is specified. |
| Guaranteed offline Android TTS | Android device voice availability cannot be guaranteed. |
| Mandatory audio downloads | Essential lesson audio must be included in the APK. |
| Automatic online content updates | Not required for the initial course and would introduce a network dependency. |
| Full grammar reference encyclopedia | The first version should teach grammar through the course, not become a large reference book. |
| User-created lesson authoring | Adds content management and validation complexity. |
| Multiple learner profiles | The app is designed for one learner. |
| Desktop or web version | The requested product is an Android app. |
| iOS version | Outside the Android build target. |
| Cloud speech recording or transcription | Conflicts with the privacy and offline requirements. |
| Gamified currencies, collectible rewards and competitions | Engagement mechanics are not a substitute for learning progress. |
| Push-notification dependency | The daily loop must work without notifications. |
| Full offline dictionary for all Spanish | Requires a separate, much larger content and licensing project. |
| Full A1–B1 course at launch | The first 30 lessons establish the foundation; a complete CEFR course needs substantially more reviewed content. |


The first release should deliver a coherent, tested learning experience rather than a large number of partially implemented features.

14. Risks and open questions
14.1 Engineering and product risks

| Risk | Impact | Mitigation or decision needed |
|---|---|---|
| Bundled audio exceeds the APK budget | Larger download and installation size | Measure the real audio corpus; adjust encoding without reducing intelligibility. |
| Spanish recordings are not reviewed by a competent speaker | Incorrect pronunciation becomes part of the course | Require human review and record review status in the audio index. |
| Arabic explanations are inaccurate or unnatural | Learner misunderstands grammar or meaning | Have the Egyptian Arabic explanations reviewed, not only machine-translated. |
| The SRS queue becomes too large after missed days | User abandons the app | Limit new material, prioritize overdue cards and preserve progress without guilt. |
| Answer checking rejects valid Spanish | Frustrating false negatives | Author accepted variants and test accents, punctuation and case handling. |
| Answer checking accepts incorrect grammar | Learner receives misleading feedback | Use exercise-specific validation, not universal string normalization. |
| Transliteration becomes a crutch | Learner fails to read Spanish spelling | Follow the gradual removal plan in Part 2. |
| Speech recognition is unavailable offline | Pronunciation exercise cannot run as designed | Make speech recognition optional and retain listen-repeat and recording alternatives. |
| Android platform changes affect permissions or background behaviour | Device-specific failures | Follow the standard's Android rules and test on supported API levels. |
| Database migration damages progress | User loses learning history | Test explicit migrations and provide backup export/import. |
| Release signing key is lost | Future APKs cannot update the installed app normally | Securely back up the release key and document custody. |
| CI passes but real-device behaviour fails | Defects reach the owner | Keep physical-device and owner acceptance separate from CI claims. |
| The owner cannot conveniently install an artifact | Testing is blocked | Establish a phone-friendly delivery route before the first acceptance test. |
| Course content is too small to support meaningful progress | The app feels repetitive | Keep the first 30 lessons coherent and plan later content as a separately reviewed expansion. |

14.2 Questions requiring the owner's answer

These should be resolved before the corresponding implementation becomes irreversible.

App name and package identity: What name should appear on the launcher and in Android settings? Is there an existing application ID that must be preserved?

Android compatibility: What Android version is currently installed on the owner's phone? This determines whether minSdk 26 is acceptable.

Distribution route: Will the app be installed directly as an APK, distributed through Google Play, or delivered through another agreed route?

Signing-key ownership: Who will securely retain the release signing key and its backup?

Arabic style: Should explanations use fully Egyptian colloquial Arabic, or a consistent mixture of Egyptian Arabic and simple Modern Standard Arabic for technical grammar terms?

Spanish accent: Should the core recordings use Spain Spanish or Latin American Spanish? The first version should select one consistent teaching accent and identify it.

Audio recording source: Can a fluent Spanish speaker review and record the core audio, or must the project budget for another reviewed recording source?

Backup destination: Is exporting a file to Downloads sufficient, or does the owner need a specific phone-friendly destination?

Daily reminders: Should reminders be enabled by default, disabled by default, or omitted entirely from the first release?

Course continuation: After the first 30 lessons, should the next content milestone prioritize completing A1 or expanding listening and conversation practice?

14.3 Decisions the engineering team can make without waiting

These are implementation details unless the owner changes the product requirements:

Room and DataStore for local persistence.

Stable IDs for content and cards.

Explicit migration testing.

Bundled core audio.

No account or server.

No INTERNET permission in the initial build unless an approved feature requires it.

A single primary daily session.

Honest learning states.

Optional TTS and speech recognition.

Versioned export and import.

CI build and test artifacts.

No destructive database migration.

Record assumptions and decisions in the project's decision log as required by the standard. Do not turn an unanswered owner question into an unrecorded engineering assumption.

15. The ten decisions the owner would notice as a user

The app opens with one clear 10-minute study session instead of asking him to plan his own course.

Essential lessons, explanations and audio are included in the app, so weak mobile data does not block study.

Arabic explains the lesson while Spanish remains visible and readable as the language being learned.

Arabic transliteration is gradually reduced instead of becoming a permanent substitute for Spanish spelling.

Reviews are scheduled automatically, with difficult items returning sooner.

Missing a day never deletes progress or produces a guilt message.

The app distinguishes items merely seen from items actually recalled across reviews.

Listening works with bundled recordings, while pronunciation scoring is never invented when the device cannot provide it.

Learning history stays on the phone, with an export file available as a backup.

The course grows through reviewed lessons and measurable learning outcomes, not subscriptions, ads or artificial fluency scores.
