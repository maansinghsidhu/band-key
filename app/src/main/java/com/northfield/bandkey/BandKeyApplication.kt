package com.northfield.bandkey

import android.app.Application
import com.northfield.bandkey.data.ai.RfTutorRepository
import com.northfield.bandkey.data.billing.BillingManager
import com.northfield.bandkey.data.cloud.CloudSyncRepository
import com.northfield.bandkey.data.local.BandKeyDatabase
import com.northfield.bandkey.data.prefs.UserPreferencesRepository
import com.northfield.bandkey.notification.DailyQuizNotificationManager

class BandKeyApplication : Application() {
    val database: BandKeyDatabase by lazy { BandKeyDatabase.getInstance(this) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
    val billingManager: BillingManager by lazy { BillingManager(this) }
    val rfTutorRepository: RfTutorRepository by lazy {
        RfTutorRepository(this, database.aiTutorNoteDao())
    }
    val cloudSyncRepository: CloudSyncRepository by lazy {
        CloudSyncRepository(
            context = this,
            examAttemptDao = database.examAttemptDao(),
            subelementStatDao = database.subelementStatDao(),
            antennaBuildDao = database.antennaBuildDao(),
            aiTutorNoteDao = database.aiTutorNoteDao(),
            prefsRepo = preferencesRepository,
        )
    }

    override fun onCreate() {
        super.onCreate()
        DailyQuizNotificationManager.ensureChannel(this)
        billingManager.startConnection()
    }
}
