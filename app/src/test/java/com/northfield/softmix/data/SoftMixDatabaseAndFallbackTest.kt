package com.northfield.softmix.data

import android.app.Application
import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.northfield.softmix.data.ai.SubstrateStainAdvisor
import com.northfield.softmix.data.billing.BillingUiState
import com.northfield.softmix.data.billing.SoftMixBillingManager
import com.northfield.softmix.data.export.QuotePdfExporter
import com.northfield.softmix.data.local.RigPresetEntity
import com.northfield.softmix.data.local.SoftMixDatabase
import com.northfield.softmix.data.local.WashQuoteEntity
import com.northfield.softmix.data.preferences.SettingsDataStore
import com.northfield.softmix.data.preferences.ThemeMode
import com.northfield.softmix.data.sync.CloudSyncManager
import com.northfield.softmix.domain.SurfaceType
import com.northfield.softmix.ui.SoftMixTab
import com.northfield.softmix.ui.SoftMixViewModel
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SoftMixDatabaseAndFallbackTest {
    private lateinit var context: Context
    private lateinit var database: SoftMixDatabase

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, SoftMixDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `room upsert and pin single rig works reliably`() = runTest {
        val dao = database.rigPresetDao()
        val first = RigPresetEntity(
            id = "rig-1",
            name = "Vinyl 10:1",
            surfaceName = SurfaceType.VINYL_SIDING.name,
            deliveryMethodName = "PROPORTIONER_VALVE",
            sourceShPercent = 12.5,
            targetShPercent = 1.2,
            shDialPosition = 0.5,
            waterDialPosition = 5.0,
            surfactantOzPerGal = 0.5,
            batchTankGallons = 50.0,
            systemGpm = 5.5,
            downstreamRatioName = "RATIO_10_1",
            isPinnedToWidget = true,
            updatedAtEpochMs = 100L,
        )
        val second = first.copy(id = "rig-2", name = "Roof 4%", isPinnedToWidget = false)
        dao.upsertAll(listOf(first, second))
        dao.pinSingleRig("rig-2")

        val pinned = dao.getPinnedRig()
        assertNotNull(pinned)
        assertEquals("rig-2", pinned?.id)
    }

    @Test
    fun `wash quote upsert and delete roundtrip`() = runTest {
        val dao = database.washQuoteDao()
        val quote = WashQuoteEntity(
            id = "q-1",
            clientLabel = "Cedar Lane",
            surfaceName = SurfaceType.CONCRETE.name,
            baseSqFt = 1000.0,
            effectiveSqFt = 1000.0,
            pitchLabel = "1.00x",
            targetShPercent = 3.0,
            mixGallonsNeeded = 7.4,
            shGallonsNeeded = 1.78,
            surfactantOzNeeded = 3.0,
            chemicalCostUsd = 8.30,
            selectedTierName = "GOOD",
            goodPriceUsd = 250.0,
            betterPriceUsd = 305.0,
            bestPriceUsd = 370.0,
            selectedPriceUsd = 250.0,
            grossMarginPercent = 96.7,
            createdAtEpochMs = 200L,
        )
        dao.upsert(quote)
        assertEquals(1, dao.getAllSnapshot().size)
        dao.deleteById("q-1")
        assertTrue(dao.getAllSnapshot().isEmpty())
    }

    @Test
    fun `stain advisor returns deterministic offline preview when uri is null`() = runTest {
        val advisor = SubstrateStainAdvisor(context)
        val report = advisor.analyzePhoto(imageUri = null, selectedSurface = SurfaceType.SHINGLE_ROOF)
        assertFalse(report.isLiveAi)
        assertEquals(4.0, report.recommendedShPercent, 0.01)
        assertTrue(report.surfactantPrepChecklist.isNotEmpty())
    }

    @Test
    fun `settings datastore persists appearance and pricing`() = runTest {
        val store = SettingsDataStore(context)
        store.updateAppearance(ThemeMode.DARK, useDynamicColor = false)
        store.updateChemicalPricing(12.5, 4.75, 36.0)
        val snap = store.getSnapshot()
        assertEquals(ThemeMode.DARK, snap.themeMode)
        assertEquals(4.75, snap.shCostPerGal, 0.01)
    }

    @Test
    fun `billing default catalog contains all three commercial skus and tracks pending separately`() {
        val defaults = BillingUiState.defaultPlanMap()
        assertTrue(defaults.containsKey(BillingUiState.PRODUCT_PRO_MONTHLY))
        assertTrue(defaults.containsKey(BillingUiState.PRODUCT_PRO_YEARLY))
        assertTrue(defaults.containsKey(BillingUiState.PRODUCT_PRO_LIFETIME))
        val pendingState = BillingUiState(hasPendingSub = true, hasPendingInApp = false)
        assertTrue(pendingState.hasPendingPurchase)
    }

    @Test
    fun `viewmodel restores tab and bid input across SavedStateHandle recreation`() {
        val app = context as Application
        val handle = SavedStateHandle()
        val firstVm = SoftMixViewModel(
            application = app,
            savedStateHandle = handle,
            database = database,
            settingsStore = SettingsDataStore(app),
            billingManager = SoftMixBillingManager(app),
            stainAdvisor = SubstrateStainAdvisor(app),
            cloudSyncManager = CloudSyncManager(app),
            exporter = QuotePdfExporter(app),
        )
        firstVm.selectTab(SoftMixTab.BID)
        firstVm.updateBidInput { it.copy(clientLabel = "Pinecrest Roof") }

        val restoredVm = SoftMixViewModel(
            application = app,
            savedStateHandle = handle,
            database = database,
            settingsStore = SettingsDataStore(app),
            billingManager = SoftMixBillingManager(app),
            stainAdvisor = SubstrateStainAdvisor(app),
            cloudSyncManager = CloudSyncManager(app),
            exporter = QuotePdfExporter(app),
        )
        assertEquals(SoftMixTab.BID, restoredVm.uiState.value.activeTab)
        assertEquals("Pinecrest Roof", restoredVm.uiState.value.bidInput.clientLabel)
    }
}
