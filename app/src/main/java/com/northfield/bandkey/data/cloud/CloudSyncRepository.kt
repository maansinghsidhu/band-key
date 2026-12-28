package com.northfield.bandkey.data.cloud

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.bandkey.BuildConfig
import com.northfield.bandkey.data.local.AiTutorNoteDao
import com.northfield.bandkey.data.local.AntennaBuildDao
import com.northfield.bandkey.data.local.ExamAttemptDao
import com.northfield.bandkey.data.local.SubelementStatDao
import com.northfield.bandkey.data.prefs.UserPreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudAuthState(
    val isFirebaseConfigured: Boolean = false,
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val uid: String? = null,
    val isSyncing: Boolean = false,
    val lastError: String? = null,
)

class CloudSyncRepository(
    private val context: Context,
    private val examAttemptDao: ExamAttemptDao,
    private val subelementStatDao: SubelementStatDao,
    private val antennaBuildDao: AntennaBuildDao,
    private val aiTutorNoteDao: AiTutorNoteDao,
    private val prefsRepo: UserPreferencesRepository,
) {
    private val appContext = context.applicationContext
    private val state = MutableStateFlow(CloudAuthState())
    val authState: StateFlow<CloudAuthState> = state.asStateFlow()

    init {
        refreshAuthSnapshot()
    }

    fun refreshAuthSnapshot() {
        val apps = runCatching { FirebaseApp.getApps(appContext) }.getOrDefault(emptyList())
        if (apps.isEmpty()) {
            state.value = CloudAuthState(isFirebaseConfigured = false)
            return
        }
        val auth = runCatching {
            FirebaseAuth.getInstance().apply {
                tenantId = BuildConfig.FIREBASE_TENANT_ID
            }
        }.getOrNull()
        val user = auth?.currentUser
        state.value = CloudAuthState(
            isFirebaseConfigured = true,
            isSignedIn = user != null,
            userEmail = user?.email,
            uid = user?.uid,
        )
    }

    suspend fun signInWithGoogle(activity: Activity): Result<String> {
        val apps = runCatching { FirebaseApp.getApps(appContext) }.getOrDefault(emptyList())
        if (apps.isEmpty()) {
            return Result.failure(IllegalStateException("Firebase not configured in offline/CI environment"))
        }
        val clientIdRes = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        if (clientIdRes == 0) {
            return Result.failure(IllegalStateException("Google OAuth client ID not provisioned yet"))
        }
        val serverClientId = appContext.getString(clientIdRes)
        if (serverClientId.isBlank()) {
            return Result.failure(IllegalStateException("Empty Google OAuth client ID"))
        }

        return runCatching {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(result.credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)

            val auth = FirebaseAuth.getInstance().apply {
                tenantId = BuildConfig.FIREBASE_TENANT_ID
            }
            val authResult = auth.signInWithCredential(firebaseCredential).await()
            val user = authResult.user ?: error("Auth returned null user")
            refreshAuthSnapshot()
            user.email ?: user.uid
        }.onFailure { err ->
            state.value = state.value.copy(lastError = err.message)
        }
    }

    fun signOut() {
        runCatching {
            val apps = FirebaseApp.getApps(appContext)
            if (apps.isNotEmpty()) {
                FirebaseAuth.getInstance().apply {
                    tenantId = BuildConfig.FIREBASE_TENANT_ID
                }.signOut()
            }
        }
        refreshAuthSnapshot()
    }

    suspend fun syncNow(): Result<Unit> = withContext(Dispatchers.IO) {
        val apps = runCatching { FirebaseApp.getApps(appContext) }.getOrDefault(emptyList())
        if (apps.isEmpty()) {
            return@withContext Result.failure(IllegalStateException("Offline mode"))
        }
        val auth = FirebaseAuth.getInstance().apply {
            tenantId = BuildConfig.FIREBASE_TENANT_ID
        }
        val uid = auth.currentUser?.uid
            ?: return@withContext Result.failure(IllegalStateException("Sign in to sync"))

        state.value = state.value.copy(isSyncing = true, lastError = null)
        return@withContext runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )

            examAttemptDao.getAll().forEach { attempt ->
                db.collection("users").document(uid)
                    .collection("records").document("exam_attempts")
                    .collection("items").document(attempt.id.toString())
                    .set(
                        mapOf(
                            "licenseClass" to attempt.licenseClass,
                            "totalQuestions" to attempt.totalQuestions,
                            "correctCount" to attempt.correctCount,
                            "scorePercent" to attempt.scorePercent,
                            "passed" to attempt.passed,
                            "weakestSubelement" to attempt.weakestSubelement,
                            "timestampEpochMs" to attempt.timestampEpochMs,
                            "updatedAtEpochMs" to attempt.updatedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            antennaBuildDao.getAll().forEach { build ->
                db.collection("users").document(uid)
                    .collection("records").document("antenna_builds")
                    .collection("items").document(build.id.toString())
                    .set(
                        mapOf(
                            "label" to build.label,
                            "bandName" to build.bandName,
                            "frequencyMHz" to build.frequencyMHz,
                            "antennaType" to build.antennaType,
                            "totalLengthFt" to build.totalLengthFt,
                            "coaxType" to build.coaxType,
                            "feedlineFt" to build.feedlineFt,
                            "swr" to build.swr,
                            "totalLossDb" to build.totalLossDb,
                            "updatedAtEpochMs" to build.updatedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            subelementStatDao.getAll().forEach { stat ->
                db.collection("users").document(uid)
                    .collection("records").document("weak_subelements")
                    .collection("items").document(stat.subelementCode)
                    .set(
                        mapOf(
                            "licenseClass" to stat.licenseClass,
                            "attempts" to stat.attempts,
                            "correct" to stat.correct,
                            "leitnerBox" to stat.leitnerBox,
                            "lastReviewedEpochMs" to stat.lastReviewedEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            aiTutorNoteDao.getAll().take(50).forEach { note ->
                db.collection("users").document(uid)
                    .collection("ai_history").document(note.questionId)
                    .set(
                        mapOf(
                            "subelementCode" to note.subelementCode,
                            "analogy" to note.analogy,
                            "stepByStepMath" to note.stepByStepMath,
                            "keyTakeaway" to note.keyTakeaway,
                            "mnemonic" to note.mnemonic,
                            "createdAtEpochMs" to note.createdAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            val prefs = prefsRepo.current()
            db.collection("users").document(uid)
                .collection("preferences").document("settings")
                .set(
                    mapOf(
                        "selectedClass" to prefs.selectedClass.name,
                        "themeMode" to prefs.themeMode.name,
                        "dynamicColorEnabled" to prefs.dynamicColorEnabled,
                        "qotdStreak" to prefs.qotdStreak,
                    ),
                    SetOptions.merge(),
                ).await()

            prefsRepo.setLastSyncEpochMs(System.currentTimeMillis())
        }.onFailure { err ->
            state.value = state.value.copy(lastError = err.message)
        }.also {
            state.value = state.value.copy(isSyncing = false)
        }
    }
}
