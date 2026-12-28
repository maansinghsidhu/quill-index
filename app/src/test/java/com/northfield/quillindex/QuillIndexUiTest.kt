package com.northfield.quillindex

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.northfield.quillindex.ui.QuillIndexApp
import com.northfield.quillindex.ui.QuillIndexViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class QuillIndexUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun workbench_rendersSeededPlateAndSupportsCensusIndexAndProToggle() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = QuillIndexViewModel(app)

        composeRule.setContent {
            QuillIndexApp(viewModel = viewModel)
        }

        composeRule.waitUntil(timeoutMillis = 8_000) {
            composeRule.onAllNodesWithTag("line_card_1").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("canvas_ink_workbench").assertIsDisplayed()

        // Switch to Census Grid mode and add a census row
        composeRule.onNodeWithTag("tab_census_grid").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_add_census_row").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("census_row_4").fetchSemanticsNodes().isNotEmpty()
        }

        // Navigate to Index and filter by surname
        composeRule.onNodeWithTag("nav_index").performClick()
        composeRule.onNodeWithTag("input_index_search").performTextInput("Whitaker")
        composeRule.onNodeWithTag("index_hit_0").assertIsDisplayed()

        // Navigate to Settings and toggle Debug Pro Preview
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("switch_debug_pro_preview").performScrollTo().performClick()
        composeRule.waitForIdle()
    }
}
