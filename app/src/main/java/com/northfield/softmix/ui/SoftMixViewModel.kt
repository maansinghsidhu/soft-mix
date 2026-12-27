package com.northfield.softmix.ui

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.softmix.data.ai.StainSafetyReport
import com.northfield.softmix.data.ai.SubstrateStainAdvisor
import com.northfield.softmix.data.billing.BillingUiState
import com.northfield.softmix.data.billing.SoftMixBillingManager
import com.northfield.softmix.data.export.QuotePdfExporter
import com.northfield.softmix.data.local.AiAdvisoryEntity
import com.northfield.softmix.data.local.RigPresetEntity
import com.northfield.softmix.data.local.SoftMixDatabase
import com.northfield.softmix.data.local.WashQuoteEntity
import com.northfield.softmix.data.preferences.SettingsDataStore
import com.northfield.softmix.data.preferences.SoftMixPreferences
import com.northfield.softmix.data.preferences.ThemeMode
import com.northfield.softmix.data.sync.CloudSyncManager
import com.northfield.softmix.data.sync.CloudSyncState
import com.northfield.softmix.domain.AreaBidInput
import com.northfield.softmix.domain.AreaBidResult
import com.northfield.softmix.domain.BidEstimatorEngine
import com.northfield.softmix.domain.BidPackageTier
import com.northfield.softmix.domain.DeliveryMethod
import com.northfield.softmix.domain.DownstreamRatio
import com.northfield.softmix.domain.PitchMultiplier
import com.northfield.softmix.domain.ProportionerEngine
import com.northfield.softmix.domain.ProportionerInput
import com.northfield.softmix.domain.ProportionerResult
import com.northfield.softmix.domain.QuoteFormatter
import com.northfield.softmix.domain.SurfaceType
import com.northfield.softmix.widget.SoftMixRigWidget
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SoftMixTab {
    DIAL,
    BID,
    RIGS,
    ADVISOR,
}

data class PendingDeleteTarget(
    val id: String,
    val label: String,
    val isQuote: Boolean,
)

data class SoftMixUiState(
    val activeTab: SoftMixTab = SoftMixTab.DIAL,
    val proportionerInput: ProportionerInput = ProportionerInput(),
    val proportionerResult: ProportionerResult = ProportionerEngine.calculate(ProportionerInput()),
    val bidInput: AreaBidInput = AreaBidInput(),
    val bidResult: AreaBidResult = BidEstimatorEngine.calculate(AreaBidInput()),
    val presets: List<RigPresetEntity> = emptyList(),
    val quotes: List<WashQuoteEntity> = emptyList(),
    val advisories: List<AiAdvisoryEntity> = emptyList(),
    val activeReport: StainSafetyReport? = null,
    val isAnalyzingPhoto: Boolean = false,
    val preferences: SoftMixPreferences = SoftMixPreferences(),
    val billing: BillingUiState = BillingUiState(),
    val cloudSync: CloudSyncState = CloudSyncState(),
    val showSettingsSheet: Boolean = false,
    val showPaywallSheet: Boolean = false,
    val showSavePresetDialog: Boolean = false,
    val pendingDelete: PendingDeleteTarget? = null,
    val toastMessage: String? = null,
) {
    val isPro: Boolean
        get() = billing.isProActive || preferences.debugProPreview
}

