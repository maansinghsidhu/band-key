package com.northfield.bandkey.ui

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.bandkey.BandKeyApplication
import com.northfield.bandkey.data.billing.BillingUiState
import com.northfield.bandkey.data.cloud.CloudAuthState
import com.northfield.bandkey.data.export.PdfDiagnosticExporter
import com.northfield.bandkey.data.local.AntennaBuildEntity
import com.northfield.bandkey.data.local.ExamAttemptEntity
import com.northfield.bandkey.data.local.SubelementStatEntity
import com.northfield.bandkey.data.prefs.ThemeMode
import com.northfield.bandkey.data.prefs.UserPreferences
import com.northfield.bandkey.domain.AiTutorBreakdown
import com.northfield.bandkey.domain.AntennaCalculatorEngine
import com.northfield.bandkey.domain.AntennaType
import com.northfield.bandkey.domain.BandAllocation
import com.northfield.bandkey.domain.BandPlanEngine
import com.northfield.bandkey.domain.CoaxType
import com.northfield.bandkey.domain.DipoleCalculationResult
import com.northfield.bandkey.domain.DrillMode
import com.northfield.bandkey.domain.ExamQuestion
import com.northfield.bandkey.domain.ExportAttemptRecord
import com.northfield.bandkey.domain.ExportBuildRecord
import com.northfield.bandkey.domain.ExportBundle
import com.northfield.bandkey.domain.ExportFormatter
import com.northfield.bandkey.domain.LicenseClass
import com.northfield.bandkey.domain.OperatingMode
import com.northfield.bandkey.domain.QuestionPoolEngine
import com.northfield.bandkey.domain.SchematicSpec
import com.northfield.bandkey.domain.SubelementMastery
import com.northfield.bandkey.notification.DailyQuizNotificationManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class BandKeyTab {
    EXAM,
    BANDS,
    DIPOLE,
    LOG,
}

data class ExamDrillState(
    val drillClass: LicenseClass = LicenseClass.TECHNICIAN,
    val drillMode: DrillMode = DrillMode.LEITNER,
    val questions: List<ExamQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedChoiceIndex: Int? = null,
    val correctCount: Int = 0,
    val isComplete: Boolean = false,
    val lastWeakestSubelement: String = "T1A",
    val sessionStartedMs: Long = System.currentTimeMillis(),
) {
    val currentQuestion: ExamQuestion?
        get() = questions.getOrNull(currentIndex)
}

data class AntennaLabState(
    val antennaType: AntennaType = AntennaType.HALF_WAVE_DIPOLE,
    val coaxType: CoaxType = CoaxType.RG8X,
    val frequencyInput: String = "14.200",
    val feedlineInput: String = "50",
    val swrInput: String = "1.3",
    val presetLabelInput: String = "",
    val isInputValid: Boolean = true,
    val result: DipoleCalculationResult = AntennaCalculatorEngine.calculate(
        frequencyMHz = 14.200,
        antennaType = AntennaType.HALF_WAVE_DIPOLE,
        coaxType = CoaxType.RG8X,
        feedlineFt = 50.0,
        swr = 1.3,
    ),
)

data class BandAtlasState(
    val classFilter: LicenseClass? = null,
    val modeFilter: OperatingMode? = null,
    val searchQuery: String = "",
    val selectedBand: BandAllocation = BandPlanEngine.allAllocations.first { it.id == "20m" },
    val filteredBands: List<BandAllocation> = BandPlanEngine.allAllocations,
)

data class BandKeyUiState(
    val prefs: UserPreferences = UserPreferences(),
    val billing: BillingUiState = BillingUiState(),
    val cloudAuth: CloudAuthState = CloudAuthState(),
    val exam: ExamDrillState = ExamDrillState(),
    val bandAtlas: BandAtlasState = BandAtlasState(),
    val antennaLab: AntennaLabState = AntennaLabState(),
    val attempts: List<ExamAttemptEntity> = emptyList(),
    val masteries: List<SubelementMastery> = emptyList(),
    val antennaBuilds: List<AntennaBuildEntity> = emptyList(),
    val inspectorSchematic: SchematicSpec? = null,
    val aiTutorQuestion: ExamQuestion? = null,
    val aiTutorLoading: Boolean = false,
    val aiTutorBreakdown: AiTutorBreakdown? = null,
    val statusBanner: String? = null,
) {
    val isProActive: Boolean
        get() = billing.hasPlayProEntitlement || prefs.debugProPreviewEnabled
}

class BandKeyViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val app = application as BandKeyApplication
    private val db = app.database
    private val prefsRepo = app.preferencesRepository
    private val billingManager = app.billingManager
    private val tutorRepo = app.rfTutorRepository
    private val cloudRepo = app.cloudSyncRepository

    private val examState = MutableStateFlow(ExamDrillState())
    private val bandAtlasState = MutableStateFlow(BandAtlasState())
    private val antennaLabState = MutableStateFlow(AntennaLabState())
    private val inspectorSchematic = MutableStateFlow<SchematicSpec?>(null)
    private val aiTutorQuestion = MutableStateFlow<ExamQuestion?>(null)
    private val aiTutorLoading = MutableStateFlow(false)
    private val aiTutorBreakdown = MutableStateFlow<AiTutorBreakdown?>(null)
    private val statusBanner = MutableStateFlow<String?>(null)

    private val sessionMissCounts = mutableMapOf<String, Int>()

    private val dbFlow = combine(
        db.examAttemptDao().observeAll(),
        db.subelementStatDao().observeAll(),
        db.antennaBuildDao().observeAll(),
    ) { attempts, stats, builds ->
        val masteries = stats.map { entity ->
            SubelementMastery(
                subelementCode = entity.subelementCode,
                licenseClass = runCatching { LicenseClass.valueOf(entity.licenseClass) }
                    .getOrDefault(LicenseClass.TECHNICIAN),
                attempts = entity.attempts,
                correct = entity.correct,
                leitnerBox = entity.leitnerBox,
            )
        }
        Triple(attempts, masteries, builds)
    }

    private val modalFlow = combine(
        inspectorSchematic,
        aiTutorQuestion,
        aiTutorLoading,
        aiTutorBreakdown,
        statusBanner,
    ) { schematic, tutorQ, tutorLoad, tutorResult, banner ->
        ModalSnapshot(schematic, tutorQ, tutorLoad, tutorResult, banner)
    }

    val uiState: StateFlow<BandKeyUiState> = combine(
        prefsRepo.preferencesFlow,
        billingManager.uiState,
        cloudRepo.authState,
        dbFlow,
        combine(examState, bandAtlasState, antennaLabState, modalFlow) { e, b, a, m ->
            FeatureSnapshot(e, b, a, m)
        },
    ) { prefs, billing, auth, dbTriple, feature ->
        BandKeyUiState(
            prefs = prefs,
            billing = billing,
            cloudAuth = auth,
            exam = feature.exam,
            bandAtlas = feature.bands,
            antennaLab = feature.antenna,
            attempts = dbTriple.first,
            masteries = dbTriple.second,
            antennaBuilds = dbTriple.third,
            inspectorSchematic = feature.modal.schematic,
            aiTutorQuestion = feature.modal.tutorQuestion,
            aiTutorLoading = feature.modal.tutorLoading,
            aiTutorBreakdown = feature.modal.tutorResult,
            statusBanner = feature.modal.banner,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BandKeyUiState(),
    )

    init {
        viewModelScope.launch {
            val initialPrefs = prefsRepo.current()
            startDrill(initialPrefs.selectedClass, DrillMode.LEITNER)
        }
    }

    fun startDrill(licenseClass: LicenseClass, mode: DrillMode) {
        viewModelScope.launch {
            prefsRepo.setSelectedClass(licenseClass)
            val stats = db.subelementStatDao().getAll().map {
                SubelementMastery(
                    subelementCode = it.subelementCode,
                    licenseClass = runCatching { LicenseClass.valueOf(it.licenseClass) }
                        .getOrDefault(LicenseClass.TECHNICIAN),
                    attempts = it.attempts,
                    correct = it.correct,
                    leitnerBox = it.leitnerBox,
                )
            }
            val questions = QuestionPoolEngine.selectDrill(
                licenseClass = licenseClass,
                mode = mode,
                masteryList = stats,
                maxQuestions = 10,
            )
            sessionMissCounts.clear()
            examState.value = ExamDrillState(
                drillClass = licenseClass,
                drillMode = mode,
                questions = questions,
                currentIndex = 0,
                selectedChoiceIndex = null,
                correctCount = 0,
                isComplete = false,
                sessionStartedMs = System.currentTimeMillis(),
            )
        }
    }

    fun submitAnswer(choiceIndex: Int) {
        val current = examState.value
        val question = current.currentQuestion ?: return
        if (current.selectedChoiceIndex != null || current.isComplete) return

        val isCorrect = choiceIndex == question.correctIndex
        if (!isCorrect) {
            sessionMissCounts[question.subelementCode] =
                (sessionMissCounts[question.subelementCode] ?: 0) + 1
        }
        examState.value = current.copy(
            selectedChoiceIndex = choiceIndex,
            correctCount = current.correctCount + if (isCorrect) 1 else 0,
        )

        viewModelScope.launch {
            val dao = db.subelementStatDao()
            val existing = dao.getByCode(question.subelementCode)
            val nextBox = QuestionPoolEngine.nextLeitnerBox(existing?.leitnerBox ?: 1, isCorrect)
            dao.upsert(
                SubelementStatEntity(
                    subelementCode = question.subelementCode,
                    licenseClass = question.licenseClass.name,
                    attempts = (existing?.attempts ?: 0) + 1,
                    correct = (existing?.correct ?: 0) + if (isCorrect) 1 else 0,
                    leitnerBox = nextBox,
                    lastReviewedEpochMs = System.currentTimeMillis(),
                ),
            )
        }
    }

    fun advanceQuestion() {
        val current = examState.value
        if (current.questions.isEmpty()) return

        if (current.currentIndex + 1 < current.questions.size) {
            examState.value = current.copy(
                currentIndex = current.currentIndex + 1,
                selectedChoiceIndex = null,
            )
        } else {
            val total = current.questions.size
            val pct = QuestionPoolEngine.calculateScorePercent(current.correctCount, total)
            val passed = pct >= QuestionPoolEngine.PASS_THRESHOLD_PERCENT
            val weakest = sessionMissCounts.maxByOrNull { it.value }?.key
                ?: current.questions.first().subelementCode
            val now = System.currentTimeMillis()
            val durationSec = ((now - current.sessionStartedMs) / 1000L).toInt().coerceAtLeast(1)

            examState.value = current.copy(
                isComplete = true,
                lastWeakestSubelement = weakest,
            )

            viewModelScope.launch {
                db.examAttemptDao().upsert(
                    ExamAttemptEntity(
                        licenseClass = current.drillClass.name,
                        totalQuestions = total,
                        correctCount = current.correctCount,
                        scorePercent = pct,
                        passed = passed,
                        weakestSubelement = weakest,
                        durationSeconds = durationSec,
                        timestampEpochMs = now,
                        updatedAtEpochMs = now,
                    ),
                )
            }
        }
    }

    fun openSchematicInspector(spec: SchematicSpec) {
        inspectorSchematic.value = spec
    }

    fun closeSchematicInspector() {
        inspectorSchematic.value = null
    }

    fun requestAiTutor(question: ExamQuestion) {
        aiTutorQuestion.value = question
        aiTutorBreakdown.value = null
        aiTutorLoading.value = true
        viewModelScope.launch {
            val result = tutorRepo.explainQuestion(question)
            aiTutorBreakdown.value = result
            aiTutorLoading.value = false
        }
    }

    fun closeAiTutor() {
        aiTutorQuestion.value = null
        aiTutorBreakdown.value = null
        aiTutorLoading.value = false
    }

    fun updateBandFilters(
        classFilter: LicenseClass? = bandAtlasState.value.classFilter,
        modeFilter: OperatingMode? = bandAtlasState.value.modeFilter,
        searchQuery: String = bandAtlasState.value.searchQuery,
    ) {
        val filtered = BandPlanEngine.filter(classFilter, modeFilter, searchQuery)
        val selected = if (bandAtlasState.value.selectedBand in filtered) {
            bandAtlasState.value.selectedBand
        } else {
            filtered.firstOrNull() ?: bandAtlasState.value.selectedBand
        }
        bandAtlasState.value = BandAtlasState(
            classFilter = classFilter,
            modeFilter = modeFilter,
            searchQuery = searchQuery,
            selectedBand = selected,
            filteredBands = filtered,
        )
    }

    fun resetBandFilters() {
        updateBandFilters(classFilter = null, modeFilter = null, searchQuery = "")
    }

    fun selectBand(band: BandAllocation) {
        bandAtlasState.value = bandAtlasState.value.copy(selectedBand = band)
    }

    fun setAntennaType(type: AntennaType) {
        val cur = antennaLabState.value.copy(antennaType = type)
        recomputeAntenna(cur)
    }

    fun setCoaxType(coax: CoaxType) {
        val cur = antennaLabState.value.copy(coaxType = coax)
        recomputeAntenna(cur)
    }

    fun updateAntennaInputs(
        freqText: String = antennaLabState.value.frequencyInput,
        feedlineText: String = antennaLabState.value.feedlineInput,
        swrText: String = antennaLabState.value.swrInput,
    ) {
        val cur = antennaLabState.value.copy(
            frequencyInput = freqText,
            feedlineInput = feedlineText,
            swrInput = swrText,
        )
        recomputeAntenna(cur)
    }

    fun applyBandFrequencyPreset(freqMHz: String) {
        updateAntennaInputs(freqText = freqMHz)
    }

    fun updatePresetLabel(label: String) {
        antennaLabState.value = antennaLabState.value.copy(presetLabelInput = label)
    }

    private fun recomputeAntenna(draft: AntennaLabState) {
        val f = draft.frequencyInput.trim().toDoubleOrNull()
        val len = draft.feedlineInput.trim().toDoubleOrNull()
        val swr = draft.swrInput.trim().toDoubleOrNull()
        val valid = AntennaCalculatorEngine.isValidInput(f, len, swr)
        val result = if (valid && f != null && len != null && swr != null) {
            AntennaCalculatorEngine.calculate(f, draft.antennaType, draft.coaxType, len, swr)
        } else {
            draft.result
        }
        antennaLabState.value = draft.copy(isInputValid = valid, result = result)
    }

    fun saveAntennaPreset() {
        val lab = antennaLabState.value
        if (!lab.isInputValid) return
        val result = lab.result
        val band = AntennaCalculatorEngine.inferBandName(result.frequencyMHz)
        val label = lab.presetLabelInput.trim().ifEmpty { "$band ${lab.coaxType.name}" }
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            db.antennaBuildDao().upsert(
                AntennaBuildEntity(
                    label = label,
                    bandName = band,
                    frequencyMHz = result.frequencyMHz,
                    antennaType = lab.antennaType.name,
                    totalLengthFt = result.totalLengthFt,
                    legLengthFt = result.legLengthFt,
                    coaxType = lab.coaxType.name,
                    feedlineFt = lab.feedlineInput.trim().toDoubleOrNull() ?: 50.0,
                    swr = lab.swrInput.trim().toDoubleOrNull() ?: 1.3,
                    totalLossDb = result.totalFeedlineLossDb,
                    createdAtEpochMs = now,
                    updatedAtEpochMs = now,
                ),
            )
            antennaLabState.value = antennaLabState.value.copy(presetLabelInput = "")
        }
    }

    fun loadAntennaPreset(build: AntennaBuildEntity) {
        val type = runCatching { AntennaType.valueOf(build.antennaType) }
            .getOrDefault(AntennaType.HALF_WAVE_DIPOLE)
        val coax = runCatching { CoaxType.valueOf(build.coaxType) }.getOrDefault(CoaxType.RG8X)
        recomputeAntenna(
            antennaLabState.value.copy(
                antennaType = type,
                coaxType = coax,
                frequencyInput = String.format(java.util.Locale.US, "%.3f", build.frequencyMHz),
                feedlineInput = build.feedlineFt.toInt().toString(),
                swrInput = String.format(java.util.Locale.US, "%.1f", build.swr),
            ),
        )
    }

    fun deleteAntennaPreset(id: Long) {
        viewModelScope.launch {
            db.antennaBuildDao().deleteById(id)
        }
    }

    fun deleteAttempt(id: Long) {
        viewModelScope.launch {
            db.examAttemptDao().deleteById(id)
        }
    }

    fun buildPlainTextSummary(): String {
        val state = uiState.value
        val attemptRecords = state.attempts.map {
            ExportAttemptRecord(
                id = it.id,
                licenseClass = it.licenseClass,
                totalQuestions = it.totalQuestions,
                correctCount = it.correctCount,
                scorePercent = it.scorePercent,
                passed = it.passed,
                weakestSubelement = it.weakestSubelement,
                timestampEpochMs = it.timestampEpochMs,
            )
        }
        return ExportFormatter.toPlainTextSummary(attemptRecords, state.masteries)
    }

    fun buildCsvExport(): String {
        val state = uiState.value
        val attempts = state.attempts.map {
            ExportAttemptRecord(
                id = it.id,
                licenseClass = it.licenseClass,
                totalQuestions = it.totalQuestions,
                correctCount = it.correctCount,
                scorePercent = it.scorePercent,
                passed = it.passed,
                weakestSubelement = it.weakestSubelement,
                timestampEpochMs = it.timestampEpochMs,
            )
        }
        val builds = state.antennaBuilds.map {
            ExportBuildRecord(
                id = it.id,
                label = it.label,
                bandName = it.bandName,
                frequencyMHz = it.frequencyMHz,
                antennaType = it.antennaType,
                totalLengthFt = it.totalLengthFt,
                coaxType = it.coaxType,
                feedlineFt = it.feedlineFt,
                swr = it.swr,
                totalLossDb = it.totalLossDb,
            )
        }
        return ExportFormatter.toAttemptsCsv(attempts, builds)
    }

    fun buildJsonBackup(): String {
        val state = uiState.value
        val bundle = ExportBundle(
            exportedAtEpochMs = System.currentTimeMillis(),
            attempts = state.attempts.map {
                ExportAttemptRecord(
                    id = it.id,
                    licenseClass = it.licenseClass,
                    totalQuestions = it.totalQuestions,
                    correctCount = it.correctCount,
                    scorePercent = it.scorePercent,
                    passed = it.passed,
                    weakestSubelement = it.weakestSubelement,
                    timestampEpochMs = it.timestampEpochMs,
                )
            },
            builds = state.antennaBuilds.map {
                ExportBuildRecord(
                    id = it.id,
                    label = it.label,
                    bandName = it.bandName,
                    frequencyMHz = it.frequencyMHz,
                    antennaType = it.antennaType,
                    totalLengthFt = it.totalLengthFt,
                    coaxType = it.coaxType,
                    feedlineFt = it.feedlineFt,
                    swr = it.swr,
                    totalLossDb = it.totalLossDb,
                )
            },
        )
        return ExportFormatter.encodeBundleJson(bundle)
    }

    suspend fun importJsonBytes(rawBytes: ByteArray): Result<Int> {
        val decoded = ExportFormatter.decodeBundleJson(rawBytes)
        return decoded.map { bundle ->
            val now = System.currentTimeMillis()
            val attemptEntities = bundle.attempts.map {
                ExamAttemptEntity(
                    licenseClass = it.licenseClass,
                    totalQuestions = it.totalQuestions,
                    correctCount = it.correctCount,
                    scorePercent = it.scorePercent,
                    passed = it.passed,
                    weakestSubelement = it.weakestSubelement,
                    durationSeconds = 60,
                    timestampEpochMs = it.timestampEpochMs,
                    updatedAtEpochMs = now,
                )
            }
            val buildEntities = bundle.builds.map {
                AntennaBuildEntity(
                    label = it.label,
                    bandName = it.bandName,
                    frequencyMHz = it.frequencyMHz,
                    antennaType = it.antennaType,
                    totalLengthFt = it.totalLengthFt,
                    legLengthFt = it.totalLengthFt / 2.0,
                    coaxType = it.coaxType,
                    feedlineFt = it.feedlineFt,
                    swr = it.swr,
                    totalLossDb = it.totalLossDb,
                    createdAtEpochMs = now,
                    updatedAtEpochMs = now,
                )
            }
            db.examAttemptDao().upsertAll(attemptEntities)
            db.antennaBuildDao().upsertAll(buildEntities)
            attemptEntities.size + buildEntities.size
        }
    }

    suspend fun exportDiagnosticPdf(): Result<Uri> {
        val state = uiState.value
        return PdfDiagnosticExporter.exportPacket(
            context = app,
            attempts = state.attempts,
            masteries = state.masteries,
            builds = state.antennaBuilds,
        )
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefsRepo.setThemeMode(mode) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDynamicColorEnabled(enabled) }
    }

    fun setDailyQotdEnabled(enabled: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDailyQotdEnabled(enabled)
            DailyQuizNotificationManager.scheduleDaily(app, enabled)
        }
    }

    fun setDebugProPreview(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDebugProPreviewEnabled(enabled) }
    }

    fun launchPurchase(activity: Activity, productId: String) {
        billingManager.launchPurchase(activity, productId)
    }

    fun restorePurchases() {
        billingManager.restorePurchases()
    }

    fun refreshBillingOnResume() {
        billingManager.refreshOnResume()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            val res = cloudRepo.signInWithGoogle(activity)
            statusBanner.value = res.fold(
                onSuccess = { "Signed in: $it" },
                onFailure = { it.message ?: "Sign-in unavailable" },
            )
        }
    }

    fun signOut() {
        cloudRepo.signOut()
    }

    fun syncCloudNow() {
        viewModelScope.launch {
            val res = cloudRepo.syncNow()
            statusBanner.value = res.fold(
                onSuccess = { "Cloud sync complete" },
                onFailure = { it.message ?: "Sync failed" },
            )
        }
    }

    fun showStatus(msg: String) {
        statusBanner.value = msg
    }

    fun clearStatus() {
        statusBanner.value = null
    }

    private data class ModalSnapshot(
        val schematic: SchematicSpec?,
        val tutorQuestion: ExamQuestion?,
        val tutorLoading: Boolean,
        val tutorResult: AiTutorBreakdown?,
        val banner: String?,
    )

    private data class FeatureSnapshot(
        val exam: ExamDrillState,
        val bands: BandAtlasState,
        val antenna: AntennaLabState,
        val modal: ModalSnapshot,
    )
}
