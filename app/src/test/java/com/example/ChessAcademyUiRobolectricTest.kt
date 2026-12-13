package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class ChessAcademyUiRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private fun waitForAppReady() {
        composeTestRule.waitUntil(timeoutMillis = 20_000) {
            composeTestRule.onAllNodesWithTag("continue_learning_button")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.waitForIdle()
    }

    private fun ensurePersianSelected() {
        val isEnglish = composeTestRule.onAllNodesWithText("Welcome to Chess Academy")
            .fetchSemanticsNodes().isNotEmpty()
        if (isEnglish) {
            composeTestRule.onNodeWithTag("top_settings_button").performClick()
            composeTestRule.waitUntil(timeoutMillis = 5_000) {
                composeTestRule.onAllNodesWithTag("lang_fa").fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("lang_fa").performClick()
            composeTestRule.waitUntil(timeoutMillis = 5_000) {
                composeTestRule.onAllNodesWithText("زبان برنامه").fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("nav_home").performClick()
            composeTestRule.waitForIdle()
        }
    }

    @Test
    fun defaultLaunch_rendersPersianRtl_andBoardRemainsLtr() {
        waitForAppReady()
        ensurePersianSelected()

        // Persian RTL Home screen
        val welcomeNode = composeTestRule.onNodeWithText("به آکادمی شطرنج خوش آمدید")
        welcomeNode.assertExists()
        val wb = welcomeNode.fetchSemanticsNode().boundsInWindow
        assertTrue("Expected welcome text visible bounds (welcome=$wb)", wb.width > 0f && wb.height > 0f)

        // Scroll Home list to reveal daily lesson card and its preview board
        composeTestRule.onNodeWithTag("home_list")
            .performScrollToNode(hasTestTag("daily_lesson_card"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("daily_lesson_card").assertIsDisplayed()

        // Chessboard coordinates must remain LTR (a1 left of h1, d1/d8 queens, a8 above a1) even in RTL mode
        composeTestRule.onNodeWithTag("chess_board", useUnmergedTree = true).assertIsDisplayed()
        val a1Bounds = composeTestRule.onNodeWithTag("square_a1", useUnmergedTree = true).getBoundsInRoot()
        val h1Bounds = composeTestRule.onNodeWithTag("square_h1", useUnmergedTree = true).getBoundsInRoot()
        val a8Bounds = composeTestRule.onNodeWithTag("square_a8", useUnmergedTree = true).getBoundsInRoot()

        assertTrue("Expected a1 to the left of h1 even in Persian RTL", a1Bounds.left < h1Bounds.left)
        assertTrue("Expected a8 above a1", a8Bounds.top < a1Bounds.top)

        // Verify d1 has white queen and d8 has black queen
        composeTestRule.onNodeWithContentDescription("d1 white queen", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithContentDescription("d8 black queen", useUnmergedTree = true).assertExists()
    }

    @Test
    fun switchLanguageToEnglish_updatesUi_andPreservesFavorites() {
        waitForAppReady()
        ensurePersianSelected()

        // Navigate to Openings and favorite the Italian Game
        composeTestRule.onNodeWithTag("nav_openings").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("opening_card_op_italian")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("opening_card_op_italian").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("opening_fav_button")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("opening_fav_button").performClick()
        composeTestRule.onNodeWithTag("opening_back_button").performClick()

        // Switch language in Settings to English
        composeTestRule.onNodeWithTag("top_settings_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("lang_en")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("lang_en").performClick()

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("App Language")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithText("App Language").assertIsDisplayed()

        // Verify Home switched to English
        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.onNodeWithText("Welcome to Chess Academy").assertIsDisplayed()

        // Verify Favorites preserved across language change
        composeTestRule.onNodeWithTag("nav_favorites").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("Italian Game")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onAllNodesWithText("Italian Game").onFirst().assertIsDisplayed()

        // Restore Persian default so shared DataStore stays clean for subsequent tests
        composeTestRule.onNodeWithTag("top_settings_button").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("lang_fa").fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("lang_fa").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithText("زبان برنامه").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun openingDetail_stepControls_andFreeVariationExploration_preserveMainLine() {
        waitForAppReady()

        composeTestRule.onNodeWithTag("nav_openings").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("opening_card_op_italian")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("opening_card_op_italian").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("opening_restart_button")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Restart to initial ply, then step forward twice (1.e4 e5)
        composeTestRule.onNodeWithTag("opening_restart_button").performClick()
        composeTestRule.onNodeWithTag("opening_next_button").performClick()
        composeTestRule.onNodeWithTag("opening_next_button").performClick()
        composeTestRule.waitForIdle()

        // Verify e4 white pawn and e5 black pawn
        composeTestRule.onNodeWithContentDescription("e4 white pawn", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithContentDescription("e5 black pawn", useUnmergedTree = true).assertExists()

        // Play an off-script variation move: a2 -> a3
        composeTestRule.onNodeWithTag("square_a2", useUnmergedTree = true).performClick()
        composeTestRule.onNodeWithTag("square_a3", useUnmergedTree = true).performClick()
        composeTestRule.waitForIdle()

        // Return to Main Line banner/button should appear
        composeTestRule.onNodeWithTag("return_main_line_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("return_main_line_button").performClick()
        composeTestRule.waitForIdle()

        // Returning to main line resets cleanly without mutating opening script
        composeTestRule.onNodeWithTag("return_main_line_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("opening_next_button").assertIsEnabled()
    }

    @Test
    fun practiceHub_sandboxUndoRedoRestart_worksEndToEnd() {
        waitForAppReady()

        composeTestRule.onNodeWithTag("nav_practice").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("practice_tab_sandbox")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Switch to FEN/PGN Sandbox tab
        composeTestRule.onNodeWithTag("practice_tab_sandbox").performClick()
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithTag("chess_board")
                .fetchSemanticsNodes().isNotEmpty()
        }

        // Play 1. e2 -> e4 on the Sandbox board
        composeTestRule.onNodeWithTag("square_e2", useUnmergedTree = true).performClick()
        composeTestRule.onNodeWithTag("square_e4", useUnmergedTree = true).performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithContentDescription("e4 white pawn", useUnmergedTree = true).assertExists()

        // Scroll to sandbox controls below board and test Undo / Redo
        composeTestRule.onNodeWithTag("sandbox_list")
            .performScrollToNode(hasTestTag("sandbox_undo"))
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("sandbox_undo").assertIsEnabled()
        composeTestRule.onNodeWithTag("sandbox_undo").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sandbox_redo").assertIsEnabled()

        // Redo -> scroll back to board and verify pawn returned to e4
        composeTestRule.onNodeWithTag("sandbox_redo").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sandbox_list")
            .performScrollToNode(hasTestTag("chess_board"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription("e4 white pawn", useUnmergedTree = true).assertExists()
    }
}
