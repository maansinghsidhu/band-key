package com.northfield.bandkey

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.northfield.bandkey.ui.BandKeyViewModel
import com.northfield.bandkey.ui.screens.BandKeyAppRoot
import com.northfield.bandkey.ui.theme.BandKeyTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class BandKeyUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun fullSegmentedNavigationAndDipoleCalcRenderCleanly() {
        val app = ApplicationProvider.getApplicationContext<BandKeyApplication>()
        val viewModel = BandKeyViewModel(app)

        composeRule.setContent {
            val state by viewModel.uiState.collectAsState()
            BandKeyTheme(themeMode = state.prefs.themeMode, dynamicColor = false) {
                BandKeyAppRoot(
                    uiState = state,
                    viewModel = viewModel,
                    onTriggerQotdNotification = {},
                    onToggleDailyQotd = {},
                    onSharePlainText = {},
                    onExportCsv = {},
                    onExportJson = {},
                    onImportJson = {},
                    onExportPdf = {},
                    onPurchaseProduct = {},
                    onGoogleSignIn = {},
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("choice_0").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("txt_question_prompt").assertIsDisplayed()
        composeRule.onNodeWithTag("choice_0").performScrollTo().performClick()
        composeRule.onNodeWithTag("card_answer_feedback").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_next_question").performScrollTo().assertIsDisplayed()

        // Band Atlas tab
        composeRule.onNodeWithTag("tab_bands").performClick()
        composeRule.onNodeWithTag("canvas_spectrum_ruler").assertIsDisplayed()
        composeRule.onNodeWithTag("input_band_search").performTextReplacement("40m")
        composeRule.onNodeWithTag("band_row_40m").performScrollTo().assertIsDisplayed()

        // Antenna Lab tab
        composeRule.onNodeWithTag("tab_dipole").performClick()
        composeRule.onNodeWithTag("canvas_dipole_geometry").assertIsDisplayed()
        composeRule.onNodeWithTag("preset_freq_40m").performScrollTo().performClick()
        composeRule.onNodeWithText("Total Length: 65.00 ft", substring = true)
            .performScrollTo()
            .assertIsDisplayed()

        // Field Log tab
        composeRule.onNodeWithTag("tab_log").performClick()
        composeRule.onNodeWithTag("btn_send_qotd").performScrollTo().assertIsDisplayed()

        // Pro Paywall Sheet
        composeRule.onNodeWithTag("btn_tier_badge").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("btn_buy_yearly").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sheet_pro_paywall").assertExists()
        composeRule.onNodeWithTag("btn_buy_yearly").performScrollTo().assertIsDisplayed()
    }
}
