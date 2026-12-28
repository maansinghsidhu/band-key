package com.northfield.bandkey

import androidx.test.core.app.ApplicationProvider
import com.northfield.bandkey.data.ai.RfTutorRepository
import com.northfield.bandkey.data.billing.BillingManager
import com.northfield.bandkey.data.local.BandKeyDatabase
import com.northfield.bandkey.data.prefs.UserPreferencesRepository
import com.northfield.bandkey.domain.NcvecQuestionBank
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RepositoryFallbackTest {
    @Test
    fun rfTutorDegradesToDeterministicOfflineBriefWithoutFirebase() = runTest {
        val app = ApplicationProvider.getApplicationContext<BandKeyApplication>()
        val db = BandKeyDatabase.getInstance(app)
        val repo = RfTutorRepository(app, db.aiTutorNoteDao())
        val question = NcvecQuestionBank.allQuestions.first { it.id == "T5D01" }

        val breakdown = repo.explainQuestion(question)
        assertFalse(breakdown.isLiveGemini)
        assertTrue(breakdown.stepByStepMath.contains("3.0"))
        assertTrue(breakdown.analogy.isNotBlank())

        val cached = db.aiTutorNoteDao().getByQuestionId("T5D01")
        assertNotNull(cached)
    }

    @Test
    fun billingManagerExposesAllThreeCommercialProductOffers() {
        val app = ApplicationProvider.getApplicationContext<BandKeyApplication>()
        val manager = BillingManager(app)
        val offers = manager.uiState.value.offers
        assertTrue(offers.containsKey(BillingManager.PRODUCT_MONTHLY))
        assertTrue(offers.containsKey(BillingManager.PRODUCT_YEARLY))
        assertTrue(offers.containsKey(BillingManager.PRODUCT_LIFETIME))
        assertEquals("$24.99/yr", offers[BillingManager.PRODUCT_YEARLY]?.formattedPrice)
        manager.refreshOnResume()
    }

    @Test
    fun preferencesRepositoryTracksQotdStreakSafely() = runTest {
        val app = ApplicationProvider.getApplicationContext<BandKeyApplication>()
        val prefs = UserPreferencesRepository(app)
        val day1 = prefs.recordQotdAnswer(epochDay = 20000L, isCorrect = true)
        assertEquals(1, day1)
        val day2 = prefs.recordQotdAnswer(epochDay = 20001L, isCorrect = true)
        assertEquals(2, day2)
        val miss = prefs.recordQotdAnswer(epochDay = 20002L, isCorrect = false)
        assertEquals(0, miss)
    }
}
