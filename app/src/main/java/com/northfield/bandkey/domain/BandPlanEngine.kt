package com.northfield.bandkey.domain

object BandPlanEngine {
    val allAllocations: List<BandAllocation> = listOf(
        BandAllocation(
            id = "160m",
            bandName = "160m",
            startMHz = 1.800,
            endMHz = 2.000,
            allowedClasses = setOf(LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.CW, OperatingMode.DATA, OperatingMode.SSB),
            maxPowerWatts = 1500,
            callingFreqMHz = "1.840 FT8",
            notes = "Top Band — night-time regional groundwave & NVIS propagation.",
        ),
        BandAllocation(
            id = "80m",
            bandName = "80m",
            startMHz = 3.500,
            endMHz = 4.000,
            allowedClasses = setOf(LicenseClass.TECHNICIAN, LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.CW, OperatingMode.DATA, OperatingMode.SSB),
            maxPowerWatts = 1500,
            callingFreqMHz = "3.573 FT8",
            notes = "Technician CW 3.525–3.600 MHz (200 W); General/Extra phone 3.800–4.000 MHz.",
        ),
        BandAllocation(
            id = "60m",
            bandName = "60m",
            startMHz = 5.332,
            endMHz = 5.405,
            allowedClasses = setOf(LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.SSB, OperatingMode.CW, OperatingMode.DATA),
            maxPowerWatts = 100,
            callingFreqMHz = "5.357 FT8",
            notes = "Channelized secondary band (5 channels, 100 W ERP max relative to half-wave dipole, USB only).",
        ),
        BandAllocation(
            id = "40m",
            bandName = "40m",
            startMHz = 7.000,
            endMHz = 7.300,
            allowedClasses = setOf(LicenseClass.TECHNICIAN, LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.CW, OperatingMode.DATA, OperatingMode.SSB),
            maxPowerWatts = 1500,
            callingFreqMHz = "7.074 FT8",
            notes = "Workhorse POTA/SOTA band. Tech CW 7.025–7.125 MHz (200 W); Gen SSB 7.175–7.300 MHz.",
        ),
        BandAllocation(
            id = "30m",
            bandName = "30m",
            startMHz = 10.100,
            endMHz = 10.150,
            allowedClasses = setOf(LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.CW, OperatingMode.DATA),
            maxPowerWatts = 200,
            callingFreqMHz = "10.136 FT8",
            notes = "WARC band — CW & digital only (200 W max PEP, no SSB voice or contests).",
        ),
        BandAllocation(
            id = "20m",
            bandName = "20m",
            startMHz = 14.000,
            endMHz = 14.350,
            allowedClasses = setOf(LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.CW, OperatingMode.DATA, OperatingMode.SSB),
            maxPowerWatts = 1500,
            callingFreqMHz = "14.074 FT8",
            notes = "Premier daytime DX band. Extra CW 14.000–14.025; General SSB 14.225–14.350 MHz.",
        ),
        BandAllocation(
            id = "17m",
            bandName = "17m",
            startMHz = 18.068,
            endMHz = 18.168,
            allowedClasses = setOf(LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.CW, OperatingMode.DATA, OperatingMode.SSB),
            maxPowerWatts = 1500,
            callingFreqMHz = "18.100 FT8",
            notes = "Quiet WARC DX band; phone 18.110–18.168 MHz (USB).",
        ),
        BandAllocation(
            id = "15m",
            bandName = "15m",
            startMHz = 21.000,
            endMHz = 21.450,
            allowedClasses = setOf(LicenseClass.TECHNICIAN, LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.CW, OperatingMode.DATA, OperatingMode.SSB),
            maxPowerWatts = 1500,
            callingFreqMHz = "21.074 FT8",
            notes = "Technician CW 21.025–21.200 MHz (200 W); General SSB 21.275–21.450 MHz.",
        ),
        BandAllocation(
            id = "12m",
            bandName = "12m",
            startMHz = 24.890,
            endMHz = 24.990,
            allowedClasses = setOf(LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.CW, OperatingMode.DATA, OperatingMode.SSB),
            maxPowerWatts = 1500,
            callingFreqMHz = "24.915 FT8",
            notes = "Daytime solar-peak DX WARC band; phone 24.930–24.990 MHz.",
        ),
        BandAllocation(
            id = "10m",
            bandName = "10m",
            startMHz = 28.000,
            endMHz = 29.700,
            allowedClasses = setOf(LicenseClass.TECHNICIAN, LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.CW, OperatingMode.DATA, OperatingMode.SSB, OperatingMode.FM),
            maxPowerWatts = 1500,
            callingFreqMHz = "28.400 USB",
            notes = "Technician CW/Data/SSB phone 28.000–28.500 MHz (200 W PEP); FM repeaters 29.5–29.7 MHz.",
        ),
        BandAllocation(
            id = "6m",
            bandName = "6m",
            startMHz = 50.000,
            endMHz = 54.000,
            allowedClasses = setOf(LicenseClass.TECHNICIAN, LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.CW, OperatingMode.DATA, OperatingMode.SSB, OperatingMode.FM),
            maxPowerWatts = 1500,
            callingFreqMHz = "50.313 FT8",
            notes = "Magic Band — Sporadic-E summer skips; full Tech/Gen/Extra privileges.",
        ),
        BandAllocation(
            id = "2m",
            bandName = "2m",
            startMHz = 144.000,
            endMHz = 148.000,
            allowedClasses = setOf(LicenseClass.TECHNICIAN, LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.CW, OperatingMode.DATA, OperatingMode.SSB, OperatingMode.FM),
            maxPowerWatts = 1500,
            callingFreqMHz = "146.520 FM",
            notes = "Primary VHF band: 144.200 SSB, 144.390 APRS, 146.520 FM Simplex, ±600 kHz repeaters.",
        ),
        BandAllocation(
            id = "1.25m",
            bandName = "1.25m",
            startMHz = 222.000,
            endMHz = 225.000,
            allowedClasses = setOf(LicenseClass.TECHNICIAN, LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.CW, OperatingMode.DATA, OperatingMode.SSB, OperatingMode.FM),
            maxPowerWatts = 1500,
            callingFreqMHz = "223.500 FM",
            notes = "Quiet regional VHF repeater & simplex band (-1.6 MHz standard repeater split).",
        ),
        BandAllocation(
            id = "70cm",
            bandName = "70cm",
            startMHz = 420.000,
            endMHz = 450.000,
            allowedClasses = setOf(LicenseClass.TECHNICIAN, LicenseClass.GENERAL, LicenseClass.EXTRA),
            modes = setOf(OperatingMode.CW, OperatingMode.DATA, OperatingMode.SSB, OperatingMode.FM),
            maxPowerWatts = 1500,
            callingFreqMHz = "446.000 FM",
            notes = "Primary UHF band: satellites, ATV, ±5 MHz FM repeaters, and 446.000 FM simplex.",
        ),
    )

    fun filter(
        licenseClass: LicenseClass?,
        mode: OperatingMode?,
        query: String,
    ): List<BandAllocation> {
        val trimmed = query.trim().lowercase()
        val numericQuery = trimmed.toDoubleOrNull()
        return allAllocations.filter { band ->
            val classOk = licenseClass == null || licenseClass in band.allowedClasses
            val modeOk = mode == null || mode in band.modes
            val queryOk = if (trimmed.isEmpty()) {
                true
            } else {
                band.bandName.lowercase().contains(trimmed) ||
                    band.callingFreqMHz.lowercase().contains(trimmed) ||
                    band.notes.lowercase().contains(trimmed) ||
                    (numericQuery != null && numericQuery in band.startMHz..band.endMHz)
            }
            classOk && modeOk && queryOk
        }
    }
}
