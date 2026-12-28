package com.northfield.softmix.ui

import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.northfield.softmix.BuildConfig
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
import com.northfield.softmix.domain.DeliveryMethod
import com.northfield.softmix.domain.DownstreamRatio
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
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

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
    val isCloudAccount: Boolean = false,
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
        get() = billing.isProActive || (BuildConfig.DEBUG && preferences.debugProPreview)
}

private const val KEY_TAB = "draft_tab"
private const val KEY_PROP = "draft_prop"
private const val KEY_BID = "draft_bid"
private const val KEY_REPORT = "draft_report"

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

private fun restoreDraft(handle: SavedStateHandle, codec: Json): DraftState {
    val tabName = handle.get<String>(KEY_TAB)
    val tab = SoftMixTab.entries.firstOrNull { it.name == tabName } ?: SoftMixTab.DIAL
    val prop = handle.get<String>(KEY_PROP)?.let {
        runCatching { codec.decodeFromString<ProportionerInput>(it) }.getOrNull()
    } ?: ProportionerInput()
    val bid = handle.get<String>(KEY_BID)?.let {
        runCatching { codec.decodeFromString<AreaBidInput>(it) }.getOrNull()
    } ?: AreaBidInput()
    val report = handle.get<String>(KEY_REPORT)?.let {
        runCatching { codec.decodeFromString<StainSafetyReport>(it) }.getOrNull()
    }
    return DraftState(
        activeTab = tab,
        proportionerInput = prop,
        bidInput = bid,
        activeReport = report,
    )
}

private suspend fun syncWidgetFromPreset(
    context: Context,
    settingsStore: SettingsDataStore,
    preset: RigPresetEntity,
) {
    val dialSummary = "Dial ${QuoteFormatter.formatNum(preset.shDialPosition)} / " +
        "${QuoteFormatter.formatNum(preset.waterDialPosition)} · " +
        "${QuoteFormatter.formatNum(preset.surfactantOzPerGal)} oz/gal"
    val ratioLabel = DownstreamRatio.entries
        .firstOrNull { it.name == preset.downstreamRatioName }?.label ?: "10:1"
    val mixRatio = "$ratioLabel · ${QuoteFormatter.formatNum(preset.sourceShPercent)}% src"
    settingsStore.updateWidgetSummary(
        rigTitle = preset.name,
        targetSh = "${QuoteFormatter.formatNum(preset.targetShPercent)}% SH",
        dialSummary = dialSummary,
        mixRatio = mixRatio,
    )
    SoftMixRigWidget.refreshAll(context)
}

class SoftMixViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
    private val database: SoftMixDatabase = SoftMixDatabase.getInstance(application),
    private val settingsStore: SettingsDataStore = SettingsDataStore(application),
    private val billingManager: SoftMixBillingManager = SoftMixBillingManager(application),
    private val stainAdvisor: SubstrateStainAdvisor = SubstrateStainAdvisor(application),
    private val cloudSyncManager: CloudSyncManager = CloudSyncManager(application),
    private val exporter: QuotePdfExporter = QuotePdfExporter(application),
) : AndroidViewModel(application) {
    private val json = Json { ignoreUnknownKeys = true }

    private val draftFlow = MutableStateFlow(restoreDraft(savedStateHandle, json))

    private fun updateDraft(transform: (DraftState) -> DraftState) {
        draftFlow.update { prev ->
            val next = transform(prev)
            savedStateHandle[KEY_TAB] = next.activeTab.name
            savedStateHandle[KEY_PROP] = json.encodeToString(next.proportionerInput)
            savedStateHandle[KEY_BID] = json.encodeToString(next.bidInput)
            next.activeReport?.let { savedStateHandle[KEY_REPORT] = json.encodeToString(it) }
            next
        }
    }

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
        initialValue = draftFlow.value.let { d ->
            SoftMixUiState(
                activeTab = d.activeTab,
                proportionerInput = d.proportionerInput,
                proportionerResult = ProportionerEngine.calculate(d.proportionerInput),
                bidInput = d.bidInput,
                bidResult = BidEstimatorEngine.calculate(d.bidInput),
                activeReport = d.activeReport,
            )
        },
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
        updateDraft { it.copy(activeTab = tab, toastMessage = null) }
    }

    fun handleStartDestination(dest: String?) {
        when (dest) {
            "dial" -> selectTab(SoftMixTab.DIAL)
            "bid" -> selectTab(SoftMixTab.BID)
            "rigs" -> selectTab(SoftMixTab.RIGS)
            "advisor" -> selectTab(SoftMixTab.ADVISOR)
        }
    }

    fun updateDialInput(transform: (ProportionerInput) -> ProportionerInput) {
        updateDraft { it.copy(proportionerInput = transform(it.proportionerInput)) }
    }

    fun selectDialSurface(surface: SurfaceType) {
        updateDialInput { prev ->
            val recDial = ProportionerEngine.solveRecommendedShDial(
                targetShPercent = surface.recommendedShPercent,
                sourceShPercent = prev.sourceShPercent,
                waterDialPosition = prev.waterDialPosition,
            )
            prev.copy(
                surface = surface,
                targetShPercent = surface.recommendedShPercent,
                shDialPosition = recDial,
                surfactantOzPerGal = surface.defaultSurfactantOzPerGal,
            )
        }
    }

    fun snapToRecommendedDial() {
        val current = uiState.value
        val recDial = current.proportionerResult.recommendedShDial
        updateDialInput {
            it.copy(
                shDialPosition = recDial,
                targetShPercent = current.proportionerInput.surface.recommendedShPercent,
            )
        }
    }

    fun sendCurrentMixToBid() {
        val current = uiState.value
        val prop = current.proportionerInput
        val outSh = current.proportionerResult.outputShPercent.coerceAtLeast(0.5)
        updateDraft {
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

    fun updateBidInput(transform: (AreaBidInput) -> AreaBidInput) {
        updateDraft { it.copy(bidInput = transform(it.bidInput)) }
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
            val priceLabel = QuoteFormatter.formatUsd(result.selectedPriceUsd)
            draftFlow.update { it.copy(toastMessage = "Quote saved ($priceLabel)") }
        }
    }

    fun saveRigPreset(name: String, pinToWidget: Boolean = true) {
        val current = uiState.value
        val input = current.proportionerInput
        val result = current.proportionerResult
        val presetId = UUID.randomUUID().toString()
        val presetName = name.trim().ifBlank {
            "${input.surface.name} (${QuoteFormatter.formatNum(result.outputShPercent)}%)"
        }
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
                syncWidgetFromPreset(getApplication(), settingsStore, entity)
            }
            draftFlow.update {
                it.copy(showSavePresetDialog = false, toastMessage = "Saved preset: $presetName")
            }
        }
    }

    fun pinPresetToWidget(preset: RigPresetEntity) {
        viewModelScope.launch {
            database.rigPresetDao().pinSingleRig(preset.id)
            syncWidgetFromPreset(getApplication(), settingsStore, preset)
            draftFlow.update { it.copy(toastMessage = "Pinned to Home Widget: ${preset.name}") }
        }
    }

    fun loadPresetToDial(preset: RigPresetEntity) {
        val surface = SurfaceType.entries.firstOrNull { it.name == preset.surfaceName }
            ?: SurfaceType.VINYL_SIDING
        val method = DeliveryMethod.entries.firstOrNull { it.name == preset.deliveryMethodName }
            ?: DeliveryMethod.PROPORTIONER_VALVE
        val ratio = DownstreamRatio.entries.firstOrNull { it.name == preset.downstreamRatioName }
            ?: DownstreamRatio.RATIO_10_1
        updateDraft {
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

    fun manageDialogs(
        showSettings: Boolean? = null,
        showPaywall: Boolean? = null,
        showSavePreset: Boolean? = null,
        pendingDelete: PendingDeleteTarget? = null,
        clearDelete: Boolean = false,
    ) {
        draftFlow.update { prev ->
            prev.copy(
                showSettingsSheet = showSettings ?: prev.showSettingsSheet,
                showPaywallSheet = showPaywall ?: prev.showPaywallSheet,
                showSavePresetDialog = showSavePreset ?: prev.showSavePresetDialog,
                pendingDelete = if (clearDelete) null else pendingDelete ?: prev.pendingDelete,
            )
        }
    }

    fun confirmDelete() {
        val target = draftFlow.value.pendingDelete ?: return
        viewModelScope.launch {
            when {
                target.isCloudAccount -> {
                    cloudSyncManager.deleteCloudData()
                    draftFlow.update { it.copy(pendingDelete = null) }
                }
                target.isQuote -> {
                    database.washQuoteDao().deleteById(target.id)
                    draftFlow.update { it.copy(pendingDelete = null, toastMessage = "Deleted ${target.label}") }
                }
                else -> {
                    database.rigPresetDao().deleteById(target.id)
                    draftFlow.update { it.copy(pendingDelete = null, toastMessage = "Deleted ${target.label}") }
                }
            }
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
            updateDraft { it.copy(isAnalyzingPhoto = false, activeReport = report) }
        }
    }

    fun applyAiRecommendedSh(recommendedSh: Double) {
        val current = uiState.value
        val dial = ProportionerEngine.solveRecommendedShDial(
            targetShPercent = recommendedSh,
            sourceShPercent = current.proportionerInput.sourceShPercent,
            waterDialPosition = current.proportionerInput.waterDialPosition,
        )
        updateDraft {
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

    fun handleCloudAction(
        activity: Activity? = null,
        signOut: Boolean = false,
        syncNow: Boolean = false,
        requestDeleteCloud: Boolean = false,
    ) {
        if (requestDeleteCloud) {
            val email = uiState.value.cloudSync.signedInEmail ?: "Cloud Account"
            manageDialogs(
                pendingDelete = PendingDeleteTarget(
                    id = "cloud",
                    label = email,
                    isQuote = false,
                    isCloudAccount = true,
                ),
            )
            return
        }
        if (signOut) {
            cloudSyncManager.signOut()
            return
        }
        if (activity != null) {
            viewModelScope.launch { cloudSyncManager.signInWithGoogle(activity) }
            return
        }
        if (syncNow) {
            val current = uiState.value
            if (!current.isPro) {
                manageDialogs(showPaywall = true)
                return
            }
            viewModelScope.launch {
                val res = cloudSyncManager.syncRecords(
                    presets = current.presets,
                    quotes = current.quotes,
                    advisories = current.advisories,
                    companyName = current.preferences.companyName,
                )
                if (res.isSuccess) {
                    settingsStore.updateLastSynced(System.currentTimeMillis())
                }
            }
        }
    }

    fun shareQuoteOrExport(
        mode: ExportMode,
        surfaceLabel: String = "",
        tierLabel: String = "",
        onIntentReady: (Intent) -> Unit,
    ) {
        val current = uiState.value
        when (mode) {
            ExportMode.SMS -> {
                val summary = QuoteFormatter.formatSmsSummary(
                    companyName = current.preferences.companyName,
                    clientLabel = current.bidInput.clientLabel,
                    surfaceLabel = surfaceLabel,
                    tierLabel = tierLabel,
                    bid = current.bidResult,
                    targetShPercent = current.bidInput.targetShPercent,
                )
                onIntentReady(exporter.shareTextIntent(summary, "Wash Estimate — $surfaceLabel"))
            }
            ExportMode.CSV -> viewModelScope.launch {
                val file = exporter.writeCsvExport(current.quotes)
                onIntentReady(exporter.shareFileIntent(file, "text/csv", "SoftMix Quotes CSV"))
            }
            ExportMode.PDF -> {
                if (!current.isPro) {
                    manageDialogs(showPaywall = true)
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
            ExportMode.JSON -> viewModelScope.launch {
                val file = exporter.writeJsonBackup(current.presets, current.quotes)
                onIntentReady(exporter.shareFileIntent(file, "application/json", "SoftMix Backup JSON"))
            }
        }
    }

    fun importJsonBackup(uri: Uri) {
        viewModelScope.launch {
            exporter.parseJsonBackup(uri)
                .onSuccess { bundle ->
                    if (bundle.presets.isNotEmpty()) database.rigPresetDao().upsertAll(bundle.presets)
                    if (bundle.quotes.isNotEmpty()) database.washQuoteDao().upsertAll(bundle.quotes)
                    val msg = "Imported ${bundle.presets.size} rigs & ${bundle.quotes.size} quotes"
                    draftFlow.update { it.copy(toastMessage = msg) }
                }
                .onFailure { err ->
                    draftFlow.update { it.copy(toastMessage = err.message ?: "Import failed") }
                }
        }
    }

    fun updateSettings(
        themeMode: ThemeMode? = null,
        useDynamicColor: Boolean? = null,
        sourceSh: Double? = null,
        shCost: Double? = null,
        surfCost: Double? = null,
        companyName: String? = null,
        companyPhone: String? = null,
    ) {
        val prev = uiState.value.preferences
        viewModelScope.launch {
            if (themeMode != null || useDynamicColor != null) {
                settingsStore.updateAppearance(
                    themeMode ?: prev.themeMode,
                    useDynamicColor ?: prev.useDynamicColor,
                )
            }
            if (sourceSh != null || shCost != null || surfCost != null) {
                val resolvedSrc = sourceSh ?: prev.sourceShPercent
                settingsStore.updateChemicalPricing(
                    resolvedSrc,
                    shCost ?: prev.shCostPerGal,
                    surfCost ?: prev.surfactantCostPerGal,
                )
                updateDialInput { it.copy(sourceShPercent = resolvedSrc.coerceIn(10.0, 12.5)) }
            }
            if (companyName != null || companyPhone != null) {
                settingsStore.updateCompanyProfile(
                    companyName ?: prev.companyName,
                    companyPhone ?: prev.companyPhone,
                )
            }
        }
    }

    fun handleBillingAction(
        activity: Activity? = null,
        productId: String? = null,
        restore: Boolean = false,
        debugPreview: Boolean? = null,
    ) {
        if (debugPreview != null) {
            billingManager.setDebugPreviewEnabled(debugPreview)
            viewModelScope.launch { settingsStore.setDebugProPreview(debugPreview) }
            return
        }
        if (restore) {
            billingManager.restorePurchases()
            return
        }
        if (activity != null && productId != null) {
            billingManager.launchPurchase(activity, productId)
        }
    }

    fun clearToast() {
        draftFlow.update { it.copy(toastMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        billingManager.endConnection()
    }

    enum class ExportMode {
        SMS,
        CSV,
        PDF,
        JSON,
    }

    private data class PersistedSnapshot(
        val presets: List<RigPresetEntity>,
        val quotes: List<WashQuoteEntity>,
        val advisories: List<AiAdvisoryEntity>,
        val prefs: SoftMixPreferences,
    )
}
