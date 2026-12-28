package com.northfield.bandkey.domain

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale

object ExportFormatter {
    const val MAX_IMPORT_BYTES = 512 * 1024
    const val MAX_IMPORT_RECORDS = 500

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun escapeCsvCell(raw: String): String {
        val needsPrefix = raw.isNotEmpty() && (
            raw[0] == '=' ||
                raw[0] == '+' ||
                raw[0] == '-' ||
                raw[0] == '@' ||
                raw[0] == '\t' ||
                raw[0] == '\r' ||
                raw.trimStart().firstOrNull() in setOf('=', '+', '-', '@')
            )
        val safe = if (needsPrefix) "'$raw" else raw
        val escaped = safe.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun toAttemptsCsv(
        attempts: List<ExportAttemptRecord>,
        builds: List<ExportBuildRecord>,
    ): String {
        val sb = StringBuilder()
        sb.appendLine("record_type,id,label_or_class,detail,metric_a,metric_b,passed_or_coax,timestamp")
        attempts.forEach { a ->
            sb.appendLine(
                listOf(
                    escapeCsvCell("EXAM_ATTEMPT"),
                    escapeCsvCell(a.id.toString()),
                    escapeCsvCell(a.licenseClass),
                    escapeCsvCell(a.weakestSubelement),
                    escapeCsvCell("${a.correctCount}/${a.totalQuestions}"),
                    escapeCsvCell("${a.scorePercent}%"),
                    escapeCsvCell(a.passed.toString()),
                    escapeCsvCell(a.timestampEpochMs.toString()),
                ).joinToString(","),
            )
        }
        builds.forEach { b ->
            sb.appendLine(
                listOf(
                    escapeCsvCell("ANTENNA_BUILD"),
                    escapeCsvCell(b.id.toString()),
                    escapeCsvCell(b.label),
                    escapeCsvCell("${b.bandName} (${String.format(Locale.US, "%.3f", b.frequencyMHz)} MHz)"),
                    escapeCsvCell("${String.format(Locale.US, "%.2f", b.totalLengthFt)} ft"),
                    escapeCsvCell("${String.format(Locale.US, "%.2f", b.totalLossDb)} dB"),
                    escapeCsvCell(b.coaxType),
                    escapeCsvCell("SWR ${String.format(Locale.US, "%.2f", b.swr)}"),
                ).joinToString(","),
            )
        }
        return sb.toString()
    }

    fun toPlainTextSummary(
        attempts: List<ExportAttemptRecord>,
        masteries: List<SubelementMastery>,
    ): String {
        val total = attempts.size
        val avg = if (total == 0) 0 else attempts.sumOf { it.scorePercent } / total
        val weak = masteries.filter { it.attempts > 0 && it.accuracyPercent < 74 }
            .sortedBy { it.accuracyPercent }
            .take(5)
        val sb = StringBuilder()
        sb.appendLine("BandKey FCC Exam Readiness Summary")
        sb.appendLine("Sessions Completed: $total | Average Score: $avg%")
        if (weak.isNotEmpty()) {
            sb.appendLine("Focus Subelements (<74%):")
            weak.forEach {
                val line = " - ${it.subelementCode} (${it.licenseClass.code}): " +
                    "${it.accuracyPercent}% (Box ${it.leitnerBox})"
                sb.appendLine(line)
            }
        }
        return sb.toString().trim()
    }

    fun encodeBundleJson(bundle: ExportBundle): String = json.encodeToString(bundle)

    fun decodeBundleJson(rawBytes: ByteArray): Result<ExportBundle> {
        if (rawBytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Backup exceeds 512 KB limit"))
        }
        return runCatching {
            val decoded = json.decodeFromString<ExportBundle>(rawBytes.decodeToString())
            require(decoded.attempts.size <= MAX_IMPORT_RECORDS && decoded.builds.size <= MAX_IMPORT_RECORDS) {
                "Backup exceeds 500-record safety cap"
            }
            decoded
        }
    }
}
