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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.bandkey.R
import com.northfield.bandkey.data.local.ExamAttemptEntity
import com.northfield.bandkey.domain.SubelementMastery

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FieldLogScreen(
    attempts: List<ExamAttemptEntity>,
    masteries: List<SubelementMastery>,
    qotdStreak: Int,
    isProActive: Boolean,
    onTriggerQotdNotification: () -> Unit,
    onSharePlainText: () -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: () -> Unit,
    onExportPdf: () -> Unit,
    onOpenPaywall: () -> Unit,
    onDeleteAttempt: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    val avgScore = if (attempts.isEmpty()) 0 else attempts.sumOf { it.scorePercent } / attempts.size

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.log_header_title),
            style = MaterialTheme.typography.titleLarge,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MetricChipCard(
                text = stringResource(R.string.log_total_attempts, attempts.size),
                tag = "txt_log_sessions",
            )
            MetricChipCard(
                text = stringResource(R.string.log_average_score, avgScore),
                tag = "txt_log_avg",
            )
            MetricChipCard(
                text = stringResource(R.string.log_qotd_streak, qotdStreak),
                tag = "txt_log_streak",
            )
        }

        OutlinedButton(
            onClick = onTriggerQotdNotification,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_send_qotd"),
        ) {
            Icon(Icons.Outlined.NotificationsActive, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.log_qotd_trigger_btn))
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onSharePlainText,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_share_summary"),
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.log_share_summary))
            }
            OutlinedButton(
                onClick = onExportCsv,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_export_csv"),
            ) {
                Text(stringResource(R.string.log_export_csv))
            }
            OutlinedButton(
                onClick = onExportJson,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_export_json"),
            ) {
                Text(stringResource(R.string.log_export_json))
            }
            OutlinedButton(
                onClick = onImportJson,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_import_json"),
            ) {
                Text(stringResource(R.string.log_import_json))
            }
        }

        Button(
            onClick = { if (isProActive) onExportPdf() else onOpenPaywall() },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_export_pdf"),
        ) {
            Icon(Icons.Outlined.PictureAsPdf, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.log_export_pdf))
        }

        Text(
            text = stringResource(R.string.log_weakest_section),
            style = MaterialTheme.typography.titleMedium,
        )

        val sortedWeak = masteries.sortedBy { it.accuracyPercent }.take(8)
        if (sortedWeak.isEmpty()) {
            Text(
                text = stringResource(R.string.log_empty_history),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            sortedWeak.forEach { stat ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val badgeText = stringResource(
                                R.string.exam_subelement_badge,
                                stat.subelementCode,
                                stat.leitnerBox,
                            )
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                            )
                            Text(
                                text = "${stat.correct}/${stat.attempts} (${stat.accuracyPercent}%)",
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { (stat.accuracyPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        Text(
            text = stringResource(R.string.log_recent_sessions),
            style = MaterialTheme.typography.titleMedium,
        )

        attempts.take(10).forEach { attempt ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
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
                        val scoreSummary = "${attempt.licenseClass} · " +
                            "${attempt.correctCount}/${attempt.totalQuestions} (${attempt.scorePercent}%)"
                        Text(
                            text = scoreSummary,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = attempt.weakestSubelement,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(
                        onClick = { onDeleteAttempt(attempt.id) },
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
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MetricChipCard(
    text: String,
    tag: String,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .testTag(tag),
        )
    }
}
