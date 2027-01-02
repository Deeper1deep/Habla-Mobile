package com.deeper.habla.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
        ActiveSessionEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class HablaDatabase : RoomDatabase() {
    abstract fun contentDao(): ContentDao
    abstract fun progressDao(): ProgressDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `active_session` (" +
                        "`id` INTEGER NOT NULL, `sessionId` INTEGER NOT NULL, `lessonId` TEXT, " +
                        "`startedAtEpochMs` INTEGER NOT NULL, `exercisesJson` TEXT NOT NULL, " +
                        "`index` INTEGER NOT NULL, `reviewsAttempted` INTEGER NOT NULL, " +
                        "`reviewsCorrect` INTEGER NOT NULL, `correctCount` INTEGER NOT NULL, " +
                        "`correctedCount` INTEGER NOT NULL, `wrongCount` INTEGER NOT NULL, " +
                        "`listeningCount` INTEGER NOT NULL, `newItemIds` TEXT NOT NULL, " +
                        "`scheduledItemIds` TEXT NOT NULL, `updatedAtEpochMs` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))",
                )
            }
        }

        fun create(context: Context): HablaDatabase =
            Room.databaseBuilder(context, HablaDatabase::class.java, "habla.db")
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
