package com.northfield.bandkey.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.northfield.bandkey.MainActivity
import com.northfield.bandkey.R
import com.northfield.bandkey.data.local.BandKeyDatabase
import com.northfield.bandkey.data.local.SubelementStatEntity
import com.northfield.bandkey.data.prefs.UserPreferencesRepository
import com.northfield.bandkey.domain.QuestionPoolEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.concurrent.TimeUnit

object DailyQuizNotificationManager {
    const val CHANNEL_ID = "bandkey_qotd"
    const val NOTIFICATION_ID = 8201
    const val ACTION_ANSWER_QOTD = "com.northfield.bandkey.ACTION_ANSWER_QOTD"
    const val EXTRA_QUESTION_ID = "extra_question_id"
    const val EXTRA_CHOICE_INDEX = "extra_choice_index"
    private const val WORK_NAME = "bandkey_daily_qotd_work"

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.qotd_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.qotd_channel_desc)
        }
        manager.createNotificationChannel(channel)
    }

    fun hasPostPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun postDailyQuiz(context: Context): Boolean {
        if (!hasPostPermission(context)) return false
        ensureChannel(context)

        val epochDay = LocalDate.now().toEpochDay()
        val question = QuestionPoolEngine.questionOfTheDay(epochDay)

        val openIntent = PendingIntent.getActivity(
            context,
            100,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val labels = listOf("A", "B", "C", "D")
        val bodyText = buildString {
            appendLine(question.prompt)
            question.choices.forEachIndexed { idx, choice ->
                appendLine("${labels[idx]}: $choice")
            }
        }.trim()

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_radio)
            .setContentTitle(context.getString(R.string.qotd_notification_title, question.subelementCode))
            .setContentText(question.prompt)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setContentIntent(openIntent)
            .setAutoCancel(false)

        labels.forEachIndexed { idx, letter ->
            val actionIntent = Intent(context, QotdAnswerReceiver::class.java).apply {
                action = ACTION_ANSWER_QOTD
                putExtra(EXTRA_QUESTION_ID, question.id)
                putExtra(EXTRA_CHOICE_INDEX, idx)
            }
            val pending = PendingIntent.getBroadcast(
                context,
                200 + idx,
                actionIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            builder.addAction(0, letter, pending)
        }

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
        return true
    }

    fun scheduleDaily(context: Context, enabled: Boolean) {
        val workManager = WorkManager.getInstance(context)
        if (enabled) {
            val request = PeriodicWorkRequestBuilder<DailyQotdWorker>(24, TimeUnit.HOURS).build()
            workManager.enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request,
            )
        } else {
            workManager.cancelUniqueWork(WORK_NAME)
        }
    }
}

class DailyQotdWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        DailyQuizNotificationManager.postDailyQuiz(applicationContext)
        return Result.success()
    }
}

class QotdAnswerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != DailyQuizNotificationManager.ACTION_ANSWER_QOTD) return
        val questionId = intent.getStringExtra(DailyQuizNotificationManager.EXTRA_QUESTION_ID) ?: return
        val chosenIndex = intent.getIntExtra(DailyQuizNotificationManager.EXTRA_CHOICE_INDEX, -1)
        if (chosenIndex !in 0..3) return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val question = QuestionPoolEngine.questionOfTheDay(LocalDate.now().toEpochDay())
                    .takeIf { it.id == questionId }
                    ?: com.northfield.bandkey.domain.NcvecQuestionBank.allQuestions
                        .firstOrNull { it.id == questionId }
                    ?: return@launch

                val isCorrect = chosenIndex == question.correctIndex
                val prefsRepo = UserPreferencesRepository(context)
                val streak = prefsRepo.recordQotdAnswer(LocalDate.now().toEpochDay(), isCorrect)

                val dao = BandKeyDatabase.getInstance(context).subelementStatDao()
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

                if (DailyQuizNotificationManager.hasPostPermission(context)) {
                    postFeedbackNotification(context, question, isCorrect, streak)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun postFeedbackNotification(
        context: Context,
        question: com.northfield.bandkey.domain.ExamQuestion,
        isCorrect: Boolean,
        streak: Int,
    ) {
        val labels = listOf("A", "B", "C", "D")
        val answerLetter = labels.getOrElse(question.correctIndex) { "A" }
        val summary = if (isCorrect) {
            context.getString(R.string.qotd_result_correct, streak, question.explanation)
        } else {
            context.getString(R.string.qotd_result_wrong, answerLetter, question.explanation)
        }
        val openIntent = PendingIntent.getActivity(
            context,
            101,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val updated = NotificationCompat.Builder(context, DailyQuizNotificationManager.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification_radio)
            .setContentTitle(
                context.getString(R.string.qotd_notification_title, question.subelementCode),
            )
            .setContentText(summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(summary))
            .setContentIntent(openIntent)
            .addAction(0, context.getString(R.string.qotd_open_app), openIntent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context)
            .notify(DailyQuizNotificationManager.NOTIFICATION_ID, updated)
    }
}
