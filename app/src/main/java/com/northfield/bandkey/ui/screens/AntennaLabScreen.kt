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
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.northfield.bandkey.R
import com.northfield.bandkey.data.local.AntennaBuildEntity
import com.northfield.bandkey.domain.AntennaType
import com.northfield.bandkey.domain.CoaxType
import com.northfield.bandkey.ui.AntennaLabState
import com.northfield.bandkey.ui.components.DipoleGeometryCanvas
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AntennaLabScreen(
    state: AntennaLabState,
    savedBuilds: List<AntennaBuildEntity>,
    onSetAntennaType: (AntennaType) -> Unit,
    onSetCoaxType: (CoaxType) -> Unit,
    onUpdateInputs: (String, String, String) -> Unit,
    onApplyPresetFreq: (String) -> Unit,
    onUpdatePresetLabel: (String) -> Unit,
    onSavePreset: () -> Unit,
    onLoadPreset: (AntennaBuildEntity) -> Unit,
    onDeletePreset: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val swrVal = state.swrInput.toDoubleOrNull() ?: 1.3

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.antenna_header_title),
            style = MaterialTheme.typography.titleLarge,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FilterChip(
                selected = state.antennaType == AntennaType.HALF_WAVE_DIPOLE,
                onClick = { onSetAntennaType(AntennaType.HALF_WAVE_DIPOLE) },
                label = { Text(stringResource(R.string.antenna_type_dipole)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_type_dipole"),
            )
            FilterChip(
                selected = state.antennaType == AntennaType.QUARTER_WAVE_VERTICAL,
                onClick = { onSetAntennaType(AntennaType.QUARTER_WAVE_VERTICAL) },
                label = { Text(stringResource(R.string.antenna_type_vertical)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_type_vertical"),
            )
        }

        DipoleGeometryCanvas(
            result = state.result,
            swr = swrVal,
            modifier = Modifier.testTag("canvas_dipole_geometry"),
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            listOf(
                "7.200" to "40m",
                "14.200" to "20m",
                "28.400" to "10m",
                "146.520" to "2m",
            ).forEach { (freq, band) ->
                FilterChip(
                    selected = state.frequencyInput.trim() == freq,
                    onClick = { onApplyPresetFreq(freq) },
                    label = { Text("$band ($freq)") },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("preset_freq_$band"),
                )
            }
        }

        OutlinedTextField(
            value = state.frequencyInput,
            onValueChange = { onUpdateInputs(it, state.feedlineInput, state.swrInput) },
            label = { Text(stringResource(R.string.antenna_freq_label)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            isError = !state.isInputValid,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_freq_mhz"),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedTextField(
                value = state.feedlineInput,
                onValueChange = { onUpdateInputs(state.frequencyInput, it, state.swrInput) },
                label = { Text(stringResource(R.string.antenna_feedline_ft_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_feedline_ft"),
            )
            OutlinedTextField(
                value = state.swrInput,
                onValueChange = { onUpdateInputs(state.frequencyInput, state.feedlineInput, it) },
                label = { Text(stringResource(R.string.antenna_swr_label)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("input_swr"),
            )
        }

        if (!state.isInputValid) {
            Text(
                text = stringResource(R.string.antenna_invalid_input),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Text(
            text = stringResource(R.string.antenna_coax_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            CoaxType.entries.forEach { coax ->
                FilterChip(
                    selected = state.coaxType == coax,
                    onClick = { onSetCoaxType(coax) },
                    label = { Text(coax.displayName) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("coax_${coax.name}"),
                )
            }
        }

        val res = state.result
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_dipole_metrics"),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(
                        R.string.antenna_total_length_ft,
                        String.format(Locale.US, "%.2f", res.totalLengthFt),
                    ),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("txt_total_length_ft"),
                )
                Text(
                    text = stringResource(
                        R.string.antenna_each_leg_ft,
                        String.format(Locale.US, "%.2f", res.legLengthFt),
                        String.format(Locale.US, "%.2f", res.legLengthMeters),
                    ),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = stringResource(
                        R.string.antenna_wavelength_m,
                        String.format(Locale.US, "%.2f", res.freeSpaceWavelengthMeters),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = stringResource(
                        R.string.antenna_coax_loss_db,
                        String.format(Locale.US, "%.2f", res.totalFeedlineLossDb),
                    ) + " · " + stringResource(
                        R.string.antenna_erp_percent,
                        String.format(Locale.US, "%.1f", res.erpPercent),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                )
                Text(
                    text = stringResource(
                        R.string.antenna_stub_ft,
                        String.format(Locale.US, "%.2f", res.quarterWaveStubFt),
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }
        }

        OutlinedTextField(
            value = state.presetLabelInput,
            onValueChange = onUpdatePresetLabel,
            label = { Text(stringResource(R.string.antenna_preset_name_hint)) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_preset_label"),
        )

        Button(
            onClick = onSavePreset,
            enabled = state.isInputValid,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_save_preset"),
        ) {
            Text(stringResource(R.string.antenna_save_preset))
        }

        Text(
            text = stringResource(R.string.antenna_saved_presets_title),
            style = MaterialTheme.typography.titleMedium,
        )

        if (savedBuilds.isEmpty()) {
            Text(
                text = stringResource(R.string.antenna_presets_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            savedBuilds.forEach { build ->
                Card(
                    onClick = { onLoadPreset(build) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(build.label, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "%s %.3f MHz · %.2f ft · %.2f dB",
                                    build.bandName,
                                    build.frequencyMHz,
                                    build.totalLengthFt,
                                    build.totalLossDb,
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { onDeletePreset(build.id) },
                            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(
                                Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete),
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}
