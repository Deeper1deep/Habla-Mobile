package com.deeper.habla.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.deeper.habla.R
import com.deeper.habla.core.datastore.ThemeMode
import com.deeper.habla.core.designsystem.HablaSpacing
import com.deeper.habla.core.designsystem.HablaTheme
import com.deeper.habla.feature.course.CourseScreen
import com.deeper.habla.feature.lesson.SessionRoute
import com.deeper.habla.feature.lesson.SessionViewModel
import com.deeper.habla.feature.progress.ProgressScreen
import com.deeper.habla.feature.settings.SettingsScreen
import com.deeper.habla.feature.today.TodayRoute
import com.deeper.habla.feature.today.TodayViewModel
import com.deeper.habla.feature.vocabulary.VocabularyScreen

private enum class Tab(val label: Int, val icon: Int) {
    TODAY(R.string.nav_today, R.drawable.ic_home),
    COURSE(R.string.nav_course, R.drawable.ic_review),
    WORDS(R.string.nav_words, R.drawable.ic_words),
    PROGRESS(R.string.nav_progress, R.drawable.ic_chart),
    SETTINGS(R.string.nav_settings, R.drawable.ic_settings),
}

/** Saveable session markers: "" means no session is open. */
private const val NO_SESSION = ""
private const val REVIEW_SESSION = "review"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as HablaApplication
        setContent {
            val themeFlow = remember { app.settingsRepository.themeMode }
            val themeMode by themeFlow.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
            val dark = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            DisposableEffect(dark) {
                val bars = if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
                onDispose {}
            }
            HablaTheme(darkTheme = dark) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    HablaApp(app)
                }
            }
        }
    }
}

@Composable
private fun HablaApp(app: HablaApplication) {
    var tab by rememberSaveable { mutableStateOf(Tab.TODAY) }
    var session by rememberSaveable { mutableStateOf(NO_SESSION) }
    // Each opened session gets its own ViewModel, so a finished one is never shown again.
    var sessionNumber by rememberSaveable { mutableIntStateOf(0) }
    val tabState = rememberSaveableStateHolder()
    fun open(marker: String) {
        sessionNumber++
        session = marker
    }

    BackHandler(enabled = session != NO_SESSION || tab != Tab.TODAY) {
        if (session != NO_SESSION) session = NO_SESSION else tab = Tab.TODAY
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { if (session == NO_SESSION) BottomBar(tab) { tab = it } },
    ) { insets ->
        Box(
            Modifier.fillMaxSize().padding(insets).imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            // Tablets and landscape keep a comfortable reading width.
            Box(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
                if (session != NO_SESSION) {
                    val lessonId = session.takeIf { it != REVIEW_SESSION }
                    val viewModel: SessionViewModel = viewModel(
                        key = "session-$sessionNumber",
                        factory = SessionViewModel.factory(app.learningRepository, lessonId),
                    )
                    SessionRoute(
                        viewModel = viewModel,
                        onPlayClip = { app.audioPlayer.play(it) },
                        hasAudio = { app.audioPlayer.hasRecording(it) },
                        onFinish = { session = NO_SESSION },
                    )
                } else {
                    Crossfade(targetState = tab, animationSpec = tween(180), label = "tab") { current ->
                        tabState.SaveableStateProvider(current) {
                            when (current) {
                                Tab.TODAY -> {
                                    val viewModel: TodayViewModel = viewModel(
                                        factory = TodayViewModel.factory(app.learningRepository),
                                    )
                                    TodayRoute(
                                        viewModel = viewModel,
                                        settings = app.settingsRepository,
                                        onStartSession = { open(it) },
                                        onStartReview = { open(REVIEW_SESSION) },
                                    )
                                }
                                Tab.COURSE -> CourseScreen(app.learningRepository, onOpenLesson = { open(it) })
                                Tab.WORDS -> VocabularyScreen(app.learningRepository) { itemId ->
                                    app.audioPlayer.play(itemId)
                                }
                                Tab.PROGRESS -> ProgressScreen(app.learningRepository)
                                Tab.SETTINGS -> SettingsScreen(
                                    settings = app.settingsRepository,
                                    repository = app.learningRepository,
                                ) {
                                    app.audioPlayer.play("l1-hola")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Branded bottom bar: brand surface, hairline divider, soft-mint pill on the current tab. */
@Composable
private fun BottomBar(selected: Tab, onSelect: (Tab) -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = HablaSpacing.sm, vertical = HablaSpacing.xs),
                horizontalArrangement = Arrangement.spacedBy(HablaSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Tab.entries.forEach { tab ->
                    BottomBarItem(tab = tab, selected = tab == selected, onClick = { onSelect(tab) })
                }
            }
        }
    }
}

@Composable
private fun RowScope.BottomBarItem(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val contentColor = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant
    Column(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(HablaSpacing.optionRadius))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(vertical = HablaSpacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(HablaSpacing.xs),
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(if (selected) colors.primaryContainer else colors.surface)
                .padding(horizontal = HablaSpacing.md, vertical = HablaSpacing.xs),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(tab.icon),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            stringResource(tab.label),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
        )
    }
}

