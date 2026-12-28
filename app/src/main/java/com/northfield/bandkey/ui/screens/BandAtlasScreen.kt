package com.northfield.bandkey.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.bandkey.R
import com.northfield.bandkey.domain.BandAllocation
import com.northfield.bandkey.domain.BandPlanEngine
import com.northfield.bandkey.domain.LicenseClass
import com.northfield.bandkey.domain.OperatingMode
import com.northfield.bandkey.ui.BandAtlasState
import com.northfield.bandkey.ui.components.SpectrumRulerCanvas
import com.northfield.bandkey.ui.theme.TacticalAmber
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BandAtlasScreen(
    state: BandAtlasState,
    onUpdateFilters: (LicenseClass?, OperatingMode?, String) -> Unit,
    onResetFilters: () -> Unit,
    onSelectBand: (BandAllocation) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.bands_header_title),
            style = MaterialTheme.typography.titleLarge,
        )

        Text(
            text = stringResource(R.string.bands_ruler_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SpectrumRulerCanvas(
            bands = BandPlanEngine.allAllocations,
            selectedBand = state.selectedBand,
            onSelectBand = onSelectBand,
            modifier = Modifier.testTag("canvas_spectrum_ruler"),
        )

        SelectedBandHighlightCard(band = state.selectedBand)

        OutlinedTextField(
            value = state.searchQuery,
            onValueChange = { onUpdateFilters(state.classFilter, state.modeFilter, it) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            placeholder = { Text(stringResource(R.string.bands_search_hint)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_band_search"),
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FilterChip(
                selected = state.classFilter == null,
                onClick = { onUpdateFilters(null, state.modeFilter, state.searchQuery) },
                label = { Text(stringResource(R.string.class_all)) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            LicenseClass.entries.forEach { lc ->
                val label = when (lc) {
                    LicenseClass.TECHNICIAN -> stringResource(R.string.class_technician)
                    LicenseClass.GENERAL -> stringResource(R.string.class_general)
                    LicenseClass.EXTRA -> stringResource(R.string.class_extra)
                }
                FilterChip(
                    selected = state.classFilter == lc,
                    onClick = { onUpdateFilters(lc, state.modeFilter, state.searchQuery) },
                    label = { Text(label) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FilterChip(
                selected = state.modeFilter == null,
                onClick = { onUpdateFilters(state.classFilter, null, state.searchQuery) },
                label = { Text(stringResource(R.string.bands_filter_mode_all)) },
                modifier = Modifier.heightIn(min = 48.dp),
            )
            val modeItems = listOf(
                OperatingMode.CW to stringResource(R.string.bands_filter_mode_cw),
                OperatingMode.DATA to stringResource(R.string.bands_filter_mode_data),
                OperatingMode.SSB to stringResource(R.string.bands_filter_mode_ssb),
                OperatingMode.FM to stringResource(R.string.bands_filter_mode_fm),
            )
            modeItems.forEach { (mode, label) ->
                FilterChip(
                    selected = state.modeFilter == mode,
                    onClick = { onUpdateFilters(state.classFilter, mode, state.searchQuery) },
                    label = { Text(label) },
                    modifier = Modifier.heightIn(min = 48.dp),
                )
            }
        }

        if (state.filteredBands.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.bands_empty_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = stringResource(R.string.bands_empty_body),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Button(
                        onClick = onResetFilters,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_reset_band_filters"),
                    ) {
                        Text(stringResource(R.string.bands_clear_filters))
                    }
                }
            }
        } else {
            state.filteredBands.forEach { band ->
                val isSelected = band.id == state.selectedBand.id
                Card(
                    onClick = { onSelectBand(band) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) {
                            TacticalAmber
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("band_row_${band.id}"),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.bands_selected_range,
                                    band.bandName,
                                    String.format(Locale.US, "%.3f", band.startMHz),
                                    String.format(Locale.US, "%.3f", band.endMHz),
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(6.dp),
                            ) {
                                Text(
                                    text = band.allowedClasses.joinToString("/") { it.code },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        Text(
                            text = stringResource(R.string.bands_calling_freq, band.callingFreqMHz) +
                                " · " +
                                stringResource(R.string.bands_power_limit, band.maxPowerWatts),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = band.notes,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun SelectedBandHighlightCard(band: BandAllocation) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_selected_band"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(
                    R.string.bands_selected_range,
                    band.bandName,
                    String.format(Locale.US, "%.3f", band.startMHz),
                    String.format(Locale.US, "%.3f", band.endMHz),
                ),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.bands_calling_freq, band.callingFreqMHz),
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}
