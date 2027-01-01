package com.deeper.habla.app

import android.app.Application
import com.deeper.habla.core.audio.AudioPlayer
import com.deeper.habla.core.content.AssetCourse
import com.deeper.habla.core.content.LearningRepository
import com.deeper.habla.core.database.HablaDatabase
import com.deeper.habla.core.datastore.SettingsRepository

class HablaApplication : Application() {
    val database: HablaDatabase by lazy { HablaDatabase.create(this) }
    val learningRepository: LearningRepository by lazy {
        LearningRepository(database, AssetCourse(this))
    }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
    val audioPlayer: AudioPlayer by lazy { AudioPlayer(this) }
}
