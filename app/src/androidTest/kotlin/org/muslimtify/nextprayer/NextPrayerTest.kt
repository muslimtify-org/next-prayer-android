package org.muslimtify.nextprayer

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class NextPrayerTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun morningInJakartaShowsDhuhr() {
        // 02:00 UTC is 09:00 in Jakarta.
        compose.setContent { NextPrayerApp(clock = { Instant.parse("2026-07-12T02:00:00Z") }) }
        compose.onNodeWithTag("next-name").assertTextEquals("Dhuhr")
    }

    @Test
    fun afterIshaTheCountdownIsToTomorrowsFajr() {
        // 16:00 UTC is 23:00 in Jakarta, after Isha.
        compose.setContent { NextPrayerApp(clock = { Instant.parse("2026-07-12T16:00:00Z") }) }
        compose.onNodeWithTag("next-name").assertTextEquals("Fajr")

        val node = compose.onNodeWithTag("countdown").fetchSemanticsNode()
        val text = node.config[SemanticsProperties.Text].first().text
        assertTrue(text, Regex("""0[4-6]:\d{2}:\d{2}""").matches(text))
    }
}
