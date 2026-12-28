package com.northfield.bandkey.domain

object NcvecQuestionBank {
    private val schematicSeriesRlc = SchematicSpec(
        kind = SchematicKind.SERIES_RLC_FILTER,
        title = "Series RLC Resonant Network",
        nodes = listOf(
            SchematicNode("R1", "R1", "50 Ω", "Dissipates power & sets resonant Q bandwidth."),
            SchematicNode("L1", "L1", "2.2 µH", "Inductive reactance XL = 2πfL opposes AC rise."),
            SchematicNode("C1", "C1", "47 pF", "Capacitive reactance XC = 1/(2πfC) cancels XL at resonance."),
        ),
    )

    private val schematicCommonEmitter = SchematicSpec(
        kind = SchematicKind.NPN_COMMON_EMITTER,
        title = "NPN Common-Emitter RF Stage",
        nodes = listOf(
            SchematicNode("Q1", "Q1 (NPN)", "2N2222", "Amplifies base current into inverted collector signal."),
            SchematicNode("RB", "R_B1 / R_B2", "47 kΩ / 10 kΩ", "Voltage-divider network establishing DC base bias."),
            SchematicNode("CE", "C_E", "100 nF", "Emitter bypass capacitor boosting AC RF gain."),
        ),
    )

    private val schematicPiMatch = SchematicSpec(
        kind = SchematicKind.PI_MATCH_NETWORK,
        title = "Pi-Network Antenna Tuner",
        nodes = listOf(
            SchematicNode("C_TUNE", "C1 (Plate)", "250 pF", "Tunes reactance and sets input impedance match."),
            SchematicNode("L_TANK", "L1 (Roller)", "12 µH", "Stores magnetic energy & suppresses harmonics."),
            SchematicNode("C_LOAD", "C2 (Load)", "500 pF", "Matches variable feedline impedance to 50 Ω."),
        ),
    )

    private val schematicDipoleBalun = SchematicSpec(
        kind = SchematicKind.HALF_WAVE_DIPOLE_BALUN,
        title = "Center-Fed Half-Wave Dipole + 1:1 Balun",
        nodes = listOf(
            SchematicNode("BALUN", "1:1 Choke", "Ferrite Toroid", "Blocks common-mode RF current on coax shield."),
            SchematicNode(
                "LEG_A",
                "Leg A (λ/4)",
                "234 / f ft",
                "Half of resonant dipole radiator connected to center.",
            ),
            SchematicNode("LEG_B", "Leg B (λ/4)", "234 / f ft", "Symmetrical second leg connected to shield side."),
        ),
    )

    private val schematicDiodeBridge = SchematicSpec(
        kind = SchematicKind.DIODE_BRIDGE_RECTIFIER,
        title = "Full-Wave Bridge Rectifier",
        nodes = listOf(
            SchematicNode("D1_D4", "D1–D4", "1N5408", "Four diodes steering both AC half-cycles into DC."),
            SchematicNode("C_FILT", "C_F", "4700 µF", "Bulk electrolytic capacitor smoothing DC ripple."),
            SchematicNode("R_BLEED", "R_B", "10 kΩ", "Bleeder resistor safely discharging capacitor at power-off."),
        ),
    )

    private val schematicVoltageDivider = SchematicSpec(
        kind = SchematicKind.RESISTIVE_VOLTAGE_DIVIDER,
        title = "Precision Resistive Divider",
        nodes = listOf(
            SchematicNode("R_TOP", "R1", "300 Ω", "Upper series resistor dropping input voltage."),
            SchematicNode("R_BOT", "R2", "100 Ω", "Lower shunt resistor setting Vout = Vin × R2/(R1+R2)."),
            SchematicNode("TAP", "V_OUT", "Test Tap", "Output node supplying 25% of unloaded source voltage."),
        ),
    )

