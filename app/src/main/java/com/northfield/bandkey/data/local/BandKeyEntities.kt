package com.northfield.bandkey.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exam_attempts")
data class ExamAttemptEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val licenseClass: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val scorePercent: Int,
    val passed: Boolean,
    val weakestSubelement: String,
    val durationSeconds: Int,
    val timestampEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "subelement_stats")
data class SubelementStatEntity(
    @PrimaryKey
    val subelementCode: String,
    val licenseClass: String,
    val attempts: Int,
    val correct: Int,
    val leitnerBox: Int,
    val lastReviewedEpochMs: Long,
)

@Entity(tableName = "antenna_builds")
data class AntennaBuildEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val label: String,
    val bandName: String,
    val frequencyMHz: Double,
    val antennaType: String,
    val totalLengthFt: Double,
    val legLengthFt: Double,
    val coaxType: String,
    val feedlineFt: Double,
    val swr: Double,
    val totalLossDb: Double,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Entity(tableName = "ai_tutor_notes")
data class AiTutorNoteEntity(
    @PrimaryKey
    val questionId: String,
    val subelementCode: String,
    val analogy: String,
    val stepByStepMath: String,
    val keyTakeaway: String,
    val mnemonic: String,
    val isLiveGemini: Boolean,
    val createdAtEpochMs: Long,
)
