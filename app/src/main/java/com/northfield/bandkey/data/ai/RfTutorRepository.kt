package com.northfield.bandkey.data.ai

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import com.northfield.bandkey.data.local.AiTutorNoteDao
import com.northfield.bandkey.data.local.AiTutorNoteEntity
import com.northfield.bandkey.domain.AiTutorBreakdown
import com.northfield.bandkey.domain.ExamQuestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class RfTutorRepository(
    private val context: Context,
    private val aiTutorNoteDao: AiTutorNoteDao,
) {
    private val json = Json { ignoreUnknownKeys = true }

    private val tutorSchema = Schema.obj(
        properties = mapOf(
            "analogy" to Schema.string("Clear real-world RF or water-pipe field analogy"),
            "stepByStepMath" to Schema.string("Step-by-step Ohm, reactance, or decibel equation"),
            "keyTakeaway" to Schema.string("Core FCC exam takeaway in 1-2 crisp sentences"),
            "mnemonic" to Schema.string("Short memorable exam memory hook"),
        ),
    )

    suspend fun explainQuestion(question: ExamQuestion): AiTutorBreakdown = withContext(Dispatchers.IO) {
        val cached = aiTutorNoteDao.getByQuestionId(question.id)
        if (cached != null && cached.isLiveGemini) {
            return@withContext AiTutorBreakdown(
                analogy = cached.analogy,
                stepByStepMath = cached.stepByStepMath,
                keyTakeaway = cached.keyTakeaway,
                mnemonic = cached.mnemonic,
                isLiveGemini = true,
            )
        }

        val liveBreakdown = tryLiveGemini(question)
        val finalResult = liveBreakdown ?: buildDeterministicOfflineBrief(question)

        aiTutorNoteDao.upsert(
            AiTutorNoteEntity(
                questionId = question.id,
                subelementCode = question.subelementCode,
                analogy = finalResult.analogy,
                stepByStepMath = finalResult.stepByStepMath,
                keyTakeaway = finalResult.keyTakeaway,
                mnemonic = finalResult.mnemonic,
                isLiveGemini = finalResult.isLiveGemini,
                createdAtEpochMs = System.currentTimeMillis(),
            ),
        )
        finalResult
    }

    private suspend fun tryLiveGemini(question: ExamQuestion): AiTutorBreakdown? {
        if (FirebaseApp.getApps(context).isEmpty()) return null
        return runCatching {
            val model = Firebase.ai.generativeModel(
                modelName = "gemini-2.5-flash",
                generationConfig = generationConfig {
                    responseMimeType = "application/json"
                    responseSchema = tutorSchema
                },
            )
            val prompt = buildString {
                appendLine("You are an Amateur Radio RF Elmer tutor.")
                appendLine("FCC Question (${question.id}, Subelement ${question.subelementCode}): ${question.prompt}")
                appendLine("Correct Answer: ${question.choices[question.correctIndex]}")
                appendLine("Reference Explanation: ${question.explanation}")
                if (question.schematic != null) {
                    appendLine("Schematic: ${question.schematic.title}")
                }
                appendLine("Provide concise structured JSON with analogy, stepByStepMath, keyTakeaway, and mnemonic.")
            }
            val rawText = model.generateContent(prompt).text ?: return null
            val parsed = json.decodeFromString<AiTutorBreakdown>(rawText)
            parsed.copy(isLiveGemini = true)
        }.getOrNull()
    }

    fun buildDeterministicOfflineBrief(question: ExamQuestion): AiTutorBreakdown {
        val correctText = question.choices.getOrElse(question.correctIndex) { "" }
        val analogy = when {
            question.schematic != null ->
                "Think of ${question.schematic.title} like a tuned water valve network: " +
                    "reactive parts steer AC energy while resistive parts convert it cleanly."
            question.subelementCode.startsWith("T9") ||
                question.subelementCode.startsWith("G9") ||
                question.subelementCode.startsWith("E9") ->
                "Picture a half-wave dipole like a tuning fork cut to exact air resonance — " +
                    "only exact half-wavelength legs ring with zero reactance."
            question.subelementCode.contains("5") ->
                "Treat voltage like water pressure, current like flow rate, " +
                    "and impedance/resistance like pipe constriction."
            else ->
                "Tie this rule directly to station safety and interference-free operation " +
                    "across shared amateur spectrum."
        }
        val mathStep = when {
            question.id.startsWith("T5D01") -> "V_OUT = Vin × R2 / (R1 + R2) = 12 V × 100 / 400 = 3.0 V"
            question.id.startsWith("T5D06") -> "P = I² × R = (2 A)² × 50 Ω = 4 × 50 = 200 W"
            question.id.startsWith("T9A03") -> "L_total = 468 / f(MHz) = 468 / 14.2 = 32.96 ft (16.48 ft/leg)"
            question.id.startsWith("G5B03") -> "P_out = P_in × 10^(-dB/10) = 100 W × 10^(-0.3) = 50 W"
            question.id.startsWith("G9B05") -> "L_stub = (246 / 14.2) × 0.82 VF = 17.32 × 0.82 = 14.20 ft"
            question.id.startsWith("E4B04") -> "|Γ| = sqrt(11.1/100) = 0.333 → SWR = (1+0.333)/(1-0.333) = 2.0:1"
            question.id.startsWith("E5A04") -> "Z = R + j(XL - XC) = 50 + j(200 - 150) = 50 + j50 Ω"
            question.id.startsWith("E5B07") -> "Series Q = XL / R = 500 / 10 = 50"
            else -> question.explanation
        }
        val mnemonic = "Pool ${question.subelementCode}: Anchor '${correctText.take(42)}' to ${question.id}."
        return AiTutorBreakdown(
            analogy = analogy,
            stepByStepMath = mathStep,
            keyTakeaway = question.explanation,
            mnemonic = mnemonic,
            isLiveGemini = false,
        )
    }
}
