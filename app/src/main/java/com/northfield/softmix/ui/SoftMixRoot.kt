package com.northfield.softmix.ui

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.softmix.R
import com.northfield.softmix.domain.QuoteFormatter
import com.northfield.softmix.ui.components.surfaceLabel
import com.northfield.softmix.ui.screens.AdvisorSyncScreen
import com.northfield.softmix.ui.screens.BidCardStackScreen
import com.northfield.softmix.ui.screens.ConfirmDeleteDialog
import com.northfield.softmix.ui.screens.DialDeckScreen
import com.northfield.softmix.ui.screens.ProPaywallSheet
import com.northfield.softmix.ui.screens.RigGarageScreen
import com.northfield.softmix.ui.screens.SavePresetDialog
import com.northfield.softmix.ui.screens.SettingsSheet
import com.northfield.softmix.ui.theme.SoftMixTheme

private const val PRIVACY_POLICY_URL =
    "https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#soft-mix"

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SoftMixRoot(
    viewModel: SoftMixViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity
    val snackbarHostState = remember { SnackbarHostState() }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.analyzePhoto(uri)
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importJsonBackup(uri)
        }
    }

    LaunchedEffect(state.toastMessage) {
        val msg = state.toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    SoftMixTheme(
        themeMode = state.preferences.themeMode,
        useDynamicColor = state.preferences.useDynamicColor,
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                SoftMixTopBar(
                    isPro = state.isPro,
                    onOpenPaywall = { viewModel.setShowPaywallSheet(true) },
                    onOpenSettings = { viewModel.setShowSettingsSheet(true) },
                )
            },
            bottomBar = {
                NavigationBar(modifier = Modifier.testTag("bottom_nav_bar")) {
                    NavigationBarItem(
                        selected = state.activeTab == SoftMixTab.DIAL,
                        onClick = { viewModel.selectTab(SoftMixTab.DIAL) },
                        icon = { Icon(Icons.Filled.Speed, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_dial), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("nav_dial"),
                    )
                    NavigationBarItem(
                        selected = state.activeTab == SoftMixTab.BID,
                        onClick = { viewModel.selectTab(SoftMixTab.BID) },
                        icon = { Icon(Icons.Filled.Calculate, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_bid), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("nav_bid"),
                    )
                    NavigationBarItem(
                        selected = state.activeTab == SoftMixTab.RIGS,
                        onClick = { viewModel.selectTab(SoftMixTab.RIGS) },
                        icon = { Icon(Icons.Filled.Garage, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_rigs), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("nav_rigs"),
                    )
                    NavigationBarItem(
                        selected = state.activeTab == SoftMixTab.ADVISOR,
                        onClick = { viewModel.selectTab(SoftMixTab.ADVISOR) },
                        icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null) },
                        label = { Text(stringResource(R.string.nav_ai_sync), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("nav_ai_sync"),
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (state.activeTab) {
                    SoftMixTab.DIAL -> DialDeckScreen(
                        input = state.proportionerInput,
                        result = state.proportionerResult,
                        onSelectSurface = viewModel::selectSurface,
                        onSelectDeliveryMethod = viewModel::selectDeliveryMethod,
                        onUpdateSourceSh = viewModel::updateSourceSh,
                        onUpdateShDial = viewModel::updateShDial,
                        onUpdateWaterDial = viewModel::updateWaterDial,
                        onUpdateTargetSh = viewModel::updateTargetSh,
                        onUpdateBatchTank = viewModel::updateBatchTankGallons,
                        onUpdateSurfactant = viewModel::updateSurfactantOz,
                        onSelectDownstreamRatio = viewModel::updateDownstreamRatio,
                        onSnapRecommendedDial = viewModel::snapToRecommendedDial,
                        onOpenSavePreset = { viewModel.setShowSavePresetDialog(true) },
                        onSendToBid = viewModel::sendCurrentMixToBid,
                    )

                    SoftMixTab.BID -> BidCardStackScreen(
                        input = state.bidInput,
                        result = state.bidResult,
                        savedQuotes = state.quotes,
                        isPro = state.isPro,
                        onUpdateClientLabel = viewModel::updateBidClientLabel,
                        onSelectSurface = viewModel::selectBidSurface,
                        onUpdateLength = viewModel::updateBidLength,
                        onUpdateWidth = viewModel::updateBidWidth,
                        onUpdateDirectSqFt = viewModel::updateBidDirectSqFt,
                        onToggleDirectSqFt = viewModel::toggleDirectSqFt,
                        onUpdateLinearFt = viewModel::updateBidLinearFt,
                        onSelectPitch = viewModel::selectPitchMultiplier,
                        onUpdateRatePerSqFt = viewModel::updateBidRatePerSqFt,
                        onUpdateMinCharge = viewModel::updateMinimumCharge,
                        onSelectPackageTier = viewModel::selectPackageTier,
                        onSaveQuote = viewModel::saveCurrentQuote,
                        onShareSms = { surfaceLabel, tierLabel ->
                            val intent = viewModel.buildShareSmsIntent(surfaceLabel, tierLabel)
                            context.startActivity(Intent.createChooser(intent, surfaceLabel))
                        },
                        onExportCsv = {
                            viewModel.exportCsvAndShare { intent ->
                                context.startActivity(Intent.createChooser(intent, "CSV"))
                            }
                        },
                        onExportPdf = { surfaceLabel ->
                            viewModel.exportPdfAndShare(surfaceLabel) { intent ->
                                context.startActivity(Intent.createChooser(intent, "PDF"))
                            }
                        },
                        onRequestDeleteQuote = viewModel::requestDelete,
                    )

                    SoftMixTab.RIGS -> RigGarageScreen(
                        presets = state.presets,
                        quotes = state.quotes,
                        onPinWidget = viewModel::pinPresetToWidget,
                        onLoadPreset = viewModel::loadPresetToDial,
                        onRequestDeletePreset = viewModel::requestDelete,
                        onExportJsonBackup = {
                            viewModel.exportJsonBackupAndShare { intent ->
                                context.startActivity(Intent.createChooser(intent, "JSON"))
                            }
                        },
                        onImportJsonBackup = {
                            importJsonLauncher.launch(arrayOf("application/json", "text/plain"))
                        },
                    )

                    SoftMixTab.ADVISOR -> AdvisorSyncScreen(
                        activeReport = state.activeReport,
                        isAnalyzing = state.isAnalyzingPhoto,
                        cloudSync = state.cloudSync,
                        isPro = state.isPro,
                        onPickPhoto = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        onRunSampleAnalysis = { viewModel.analyzePhoto(null) },
                        onApplyAiSh = viewModel::applyAiRecommendedSh,
                        onGoogleSignIn = {
                            if (activity != null) {
                                viewModel.signInWithGoogle(activity)
                            }
                        },
                        onSyncNow = viewModel::syncCloudNow,
                        onSignOut = viewModel::signOutCloud,
                        onOpenPaywall = { viewModel.setShowPaywallSheet(true) },
                    )
                }
            }
        }

        if (state.showPaywallSheet) {
            ProPaywallSheet(
                billing = state.billing,
                isPro = state.isPro,
                debugPreviewEnabled = state.preferences.debugProPreview,
                onSelectPlan = { productId ->
                    if (activity != null) {
                        viewModel.launchBillingPurchase(activity, productId)
                    }
                },
                onRestorePurchases = viewModel::restorePurchases,
                onToggleDebugPreview = viewModel::setDebugProPreview,
                onDismiss = { viewModel.setShowPaywallSheet(false) },
            )
        }

        if (state.showSettingsSheet) {
            SettingsSheet(
                preferences = state.preferences,
                onUpdateAppearance = viewModel::updateAppearance,
                onUpdateChemicalPricing = viewModel::updateChemicalPricing,
                onUpdateCompanyProfile = viewModel::updateCompanyProfile,
                onOpenPrivacyPolicy = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PRIVACY_POLICY_URL))
                    context.startActivity(intent)
                },
                onDismiss = { viewModel.setShowSettingsSheet(false) },
            )
        }

        if (state.showSavePresetDialog) {
            val defaultName = "${surfaceLabel(state.proportionerInput.surface)} " +
                "(${QuoteFormatter.formatNum(state.proportionerResult.outputShPercent)}%)"
            SavePresetDialog(
                defaultName = defaultName,
                onSave = { name -> viewModel.saveRigPreset(name, pinToWidget = true) },
                onDismiss = { viewModel.setShowSavePresetDialog(false) },
            )
        }

        state.pendingDelete?.let { target ->
            ConfirmDeleteDialog(
                target = target,
                onConfirm = viewModel::confirmDelete,
                onDismiss = viewModel::cancelDelete,
            )
        }
    }
}

@Composable
private fun SoftMixTopBar(
    isPro: Boolean,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = stringResource(R.string.app_tagline),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilledTonalButton(
                    onClick = onOpenPaywall,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("btn_open_paywall"),
                ) {
                    Icon(Icons.Filled.WorkspacePremium, contentDescription = stringResource(R.string.cd_pro_paywall))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isPro) {
                            stringResource(R.string.action_pro_badge)
                        } else {
                            stringResource(R.string.action_upgrade_badge)
                        },
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("btn_open_settings"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = stringResource(R.string.cd_settings),
                    )
                }
            }
        }
    }
}
