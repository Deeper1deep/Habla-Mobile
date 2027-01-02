package com.deeper.habla.core.content

import com.deeper.habla.core.database.ExerciseEntity
import org.json.JSONArray
import org.json.JSONObject

/** The in-progress session data needed to resume after leaving the app. */
data class ActiveSessionState(
    val sessionId: Long,
    val lessonId: String?,
    val startedAtEpochMs: Long,
    val exercises: List<ExerciseEntity>,
    val index: Int,
    val reviewsAttempted: Int,
    val reviewsCorrect: Int,
    val correctCount: Int,
    val correctedCount: Int,
    val wrongCount: Int,
    val listeningCount: Int,
    val newItemIds: Set<String>,
    val scheduledItemIds: Set<String>,
)

object SessionSnapshot {
    fun exercisesToJson(exercises: List<ExerciseEntity>): String {
        val array = JSONArray()
        exercises.forEach { e ->
            array.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("lessonId", e.lessonId)
                    put("itemId", e.itemId)
                    put("exerciseType", e.exerciseType)
                    put("sortOrder", e.sortOrder)
                    put("promptAr", e.promptAr)
                    put("spanishPrompt", e.spanishPrompt)
                    put("expectedAnswer", e.expectedAnswer)
                    put("acceptedAnswers", e.acceptedAnswers)
                    put("options", e.options)
                    put("explanationAr", e.explanationAr)
                    if (e.audioAssetId != null) put("audioAssetId", e.audioAssetId)
                },
            )
        }
        return array.toString()
    }

    fun exercisesFromJson(json: String): List<ExerciseEntity> {
        if (json.isBlank()) return emptyList()
        val array = JSONArray(json)
        return (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            ExerciseEntity(
                id = o.getString("id"),
                lessonId = o.getString("lessonId"),
                itemId = o.getString("itemId"),
                exerciseType = o.getString("exerciseType"),
                sortOrder = o.optInt("sortOrder"),
                promptAr = o.optString("promptAr"),
                spanishPrompt = o.optString("spanishPrompt"),
                expectedAnswer = o.optString("expectedAnswer"),
                acceptedAnswers = o.optString("acceptedAnswers"),
                options = o.optString("options"),
                explanationAr = o.optString("explanationAr"),
                audioAssetId = if (o.has("audioAssetId") && !o.isNull("audioAssetId")) {
                    o.getString("audioAssetId")
                } else {
                    null
                },
            )
        }
    }

    fun idsToJson(ids: Collection<String>): String = JSONArray(ids.toList()).toString()

    fun idsFromJson(json: String): Set<String> {
        if (json.isBlank()) return emptySet()
        val array = JSONArray(json)
        return (0 until array.length()).map { array.getString(it) }.toSet()
    }
}
