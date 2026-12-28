package com.northfield.quillindex.data.remote

import android.annotation.SuppressLint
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
import com.northfield.quillindex.BuildConfig
import com.northfield.quillindex.data.local.ArchivalDocumentEntity
import com.northfield.quillindex.data.local.CensusRowEntity
import com.northfield.quillindex.data.local.SurnameIndexEntity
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
    val isBusy: Boolean = false,
    val lastSyncedCount: Int = 0,
    val statusMessage: String? = null,
)

/**
 * Optional Identity Platform tenant-scoped Auth + Named Firestore Sync (`quill-index`).
 * Strictly optional inside Settings/Sync and never blocks cold start or offline usage.
 */
class CloudSyncRepository(private val context: Context) {
    private val appContext = context.applicationContext
    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    fun refreshAuthState() {
        val configured = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
        if (!configured) {
            _state.update { it.copy(isFirebaseConfigured = false, signedInEmail = null, signedInUid = null) }
            return
        }
        val auth = getTenantAuth()
        val user = auth?.currentUser
        _state.update {
            it.copy(
                isFirebaseConfigured = true,
                signedInEmail = user?.email,
                signedInUid = user?.uid,
            )
        }
    }

    suspend fun signInWithGoogle(activity: Activity) = withContext(Dispatchers.IO) {
        val configured = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }.getOrDefault(false)
        if (!configured) {
            _state.update {
                it.copy(statusMessage = "Cloud sync requires provisioned Firebase configuration.")
            }
            return@withContext
        }
        val webClientId = resolveWebClientId()
        if (webClientId.isBlank() || webClientId.startsWith("REPLACE_")) {
            _state.update {
                it.copy(statusMessage = "Google OAuth client ID not provisioned in this build.")
            }
            return@withContext
        }

        _state.update { it.copy(isBusy = true, statusMessage = null) }
        runCatching {
            val credentialManager = CredentialManager.create(activity)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()
            val response = credentialManager.getCredential(activity, request)
            val googleCred = GoogleIdTokenCredential.createFrom(response.credential.data)
            val authCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val auth = getTenantAuth() ?: error("Firebase Auth unavailable")
            val authResult = auth.signInWithCredential(authCred).await()
            val user = authResult.user
            _state.update {
                it.copy(
                    isBusy = false,
                    signedInEmail = user?.email,
                    signedInUid = user?.uid,
                    statusMessage = "Signed in as ${user?.email ?: user?.uid.orEmpty()}",
                )
            }
        }.onFailure { err ->
            _state.update {
                it.copy(
                    isBusy = false,
                    statusMessage = err.localizedMessage ?: "Sign-in cancelled.",
                )
            }
        }
    }

    fun signOut() {
        runCatching { getTenantAuth()?.signOut() }
        _state.update {
            it.copy(signedInEmail = null, signedInUid = null, statusMessage = "Signed out of cloud archive.")
        }
    }

    suspend fun syncArchiveToFirestore(
        documents: List<ArchivalDocumentEntity>,
        censusRows: List<CensusRowEntity>,
        indexHits: List<SurnameIndexEntity>,
    ): Result<Int> = withContext(Dispatchers.IO) {
        val auth = getTenantAuth()
        val uid = auth?.currentUser?.uid
        if (uid.isNullOrBlank()) {
            val msg = "Sign in inside Settings to sync across devices."
            _state.update { it.copy(statusMessage = msg) }
            return@withContext Result.failure(IllegalStateException(msg))
        }

        _state.update { it.copy(isBusy = true, statusMessage = null) }
        return@withContext runCatching {
            val db = FirebaseFirestore.getInstance(
                FirebaseApp.getInstance(),
                BuildConfig.FIRESTORE_DATABASE_ID,
            )
            var count = 0
            val userRoot = db.collection("users").document(uid)

            for (doc in documents) {
                userRoot.collection("records")
                    .document("archival_documents")
                    .collection("items")
                    .document(doc.id)
                    .set(
                        mapOf(
                            "id" to doc.id,
                            "title" to doc.title,
                            "recordType" to doc.recordType,
                            "eraLabel" to doc.eraLabel,
                            "updatedAtEpochMs" to doc.updatedAtEpochMs,
                            "presetName" to doc.presetName,
                            "contrastBoost" to doc.contrastBoost,
                            "stainRemoval" to doc.stainRemoval,
                            "bleedSuppression" to doc.bleedSuppression,
                        ),
                        SetOptions.merge(),
                    ).await()
                count++
            }

            for (row in censusRows) {
                userRoot.collection("records")
                    .document("census_rows")
                    .collection("items")
                    .document(row.id)
                    .set(
                        mapOf(
                            "id" to row.id,
                            "documentId" to row.documentId,
                            "lineCode" to row.lineCode,
                            "fullName" to row.fullName,
                            "age" to row.age,
                            "birthplace" to row.birthplace,
                            "occupation" to row.occupation,
                        ),
                        SetOptions.merge(),
                    ).await()
                count++
            }

            for (hit in indexHits) {
                userRoot.collection("records")
                    .document("surname_index")
                    .collection("items")
                    .document(hit.id)
                    .set(
                        mapOf(
                            "id" to hit.id,
                            "documentId" to hit.documentId,
                            "term" to hit.term,
                            "entryType" to hit.entryType,
                            "lineRef" to hit.lineRef,
                        ),
                        SetOptions.merge(),
                    ).await()
                count++
            }

            userRoot.collection("backups")
                .document("latest")
                .set(
                    mapOf(
                        "syncedAtEpochMs" to System.currentTimeMillis(),
                        "recordCount" to count,
                        "tenantId" to BuildConfig.FIREBASE_TENANT_ID,
                    ),
                    SetOptions.merge(),
                ).await()

            _state.update {
                it.copy(
                    isBusy = false,
                    lastSyncedCount = count,
                    statusMessage = "Synced $count archival records to cloud.",
                )
            }
            count
        }.onFailure { err ->
            _state.update {
                it.copy(isBusy = false, statusMessage = err.localizedMessage ?: "Cloud sync unavailable.")
            }
        }
    }

    @SuppressLint("DiscouragedApi")
    private fun resolveWebClientId(): String {
        val resId = appContext.resources.getIdentifier(
            "default_web_client_id",
            "string",
            appContext.packageName,
        )
        return if (resId != 0) {
            runCatching { appContext.getString(resId) }.getOrNull().orEmpty()
        } else {
            ""
        }
    }

    private fun getTenantAuth(): FirebaseAuth? = runCatching {
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()
}
