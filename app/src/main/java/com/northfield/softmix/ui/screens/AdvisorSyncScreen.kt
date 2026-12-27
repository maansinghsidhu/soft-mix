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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
    onGoogleSignIn: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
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
        // AI Stain & Substrate Safety Card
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
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.advisor_header),
                        style = MaterialTheme.typography.titleLarge,
                    )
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
                        Text(
                            text = stringResource(R.string.btn_pick_photo),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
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
                        Text(
                            text = stringResource(R.string.btn_sample_analysis),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (isAnalyzing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator()
                    }
                }

                if (activeReport != null) {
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
                            AssistChip(
                                onClick = {},
                                label = {
                                    Text(
                                        text = if (activeReport.isLiveAi) {
                                            stringResource(R.string.badge_live_gemini)
                                        } else {
                                            stringResource(R.string.badge_offline_preview)
                                        },
                                    )
                                },
                            )
                            ReportField(
                                label = stringResource(R.string.label_stain_category),
                                value = activeReport.stainCategory,
                            )
                            ReportField(
                                label = stringResource(R.string.label_detected_substrate),
                                value = activeReport.detectedSubstrate,
                            )
                            ReportField(
                                label = stringResource(R.string.label_safe_sh_range),
                                value = activeReport.safeShRangeLabel,
                                mono = true,
                            )
                            if (activeReport.delicateSurfaceFlags.isNotEmpty()) {
                                ReportField(
                                    label = stringResource(R.string.label_delicate_flags),
                                    value = activeReport.delicateSurfaceFlags.joinToString(" • "),
                                )
                            }
                            if (activeReport.surfactantPrepChecklist.isNotEmpty()) {
                                ReportField(
                                    label = stringResource(R.string.label_prep_checklist),
                                    value = activeReport.surfactantPrepChecklist.joinToString("\n• ", prefix = "• "),
                                )
                            }
                            if (activeReport.safetyWarnings.isNotBlank()) {
                                Text(
                                    text = activeReport.safetyWarnings,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Medium,
                                )
                            }

                            Button(
                                onClick = { onApplyAiSh(activeReport.recommendedShPercent) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_apply_ai_sh"),
                            ) {
                                Icon(Icons.Filled.Tune, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = stringResource(
                                        R.string.btn_apply_ai_sh,
                                        QuoteFormatter.formatNum(activeReport.recommendedShPercent),
                                    ),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Optional Multi-Device Crew Cloud Sync Card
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
                    Icon(
                        imageVector = Icons.Filled.CloudSync,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.sync_header),
                        style = MaterialTheme.typography.titleLarge,
                    )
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
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )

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
                        Icon(Icons.Filled.Login, contentDescription = null)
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
                            Icon(Icons.Filled.Logout, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.btn_sign_out))
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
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
