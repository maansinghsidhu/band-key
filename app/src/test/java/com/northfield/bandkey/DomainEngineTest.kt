package com.northfield.bandkey

import com.northfield.bandkey.domain.AntennaCalculatorEngine
import com.northfield.bandkey.domain.AntennaType
import com.northfield.bandkey.domain.BandPlanEngine
import com.northfield.bandkey.domain.CoaxType
import com.northfield.bandkey.domain.DrillMode
import com.northfield.bandkey.domain.ExportAttemptRecord
import com.northfield.bandkey.domain.ExportBuildRecord
import com.northfield.bandkey.domain.ExportBundle
import com.northfield.bandkey.domain.ExportFormatter
import com.northfield.bandkey.domain.LicenseClass
import com.northfield.bandkey.domain.OperatingMode
import com.northfield.bandkey.domain.QuestionPoolEngine
import com.northfield.bandkey.domain.SubelementMastery
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class DomainEngineTest {
    @Test
    fun halfWaveDipoleFormulaMatches468OverFreq() {
        val result = AntennaCalculatorEngine.calculate(
            frequencyMHz = 14.200,
            antennaType = AntennaType.HALF_WAVE_DIPOLE,
            coaxType = CoaxType.RG8X,
            feedlineFt = 50.0,
            swr = 1.0,
        )
        assertEquals(468.0 / 14.200, result.totalLengthFt, 0.01)
        assertEquals(234.0 / 14.200, result.legLengthFt, 0.01)
        assertEquals(0.0, result.mismatchLossDb, 0.001)
        assertTrue(result.erpPercent in 80.0..100.0)
    }

    @Test
    fun quarterWaveVerticalAndSwrLossBehaveCorrectly() {
        val matched = AntennaCalculatorEngine.calculate(
            frequencyMHz = 7.200,
            antennaType = AntennaType.QUARTER_WAVE_VERTICAL,
            coaxType = CoaxType.RG58,
            feedlineFt = 100.0,
            swr = 1.0,
        )
        val mismatched = AntennaCalculatorEngine.calculate(
            frequencyMHz = 7.200,
            antennaType = AntennaType.QUARTER_WAVE_VERTICAL,
            coaxType = CoaxType.RG58,
            feedlineFt = 100.0,
            swr = 3.0,
        )
        assertEquals(234.0 / 7.200, matched.totalLengthFt, 0.01)
        assertTrue(mismatched.totalFeedlineLossDb > matched.totalFeedlineLossDb)
        assertTrue(mismatched.erpPercent < matched.erpPercent)
    }

    @Test
    fun antennaInputValidationRejectsOutOfRangeValues() {
        assertFalse(AntennaCalculatorEngine.isValidInput(0.5, 50.0, 1.3))
        assertFalse(AntennaCalculatorEngine.isValidInput(14.2, 0.0, 1.3))
        assertFalse(AntennaCalculatorEngine.isValidInput(14.2, 50.0, 0.8))
        assertFalse(AntennaCalculatorEngine.isValidInput(Double.NaN, 50.0, 1.3))
        assertTrue(AntennaCalculatorEngine.isValidInput(146.520, 25.0, 1.2))
    }

    @Test
    fun bandPlanFiltersByClassModeAndFrequency() {
        val techFm = BandPlanEngine.filter(LicenseClass.TECHNICIAN, OperatingMode.FM, "")
        assertTrue(techFm.any { it.id == "2m" })
        assertFalse(techFm.any { it.id == "20m" })

        val freqMatch = BandPlanEngine.filter(null, null, "14.074")
        assertEquals(1, freqMatch.size)
        assertEquals("20m", freqMatch.first().id)
    }

    @Test
    fun leitnerBoxAndWeightedDrillSelectionWork() {
        assertEquals(2, QuestionPoolEngine.nextLeitnerBox(1, isCorrect = true))
        assertEquals(5, QuestionPoolEngine.nextLeitnerBox(5, isCorrect = true))
        assertEquals(1, QuestionPoolEngine.nextLeitnerBox(1, isCorrect = false))
        assertEquals(2, QuestionPoolEngine.nextLeitnerBox(3, isCorrect = false))

        val schematicDrill = QuestionPoolEngine.selectDrill(
            licenseClass = LicenseClass.TECHNICIAN,
            mode = DrillMode.SCHEMATIC_ONLY,
            masteryList = emptyList(),
            maxQuestions = 10,
            random = Random(42),
        )
        assertTrue(schematicDrill.isNotEmpty())
        assertTrue(schematicDrill.all { it.schematic != null })

        val weakDrill = QuestionPoolEngine.selectDrill(
            licenseClass = LicenseClass.GENERAL,
            mode = DrillMode.WEAK_TOPICS,
            masteryList = listOf(
                SubelementMastery("G5A", LicenseClass.GENERAL, attempts = 3, correct = 1, leitnerBox = 1),
            ),
            maxQuestions = 5,
            random = Random(7),
        )
        assertTrue(weakDrill.isNotEmpty())
        assertTrue(weakDrill.all { it.subelementCode == "G5A" })
    }

    @Test
    fun csvEscapesFormulaInjectionAndJsonEnforcesLimits() {
        assertEquals("\"'=CMD|'/C calc'!A0\"", ExportFormatter.escapeCsvCell("=CMD|'/C calc'!A0"))
        assertEquals("\"'+123\"", ExportFormatter.escapeCsvCell("+123"))
        assertEquals("\"'-456\"", ExportFormatter.escapeCsvCell("-456"))
        assertEquals("\"'@SUM(A1)\"", ExportFormatter.escapeCsvCell("@SUM(A1)"))
        assertEquals("\"Normal Label\"", ExportFormatter.escapeCsvCell("Normal Label"))

        val bundle = ExportBundle(
            exportedAtEpochMs = 1700000000000L,
            attempts = listOf(
                ExportAttemptRecord(1L, "TECHNICIAN", 10, 9, 90, true, "T1A", 1700000000000L),
            ),
            builds = listOf(
                ExportBuildRecord(1L, "20m POTA", "20m", 14.200, "HALF_WAVE_DIPOLE", 32.96, "RG8X", 50.0, 1.3, 0.7),
            ),
        )
        val json = ExportFormatter.encodeBundleJson(bundle)
        val decoded = ExportFormatter.decodeBundleJson(json.toByteArray(Charsets.UTF_8))
        assertTrue(decoded.isSuccess)
        assertEquals(1, decoded.getOrThrow().attempts.size)

        val oversized = ByteArray(ExportFormatter.MAX_IMPORT_BYTES + 10) { 'a'.code.toByte() }
        assertTrue(ExportFormatter.decodeBundleJson(oversized).isFailure)
    }
}
