package com.northfield.softmix.data.sync

import android.app.Activity
import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.softmix.BuildConfig
import com.northfield.softmix.data.local.AiAdvisoryEntity
import com.northfield.softmix.data.local.RigPresetEntity
import com.northfield.softmix.data.local.WashQuoteEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncMessage: String? = null,
)

class CloudSyncManager(
    context: Context,
) {
    private val appContext = context.applicationContext
    private val stateFlow = MutableStateFlow(CloudSyncState())
    val syncState: StateFlow<CloudSyncState> = stateFlow.asStateFlow()

    fun refreshAuthState() {
        val firebaseReady = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }
            .getOrDefault(false)
        if (!firebaseReady) {
            stateFlow.update {
                it.copy(
                    isFirebaseConfigured = false,
                    signedInEmail = null,
                    signedInUid = null,
                )
            }
            return
        }
        val auth = configuredAuth()
        val user = auth?.currentUser
        stateFlow.update {
            it.copy(
                isFirebaseConfigured = true,
                signedInEmail = user?.email,
                signedInUid = user?.uid,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity): Result<String> = withContext(Dispatchers.Main) {
        runCatching {
            val firebaseReady = FirebaseApp.getApps(appContext).isNotEmpty()
            require(firebaseReady) { "Firebase is not configured in this build." }
            val webClientIdRes = appContext.resources.getIdentifier(
                "default_web_client_id",
                "string",
                appContext.packageName,
            )
            require(webClientIdRes != 0) { "Google OAuth client ID is not configured." }
            val webClientId = appContext.getString(webClientIdRes)

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential
            val isGoogleToken = credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            require(isGoogleToken) {
                "Unsupported Google credential response."
            }
            val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
            val auth = configuredAuth() ?: error("FirebaseAuth unavailable")
            val authResult = auth.signInWithCredential(
                GoogleAuthProvider.getCredential(googleIdToken, null),
            ).await()
            val user = authResult.user ?: error("Sign-in succeeded without user record.")
            stateFlow.update {
                it.copy(
                    isFirebaseConfigured = true,
                    signedInEmail = user.email,
                    signedInUid = user.uid,
                    lastSyncMessage = "Signed in as ${user.email ?: user.uid}",
                )
            }
            user.uid
        }.onFailure { err ->
            stateFlow.update { it.copy(lastSyncMessage = err.message ?: "Sign-in canceled") }
        }
    }

    fun signOut() {
        configuredAuth()?.signOut()
        stateFlow.update {
            it.copy(
                signedInEmail = null,
                signedInUid = null,
                lastSyncMessage = "Signed out of cloud sync",
            )
        }
    }

    suspend fun deleteCloudData(): Result<Unit> = withContext(Dispatchers.IO) {
        val auth = configuredAuth()
        val uid = auth?.currentUser?.uid
        if (auth == null || uid.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("Not signed in."))
        }
        stateFlow.update { it.copy(isSyncing = true) }
        val result = runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            val userDoc = db.collection("users").document(uid)
            val collections = listOf("equipment_rigs", "wash_jobs")
            for (col in collections) {
                val items = userDoc.collection("records").document(col).collection("items").get().await()
                items.documents.forEach { it.reference.delete().await() }
            }
            val aiDocs = userDoc.collection("ai_history").get().await()
            aiDocs.documents.forEach { it.reference.delete().await() }
            userDoc.collection("preferences").document("profile").delete().await()
            auth.currentUser?.delete()?.await()
            Unit
        }
        stateFlow.update {
            it.copy(
                isSyncing = false,
                signedInEmail = if (result.isSuccess) null else it.signedInEmail,
                signedInUid = if (result.isSuccess) null else it.signedInUid,
                lastSyncMessage = result.fold(
                    onSuccess = { "Cloud data & account deleted" },
                    onFailure = { err -> err.message ?: "Cloud deletion failed" },
                ),
            )
        }
        result
    }

    suspend fun syncRecords(
        presets: List<RigPresetEntity>,
        quotes: List<WashQuoteEntity>,
        advisories: List<AiAdvisoryEntity>,
        companyName: String,
    ): Result<Int> = withContext(Dispatchers.IO) {
        val auth = configuredAuth()
        val uid = auth?.currentUser?.uid
        if (auth == null || uid.isNullOrBlank()) {
            return@withContext Result.failure(IllegalStateException("Sign in first to sync across devices."))
        }
        stateFlow.update { it.copy(isSyncing = true) }
        val result = runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            var syncedCount = 0

            for (preset in presets.take(MAX_SYNC_ITEMS)) {
                val payload = mapOf(
                    "id" to preset.id,
                    "name" to preset.name,
                    "surfaceName" to preset.surfaceName,
                    "deliveryMethodName" to preset.deliveryMethodName,
                    "sourceShPercent" to preset.sourceShPercent,
                    "targetShPercent" to preset.targetShPercent,
                    "shDialPosition" to preset.shDialPosition,
                    "waterDialPosition" to preset.waterDialPosition,
                    "surfactantOzPerGal" to preset.surfactantOzPerGal,
                    "batchTankGallons" to preset.batchTankGallons,
                    "systemGpm" to preset.systemGpm,
                    "downstreamRatioName" to preset.downstreamRatioName,
                    "isPinnedToWidget" to preset.isPinnedToWidget,
                    "updatedAtEpochMs" to preset.updatedAtEpochMs,
                )
                db.collection("users").document(uid)
                    .collection("records").document("equipment_rigs")
                    .collection("items").document(preset.id)
                    .set(payload, SetOptions.merge())
                    .await()
                syncedCount++
            }

            for (quote in quotes.take(MAX_SYNC_ITEMS)) {
                val payload = mapOf(
                    "id" to quote.id,
                    "clientLabel" to quote.clientLabel,
                    "surfaceName" to quote.surfaceName,
                    "effectiveSqFt" to quote.effectiveSqFt,
                    "targetShPercent" to quote.targetShPercent,
                    "mixGallonsNeeded" to quote.mixGallonsNeeded,
                    "chemicalCostUsd" to quote.chemicalCostUsd,
                    "selectedTierName" to quote.selectedTierName,
                    "selectedPriceUsd" to quote.selectedPriceUsd,
                    "grossMarginPercent" to quote.grossMarginPercent,
                    "createdAtEpochMs" to quote.createdAtEpochMs,
                )
                db.collection("users").document(uid)
                    .collection("records").document("wash_jobs")
                    .collection("items").document(quote.id)
                    .set(payload, SetOptions.merge())
                    .await()
                syncedCount++
            }

            for (advisory in advisories.take(MAX_SYNC_ITEMS)) {
                val payload = mapOf(
                    "id" to advisory.id,
                    "stainCategory" to advisory.stainCategory,
                    "detectedSubstrate" to advisory.detectedSubstrate,
                    "safeShRangeLabel" to advisory.safeShRangeLabel,
                    "recommendedShPercent" to advisory.recommendedShPercent,
                    "createdAtEpochMs" to advisory.createdAtEpochMs,
                )
                db.collection("users").document(uid)
                    .collection("ai_history").document(advisory.id)
                    .set(payload, SetOptions.merge())
                    .await()
                syncedCount++
            }

            db.collection("users").document(uid)
                .collection("preferences").document("profile")
                .set(
                    mapOf(
                        "companyName" to companyName,
                        "updatedAtEpochMs" to System.currentTimeMillis(),
                    ),
                    SetOptions.merge(),
                )
                .await()

            syncedCount
        }

        stateFlow.update {
            it.copy(
                isSyncing = false,
                lastSyncMessage = result.fold(
                    onSuccess = { count -> "Synced $count field records" },
                    onFailure = { err -> err.message ?: "Sync failed" },
                ),
            )
        }
        result
    }

    private fun configuredAuth(): FirebaseAuth? = runCatching {
        if (FirebaseApp.getApps(appContext).isEmpty()) return null
        FirebaseAuth.getInstance().apply {
            if (BuildConfig.FIREBASE_TENANT_ID.isNotBlank()) {
                setTenantId(BuildConfig.FIREBASE_TENANT_ID)
            }
        }
    }.getOrNull()

    private companion object {
        const val MAX_SYNC_ITEMS = 100
    }
}
