package com.northfield.bandkey.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.bandkey.R
import com.northfield.bandkey.ui.BandKeyTab
import com.northfield.bandkey.ui.BandKeyUiState
import com.northfield.bandkey.ui.BandKeyViewModel
import com.northfield.bandkey.ui.theme.LightOnSurface
import com.northfield.bandkey.ui.theme.TacticalAmber

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BandKeyAppRoot(
    uiState: BandKeyUiState,
    viewModel: BandKeyViewModel,
    onTriggerQotdNotification: () -> Unit,
    onToggleDailyQotd: (Boolean) -> Unit,
    onSharePlainText: () -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onExportPdf: () -> Unit,
    onPurchaseProduct: (String) -> Unit,
    onGoogleSignIn: () -> Unit,
) {
    var activeTab by rememberSaveable { mutableStateOf(BandKeyTab.EXAM) }
    var showPaywall by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusBanner) {
        val msg = uiState.statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatus()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .semantics { testTagsAsResourceId = true },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            TacticalConsoleHeader(
                isProActive = uiState.isProActive,
                activeTab = activeTab,
                onSelectTab = { activeTab = it },
                onOpenPaywall = { showPaywall = true },
                onOpenSettings = { showSettings = true },
            )

            Box(modifier = Modifier.weight(1f)) {
                when (activeTab) {
                    BandKeyTab.EXAM -> ExamDrillScreen(
                        examState = uiState.exam,
                        masteries = uiState.masteries,
                        isProActive = uiState.isProActive,
                        onStartDrill = viewModel::startDrill,
                        onSelectAnswer = viewModel::submitAnswer,
                        onAdvanceQuestion = viewModel::advanceQuestion,
                        onInspectSchematic = viewModel::openSchematicInspector,
                        onAskAiTutor = viewModel::requestAiTutor,
                        onOpenPaywall = { showPaywall = true },
                        onOpenLogTab = { activeTab = BandKeyTab.LOG },
                    )
                    BandKeyTab.BANDS -> BandAtlasScreen(
                        state = uiState.bandAtlas,
                        onUpdateFilters = viewModel::updateBandFilters,
                        onResetFilters = viewModel::resetBandFilters,
                        onSelectBand = viewModel::selectBand,
                    )
                    BandKeyTab.DIPOLE -> AntennaLabScreen(
                        state = uiState.antennaLab,
                        savedBuilds = uiState.antennaBuilds,
                        onSetAntennaType = viewModel::setAntennaType,
                        onSetCoaxType = viewModel::setCoaxType,
                        onUpdateInputs = viewModel::updateAntennaInputs,
                        onApplyPresetFreq = viewModel::applyBandFrequencyPreset,
                        onUpdatePresetLabel = viewModel::updatePresetLabel,
                        onSavePreset = viewModel::saveAntennaPreset,
                        onLoadPreset = viewModel::loadAntennaPreset,
                        onDeletePreset = viewModel::deleteAntennaPreset,
                    )
                    BandKeyTab.LOG -> FieldLogScreen(
                        attempts = uiState.attempts,
                        masteries = uiState.masteries,
                        qotdStreak = uiState.prefs.qotdStreak,
                        isProActive = uiState.isProActive,
                        onTriggerQotdNotification = onTriggerQotdNotification,
                        onSharePlainText = onSharePlainText,
                        onExportCsv = onExportCsv,
                        onExportJson = onExportJson,
                        onImportJson = onImportJson,
                        onExportPdf = onExportPdf,
                        onOpenPaywall = { showPaywall = true },
                        onDeleteAttempt = viewModel::deleteAttempt,
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
        )
    }

    uiState.inspectorSchematic?.let { spec ->
        SchematicInspectorSheet(
            spec = spec,
            onDismiss = viewModel::closeSchematicInspector,
        )
    }

    uiState.aiTutorQuestion?.let { question ->
        AiTutorSheet(
            question = question,
            isLoading = uiState.aiTutorLoading,
            breakdown = uiState.aiTutorBreakdown,
            onDismiss = viewModel::closeAiTutor,
        )
    }

    if (showPaywall) {
        ProPaywallSheet(
            billing = uiState.billing,
            isProActive = uiState.isProActive,
            onPurchaseProduct = onPurchaseProduct,
            onRestorePurchases = viewModel::restorePurchases,
            onDismiss = { showPaywall = false },
        )
    }

    if (showSettings) {
        SettingsSheet(
            prefs = uiState.prefs,
            cloudAuth = uiState.cloudAuth,
            isProActive = uiState.isProActive,
            onSetThemeMode = viewModel::setThemeMode,
            onSetDynamicColor = viewModel::setDynamicColor,
            onSetDailyQotd = onToggleDailyQotd,
            onSetDebugProPreview = viewModel::setDebugProPreview,
            onOpenPaywall = { showPaywall = true },
            onGoogleSignIn = onGoogleSignIn,
            onSignOut = viewModel::signOut,
            onSyncNow = viewModel::syncCloudNow,
            onDismiss = { showSettings = false },
        )
    }
}

@Composable
private fun TacticalConsoleHeader(
    isProActive: Boolean,
    activeTab: BandKeyTab,
    onSelectTab: (BandKeyTab) -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        onClick = onOpenPaywall,
                        color = if (isProActive) TacticalAmber else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("btn_tier_badge"),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = if (isProActive) {
                                    stringResource(R.string.action_pro_badge)
                                } else {
                                    stringResource(R.string.action_free_badge)
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isProActive) {
                                    LightOnSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            )
                        }
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("btn_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.action_settings),
                        )
                    }
                }
            }

            // Segmented Band-Chart Mode Switcher
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val tabs = listOf(
                    Triple(BandKeyTab.EXAM, stringResource(R.string.nav_exam_drill), "tab_exam"),
                    Triple(BandKeyTab.BANDS, stringResource(R.string.nav_band_atlas), "tab_bands"),
                    Triple(BandKeyTab.DIPOLE, stringResource(R.string.nav_antenna_lab), "tab_dipole"),
                    Triple(BandKeyTab.LOG, stringResource(R.string.nav_field_log), "tab_log"),
                )
                tabs.forEach { (tab, label, tag) ->
                    val selected = activeTab == tab
                    OutlinedButton(
                        onClick = { onSelectTab(tab) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            contentColor = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (selected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                            },
                        ),
                        modifier = Modifier
                            .widthIn(min = 78.dp)
                            .heightIn(min = 48.dp)
                            .testTag(tag),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }
        }
    }
}