class SoftMixViewModel @JvmOverloads constructor(
    application: Application,
    private val database: SoftMixDatabase = SoftMixDatabase.getInstance(application),
    private val settingsStore: SettingsDataStore = SettingsDataStore(application),
    private val billingManager: SoftMixBillingManager = SoftMixBillingManager(application),
    private val stainAdvisor: SubstrateStainAdvisor = SubstrateStainAdvisor(application),
    private val cloudSyncManager: CloudSyncManager = CloudSyncManager(application),
    private val exporter: QuotePdfExporter = QuotePdfExporter(application),
) : AndroidViewModel(application) {

    private data class DraftState(
        val activeTab: SoftMixTab = SoftMixTab.DIAL,
        val proportionerInput: ProportionerInput = ProportionerInput(),
        val bidInput: AreaBidInput = AreaBidInput(),
        val activeReport: StainSafetyReport? = null,
        val isAnalyzingPhoto: Boolean = false,
        val showSettingsSheet: Boolean = false,
        val showPaywallSheet: Boolean = false,
        val showSavePresetDialog: Boolean = false,
        val pendingDelete: PendingDeleteTarget? = null,
        val toastMessage: String? = null,
    )

    private val draftFlow = MutableStateFlow(DraftState())

    private val persistedFlow = combine(
        database.rigPresetDao().observeAll(),
        database.washQuoteDao().observeAll(),
        database.aiAdvisoryDao().observeAll(),
        settingsStore.preferencesFlow,
    ) { presets, quotes, advisories, prefs ->
        PersistedSnapshot(presets, quotes, advisories, prefs)
    }

    val uiState: StateFlow<SoftMixUiState> = combine(
        draftFlow,
        persistedFlow,
        billingManager.billingState,
        cloudSyncManager.syncState,
    ) { draft, persisted, billing, sync ->
        val syncedPropInput = draft.proportionerInput.copy(
            shPricePerGal = persisted.prefs.shCostPerGal,
            surfactantPricePerGal = persisted.prefs.surfactantCostPerGal,
        )
        val syncedBidInput = draft.bidInput.copy(
            shPricePerGal = persisted.prefs.shCostPerGal,
            surfactantPricePerGal = persisted.prefs.surfactantCostPerGal,
        )
        SoftMixUiState(
            activeTab = draft.activeTab,
            proportionerInput = syncedPropInput,
            proportionerResult = ProportionerEngine.calculate(syncedPropInput),
            bidInput = syncedBidInput,
            bidResult = BidEstimatorEngine.calculate(syncedBidInput),
            presets = persisted.presets,
            quotes = persisted.quotes,
            advisories = persisted.advisories,
            activeReport = draft.activeReport,
            isAnalyzingPhoto = draft.isAnalyzingPhoto,
            preferences = persisted.prefs,
            billing = billing,
            cloudSync = sync,
            showSettingsSheet = draft.showSettingsSheet,
            showPaywallSheet = draft.showPaywallSheet,
            showSavePresetDialog = draft.showSavePresetDialog,
            pendingDelete = draft.pendingDelete,
            toastMessage = draft.toastMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SoftMixUiState(),
    )

    init {
        billingManager.startConnection()
        cloudSyncManager.refreshAuthState()
    }

    fun onResume() {
        billingManager.onResumeRefresh()
        cloudSyncManager.refreshAuthState()
    }

    fun selectTab(tab: SoftMixTab) {
        draftFlow.update { it.copy(activeTab = tab) }
    }

    fun handleStartDestination(dest: String?) {
        when (dest) {
            "dial" -> selectTab(SoftMixTab.DIAL)
            "bid" -> selectTab(SoftMixTab.BID)
            "rigs" -> selectTab(SoftMixTab.RIGS)
            "advisor" -> selectTab(SoftMixTab.ADVISOR)
        }
    }

    fun selectSurface(surface: SurfaceType) {
        draftFlow.update { state ->
            val recommendedDial = ProportionerEngine.solveRecommendedShDial(
                targetShPercent = surface.recommendedShPercent,
                sourceShPercent = state.proportionerInput.sourceShPercent,
                waterDialPosition = state.proportionerInput.waterDialPosition,
            )
            state.copy(
                proportionerInput = state.proportionerInput.copy(
                    surface = surface,
                    targetShPercent = surface.recommendedShPercent,
                    shDialPosition = recommendedDial,
                    surfactantOzPerGal = surface.defaultSurfactantOzPerGal,
                ),
            )
        }
    }

    fun selectDeliveryMethod(method: DeliveryMethod) {
        draftFlow.update {
            it.copy(proportionerInput = it.proportionerInput.copy(deliveryMethod = method))
        }
    }

    fun updateSourceSh(percent: Double) {
        draftFlow.update {
            it.copy(
                proportionerInput = it.proportionerInput.copy(
                    sourceShPercent = percent.coerceIn(10.0, 12.5),
                ),
            )
        }
    }

    fun updateShDial(position: Double) {
        val clamped = position.coerceIn(0.0, 5.0)
        draftFlow.update {
            it.copy(proportionerInput = it.proportionerInput.copy(shDialPosition = clamped))
        }
    }

    fun updateWaterDial(position: Double) {
        val clamped = position.coerceIn(0.5, 5.0)
        draftFlow.update {
            it.copy(proportionerInput = it.proportionerInput.copy(waterDialPosition = clamped))
        }
    }

    fun updateSurfactantOz(ozPerGal: Double) {
        val clamped = ozPerGal.coerceIn(0.0, 4.0)
        draftFlow.update {
            it.copy(proportionerInput = it.proportionerInput.copy(surfactantOzPerGal = clamped))
        }
    }

    fun updateTargetSh(percent: Double) {
        draftFlow.update {
            val maxSh = it.proportionerInput.sourceShPercent
            it.copy(
                proportionerInput = it.proportionerInput.copy(
                    targetShPercent = percent.coerceIn(0.25, maxSh),
                ),
            )
        }
    }

    fun updateBatchTankGallons(gallons: Double) {
        draftFlow.update {
            it.copy(
                proportionerInput = it.proportionerInput.copy(
                    batchTankGallons = gallons.coerceIn(5.0, 300.0),
                ),
            )
        }
    }

    fun updateDownstreamRatio(ratio: DownstreamRatio) {
        draftFlow.update {
            it.copy(proportionerInput = it.proportionerInput.copy(downstreamRatio = ratio))
        }
    }

    fun snapToRecommendedDial() {
        val current = uiState.value
        val recDial = current.proportionerResult.recommendedShDial
        draftFlow.update {
            it.copy(
                proportionerInput = it.proportionerInput.copy(
                    shDialPosition = recDial,
                    targetShPercent = current.proportionerInput.surface.recommendedShPercent,
                ),
            )
        }
    }

    fun sendCurrentMixToBid() {
        val current = uiState.value
        val prop = current.proportionerInput
        val outSh = current.proportionerResult.outputShPercent.coerceAtLeast(0.5)
        draftFlow.update {
            it.copy(
                activeTab = SoftMixTab.BID,
                bidInput = it.bidInput.copy(
                    surface = prop.surface,
                    sourceShPercent = prop.sourceShPercent,
                    targetShPercent = outSh,
                    surfactantOzPerGal = prop.surfactantOzPerGal,
                    ratePerSqFt = prop.surface.defaultRatePerSqFt,
                ),
            )
        }
    }

    fun updateBidClientLabel(label: String) {
        draftFlow.update { it.copy(bidInput = it.bidInput.copy(clientLabel = label.take(80))) }
    }

    fun selectBidSurface(surface: SurfaceType) {
        draftFlow.update {
            it.copy(
                bidInput = it.bidInput.copy(
                    surface = surface,
                    targetShPercent = surface.recommendedShPercent,
                    surfactantOzPerGal = surface.defaultSurfactantOzPerGal,
                    ratePerSqFt = surface.defaultRatePerSqFt,
                ),
            )
        }
    }

    fun updateBidLength(value: Double) {
        draftFlow.update { it.copy(bidInput = it.bidInput.copy(lengthFt = value.coerceAtLeast(0.0))) }
    }

    fun updateBidWidth(value: Double) {
        draftFlow.update { it.copy(bidInput = it.bidInput.copy(widthFt = value.coerceAtLeast(0.0))) }
    }

    fun updateBidDirectSqFt(value: Double) {
        draftFlow.update { it.copy(bidInput = it.bidInput.copy(directSqFt = value.coerceAtLeast(0.0))) }
    }

    fun toggleDirectSqFt(useDirect: Boolean) {
        draftFlow.update { it.copy(bidInput = it.bidInput.copy(useDirectSqFt = useDirect)) }
    }

    fun updateBidLinearFt(value: Double) {
        draftFlow.update { it.copy(bidInput = it.bidInput.copy(linearFt = value.coerceAtLeast(0.0))) }
    }

    fun selectPitchMultiplier(pitch: PitchMultiplier) {
        draftFlow.update { it.copy(bidInput = it.bidInput.copy(pitchMultiplier = pitch)) }
    }

    fun updateBidRatePerSqFt(rate: Double) {
        draftFlow.update { it.copy(bidInput = it.bidInput.copy(ratePerSqFt = rate.coerceAtLeast(0.0))) }
    }

    fun updateMinimumCharge(minUsd: Double) {
        draftFlow.update { it.copy(bidInput = it.bidInput.copy(minimumChargeUsd = minUsd.coerceAtLeast(0.0))) }
    }

    fun selectPackageTier(tier: BidPackageTier) {
        draftFlow.update { it.copy(bidInput = it.bidInput.copy(selectedTier = tier)) }
    }

    fun saveCurrentQuote() {
        val current = uiState.value
        val input = current.bidInput
        val result = current.bidResult
        val entity = WashQuoteEntity(
            id = UUID.randomUUID().toString(),
            clientLabel = input.clientLabel.ifBlank { input.surface.name },
            surfaceName = input.surface.name,
            baseSqFt = result.baseSqFt,
            effectiveSqFt = result.effectiveSqFt,
            pitchLabel = input.pitchMultiplier.label,
            targetShPercent = input.targetShPercent,
            mixGallonsNeeded = result.mixGallonsNeeded,
            shGallonsNeeded = result.shGallonsNeeded,
            surfactantOzNeeded = result.surfactantOuncesNeeded,
            chemicalCostUsd = result.chemicalCostUsd,
            selectedTierName = input.selectedTier.name,
            goodPriceUsd = result.goodPriceUsd,
            betterPriceUsd = result.betterPriceUsd,
            bestPriceUsd = result.bestPriceUsd,
            selectedPriceUsd = result.selectedPriceUsd,
            grossMarginPercent = result.grossMarginPercent,
            createdAtEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            database.washQuoteDao().upsert(entity)
            draftFlow.update { it.copy(toastMessage = "Quote saved (${QuoteFormatter.formatUsd(result.selectedPriceUsd)})") }
        }
    }

    fun setShowSavePresetDialog(show: Boolean) {
        draftFlow.update { it.copy(showSavePresetDialog = show) }
    }

    fun saveRigPreset(name: String, pinToWidget: Boolean = true) {
        val current = uiState.value
        val input = current.proportionerInput
        val result = current.proportionerResult
        val presetId = UUID.randomUUID().toString()
        val presetName = name.trim().ifBlank { "${input.surface.name} (${QuoteFormatter.formatNum(result.outputShPercent)}%)" }
        val entity = RigPresetEntity(
            id = presetId,
            name = presetName,
            surfaceName = input.surface.name,
            deliveryMethodName = input.deliveryMethod.name,
            sourceShPercent = input.sourceShPercent,
            targetShPercent = result.outputShPercent,
            shDialPosition = input.shDialPosition,
            waterDialPosition = input.waterDialPosition,
            surfactantOzPerGal = input.surfactantOzPerGal,
            batchTankGallons = input.batchTankGallons,
            systemGpm = input.systemGpm,
            downstreamRatioName = input.downstreamRatio.name,
            isPinnedToWidget = pinToWidget,
            updatedAtEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            database.rigPresetDao().upsert(entity)
            if (pinToWidget) {
                database.rigPresetDao().pinSingleRig(presetId)
                syncWidgetFromPreset(entity)
            }
            draftFlow.update {
                it.copy(
                    showSavePresetDialog = false,
                    toastMessage = "Saved preset: $presetName",
                )
            }
        }
    }

    fun pinPresetToWidget(preset: RigPresetEntity) {
        viewModelScope.launch {
            database.rigPresetDao().pinSingleRig(preset.id)
            syncWidgetFromPreset(preset)
            draftFlow.update { it.copy(toastMessage = "Pinned to Home Widget: ${preset.name}") }
        }
    }

    fun loadPresetToDial(preset: RigPresetEntity) {
        val surface = SurfaceType.entries.firstOrNull { it.name == preset.surfaceName } ?: SurfaceType.VINYL_SIDING
        val method = DeliveryMethod.entries.firstOrNull { it.name == preset.deliveryMethodName }
            ?: DeliveryMethod.PROPORTIONER_VALVE
        val ratio = DownstreamRatio.entries.firstOrNull { it.name == preset.downstreamRatioName }
            ?: DownstreamRatio.RATIO_10_1
        draftFlow.update {
            it.copy(
                activeTab = SoftMixTab.DIAL,
                proportionerInput = it.proportionerInput.copy(
                    surface = surface,
                    deliveryMethod = method,
                    sourceShPercent = preset.sourceShPercent,
                    targetShPercent = preset.targetShPercent,
                    shDialPosition = preset.shDialPosition,
                    waterDialPosition = preset.waterDialPosition,
                    surfactantOzPerGal = preset.surfactantOzPerGal,
                    batchTankGallons = preset.batchTankGallons,
                    systemGpm = preset.systemGpm,
                    downstreamRatio = ratio,
                ),
            )
        }
    }

    private suspend fun syncWidgetFromPreset(preset: RigPresetEntity) {
        val dialSummary = "Dial ${QuoteFormatter.formatNum(preset.shDialPosition)} / " +
            "${QuoteFormatter.formatNum(preset.waterDialPosition)} · " +
            "${QuoteFormatter.formatNum(preset.surfactantOzPerGal)} oz/gal"
        val ratioLabel = DownstreamRatio.entries.firstOrNull { it.name == preset.downstreamRatioName }?.label ?: "10:1"
        val mixRatio = "$ratioLabel · ${QuoteFormatter.formatNum(preset.sourceShPercent)}% src"
        settingsStore.updateWidgetSummary(
            rigTitle = preset.name,
            targetSh = "${QuoteFormatter.formatNum(preset.targetShPercent)}% SH",
            dialSummary = dialSummary,
            mixRatio = mixRatio,
        )
        SoftMixRigWidget.refreshAll(getApplication())
    }

    fun requestDelete(target: PendingDeleteTarget) {
        draftFlow.update { it.copy(pendingDelete = target) }
    }

    fun cancelDelete() {
        draftFlow.update { it.copy(pendingDelete = null) }
    }

    fun confirmDelete() {
        val target = draftFlow.value.pendingDelete ?: return
        viewModelScope.launch {
            if (target.isQuote) {
                database.washQuoteDao().deleteById(target.id)
            } else {
                database.rigPresetDao().deleteById(target.id)
            }
            draftFlow.update { it.copy(pendingDelete = null, toastMessage = "Deleted ${target.label}") }
        }
    }

    fun analyzePhoto(uri: Uri?) {
        val surface = uiState.value.proportionerInput.surface
        draftFlow.update { it.copy(isAnalyzingPhoto = true) }
        viewModelScope.launch {
            val report = stainAdvisor.analyzePhoto(uri, surface)
            val entity = AiAdvisoryEntity(
                id = UUID.randomUUID().toString(),
                sourceLabel = if (uri == null) "Field Sample" else "Property Photo",
                stainCategory = report.stainCategory,
                detectedSubstrate = report.detectedSubstrate,
                delicateSurfaceFlags = report.delicateSurfaceFlags.joinToString("; "),
                safeShRangeLabel = report.safeShRangeLabel,
                recommendedShPercent = report.recommendedShPercent,
                checklistSummary = report.surfactantPrepChecklist.joinToString(" • "),
                isLiveAi = report.isLiveAi,
                createdAtEpochMs = System.currentTimeMillis(),
            )
            database.aiAdvisoryDao().upsert(entity)
            draftFlow.update {
                it.copy(
                    isAnalyzingPhoto = false,
                    activeReport = report,
                )
            }
        }
    }

    fun applyAiRecommendedSh(recommendedSh: Double) {
        val current = uiState.value
        val dial = ProportionerEngine.solveRecommendedShDial(
            targetShPercent = recommendedSh,
            sourceShPercent = current.proportionerInput.sourceShPercent,
            waterDialPosition = current.proportionerInput.waterDialPosition,
        )
        draftFlow.update {
            it.copy(
                activeTab = SoftMixTab.DIAL,
                proportionerInput = it.proportionerInput.copy(
                    targetShPercent = recommendedSh,
                    shDialPosition = dial,
                ),
                toastMessage = "Applied ${QuoteFormatter.formatNum(recommendedSh)}% SH to dial",
            )
        }
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSyncManager.signInWithGoogle(activity)
        }
    }

    fun signOutCloud() {
        cloudSyncManager.signOut()
    }

    fun syncCloudNow() {
        val current = uiState.value
        if (!current.isPro) {
            setShowPaywallSheet(true)
            return
        }
        viewModelScope.launch {
            val result = cloudSyncManager.syncRecords(
                presets = current.presets,
                quotes = current.quotes,
                advisories = current.advisories,
                companyName = current.preferences.companyName,
            )
            if (result.isSuccess) {
                settingsStore.updateLastSynced(System.currentTimeMillis())
            }
        }
    }

    fun buildShareSmsIntent(surfaceLabel: String, tierLabel: String): Intent {
        val current = uiState.value
        val summary = QuoteFormatter.formatSmsSummary(
            companyName = current.preferences.companyName,
            clientLabel = current.bidInput.clientLabel,
            surfaceLabel = surfaceLabel,
            tierLabel = tierLabel,
            bid = current.bidResult,
            targetShPercent = current.bidInput.targetShPercent,
        )
        return exporter.shareTextIntent(summary, "Wash Estimate — $surfaceLabel")
    }

    fun exportCsvAndShare(onIntentReady: (Intent) -> Unit) {
        val current = uiState.value
        viewModelScope.launch {
            val file = exporter.writeCsvExport(current.quotes)
            onIntentReady(exporter.shareFileIntent(file, "text/csv", "SoftMix Quotes CSV"))
        }
    }

    fun exportPdfAndShare(
        surfaceLabel: String,
        onIntentReady: (Intent) -> Unit,
    ) {
        val current = uiState.value
        if (!current.isPro) {
            setShowPaywallSheet(true)
            return
        }
        viewModelScope.launch {
            val file = exporter.generateQuotePdf(
                companyName = current.preferences.companyName,
                companyPhone = current.preferences.companyPhone,
                clientLabel = current.bidInput.clientLabel,
                surfaceLabel = surfaceLabel,
                pitchLabel = current.bidInput.pitchMultiplier.label,
                targetShPercent = current.bidInput.targetShPercent,
                bid = current.bidResult,
            )
            onIntentReady(exporter.shareFileIntent(file, "application/pdf", "Wash Proposal PDF"))
        }
    }

    fun exportJsonBackupAndShare(onIntentReady: (Intent) -> Unit) {
        val current = uiState.value
        viewModelScope.launch {
            val file = exporter.writeJsonBackup(current.presets, current.quotes)
            onIntentReady(exporter.shareFileIntent(file, "application/json", "SoftMix Backup JSON"))
        }
    }

    fun importJsonBackup(uri: Uri) {
        viewModelScope.launch {
            exporter.parseJsonBackup(uri)
                .onSuccess { bundle ->
                    if (bundle.presets.isNotEmpty()) {
                        database.rigPresetDao().upsertAll(bundle.presets)
                    }
                    if (bundle.quotes.isNotEmpty()) {
                        database.washQuoteDao().upsertAll(bundle.quotes)
                    }
                    draftFlow.update {
                        it.copy(
                            toastMessage = "Imported ${bundle.presets.size} rigs & ${bundle.quotes.size} quotes",
                        )
                    }
                }
                .onFailure { err ->
                    draftFlow.update { it.copy(toastMessage = err.message ?: "Import failed") }
                }
        }
    }

    fun setShowSettingsSheet(show: Boolean) {
        draftFlow.update { it.copy(showSettingsSheet = show) }
    }

    fun setShowPaywallSheet(show: Boolean) {
        draftFlow.update { it.copy(showPaywallSheet = show) }
    }

    fun updateAppearance(themeMode: ThemeMode, useDynamicColor: Boolean) {
        viewModelScope.launch {
            settingsStore.updateAppearance(themeMode, useDynamicColor)
        }
    }

    fun updateChemicalPricing(sourceSh: Double, shCost: Double, surfCost: Double) {
        viewModelScope.launch {
            settingsStore.updateChemicalPricing(sourceSh, shCost, surfCost)
        }
        updateSourceSh(sourceSh)
    }

    fun updateCompanyProfile(name: String, phone: String) {
        viewModelScope.launch {
            settingsStore.updateCompanyProfile(name, phone)
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        billingManager.setDebugPreviewEnabled(enabled)
        viewModelScope.launch {
            settingsStore.setDebugProPreview(enabled)
        }
    }

    fun launchBillingPurchase(activity: Activity, productId: String) {
        billingManager.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun clearToast() {
        draftFlow.update { it.copy(toastMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        billingManager.endConnection()
    }

    private data class PersistedSnapshot(
        val presets: List<RigPresetEntity>,
        val quotes: List<WashQuoteEntity>,
        val advisories: List<AiAdvisoryEntity>,
        val prefs: SoftMixPreferences,
    )
}
