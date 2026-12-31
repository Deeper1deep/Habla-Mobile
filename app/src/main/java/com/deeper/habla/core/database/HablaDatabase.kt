package com.deeper.habla.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        LessonEntity::class,
        ContentItemEntity::class,
        AudioAssetEntity::class,
        ExerciseEntity::class,
        ReviewStateEntity::class,
        LessonProgressEntity::class,
        SessionLogEntity::class,
        AnswerLogEntity::class,
        ContentVersionEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class HablaDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
    abstract fun progressDao(): ProgressDao

    companion object {
        fun create(context: Context): HablaDatabase =
            Room.databaseBuilder(context, HablaDatabase::class.java, "habla.db")
                .build()
    }
}
