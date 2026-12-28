package com.northfield.bandkey.data.export

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.northfield.bandkey.data.local.AntennaBuildEntity
import com.northfield.bandkey.data.local.ExamAttemptEntity
import com.northfield.bandkey.domain.SubelementMastery
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object PdfDiagnosticExporter {
    suspend fun exportPacket(
        context: Context,
        attempts: List<ExamAttemptEntity>,
        masteries: List<SubelementMastery>,
        builds: List<AntennaBuildEntity>,
    ): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(exportDir, "bandkey-diagnostic-packet.pdf")
            val pdf = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdf.startPage(pageInfo)
            val canvas = page.canvas

            val titlePaint = Paint().apply {
                color = Color.rgb(17, 19, 17)
                textSize = 18f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            }
            val headerPaint = Paint().apply {
                color = Color.rgb(180, 83, 9)
                textSize = 13f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(40, 44, 40)
                textSize = 10.5f
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            }

            var y = 48f
            canvas.drawText("BANDKEY // FCC EXAM & DIPOLE BUILD PACKET", 40f, y, titlePaint)
            y += 26f

            canvas.drawText("SUBELEMENT READINESS SUMMARY", 40f, y, headerPaint)
            y += 18f
            val weakOrAll = masteries.sortedBy { it.accuracyPercent }.take(10)
            if (weakOrAll.isEmpty()) {
                canvas.drawText("No subelement attempts recorded yet.", 40f, y, bodyPaint)
                y += 16f
            } else {
                weakOrAll.forEach { stat ->
                    val line = "${stat.subelementCode} [${stat.licenseClass.code}] " +
                        "${stat.correct}/${stat.attempts} (${stat.accuracyPercent}%) Box ${stat.leitnerBox}"
                    canvas.drawText(line, 40f, y, bodyPaint)
                    y += 15f
                }
            }

            y += 14f
            canvas.drawText("RECENT MOCK SESSIONS", 40f, y, headerPaint)
            y += 18f
            attempts.take(8).forEach { attempt ->
                val status = if (attempt.passed) "PASS" else "REVIEW"
                val line = "${attempt.licenseClass} | ${attempt.correctCount}/${attempt.totalQuestions} " +
                    "(${attempt.scorePercent}% $status) | Weakest: ${attempt.weakestSubelement}"
                canvas.drawText(line, 40f, y, bodyPaint)
                y += 15f
            }

            y += 14f
            canvas.drawText("SAVED DIPOLE & FEEDLINE BUILD SHEETS", 40f, y, headerPaint)
            y += 18f
            builds.take(8).forEach { build ->
                val line = String.format(
                    Locale.US,
                    "%s (%s %.3f MHz): %.2f ft | %s %.0f ft | Loss %.2f dB",
                    build.label,
                    build.bandName,
                    build.frequencyMHz,
                    build.totalLengthFt,
                    build.coaxType,
                    build.feedlineFt,
                    build.totalLossDb,
                )
                canvas.drawText(line.take(78), 40f, y, bodyPaint)
                y += 15f
            }

            pdf.finishPage(page)
            FileOutputStream(outFile).use { pdf.writeTo(it) }
            pdf.close()

            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        }
    }
}
