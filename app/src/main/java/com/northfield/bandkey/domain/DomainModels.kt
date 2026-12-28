package com.northfield.bandkey.domain

import kotlinx.serialization.Serializable

enum class LicenseClass(val code: String) {
    TECHNICIAN("T"),
    GENERAL("G"),
    EXTRA("E"),
}

enum class OperatingMode {
    CW,
    DATA,
    SSB,
    FM,
}

enum class CoaxType(
    val displayName: String,
    val velocityFactor: Double,
    val k1: Double,
    val k2: Double,
) {
    RG58("RG-58 (50Ω)", 0.66, 0.43, 0.0020),
    RG8X("RG-8X (50Ω)", 0.82, 0.30, 0.0014),
    RG213("RG-213 (50Ω)", 0.66, 0.19, 0.0010),
    LMR400("LMR-400 (50Ω)", 0.85, 0.12, 0.0005),
    LADDER_450("450Ω Ladder Line", 0.91, 0.03, 0.0001),
}

enum class AntennaType {
    HALF_WAVE_DIPOLE,
    QUARTER_WAVE_VERTICAL,
}

enum class SchematicKind {
    SERIES_RLC_FILTER,
    NPN_COMMON_EMITTER,
    PI_MATCH_NETWORK,
    HALF_WAVE_DIPOLE_BALUN,
    DIODE_BRIDGE_RECTIFIER,
    RESISTIVE_VOLTAGE_DIVIDER,
    LOW_PASS_LC_FILTER,
    SWR_DIRECTIONAL_COUPLER,
}

data class SchematicNode(
    val id: String,
    val symbolLabel: String,
    val componentValue: String,
    val rfRole: String,
)

data class SchematicSpec(
    val kind: SchematicKind,
    val title: String,
    val nodes: List<SchematicNode>,
)

data class ExamQuestion(
    val id: String,
    val licenseClass: LicenseClass,
    val subelementCode: String,
    val prompt: String,
    val choices: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val schematic: SchematicSpec? = null,
)

data class SubelementMastery(
    val subelementCode: String,
    val licenseClass: LicenseClass,
    val attempts: Int,
    val correct: Int,
    val leitnerBox: Int,
) {
    val accuracyPercent: Int
        get() = if (attempts == 0) 0 else ((correct * 100.0) / attempts).toInt()
}

data class DipoleCalculationResult(
    val frequencyMHz: Double,
    val antennaType: AntennaType,
    val totalLengthFt: Double,
    val legLengthFt: Double,
    val totalLengthMeters: Double,
    val legLengthMeters: Double,
    val freeSpaceWavelengthMeters: Double,
    val matchedFeedlineLossDb: Double,
    val mismatchLossDb: Double,
    val totalFeedlineLossDb: Double,
    val erpPercent: Double,
    val quarterWaveStubFt: Double,
)

data class BandAllocation(
    val id: String,
    val bandName: String,
    val startMHz: Double,
    val endMHz: Double,
    val allowedClasses: Set<LicenseClass>,
    val modes: Set<OperatingMode>,
    val maxPowerWatts: Int,
    val callingFreqMHz: String,
    val notes: String,
)

@Serializable
data class AiTutorBreakdown(
    val analogy: String,
    val stepByStepMath: String,
    val keyTakeaway: String,
    val mnemonic: String,
    val isLiveGemini: Boolean = false,
)

@Serializable
data class ExportAttemptRecord(
    val id: Long,
    val licenseClass: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val scorePercent: Int,
    val passed: Boolean,
    val weakestSubelement: String,
    val timestampEpochMs: Long,
)

@Serializable
data class ExportBuildRecord(
    val id: Long,
    val label: String,
    val bandName: String,
    val frequencyMHz: Double,
    val antennaType: String,
    val totalLengthFt: Double,
    val coaxType: String,
    val feedlineFt: Double,
    val swr: Double,
    val totalLossDb: Double,
)

@Serializable
data class ExportBundle(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val attempts: List<ExportAttemptRecord>,
    val builds: List<ExportBuildRecord>,
)
