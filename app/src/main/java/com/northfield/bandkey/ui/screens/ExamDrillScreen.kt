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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.bandkey.R
import com.northfield.bandkey.domain.DrillMode
import com.northfield.bandkey.domain.ExamQuestion
import com.northfield.bandkey.domain.LicenseClass
import com.northfield.bandkey.domain.QuestionPoolEngine
import com.northfield.bandkey.domain.SchematicSpec
import com.northfield.bandkey.domain.SubelementMastery
import com.northfield.bandkey.ui.ExamDrillState
import com.northfield.bandkey.ui.components.SchematicDiagramCanvas
import com.northfield.bandkey.ui.theme.LightOnSurface
import com.northfield.bandkey.ui.theme.TacticalAmber
import com.northfield.bandkey.ui.theme.TacticalEmerald

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExamDrillScreen(
    examState: ExamDrillState,
    masteries: List<SubelementMastery>,
    isProActive: Boolean,
    onStartDrill: (LicenseClass, DrillMode) -> Unit,
    onSelectAnswer: (Int) -> Unit,
    onAdvanceQuestion: () -> Unit,
    onInspectSchematic: (SchematicSpec) -> Unit,
    onAskAiTutor: (ExamQuestion) -> Unit,
    onOpenPaywall: () -> Unit,
    onOpenLogTab: () -> Unit,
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
            text = stringResource(R.string.exam_header_title),
            style = MaterialTheme.typography.titleLarge,
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            LicenseClass.entries.forEach { lc ->
                val label = when (lc) {
                    LicenseClass.TECHNICIAN -> stringResource(R.string.class_technician)
                    LicenseClass.GENERAL -> stringResource(R.string.class_general)
                    LicenseClass.EXTRA -> stringResource(R.string.class_extra)
                }
                val tag = when (lc) {
                    LicenseClass.TECHNICIAN -> "chip_class_technician"
                    LicenseClass.GENERAL -> "chip_class_general"
                    LicenseClass.EXTRA -> "chip_class_extra"
                }
                FilterChip(
                    selected = examState.drillClass == lc,
                    onClick = { onStartDrill(lc, examState.drillMode) },
                    label = { Text(label) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(tag),
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            val modes = listOf(
                Triple(DrillMode.LEITNER, stringResource(R.string.exam_mode_full_drill), "mode_leitner"),
                Triple(DrillMode.SCHEMATIC_ONLY, stringResource(R.string.exam_mode_schematic_only), "mode_schematic"),
                Triple(DrillMode.WEAK_TOPICS, stringResource(R.string.exam_mode_weak_topics), "mode_weak"),
            )
            modes.forEach { (mode, label, tag) ->
                FilterChip(
                    selected = examState.drillMode == mode,
                    onClick = {
                        if (mode == DrillMode.WEAK_TOPICS && !isProActive) {
                            onOpenPaywall()
                        } else {
                            onStartDrill(examState.drillClass, mode)
                        }
                    },
                    label = { Text(label) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag(tag),
                )
            }
        }

        if (examState.isComplete) {
            DrillSummaryCard(
                examState = examState,
                onRestart = { onStartDrill(examState.drillClass, examState.drillMode) },
                onOpenLog = onOpenLogTab,
            )
        } else {
            val question = examState.currentQuestion
            if (question == null) {
                EmptyWeakDrillCard(
                    onStartLeitner = { onStartDrill(examState.drillClass, DrillMode.LEITNER) },
                )
            } else {
                val box = masteries.firstOrNull { it.subelementCode == question.subelementCode }?.leitnerBox ?: 1
                QuestionActiveSection(
                    examState = examState,
                    question = question,
                    leitnerBox = box,
                    isProActive = isProActive,
                    onSelectAnswer = onSelectAnswer,
                    onAdvanceQuestion = onAdvanceQuestion,
                    onInspectSchematic = onInspectSchematic,
                    onAskAiTutor = onAskAiTutor,
                    onOpenPaywall = onOpenPaywall,
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionActiveSection(
    examState: ExamDrillState,
    question: ExamQuestion,
    leitnerBox: Int,
    isProActive: Boolean,
    onSelectAnswer: (Int) -> Unit,
    onAdvanceQuestion: () -> Unit,
    onInspectSchematic: (SchematicSpec) -> Unit,
    onAskAiTutor: (ExamQuestion) -> Unit,
    onOpenPaywall: () -> Unit,
) {
    val total = examState.questions.size.coerceAtLeast(1)
    val progress = (examState.currentIndex + 1).toFloat() / total.toFloat()

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.exam_question_counter, examState.currentIndex + 1, total),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.testTag("txt_question_counter"),
        )
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(8.dp),
        ) {
            Text(
                text = stringResource(R.string.exam_subelement_badge, question.subelementCode, leitnerBox),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
        }
    }

    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth(),
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = question.prompt,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.testTag("txt_question_prompt"),
            )

            question.schematic?.let { schematic ->
                SchematicDiagramCanvas(
                    spec = schematic,
                    modifier = Modifier.testTag("canvas_question_schematic"),
                )
                OutlinedButton(
                    onClick = { onInspectSchematic(schematic) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_inspect_schematic"),
                ) {
                    Icon(Icons.Outlined.Memory, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.exam_inspect_schematic))
                }
            }
        }
    }

    val letters = listOf("A", "B", "C", "D")
    val answered = examState.selectedChoiceIndex != null

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        question.choices.forEachIndexed { idx, choiceText ->
            val isSelected = examState.selectedChoiceIndex == idx
            val isCorrectChoice = idx == question.correctIndex
            val containerColor = when {
                !answered -> MaterialTheme.colorScheme.surfaceContainer
                isCorrectChoice -> TacticalEmerald.copy(alpha = 0.16f)
                isSelected -> MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                else -> MaterialTheme.colorScheme.surfaceContainer
            }
            val borderColor = when {
                !answered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                isCorrectChoice -> TacticalEmerald
                isSelected -> MaterialTheme.colorScheme.error
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
            }

            Card(
                onClick = { if (!answered) onSelectAnswer(idx) },
                colors = CardDefaults.cardColors(containerColor = containerColor),
                border = BorderStroke(if (isSelected || (answered && isCorrectChoice)) 2.dp else 1.dp, borderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("choice_$idx"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        color = if (isSelected) TacticalAmber else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = letters.getOrElse(idx) { "?" },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) {
                                LightOnSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    Text(
                        text = choiceText,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    if (answered) {
        val isCorrect = examState.selectedChoiceIndex == question.correctIndex
        val correctLetter = letters.getOrElse(question.correctIndex) { "A" }
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isCorrect) {
                    TacticalEmerald.copy(alpha = 0.12f)
                } else {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.12f)
                },
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_answer_feedback"),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = if (isCorrect) {
                        stringResource(R.string.exam_correct_feedback, question.id)
                    } else {
                        stringResource(R.string.exam_incorrect_feedback, correctLetter)
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isCorrect) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error,
                )
                Text(
                    text = question.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        OutlinedButton(
            onClick = {
                if (isProActive) onAskAiTutor(question) else onOpenPaywall()
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("btn_ai_tutor"),
        ) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (isProActive) {
                    stringResource(R.string.exam_ai_tutor_button)
                } else {
                    stringResource(R.string.exam_ai_tutor_pro_button)
                },
            )
        }

        val isLast = examState.currentIndex + 1 >= examState.questions.size
        Button(
            onClick = onAdvanceQuestion,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("btn_next_question"),
        ) {
            Text(
                text = if (isLast) {
                    stringResource(R.string.exam_finish_session)
                } else {
                    stringResource(R.string.exam_next_question)
                },
            )
        }
    }
}

@Composable
private fun DrillSummaryCard(
    examState: ExamDrillState,
    onRestart: () -> Unit,
    onOpenLog: () -> Unit,
) {
    val total = examState.questions.size.coerceAtLeast(1)
    val pct = QuestionPoolEngine.calculateScorePercent(examState.correctCount, total)
    val passed = pct >= QuestionPoolEngine.PASS_THRESHOLD_PERCENT

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_drill_complete"),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.exam_session_complete_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                text = stringResource(R.string.exam_session_score_summary, examState.correctCount, total, pct),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                text = if (passed) {
                    stringResource(R.string.exam_session_passed)
                } else {
                    stringResource(R.string.exam_session_review_needed)
                },
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = onRestart,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_new_drill"),
                ) {
                    Icon(Icons.Outlined.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.exam_restart_session))
                }
                OutlinedButton(
                    onClick = onOpenLog,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_view_log"),
                ) {
                    Text(stringResource(R.string.nav_field_log))
                }
            }
        }
    }
}

@Composable
private fun EmptyWeakDrillCard(onStartLeitner: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.exam_empty_weak_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.exam_empty_weak_body),
                style = MaterialTheme.typography.bodyMedium,
            )
            Button(
                onClick = onStartLeitner,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.exam_start_leitner_cta))
            }
        }
    }
}
