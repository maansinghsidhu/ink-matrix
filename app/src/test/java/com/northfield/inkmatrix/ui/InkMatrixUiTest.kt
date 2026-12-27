package com.northfield.inkmatrix.ui

import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.inkmatrix.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class InkMatrixUiTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun coldLaunchShowsMatrixGridAndSwitchesToEmbroidery() {
        composeRule.onNodeWithTag("tag_metric_quote_total").assertIsDisplayed()
        composeRule.onNodeWithTag("tag_process_screen_print").assertIsDisplayed()
        composeRule.onNodeWithTag("tag_process_embroidery").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tag_tab_heatmap").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tag_pantone_canvas").assertIsDisplayed()
    }

    @Test
    fun catalogAiSampleScanProducesStructuredSpecs() {
        composeRule.onNodeWithTag("tag_tab_catalog").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tag_btn_sample_ai_scan").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Local Heuristic Preview").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tag_btn_apply_ai_specs").assertIsDisplayed()
    }

    @Test
    fun settingsProPreviewTogglesProBadgeAndUnlocksPdfExport() {
        composeRule.onNodeWithText("FREE").assertIsDisplayed()
        composeRule.onNodeWithTag("tag_btn_settings").performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("tag_switch_pro_preview").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tag_switch_pro_preview").assertIsDisplayed().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodes(
                SemanticsMatcher.expectValue(
                    androidx.compose.ui.semantics.SemanticsProperties.TestTag,
                    "tag_switch_pro_preview",
                ) and isOn(),
            ).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("tag_switch_pro_preview").assertIsOn()
        composeRule.onNodeWithTag("tag_btn_close_settings").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("PRO").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("PRO").assertIsDisplayed()

        composeRule.onNodeWithTag("tag_tab_export").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tag_btn_export_text").assertIsDisplayed()
        composeRule.onNodeWithTag("tag_btn_export_csv").assertIsDisplayed()
        composeRule.onNodeWithTag("tag_btn_export_pdf").assertExists()
    }
}
