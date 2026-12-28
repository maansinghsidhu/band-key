package com.northfield.bandkey.domain

import kotlin.math.max
import kotlin.random.Random

enum class DrillMode {
    LEITNER,
    SCHEMATIC_ONLY,
    WEAK_TOPICS,
}

object QuestionPoolEngine {
    const val PASS_THRESHOLD_PERCENT = 74
    const val MAX_LEITNER_BOX = 5
    const val MIN_LEITNER_BOX = 1

    fun selectDrill(
        licenseClass: LicenseClass,
        mode: DrillMode,
        masteryList: List<SubelementMastery>,
        maxQuestions: Int = 10,
        random: Random = Random.Default,
    ): List<ExamQuestion> {
        val poolByClass = NcvecQuestionBank.allQuestions.filter { it.licenseClass == licenseClass }
        val filtered = when (mode) {
            DrillMode.LEITNER -> poolByClass
            DrillMode.SCHEMATIC_ONLY -> poolByClass.filter { it.schematic != null }
            DrillMode.WEAK_TOPICS -> {
                val weakCodes = masteryList
                    .filter {
                        it.licenseClass == licenseClass &&
                            (it.leitnerBox <= 2 || it.accuracyPercent < PASS_THRESHOLD_PERCENT)
                    }
                    .map { it.subelementCode }
                    .toSet()
                if (weakCodes.isEmpty()) emptyList() else poolByClass.filter { it.subelementCode in weakCodes }
            }
        }
        if (filtered.isEmpty()) return emptyList()

        val boxBySub = masteryList.associate { it.subelementCode to it.leitnerBox }
        val weighted = filtered.map { question ->
            val box = boxBySub[question.subelementCode] ?: 1
            val weight = (MAX_LEITNER_BOX + 2 - box).coerceAtLeast(1)
            question to weight
        }

        val remaining = weighted.toMutableList()
        val picked = mutableListOf<ExamQuestion>()
        val targetCount = minOf(maxQuestions, remaining.size)
        while (picked.size < targetCount && remaining.isNotEmpty()) {
            val totalWeight = remaining.sumOf { it.second }
            var ticket = random.nextInt(totalWeight)
            var chosenIdx = 0
            for (i in remaining.indices) {
                ticket -= remaining[i].second
                if (ticket < 0) {
                    chosenIdx = i
                    break
                }
            }
            picked += remaining.removeAt(chosenIdx).first
        }
        return picked
    }

    fun nextLeitnerBox(currentBox: Int, isCorrect: Boolean): Int {
        val safeCurrent = currentBox.coerceIn(MIN_LEITNER_BOX, MAX_LEITNER_BOX)
        return if (isCorrect) {
            (safeCurrent + 1).coerceAtMost(MAX_LEITNER_BOX)
        } else {
            max(MIN_LEITNER_BOX, safeCurrent - 1)
        }
    }

    fun questionOfTheDay(epochDay: Long): ExamQuestion {
        val pool = NcvecQuestionBank.allQuestions
        val idx = ((epochDay % pool.size) + pool.size).toInt() % pool.size
        return pool[idx]
    }

    fun calculateScorePercent(correctCount: Int, totalCount: Int): Int {
        if (totalCount <= 0) return 0
        return ((correctCount * 100.0) / totalCount).toInt().coerceIn(0, 100)
    }
}
