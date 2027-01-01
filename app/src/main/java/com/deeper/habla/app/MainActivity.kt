package com.deeper.habla.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.deeper.habla.core.datastore.ThemeMode
import com.deeper.habla.core.designsystem.HablaTheme
import com.deeper.habla.feature.lesson.SessionRoute
import com.deeper.habla.feature.lesson.SessionViewModel
import com.deeper.habla.feature.progress.ProgressScreen
import com.deeper.habla.feature.settings.SettingsScreen
import com.deeper.habla.feature.today.TodayRoute
import com.deeper.habla.feature.today.TodayViewModel

private sealed interface Destination {
    data object Today : Destination
    data class Session(val lessonId: String) : Destination
    data object Progress : Destination
    data object Settings : Destination
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as HablaApplication
        setContent {
            val themeMode by app.settingsRepository.themeMode
                .collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            val dark = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            HablaTheme(darkTheme = dark) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background,
                    ) {
                        var destination by remember { mutableStateOf<Destination>(Destination.Today) }
                        when (val dest = destination) {
                            Destination.Today -> {
                                val todayViewModel: TodayViewModel = viewModel(
                                    factory = TodayViewModel.factory(app.learningRepository),
                                )
                                TodayRoute(
                                    viewModel = todayViewModel,
                                    onStartSession = { destination = Destination.Session(it) },
                                    onOpenProgress = { destination = Destination.Progress },
                                    onOpenSettings = { destination = Destination.Settings },
                                )
                            }
                            is Destination.Session -> {
                                val sessionViewModel: SessionViewModel = viewModel(
                                    key = "session-${dest.lessonId}",
                                    factory = SessionViewModel.factory(
                                        app.learningRepository, dest.lessonId,
                                    ),
                                )
                                SessionRoute(
                                    viewModel = sessionViewModel,
                                    onPlayAudio = { app.audioPlayer.playPlaceholder() },
                                    onFinish = { destination = Destination.Today },
                                )
                            }
                            Destination.Progress -> ProgressScreen(app.learningRepository) {
                                destination = Destination.Today
                            }
                            Destination.Settings -> SettingsScreen(app.settingsRepository) {
                                destination = Destination.Today
                            }
                        }
                    }
                }
            }
        }
    }
}