    private val schematicLowPass = SchematicSpec(
        kind = SchematicKind.LOW_PASS_LC_FILTER,
        title = "Low-Pass Harmonic Suppression Filter",
        nodes = listOf(
            SchematicNode("L_SER", "L1", "0.56 µH", "Series inductor presenting high impedance to VHF harmonics."),
            SchematicNode("C_SH1", "C1", "110 pF", "Input shunt capacitor bypassing high frequencies to ground."),
            SchematicNode("C_SH2", "C2", "110 pF", "Output shunt capacitor completing steep roll-off."),
        ),
    )

    private val schematicSwrBridge = SchematicSpec(
        kind = SchematicKind.SWR_DIRECTIONAL_COUPLER,
        title = "Directional SWR Wattmeter Bridge",
        nodes = listOf(
            SchematicNode(
                "T_CORE",
                "T1 Pickup",
                "Toroidal",
                "Samples forward & reflected RF waves along transmission line.",
            ),
            SchematicNode("D_FWD", "D_FWD", "1N34A", "Detects forward RF envelope voltage."),
            SchematicNode("D_REV", "D_REV", "1N34A", "Detects reflected RF voltage caused by impedance mismatch."),
        ),
    )

    val allQuestions: List<ExamQuestion> = listOf(
        // Technician Pool (14)
        ExamQuestion(
            id = "T1A01",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T1A",
            prompt = "Which of the following is part of the Basis and Purpose of the Amateur Radio Service?",
            choices = listOf(
                "Providing personal commercial dispatch for local businesses",
                "Advancing skills in the technical and communication phases of the radio art",
                "Broadcasting music and public entertainment without a license",
                "Replacing municipal cellular data networks during normal traffic",
            ),
            correctIndex = 1,
            explanation = 
                "FCC Part 97.1(b) establishes recognition and enhancement of amateur value in advancing " +
                "technical and communication radio skills.",
        ),
        ExamQuestion(
            id = "T1B03",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T1B",
            prompt = 
                "Which frequency is within the 2-meter amateur band and widely used as the national FM simplex " +
                "calling frequency?",
            choices = listOf("144.200 MHz", "146.520 MHz", "148.000 MHz", "151.625 MHz"),
            correctIndex = 1,
            explanation = "146.520 MHz is the standard North American 2-meter FM simplex calling frequency.",
        ),
        ExamQuestion(
            id = "T2A04",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T2A",
            prompt = "What is the standard repeater offset used on the 2-meter (144–148 MHz) amateur band?",
            choices = listOf("±100 kHz", "±600 kHz", "±1.6 MHz", "±5.0 MHz"),
            correctIndex = 1,
            explanation = 
                "2-meter repeaters use a 600 kHz transmit/receive offset (negative below 147 MHz, positive at " +
                "147 MHz and above).",
        ),
        ExamQuestion(
            id = "T3B02",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T3B",
            prompt = "What is the approximate velocity of electromagnetic radio waves in free space?",
            choices = listOf(
                "150,000 meters per second",
                "300,000,000 meters per second",
                "343 meters per second",
                "186,000 kilometers per hour",
            ),
            correctIndex = 1,
            explanation = 
                "Radio waves travel at the speed of light c ≈ 3.00 × 10^8 m/s (299.792458 m per MHz " +
                "wavelength).",
        ),
        ExamQuestion(
            id = "T5A05",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T5A",
            prompt = "What is the electrical unit of inductance?",
            choices = listOf("Farad", "Ohm", "Henry", "Siemens"),
            correctIndex = 2,
            explanation = "Inductance is measured in henries (H), capacitance in farads (F), " +
                "and resistance in ohms (Ω).",
        ),
        ExamQuestion(
            id = "T5D01",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T5D",
            prompt = 
                "In the schematic shown, if Vin = 12 V DC across R1 (300 Ω) and R2 (100 Ω) with no load, what " +
                "is V_OUT?",
            choices = listOf("3.0 V", "4.0 V", "6.0 V", "9.0 V"),
            correctIndex = 0,
            explanation = "By the resistive divider rule, V_OUT = 12 V × 100 / (300 + 100) = 12 × 0.25 = 3.0 V.",
            schematic = schematicVoltageDivider,
        ),
        ExamQuestion(
            id = "T5D06",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T5D",
            prompt = "How much power is dissipated in a 50 Ω dummy load when 2 amperes of current flow through it?",
            choices = listOf("25 watts", "100 watts", "200 watts", "400 watts"),
            correctIndex = 2,
            explanation = "Using Joule's law P = I² × R = 2² × 50 = 4 × 50 = 200 watts.",
        ),
        ExamQuestion(
            id = "T6A03",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T6A",
            prompt = 
                "In the NPN common-emitter stage shown, which terminal controls current flow between collector " +
                "and emitter?",
            choices = listOf("Drain", "Base", "Cathode", "Anode"),
            correctIndex = 1,
            explanation = 
                "A bipolar junction transistor (NPN) regulates collector-emitter current via small changes in " +
                "base current.",
            schematic = schematicCommonEmitter,
        ),
        ExamQuestion(
            id = "T6B02",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T6B",
            prompt = "In the full-wave rectifier schematic, what is the primary job of component C_F (4700 µF)?",
            choices = listOf(
                "Step up AC line voltage",
                "Smooth pulsating DC into steady DC",
                "Block DC from reaching the regulator",
                "Protect against antenna static discharge",
            ),
            correctIndex = 1,
            explanation = 
                "The bulk filter capacitor stores charge during peaks and supplies current between half-cycles " +
                "to reduce ripple.",
            schematic = schematicDiodeBridge,
        ),
        ExamQuestion(
            id = "T7C01",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T7C",
            prompt = "In the directional SWR coupler diagram, what does a reading of 1:1 SWR indicate?",
            choices = listOf(
                "Zero forward power is leaving the transceiver",
                "Complete impedance match with zero reflected power",
                "Open-circuit coax shield fault",
                "Maximum harmonic distortion on 2 meters",
            ),
            correctIndex = 1,
            explanation = 
                "An SWR of 1:1 indicates the load impedance matches the transmission line characteristic " +
                "impedance with zero reflection.",
            schematic = schematicSwrBridge,
        ),
        ExamQuestion(
            id = "T7C08",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T7C",
            prompt = "Why should you use low-loss coax such as LMR-400 rather than thin RG-58 at 440 MHz?",
            choices = listOf(
                "RG-58 cannot carry DC bias",
                "Higher-frequency skin effect and dielectric loss increase sharply in thin cable",
                "LMR-400 changes antenna polarization to vertical",
                "RG-58 is illegal above 148 MHz",
            ),
            correctIndex = 1,
            explanation = 
                "Coaxial attenuation rises rapidly with frequency; thicker foam-dielectric cable prevents " +
                "severe UHF power loss.",
        ),
        ExamQuestion(
            id = "T9A03",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T9A",
            prompt = 
                "Using the 468 / f(MHz) formula on the dipole diagram, what is the approximate total length of " +
                "a 20m (14.2 MHz) half-wave dipole?",
            choices = listOf("16.5 feet", "33.0 feet", "66.0 feet", "132.0 feet"),
            correctIndex = 1,
            explanation = "468 / 14.2 MHz ≈ 32.96 ft (about 33.0 feet total, or 16.5 ft per leg).",
            schematic = schematicDipoleBalun,
        ),
        ExamQuestion(
            id = "T9B04",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T9B",
            prompt = 
                "What is the purpose of the 1:1 ferrite choke balun at the center feedpoint of a coax-fed " +
                "half-wave dipole?",
            choices = listOf(
                "Double the transmitter output wattage",
                "Suppress unwanted common-mode RF current on the coax outer shield",
                "Convert horizontal polarization to circular polarization",
                "Step 50 Ω impedance up to 450 Ω",
            ),
            correctIndex = 1,
            explanation = 
                "A 1:1 current balun chokes RF current flowing back down the outside of the coax shield, " +
                "preserving pattern symmetry.",
            schematic = schematicDipoleBalun,
        ),
        ExamQuestion(
            id = "T0A02",
            licenseClass = LicenseClass.TECHNICIAN,
            subelementCode = "T0A",
            prompt = 
                "When working inside a high-voltage tube power supply, what is the role of the bleeder " +
                "resistor R_B across C_F?",
            choices = listOf(
                "Increase output ripple frequency",
                "Discharge stored high-voltage capacitor energy after power is turned off",
                "Convert AC filament current to DC",
                "Match coax impedance to 50 Ω",
            ),
            correctIndex = 1,
            explanation = 
                "Bleeder resistors safely drain lethal charge stored in filter capacitors after mains power is " +
                "disconnected.",
            schematic = schematicDiodeBridge,
        ),
        // General Pool (12)
        ExamQuestion(
            id = "G1A02",
            licenseClass = LicenseClass.GENERAL,
            subelementCode = "G1A",
            prompt = 
                "On which segment of the 40-meter band (7.000–7.300 MHz) may General class operators transmit " +
                "SSB phone?",
            choices = listOf("7.025–7.125 MHz", "7.175–7.300 MHz", "7.125–7.175 MHz", "7.000–7.300 MHz"),
            correctIndex = 1,
            explanation = "In ITU Region 2 US allocations, General phone privileges on 40m span 7.175 to 7.300 MHz.",
        ),
        ExamQuestion(
            id = "G2A01",
            licenseClass = LicenseClass.GENERAL,
            subelementCode = "G2A",
            prompt = 
                "Which sideband is conventionally used for SSB voice transmissions on amateur bands at 14 MHz " +
                "and above?",
            choices = listOf(
                "Lower Sideband (LSB)",
                "Upper Sideband (USB)",
                "Double Sideband AM",
                "Vestigial Sideband",
            ),
            correctIndex = 1,
            explanation = 
                "By long-standing amateur convention, USB is used on 20m (14 MHz) and higher, while LSB is " +
                "used on 40m, 80m, and 160m (except 60m USB).",
        ),
        ExamQuestion(
            id = "G3A04",
            licenseClass = LicenseClass.GENERAL,
            subelementCode = "G3A",
            prompt = "What is the Maximum Usable Frequency (MUF) for an HF propagation path?",
            choices = listOf(
                "The lowest frequency that penetrates the D-layer",
                "The highest frequency supporting ionospheric refraction between two points",
                "Twice the local critical frequency at midnight",
                "The resonant frequency of the station ground rod",
            ),
            correctIndex = 1,
            explanation = 
                "MUF is the highest radio frequency that the ionosphere will refract back to Earth over a " +
                "specific path.",
        ),
        ExamQuestion(
            id = "G4A05",
            licenseClass = LicenseClass.GENERAL,
            subelementCode = "G4A",
            prompt = "In the Pi-network schematic shown, what is the primary function of the LC tank combination?",
            choices = listOf(
                "Rectify AC mains into 13.8 V DC",
                "Match amplifier output impedance to the feedline while attenuating harmonics",
                "Bypass audio tones around the microphone preamplifier",
                "Measure SWR across 2-meter repeaters",
            ),
            correctIndex = 1,
            explanation = 
                "A Pi-network uses input/output variable capacitors and a series inductor to transform " +
                "impedance and act as a low-pass harmonic filter.",
            schematic = schematicPiMatch,
        ),
        ExamQuestion(
            id = "G5A02",
            licenseClass = LicenseClass.GENERAL,
            subelementCode = "G5A",
            prompt = 
                "In the series RLC circuit shown, what happens to inductive reactance XL and capacitive " +
                "reactance XC at resonance?",
            choices = listOf(
                "Both drop to zero ohms individually",
                "XL equals XC in magnitude and cancels out, leaving pure resistance R1",
                "Total circuit impedance rises to infinity",
                "Current leads voltage by 90 degrees",
            ),
            correctIndex = 1,
            explanation = 
                "At series resonance, +jXL and -jXC cancel completely so net reactance is zero and impedance " +
                "equals R1.",
            schematic = schematicSeriesRlc,
        ),
        ExamQuestion(
            id = "G5B03",
            licenseClass = LicenseClass.GENERAL,
            subelementCode = "G5B",
            prompt = 
                "A 100 W transmitter feeds a coax cable with 3.0 dB of total feedline loss. How much power " +
                "reaches the antenna?",
            choices = listOf("75 watts", "50 watts", "25 watts", "10 watts"),
            correctIndex = 1,
            explanation = "A 3 dB power loss halves the signal power: 100 W × 0.5 = 50 W.",
        ),
        ExamQuestion(
            id = "G6A04",
            licenseClass = LicenseClass.GENERAL,
            subelementCode = "G6A",
            prompt = 
                "Why is a low-pass LC filter (shown in the schematic) placed directly at an HF transmitter " +
                "output?",
            choices = listOf(
                "To boost 10-meter SSB modulation depth",
                "To pass HF fundamental signals while shunting VHF harmonic interference to ground",
                "To step up feedline voltage for end-fed antennas",
                "To isolate DC power from the microphone",
            ),
            correctIndex = 1,
            explanation = 
                "A low-pass filter passes frequencies below cutoff (~35–54 MHz) with minimal loss and " +
                "attenuates TVI/VHF harmonics.",
            schematic = schematicLowPass,
        ),
        ExamQuestion(
            id = "G7A02",
            licenseClass = LicenseClass.GENERAL,
            subelementCode = "G7A",
            prompt = 
                "In the NPN amplifier schematic, what does adding emitter bypass capacitor C_E across an " +
                "emitter resistor accomplish?",
            choices = listOf(
                "Increases DC collector current drift",
                "Provides a low-impedance AC path to ground, increasing AC gain",
                "Shorts the power supply rail during transmit",
                "Converts the stage into a full-wave rectifier",
            ),
            correctIndex = 1,
            explanation = 
                "Bypassing the emitter resistor with C_E keeps DC bias stability while eliminating AC negative " +
                "feedback, raising RF/AF gain.",
            schematic = schematicCommonEmitter,
        ),
        ExamQuestion(
            id = "G8A03",
            licenseClass = LicenseClass.GENERAL,
            subelementCode = "G8A",
            prompt = "What is the approximate bandwidth of a typical single-sideband (SSB) amateur phone transmission?",
            choices = listOf("150 Hz", "500 Hz", "2.4 to 3.0 kHz", "16 kHz"),
            correctIndex = 2,
            explanation = "Speech-filtered amateur SSB signals occupy roughly 2.4 to 3.0 kHz of RF spectrum.",
        ),
        ExamQuestion(
            id = "G9A02",
            licenseClass = LicenseClass.GENERAL,
            subelementCode = "G9A",
            prompt = 
                "What happens to the feedpoint impedance of a horizontal half-wave dipole as it is lowered " +
                "from 0.5λ to 0.1λ above ground?",
            choices = listOf(
                "It stays constant at 73 Ω",
                "It drops significantly below 50 Ω due to ground coupling",
                "It rises above 600 Ω",
                "It becomes purely capacitive regardless of frequency",
            ),
            correctIndex = 1,
            explanation = 
                "Close proximity to lossy earth lowers a horizontal dipole's radiation resistance, often " +
                "dropping feedpoint impedance to 20–40 Ω.",
        ),
        ExamQuestion(
            id = "G9B05",
            licenseClass = LicenseClass.GENERAL,
            subelementCode = "G9B",
            prompt = 
                "If RG-8X coax has a velocity factor of 0.82, what is the physical length of an electrical " +
                "quarter-wave stub at 14.2 MHz?",
            choices = listOf("17.32 ft", "14.20 ft", "28.40 ft", "8.66 ft"),
            correctIndex = 1,
            explanation = "Quarter-wave electrical stub = (246 / 14.2) × 0.82 ≈ 17.32 × 0.82 ≈ 14.20 ft.",
            schematic = schematicDipoleBalun,
        ),
        ExamQuestion(
            id = "G0A01",
            licenseClass = LicenseClass.GENERAL,
            subelementCode = "G0A",
            prompt = 
                "When evaluating station RF exposure compliance under FCC OET Bulletin 65, which factor most " +
                "directly reduces power density at a neighbor's boundary?",
            choices = listOf(
                "Increasing antenna gain toward the boundary",
                "Increasing distance (inverse-square law) and lowering duty cycle",
                "Using thicker coax jacket insulation",
                "Switching from CW to continuous FM carrier",
            ),
            correctIndex = 1,
            explanation = 
                "Far-field power density falls with the square of distance (1/r²) and averages linearly with " +
                "transmit duty cycle.",
        ),
        // Extra Pool (12)
        ExamQuestion(
            id = "E1A03",
            licenseClass = LicenseClass.EXTRA,
            subelementCode = "E1A",
            prompt = "On the 20-meter band, which sub-band is reserved exclusively for Amateur Extra class licensees?",
            choices = listOf(
                "14.225–14.350 MHz",
                "14.000–14.025 MHz and 14.150–14.175 MHz",
                "14.074–14.150 MHz",
                "14.300–14.350 MHz",
            ),
            correctIndex = 1,
            explanation = 
                "Extra class exclusive CW/Data (14.000–14.025 MHz) and Phone (14.150–14.175 MHz) segments " +
                "require an Extra license.",
        ),
        ExamQuestion(
            id = "E2A02",
            licenseClass = LicenseClass.EXTRA,
            subelementCode = "E2A",
            prompt = 
                "What is the modulation index of an FM signal with ±5 kHz peak deviation and a 2.5 kHz " +
                "modulating audio tone?",
            choices = listOf("0.5", "2.0", "5.0", "12.5"),
            correctIndex = 1,
            explanation = "Modulation index β = Δf_peak / f_mod = 5.0 kHz / 2.5 kHz = 2.0.",
        ),
        ExamQuestion(
            id = "E3A05",
            licenseClass = LicenseClass.EXTRA,
            subelementCode = "E3A",
            prompt = 
                "What phenomenon causes long-path HF signals to exhibit slight frequency spreading and hollow " +
                "echo?",
            choices = listOf(
                "Tropospheric ducting over flat water",
                "Multipath propagation across auroral or skewed ionospheric paths",
                "Excessive microphone compression",
                "Receiver AGC overload",
            ),
            correctIndex = 1,
            explanation = 
                "Signals arriving over slightly different Doppler-shifted ionospheric paths interfere and " +
                "produce flutter/echo.",
        ),
        ExamQuestion(
            id = "E4B04",
            licenseClass = LicenseClass.EXTRA,
            subelementCode = "E4B",
            prompt = 
                "Using the directional SWR bridge schematic, if forward power is 100 W and reflected power is " +
                "11.1 W, what is the SWR?",
            choices = listOf("1.5 : 1", "2.0 : 1", "3.0 : 1", "4.0 : 1"),
            correctIndex = 1,
            explanation = 
                "Reflection coefficient |Γ| = sqrt(11.1 / 100) ≈ 0.333. SWR = (1 + 0.333) / (1 - 0.333) = 2.0 " +
                ": 1.",
            schematic = schematicSwrBridge,
        ),
        ExamQuestion(
            id = "E5A04",
            licenseClass = LicenseClass.EXTRA,
            subelementCode = "E5A",
            prompt = 
                "In the series RLC circuit shown, if R1 = 50 Ω, XL = 200 Ω, and XC = 150 Ω, what is the total " +
                "complex impedance Z?",
            choices = listOf("50 + j50 Ω", "50 - j50 Ω", "50 + j350 Ω", "100 Ω"),
            correctIndex = 0,
            explanation = "Z = R + j(XL - XC) = 50 + j(200 - 150) = 50 + j50 Ω (net inductive, +45° phase angle).",
            schematic = schematicSeriesRlc,
        ),
        ExamQuestion(
            id = "E5B07",
            licenseClass = LicenseClass.EXTRA,
            subelementCode = "E5B",
            prompt = 
                "What is the loaded Q factor of a series resonant circuit with R = 10 Ω and XL = 500 Ω at " +
                "resonance?",
            choices = listOf("0.02", "50", "500", "5000"),
            correctIndex = 1,
            explanation = "For a series resonant RLC circuit, Q = XL / R = 500 / 10 = 50.",
            schematic = schematicSeriesRlc,
        ),
        ExamQuestion(
            id = "E6B02",
            licenseClass = LicenseClass.EXTRA,
            subelementCode = "E6B",
            prompt = "Why is a Class AB push-pull linear stage preferred over Class C for SSB HF power amplification?",
            choices = listOf(
                "Class C achieves higher linearity on voice peaks",
                "Class AB preserves envelope amplitude linearity without severe intermodulation distortion",
                "Class AB conducts for less than 90 degrees of the RF cycle",
                "Class C requires no tuned output network",
            ),
            correctIndex = 1,
            explanation = 
                "SSB carries both amplitude and phase information, requiring linear Class A or Class AB " +
                "operation to prevent splatter.",
        ),
        ExamQuestion(
            id = "E7A03",
            licenseClass = LicenseClass.EXTRA,
            subelementCode = "E7A",
            prompt = "In the Pi-network output stage, increasing the tank Q too far results in which trade-off?",
            choices = listOf(
                "Higher harmonic radiation",
                "Higher circulating tank current and greater inductor I²R heating loss",
                "Lower voltage across C_TUNE",
                "Wider instantaneous tuning bandwidth",
            ),
            correctIndex = 1,
            explanation = 
                "Excessively high Q narrows bandwidth and increases circulating reactive current, raising coil " +
                "heating losses.",
            schematic = schematicPiMatch,
        ),
        ExamQuestion(
            id = "E8A01",
            licenseClass = LicenseClass.EXTRA,
            subelementCode = "E8A",
            prompt = "What does the horizontal diameter line (R axis) on a Smith chart represent?",
            choices = listOf(
                "Constant capacitive reactance",
                "Purely resistive impedances (zero reactance, X = 0)",
                "Infinite standing wave ratio",
                "Constant admittance susceptance",
            ),
            correctIndex = 1,
            explanation = 
                "All points on the horizontal center axis of a Smith chart have zero reactance (pure " +
                "resistance R + j0).",
        ),
        ExamQuestion(
            id = "E9A04",
            licenseClass = LicenseClass.EXTRA,
            subelementCode = "E9A",
            prompt = 
                "If a half-wave dipole is cut slightly longer than resonance, what impedance appears at the " +
                "center feedpoint?",
            choices = listOf(
                "Pure resistance below 50 Ω",
                "Resistive plus inductive reactance (R + jX)",
                "Resistive plus capacitive reactance (R - jX)",
                "Zero impedance short circuit",
            ),
            correctIndex = 1,
            explanation = 
                "An antenna longer than resonant half-wave exhibits inductive reactance (+jX); shorter " +
                "exhibits capacitive (-jX).",
            schematic = schematicDipoleBalun,
        ),
        ExamQuestion(
            id = "E9B06",
            licenseClass = LicenseClass.EXTRA,
            subelementCode = "E9B",
            prompt = "What is the approximate free-space radiation resistance of a folded half-wave dipole?",
            choices = listOf("36 Ω", "73 Ω", "292 Ω (≈ 300 Ω)", "600 Ω"),
            correctIndex = 2,
            explanation = 
                "A folded dipole multiplies the ~73 Ω feedpoint impedance of a single dipole by 4 (N² = 2²), " +
                "yielding ~292–300 Ω.",
        ),
        ExamQuestion(
            id = "E0A01",
            licenseClass = LicenseClass.EXTRA,
            subelementCode = "E0A",
            prompt = 
                "When calculating Controlled vs Uncontrolled RF exposure limits, how do " +
                "occupational/controlled limits compare?",
            choices = listOf(
                "Controlled limits allow higher power density over a 6-minute averaging period",
                "Uncontrolled limits are 5x higher than controlled limits",
                "Controlled environments have zero SAR restrictions",
                "Both environments use identical 30-minute averaging",
            ),
            correctIndex = 0,
            explanation = 
                "Controlled RF exposure applies to informed operators over a 6-minute average and permits " +
                "higher MPE than 30-minute uncontrolled public limits.",
        ),
    )
}
