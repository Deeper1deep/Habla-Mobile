package com.deeper.habla.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem

import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.deeper.habla.R
import com.deeper.habla.core.datastore.ThemeMode
import com.deeper.habla.core.designsystem.HablaTheme
import com.deeper.habla.feature.lesson.SessionRoute
import com.deeper.habla.feature.lesson.SessionViewModel
import com.deeper.habla.feature.progress.ProgressScreen
import com.deeper.habla.feature.settings.SettingsScreen
import com.deeper.habla.feature.today.TodayRoute
import com.deeper.habla.feature.today.TodayViewModel
import com.deeper.habla.feature.vocabulary.VocabularyScreen

private enum class Tab(val label: Int, val icon: Int) {
    TODAY(R.string.nav_today, R.drawable.ic_nav_home),
    WORDS(R.string.nav_words, R.drawable.ic_nav_words),
    PROGRESS(R.string.nav_progress, R.drawable.ic_nav_progress),
    SETTINGS(R.string.nav_settings, R.drawable.ic_nav_settings),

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
            LaunchedEffect(dark) {
                val style = if (dark) {

                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                this@MainActivity.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            HablaTheme(darkTheme = dark) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HablaShell(app)
                }
            }
        }
    }
}

@Composable

private fun HablaShell(app: HablaApplication) {
    // A string so the current screen survives rotation and process recreation.
    var route by rememberSaveable { mutableStateOf(Tab.TODAY.name) }
    val tab = Tab.entries.firstOrNull { it.name == route }
    val goalEnabled by app.settingsRepository.dailyGoalEnabled
        .collectAsStateWithLifecycle(initialValue = true)

    // Each run gets its own key, so a finished session is never shown again.
    fun startSession(lessonId: String?) {
        route = "session|${lessonId.orEmpty()}|${System.currentTimeMillis()}"
    }

    BackHandler(enabled = route != Tab.TODAY.name) { route = Tab.TODAY.name }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,

        bottomBar = {
            if (tab != null) {
                NavigationBar {
                    Tab.entries.forEach { item ->
                        NavigationBarItem(
                            selected = item == tab,
                            onClick = { route = item.name },
                            icon = { Icon(painterResource(item.icon), contentDescription = null) },
                            label = { Text(stringResource(item.label)) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {

            when (tab) {
                Tab.TODAY -> {
                    val todayViewModel: TodayViewModel = viewModel(
                        factory = TodayViewModel.factory(app.learningRepository),
                    )
                    TodayRoute(
                        viewModel = todayViewModel,
                        goalEnabled = goalEnabled,
                        onStartSession = { startSession(it) },
                        onStartReview = { startSession(null) },
                    )
                }
                Tab.WORDS -> VocabularyScreen(app.learningRepository) {
                    app.audioPlayer.playPlaceholder()
                }
                Tab.PROGRESS -> ProgressScreen(app.learningRepository)

                Tab.SETTINGS -> SettingsScreen(app.settingsRepository)
                null -> {
                    val lessonId = route.split("|").getOrNull(1)?.ifEmpty { null }
                    val sessionViewModel: SessionViewModel = viewModel(
                        key = route,
                        factory = SessionViewModel.factory(app.learningRepository, lessonId),
                    )
                    SessionRoute(
                        viewModel = sessionViewModel,
                        isReview = lessonId == null,
                        onPlayAudio = { app.audioPlayer.playPlaceholder() },
                        onExit = { route = Tab.TODAY.name },
                    )
                }
            }
        }

    }
}
