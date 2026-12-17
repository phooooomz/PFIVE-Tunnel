package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun `app name matches Pfive Tunnel`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Pfive Tunnel", appName)
    }

    @Test
    fun `power button toggles connection state and navigates across all four screens`() {
        composeTestRule.waitForIdle()

        // Home screen starts disconnected by default
        composeTestRule.onNodeWithTag("connection_state_text").assertTextEquals("ยังไม่ได้เชื่อมต่อ")
        composeTestRule.onNodeWithTag("power_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("connection_state_text").assertTextEquals("เชื่อมต่อแล้ว")
        composeTestRule.onNodeWithTag("power_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("connection_state_text").assertTextEquals("ยังไม่ได้เชื่อมต่อ")

        // Navigate to Servers and filter by Reality
        composeTestRule.onNodeWithTag("nav_servers").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("server_count_text").assertTextEquals("ทั้งหมด 4 รายการ")
        composeTestRule.onNodeWithTag("segment_Reality").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("server_count_text").assertTextEquals("ทั้งหมด 1 รายการ")

        // Navigate to Rules, switch routing mode, and toggle rule switch
        composeTestRule.onNodeWithTag("nav_rules").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("segment_ตรง").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("routing_mode_desc")
            .assertTextEquals("ทุกการเชื่อมต่อผ่านทางตรง ไม่ใช้พร็อกซี")

        composeTestRule.onNodeWithTag("rule_switch_rule-ai").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        // Navigate to Settings and verify theme control is visible
        composeTestRule.onNodeWithTag("nav_settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("setting_auto_connect").assertIsDisplayed()
        composeTestRule.onNodeWithTag("segment_มืด")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("setting_reduce_motion")
            .performScrollTo()
            .assertIsDisplayed()
    }
}
