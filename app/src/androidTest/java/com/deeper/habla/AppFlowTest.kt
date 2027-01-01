package com.deeper.habla

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso
import androidx.test.platform.app.InstrumentationRegistry
import com.deeper.habla.app.MainActivity
import java.io.FileInputStream
import org.junit.Rule
import org.junit.Test

/**
 * Drives the real app on a device. The methods are run one by one by
 * scripts/device-check.sh, which changes device settings between them and
 * keeps app data, so later methods also prove that progress was persisted.
 */
class AppFlowTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val prefix: String
        get() = InstrumentationRegistry.getArguments().getString("shot", "light")

    private fun shot(name: String) {
        rule.waitForIdle()
        Thread.sleep(700)
        val fd = InstrumentationRegistry.getInstrumentation().uiAutomation
            .executeShellCommand("screencap -p /sdcard/Download/habla/${prefix}_$name.png")
        FileInputStream(fd.fileDescriptor).use { it.readBytes() }
        fd.close()
    }

    private val button = hasClickAction()
    private val radio = SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)

    private fun exists(matcher: SemanticsMatcher) =
        rule.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty()

    private fun waitFor(text: String) = rule.waitUntil(20_000) { exists(hasText(text, substring = true)) }

    private fun tap(matcher: SemanticsMatcher, scroll: Boolean = true) {
        val node = rule.onAllNodes(matcher).onFirst()
        if (scroll) runCatching { node.performScrollTo() }
        node.performClick()
        rule.waitForIdle()
    }

    private fun tab(label: String) = tap(hasText(label) and button, scroll = false)

    /** Answers whatever exercise is on screen until the summary appears. */
    private fun playSession(doneTitle: String) {
        val seen = mutableSetOf<String>()
        fun once(name: String) {
            if (seen.add(name)) shot(name)
        }
        repeat(300) {
            rule.waitForIdle()
            when {
                exists(hasText(doneTitle)) -> return
                exists(hasText("حاول مرة كمان") and button) -> {
                    once("wrong_answer")
                    if (seen.add("retried")) tap(hasText("حاول مرة كمان") and button) else tap(hasText("التالي") and button)
                }
                exists(hasText("قدرت أنطقها") and button) -> {
                    once("speaking")
                    tap(hasText("قدرت أنطقها") and button)
                }
                exists(hasText("اتأكد") and button) -> {
                    if (exists(hasSetTextAction())) {
                        once("typing")
                        rule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("zzz")
                        Espresso.closeSoftKeyboard()
                    } else {
                        once("choice")
                        tap(radio)
                    }
                    tap(hasText("اتأكد") and button and isEnabled())
                }
                exists(hasText("التالي") and button) -> {
                    if (exists(hasContentDescription("شغّل الصوت")) && seen.add("audio")) {
                        tap(hasContentDescription("شغّل الصوت"))
                    }
                    once(if (exists(hasText("المعنى بالعربي"))) "lesson_intro" else "answered")
                    tap(hasText("التالي") and button)
                }
                else -> Thread.sleep(200)
            }
        }
        throw AssertionError("session did not finish")
    }

    @Test
    fun lessonFromStartToSummary() {
        waitFor("ابدأ الدرس")
        shot("today_fresh")
        tap(hasText("ابدأ الدرس") and button)
        waitFor("الدرس الحالي")
        playSession("خلصت جلسة النهارده")
        shot("summary")
        tap(hasText("خلاص") and button)
        waitFor("خلصت 1 من 2")
        shot("today_after_lesson")
        rule.activityRule.scenario.recreate()
        waitFor("خلصت 1 من 2")
    }

    /** Runs in a new process with the clock moved forward a day. */
    @Test
    fun progressSurvivesRestartAndReviewWorks() {
        waitFor("خلصت 1 من 2")
        waitFor("مستحق دلوقتي")
        tap(hasText("ابدأ المراجعة") and button)
        waitFor("مراجعة الكلمات")
        playSession("خلصت المراجعة")
        shot("review_summary")
        tap(hasText("خلاص") and button)
        waitFor("خلصت 1 من 2")
    }

    @Test
    fun tourAllDestinations() {
        waitFor("مستواك الحالي")
        shot("today")
        rule.onNode(hasText("أسبوعك")).performScrollTo()
        shot("today_week")
        tab("مفرداتي")
        waitFor("buenos días")
        shot("words")
        tab("تقدمي")
        waitFor("دروس خلصتها")
        shot("progress")
        tab("الإعدادات")
        waitFor("المظهر")
        shot("settings")
        tab("الرئيسية")
        waitFor("مستواك الحالي")
        tap(hasText("ابدأ الدرس") and button or (hasText("كمّل التعلّم") and button))
        waitFor("الدرس الحالي")
        shot("lesson_open")
        tap(hasContentDescription("رجوع"))
        waitFor("مستواك الحالي")
    }
}
