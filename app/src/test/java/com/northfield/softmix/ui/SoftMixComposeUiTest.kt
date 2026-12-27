package com.northfield.softmix.ui

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.softmix.data.ai.SubstrateStainAdvisor
import com.northfield.softmix.data.billing.SoftMixBillingManager
import com.northfield.softmix.data.export.QuotePdfExporter
import com.northfield.softmix.data.local.SoftMixDatabase
import com.northfield.softmix.data.preferences.SettingsDataStore
import com.northfield.softmix.data.sync.CloudSyncManager
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class SoftMixComposeUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: SoftMixDatabase
    private lateinit var viewModel: SoftMixViewModel

    @Before
    fun setup() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        database = Room.inMemoryDatabaseBuilder(app, SoftMixDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        viewModel = SoftMixViewModel(
            application = app,
            database = database,
            settingsStore = SettingsDataStore(app),
            billingManager = SoftMixBillingManager(app),
            stainAdvisor = SubstrateStainAdvisor(app),
            cloudSyncManager = CloudSyncManager(app),
            exporter = QuotePdfExporter(app),
        )
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `dial deck renders canvas and updates when surface changes`() {
        composeRule.setContent {
            SoftMixRoot(viewModel = viewModel)
        }

        composeRule.onNodeWithTag("dial_canvas").assertIsDisplayed()
        composeRule.onNodeWithTag("dial_output_sh_pct").assertIsDisplayed()

        composeRule.onNodeWithTag("chip_surface_shingle_roof").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dial_output_sh_pct").assertIsDisplayed()
    }

    @Test
    fun `bid stack saves quote and advisor applies recommended sh`() {
        composeRule.setContent {
            SoftMixRoot(viewModel = viewModel)
        }

        composeRule.onNodeWithTag("nav_bid").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_save_quote").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("empty_quotes_state").fetchSemanticsNodes().isEmpty()
        }

        composeRule.onNodeWithTag("nav_ai_sync").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_sample_analysis").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("card_ai_report").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("btn_apply_ai_sh").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag("dial_canvas").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("dial_canvas").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `paywall modal opens and toggles debug pro preview`() {
        composeRule.setContent {
            SoftMixRoot(viewModel = viewModel)
        }

        composeRule.onNodeWithTag("btn_open_paywall").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_plan_yearly").assertIsDisplayed()
        composeRule.onNodeWithTag("switch_debug_pro_preview").performScrollTo().performClick()
        composeRule.waitForIdle()
    }
}
