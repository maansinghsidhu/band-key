package com.northfield.bandkey.domain

import kotlin.math.abs
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sqrt

object AntennaCalculatorEngine {
    const val MIN_FREQ_MHZ = 1.8
    const val MAX_FREQ_MHZ = 450.0
    const val MIN_FEEDLINE_FT = 1.0
    const val MAX_FEEDLINE_FT = 500.0
    const val MIN_SWR = 1.0
    const val MAX_SWR = 10.0

    private const val DIPOLE_CONSTANT_FT = 468.0
    private const val QUARTER_WAVE_CONSTANT_FT = 234.0
    private const val FREE_SPACE_CONSTANT_FT = 246.0
    private const val FT_TO_METERS = 0.3048
    private const val SPEED_OF_LIGHT_MHZ_M = 299.792458

    fun isValidInput(frequencyMHz: Double?, feedlineFt: Double?, swr: Double?): Boolean {
        if (frequencyMHz == null || feedlineFt == null || swr == null) return false
        if (frequencyMHz.isNaN() || feedlineFt.isNaN() || swr.isNaN()) return false
        return frequencyMHz in MIN_FREQ_MHZ..MAX_FREQ_MHZ &&
            feedlineFt in MIN_FEEDLINE_FT..MAX_FEEDLINE_FT &&
            swr in MIN_SWR..MAX_SWR
    }

    fun calculate(
        frequencyMHz: Double,
        antennaType: AntennaType,
        coaxType: CoaxType,
        feedlineFt: Double,
        swr: Double,
    ): DipoleCalculationResult {
        val safeFreq = frequencyMHz.coerceIn(MIN_FREQ_MHZ, MAX_FREQ_MHZ)
        val safeFeed = feedlineFt.coerceIn(MIN_FEEDLINE_FT, MAX_FEEDLINE_FT)
        val safeSwr = swr.coerceIn(MIN_SWR, MAX_SWR)

        val legFt = QUARTER_WAVE_CONSTANT_FT / safeFreq
        val totalFt = when (antennaType) {
            AntennaType.HALF_WAVE_DIPOLE -> DIPOLE_CONSTANT_FT / safeFreq
            AntennaType.QUARTER_WAVE_VERTICAL -> legFt
        }

        val totalM = totalFt * FT_TO_METERS
        val legM = legFt * FT_TO_METERS
        val lambdaM = SPEED_OF_LIGHT_MHZ_M / safeFreq

        val lossPer100Ft = coaxType.k1 * sqrt(safeFreq) + coaxType.k2 * safeFreq
        val matchedLossDb = lossPer100Ft * (safeFeed / 100.0)

        val gamma = abs(safeSwr - 1.0) / (safeSwr + 1.0)
        val gammaSq = gamma * gamma
        val mismatchLossDb = if (gammaSq >= 0.999) {
            30.0
        } else {
            -10.0 * log10(1.0 - gammaSq)
        }

        val attenuationRatio = 10.0.pow(matchedLossDb / 10.0)
        val extraSwrLossDb = if (safeSwr <= 1.001) {
            0.0
        } else {
            val denom = (1.0 - gammaSq)
            val num = attenuationRatio - (gammaSq / attenuationRatio)
            if (denom <= 0.0 || num <= 0.0) {
                mismatchLossDb
            } else {
                (10.0 * log10(num / denom) - matchedLossDb).coerceAtLeast(0.0)
            }
        }

        val totalLossDb = matchedLossDb + extraSwrLossDb
        val erpPct = (10.0.pow(-totalLossDb / 10.0) * 100.0).coerceIn(0.0, 100.0)
        val stubFt = (FREE_SPACE_CONSTANT_FT / safeFreq) * coaxType.velocityFactor

        return DipoleCalculationResult(
            frequencyMHz = safeFreq,
            antennaType = antennaType,
            totalLengthFt = totalFt,
            legLengthFt = legFt,
            totalLengthMeters = totalM,
            legLengthMeters = legM,
            freeSpaceWavelengthMeters = lambdaM,
            matchedFeedlineLossDb = matchedLossDb,
            mismatchLossDb = mismatchLossDb,
            totalFeedlineLossDb = totalLossDb,
            erpPercent = erpPct,
            quarterWaveStubFt = stubFt,
        )
    }

    fun inferBandName(frequencyMHz: Double): String {
        return BandPlanEngine.allAllocations.firstOrNull {
            frequencyMHz in it.startMHz..it.endMHz
        }?.bandName ?: "Custom RF"
    }
}
