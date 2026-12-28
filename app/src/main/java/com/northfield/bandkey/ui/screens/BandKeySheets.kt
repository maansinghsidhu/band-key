package com.northfield.bandkey.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.bandkey.BuildConfig
import com.northfield.bandkey.R
import com.northfield.bandkey.data.billing.BillingManager
import com.northfield.bandkey.data.billing.BillingStatus
import com.northfield.bandkey.data.billing.BillingUiState
import com.northfield.bandkey.data.cloud.CloudAuthState
import com.northfield.bandkey.data.prefs.ThemeMode
import com.northfield.bandkey.data.prefs.UserPreferences
import com.northfield.bandkey.domain.AiTutorBreakdown
import com.northfield.bandkey.domain.ExamQuestion
import com.northfield.bandkey.domain.SchematicSpec
import com.northfield.bandkey.ui.components.SchematicDiagramCanvas
import com.northfield.bandkey.ui.theme.LightOnSurface
import com.northfield.bandkey.ui.theme.TacticalAmber
import com.northfield.bandkey.ui.theme.TacticalEmerald

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun SchematicInspectorSheet(
    spec: SchematicSpec,
    onDismiss: () -> Unit,
) {
    var selectedNodeIdx by rememberSaveable(spec.title) { mutableIntStateOf(0) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .semantics { testTagsAsResourceId = true }
                .testTag("sheet_schematic_inspector"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.schematic_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = spec.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.schematic_sheet_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            SchematicDiagramCanvas(
                spec = spec,
                highlightedNodeIndex = selectedNodeIdx,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                spec.nodes.forEachIndexed { idx, node ->
                    FilterChip(
                        selected = selectedNodeIdx == idx,
                        onClick = { selectedNodeIdx = idx },
                        label = { Text("${node.symbolLabel} (${node.componentValue})") },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("schematic_node_$idx"),
                    )
                }
            }

            spec.nodes.getOrNull(selectedNodeIdx)?.let { active ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.schematic_node_role_header),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                        Text(
                            text = "${active.symbolLabel} · ${active.componentValue}",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = active.rfRole,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_close_schematic_sheet"),
            ) {
                Text(stringResource(R.string.action_close))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AiTutorSheet(
    question: ExamQuestion,
    isLoading: Boolean,
    breakdown: AiTutorBreakdown?,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .semantics { testTagsAsResourceId = true }
                .testTag("sheet_ai_tutor"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.ai_tutor_title),
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f),
                )
                if (breakdown != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = if (breakdown.isLiveGemini) {
                                stringResource(R.string.ai_tutor_live_badge)
                            } else {
                                stringResource(R.string.ai_tutor_offline_badge)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Text(
                text = "${question.id} (${question.subelementCode})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary,
            )

            if (isLoading) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(stringResource(R.string.exam_ai_tutor_loading))
                }
            } else if (breakdown != null) {
                TutorSectionCard(
                    title = stringResource(R.string.ai_tutor_analogy_label),
                    body = breakdown.analogy,
                )
                TutorSectionCard(
                    title = stringResource(R.string.ai_tutor_math_label),
                    body = breakdown.stepByStepMath,
                )
                TutorSectionCard(
                    title = stringResource(R.string.ai_tutor_takeaway_label),
                    body = breakdown.keyTakeaway,
                )
                TutorSectionCard(
                    title = stringResource(R.string.ai_tutor_mnemonic_label),
                    body = breakdown.mnemonic,
                )
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_close))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TutorSectionCard(
    title: String,
    body: String,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun ProPaywallSheet(
    billing: BillingUiState,
    isProActive: Boolean,
    onPurchaseProduct: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .semantics { testTagsAsResourceId = true }
                .testTag("sheet_pro_paywall"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.pro_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.pro_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (isProActive) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = TacticalEmerald.copy(alpha = 0.16f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = TacticalEmerald)
                        Text(stringResource(R.string.pro_active_status), style = MaterialTheme.typography.titleSmall)
                    }
                }
            } else if (billing.isPurchasePending || billing.status == BillingStatus.PURCHASE_PENDING) {
                Text(
                    text = stringResource(R.string.pro_pending_status),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            listOf(
                stringResource(R.string.pro_feature_ai),
                stringResource(R.string.pro_feature_pdf),
                stringResource(R.string.pro_feature_sync),
                stringResource(R.string.pro_feature_drills),
            ).forEach { feature ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(feature, style = MaterialTheme.typography.bodyMedium)
                }
            }

            val monthlyPrice = billing.offers[BillingManager.PRODUCT_MONTHLY]?.formattedPrice ?: "$3.99/mo"
            val yearlyPrice = billing.offers[BillingManager.PRODUCT_YEARLY]?.formattedPrice ?: "$24.99/yr"
            val lifetimePrice = billing.offers[BillingManager.PRODUCT_LIFETIME]?.formattedPrice ?: "$44.99"

            Card(
                onClick = { onPurchaseProduct(BillingManager.PRODUCT_YEARLY) },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                border = BorderStroke(2.dp, TacticalAmber),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("btn_buy_yearly"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.pro_plan_yearly),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = yearlyPrice,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Surface(
                        color = TacticalAmber,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.pro_plan_best_value),
                            style = MaterialTheme.typography.labelSmall,
                            color = LightOnSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = { onPurchaseProduct(BillingManager.PRODUCT_MONTHLY) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_buy_monthly"),
            ) {
                Text("${stringResource(R.string.pro_plan_monthly)} · $monthlyPrice")
            }

            OutlinedButton(
                onClick = { onPurchaseProduct(BillingManager.PRODUCT_LIFETIME) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_buy_lifetime"),
            ) {
                Text("${stringResource(R.string.pro_plan_lifetime)} · $lifetimePrice")
            }

            if (billing.status == BillingStatus.UNAVAILABLE) {
                Text(
                    text = stringResource(R.string.pro_billing_unavailable),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_restore_purchases"),
                ) {
                    Text(stringResource(R.string.pro_restore_purchases))
                }
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.action_close))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsSheet(
    prefs: UserPreferences,
    cloudAuth: CloudAuthState,
    isProActive: Boolean,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDynamicColor: (Boolean) -> Unit,
    onSetDailyQotd: (Boolean) -> Unit,
    onSetDebugProPreview: (Boolean) -> Unit,
    onOpenPaywall: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    onSyncNow: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .semantics { testTagsAsResourceId = true }
                .testTag("sheet_settings"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineSmall,
            )

            Text(
                text = stringResource(R.string.settings_appearance_section),
                style = MaterialTheme.typography.titleMedium,
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val themes = listOf(
                    ThemeMode.SYSTEM to stringResource(R.string.settings_theme_system),
                    ThemeMode.LIGHT to stringResource(R.string.settings_theme_light),
                    ThemeMode.DARK to stringResource(R.string.settings_theme_dark),
                )
                themes.forEach { (mode, label) ->
                    FilterChip(
                        selected = prefs.themeMode == mode,
                        onClick = { onSetThemeMode(mode) },
                        label = { Text(label) },
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_dynamic_color),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = prefs.dynamicColorEnabled,
                    onCheckedChange = onSetDynamicColor,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_daily_qotd),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = prefs.dailyQotdEnabled,
                    onCheckedChange = onSetDailyQotd,
                    modifier = Modifier.testTag("switch_daily_qotd"),
                )
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.settings_cloud_section),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = stringResource(R.string.settings_cloud_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (!cloudAuth.isFirebaseConfigured) {
                        Text(
                            text = stringResource(R.string.settings_sync_offline_mode),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    } else if (cloudAuth.isSignedIn) {
                        Text(
                            text = stringResource(
                                R.string.settings_sync_signed_in,
                                cloudAuth.userEmail ?: cloudAuth.uid.orEmpty(),
                            ),
                            style = MaterialTheme.typography.labelMedium,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onSyncNow,
                                enabled = !cloudAuth.isSyncing,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(stringResource(R.string.settings_sync_now))
                            }
                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier.heightIn(min = 48.dp),
                            ) {
                                Text(stringResource(R.string.settings_signout))
                            }
                        }
                    } else {
                        OutlinedButton(
                            onClick = onGoogleSignIn,
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text(stringResource(R.string.settings_google_signin))
                        }
                    }
                }
            }

            if (BuildConfig.DEBUG) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_pro_preview_title),
                                    style = MaterialTheme.typography.titleSmall,
                                )
                                Text(
                                    text = stringResource(R.string.settings_pro_preview_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = prefs.debugProPreviewEnabled,
                                onCheckedChange = onSetDebugProPreview,
                                modifier = Modifier.testTag("switch_debug_pro_preview"),
                            )
                        }
                        if (!isProActive) {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onOpenPaywall()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp),
                            ) {
                                Text(stringResource(R.string.settings_upgrade_pro))
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_close_settings"),
            ) {
                Text(stringResource(R.string.action_close))
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
