package com.northfield.softmix.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.softmix.R
import com.northfield.softmix.data.ai.StainSafetyReport
import com.northfield.softmix.data.sync.CloudSyncState
import com.northfield.softmix.domain.QuoteFormatter
import com.northfield.softmix.ui.theme.MonoMetricStyle

@Composable
fun AdvisorSyncScreen(
    activeReport: StainSafetyReport?,
    isAnalyzing: Boolean,
    cloudSync: CloudSyncState,
    isPro: Boolean,
    onPickPhoto: () -> Unit,
    onRunSampleAnalysis: () -> Unit,
    onApplyAiSh: (Double) -> Unit,
    onCloudAction: (signIn: Boolean, sync: Boolean, signOut: Boolean, deleteCloud: Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        AiAdvisorCard(
            activeReport = activeReport,
            isAnalyzing = isAnalyzing,
            onPickPhoto = onPickPhoto,
            onRunSampleAnalysis = onRunSampleAnalysis,
            onApplyAiSh = onApplyAiSh,
        )
        CloudSyncCard(
            cloudSync = cloudSync,
            isPro = isPro,
            onGoogleSignIn = { onCloudAction(true, false, false, false) },
            onSyncNow = { onCloudAction(false, true, false, false) },
            onSignOut = { onCloudAction(false, false, true, false) },
            onDeleteCloud = { onCloudAction(false, false, false, true) },
            onOpenPaywall = onOpenPaywall,
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun AiAdvisorCard(
    activeReport: StainSafetyReport?,
    isAnalyzing: Boolean,
    onPickPhoto: () -> Unit,
    onRunSampleAnalysis: () -> Unit,
    onApplyAiSh: (Double) -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.advisor_header), style = MaterialTheme.typography.titleLarge)
            }
            Text(
                text = stringResource(R.string.advisor_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onPickPhoto,
                    enabled = !isAnalyzing,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("btn_pick_photo"),
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_pick_photo), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onRunSampleAnalysis,
                    enabled = !isAnalyzing,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 52.dp)
                        .testTag("btn_sample_analysis"),
                ) {
                    Icon(Icons.Filled.Science, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_sample_analysis), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
            if (isAnalyzing) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator()
                }
            }
            if (activeReport != null) {
                AiReportCardContent(report = activeReport, onApplyAiSh = onApplyAiSh)
            }
        }
    }
}

@Composable
private fun AiReportCardContent(
    report: StainSafetyReport,
    onApplyAiSh: (Double) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_ai_report"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = if (report.isLiveAi) {
                        stringResource(R.string.badge_live_gemini)
                    } else {
                        stringResource(R.string.badge_offline_preview)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
            ReportField(stringResource(R.string.label_stain_category), report.stainCategory)
            ReportField(stringResource(R.string.label_detected_substrate), report.detectedSubstrate)
            ReportField(stringResource(R.string.label_safe_sh_range), report.safeShRangeLabel, mono = true)
            if (report.delicateSurfaceFlags.isNotEmpty()) {
                ReportField(
                    stringResource(R.string.label_delicate_flags),
                    report.delicateSurfaceFlags.joinToString(" • "),
                )
            }
            if (report.surfactantPrepChecklist.isNotEmpty()) {
                ReportField(
                    stringResource(R.string.label_prep_checklist),
                    report.surfactantPrepChecklist.joinToString("\n• ", prefix = "• "),
                )
            }
            if (report.safetyWarnings.isNotBlank()) {
                Text(
                    text = report.safetyWarnings,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium,
                )
            }
            Button(
                onClick = { onApplyAiSh(report.recommendedShPercent) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_apply_ai_sh"),
            ) {
                Icon(Icons.Filled.Tune, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.btn_apply_ai_sh, QuoteFormatter.formatNum(report.recommendedShPercent)))
            }
        }
    }
}

@Composable
private fun CloudSyncCard(
    cloudSync: CloudSyncState,
    isPro: Boolean,
    onGoogleSignIn: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onDeleteCloud: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Filled.CloudSync, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text(stringResource(R.string.sync_header), style = MaterialTheme.typography.titleLarge)
            }
            Text(
                text = stringResource(R.string.sync_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val statusText = if (!cloudSync.signedInEmail.isNullOrBlank()) {
                stringResource(R.string.sync_signed_in_as, cloudSync.signedInEmail)
            } else {
                stringResource(R.string.sync_offline_notice)
            }
            Text(statusText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            if (!cloudSync.lastSyncMessage.isNullOrBlank()) {
                Text(
                    text = cloudSync.lastSyncMessage,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (cloudSync.signedInUid.isNullOrBlank()) {
                Button(
                    onClick = onGoogleSignIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("btn_google_signin"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.Login, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.btn_google_signin))
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Button(
                        onClick = if (isPro) onSyncNow else onOpenPaywall,
                        enabled = !cloudSync.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_sync_now"),
                    ) {
                        Icon(Icons.Filled.CloudSync, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_sync_now))
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_sign_out"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.btn_sign_out))
                    }
                }
                TextButton(
                    onClick = onDeleteCloud,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_delete_cloud_data"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteForever,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportField(
    label: String,
    value: String,
    mono: Boolean = false,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = if (mono) MonoMetricStyle else MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
        )
    }
}
