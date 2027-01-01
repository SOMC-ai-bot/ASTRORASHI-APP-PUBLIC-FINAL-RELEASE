package com.astronex.app.data

import android.app.Activity
import android.content.Context
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import com.astronex.app.R
import com.astronex.app.model.BirthProfile
import com.astronex.app.model.LanguageCode
import com.astronex.app.model.PlanTier
import com.astronex.app.model.UserProfile
import com.astronex.app.state.AuthActionResponse
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Native Firebase Authentication (Jetpack Credential Manager Google Sign-In & Passwordless Email Link)
 * and Cloud Firestore repository targeting the provisioned custom database ID.
 */
object FirebaseRepository {

    private const val TAG = "Auth"
    private const val REPO_TAG = "FirebaseRepository"

    private const val COLLECTION_USERS = "users"
    private const val SUBCOLLECTION_PROFILES = "family_profiles"
    private const val SUBCOLLECTION_CALCULATIONS = "calculations"
    private const val SUBCOLLECTION_CHAT_SESSIONS = "chat_sessions"

    private val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")

    private var authStateListener: FirebaseAuth.AuthStateListener? = null

    fun isFirebaseConfigured(context: Context): Boolean {
        return try {
            val appCtx = context.applicationContext
            if (FirebaseApp.getApps(appCtx).isNotEmpty()) {
                true
            } else {
                FirebaseApp.initializeApp(appCtx) != null
            }
        } catch (t: Throwable) {
            Log.w(REPO_TAG, "Firebase initialization check failed: ${t.message}")
            false
        }
    }

    private fun getAuthOrNull(context: Context): FirebaseAuth? {
        if (!isFirebaseConfigured(context)) return null
        return try {
            Firebase.auth
        } catch (_: Throwable) {
            null
        }
    }

    fun getFirestore(context: Context): FirebaseFirestore {
        val appCtx = context.applicationContext
        check(isFirebaseConfigured(appCtx)) { "Firebase is not configured for this build." }
        val databaseId = appCtx.getString(R.string.firestore_database_id)
        require(databaseId.isNotBlank()) { "firestore_database_id string resource is blank." }
        return FirebaseFirestore.getInstance(databaseId)
    }

    private fun getFirestoreOrNull(context: Context): FirebaseFirestore? {
        return try {
            getFirestore(context)
        } catch (e: Throwable) {
            Log.w(REPO_TAG, "Firestore instance unavailable: ${e.message}")
            null
        }
    }

    private fun requireUserId(context: Context): String {
        val auth = getAuthOrNull(context)
            ?: throw IllegalStateException("Firebase Auth is not initialized.")
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun currentSignedInUidOrNull(context: Context): String? {
        return getAuthOrNull(context)?.currentUser?.uid?.takeIf { it.isNotBlank() }
    }

    /**
     * Returns the UID only when the user holds a permanent (non-anonymous) Firebase session.
     * Anonymous users are treated as guests for protected Birth Chart content and PDFs.
     */
    fun currentPermanentSignedInUidOrNull(context: Context): String? {
        val user = getAuthOrNull(context)?.currentUser ?: return null
        if (user.isAnonymous) return null
        return user.uid.takeIf { it.isNotBlank() }
    }

    fun isPermanentlySignedIn(context: Context): Boolean {
        return currentPermanentSignedInUidOrNull(context) != null
    }

    private fun sanitizeDocId(rawId: String, prefix: String): String {
        val cleaned = rawId.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            .take(100)
        return if (cleaned.isNotEmpty() && VALID_ID_REGEX.matches(cleaned)) {
            cleaned
        } else {
            "${prefix}_${System.currentTimeMillis()}"
        }
    }

    fun attachAuthStateListener(
        context: Context,
        onAuthenticated: (FirebaseUser) -> Unit,
        onSignedOut: () -> Unit
    ) {
        val auth = getAuthOrNull(context) ?: return
        authStateListener?.let { auth.removeAuthStateListener(it) }
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val current = firebaseAuth.currentUser
            if (current != null && !current.isAnonymous) {
                onAuthenticated(current)
            } else {
                onSignedOut()
            }
        }
        authStateListener = listener
        auth.addAuthStateListener(listener)
    }

    fun detachAuthStateListener(context: Context) {
        val auth = getAuthOrNull(context) ?: return
        authStateListener?.let { auth.removeAuthStateListener(it) }
        authStateListener = null
    }

    /**
     * Silent startup Google Sign-In check using `GetGoogleIdOption` in its own single-option request.
     * Never throws UI errors if no authorized credential is cached.
     */
    suspend fun attemptSilentGoogleSignIn(context: Context): Result<FirebaseUser?> {
        val auth = getAuthOrNull(context) ?: return Result.success(null)
        auth.currentUser?.let { return Result.success(it) }

        val webClientId = try {
            context.applicationContext.getString(R.string.default_web_client_id)
        } catch (e: Exception) {
            return Result.failure(e)
        }
        if (webClientId.isBlank()) return Result.success(null)
        val gmsStatus = try {
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context)
        } catch (_: Throwable) {
            ConnectionResult.SERVICE_MISSING
        }
        if (gmsStatus == ConnectionResult.SERVICE_MISSING ||
            gmsStatus == ConnectionResult.SERVICE_DISABLED ||
            gmsStatus == ConnectionResult.SERVICE_INVALID
        ) {
            return Result.success(null)
        }

        return try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(true)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(true)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(context, request)
            val cred = result.credential
            if (cred is CustomCredential && cred.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val authResult = auth.signInWithCredential(firebaseCred).await()
                val fbUser = authResult.user
                if (fbUser != null) {
                    upsertUserRecord(context, fbUser)
                }
                Result.success(fbUser)
            } else {
                Result.success(null)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.d(TAG, "Silent Google auto sign-in unavailable: ${e.message}")
            Result.success(null)
        }
    }

    /**
     * Interactive Google Sign-In using `GetSignInWithGoogleOption` in its own single-option request.
     * Catches `GetCredentialCancellationException` separately for diagnostic logging.
     */
    suspend fun signInWithGoogle(activity: Activity): Result<FirebaseUser> {
        val auth = getAuthOrNull(activity)
            ?: return Result.failure(
                IllegalStateException("Firebase Auth is not initialized for this build.")
            )

        val webClientId = try {
            activity.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            ""
        }
        if (webClientId.isBlank()) {
            return Result.failure(
                IllegalStateException("Google Sign-In configuration missing: default_web_client_id not found.")
            )
        }
        val gmsStatus = try {
            GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(activity)
        } catch (_: Throwable) {
            ConnectionResult.SERVICE_MISSING
        }
        if (gmsStatus == ConnectionResult.SERVICE_MISSING ||
            gmsStatus == ConnectionResult.SERVICE_DISABLED ||
            gmsStatus == ConnectionResult.SERVICE_INVALID
        ) {
            return Result.failure(
                IllegalStateException(
                    "Google Play Services is unavailable on this device. Please install or enable Google Play Services to use Google Sign-In."
                )
            )
        }

        return try {
            val credentialManager = CredentialManager.create(activity)
            val googleOption = GetSignInWithGoogleOption.Builder(serverClientId = webClientId)
                .build()
            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleOption)
                .build()

            val result = credentialManager.getCredential(activity, request)
            val cred = result.credential
            if (cred !is CustomCredential || cred.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                return Result.failure(IllegalStateException("Unexpected credential type returned by Google Identity."))
            }
            val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            val authResult = auth.signInWithCredential(firebaseCred).await()
            val firebaseUser = authResult.user
                ?: return Result.failure(IllegalStateException("Firebase sign-in returned no user."))
            upsertUserRecord(activity, firebaseUser)
            Result.success(firebaseUser)
        } catch (e: CancellationException) {
            throw e
        } catch (e: GetCredentialCancellationException) {
            Log.w(TAG, "Google Sign-In cancelled or dismissed: ${e.message}", e)
            Result.failure(
                IllegalStateException(
                    "Google Sign-In was cancelled. Please select a Google account to continue.",
                    e
                )
            )
        } catch (e: Exception) {
            Log.e(TAG, "Google Sign-In failed", e)
            Result.failure(e)
        }
    }

    /**
     * Passwordless Email Sign-In Link is not provisioned in this Firebase project (only Google Sign-In
     * via Credential Manager is enabled). Return a clear error without calling `getOobCode`.
     */
    suspend fun sendEmailSignInLink(context: Context, email: String): AuthActionResponse {
        val clean = email.trim().lowercase()
        if (clean.isEmpty() || !clean.contains("@")) {
            return AuthActionResponse(success = false, error = "Please enter a valid email address.")
        }
        getAuthOrNull(context)
            ?: return AuthActionResponse(
                success = false,
                error = "Firebase Authentication is unavailable on this device.",
                code = "auth/unavailable"
            )
        return AuthActionResponse(
            success = false,
            error = "Email link sign-in is disabled for this project. Please use Sign in with Google.",
            code = "auth/operation-not-allowed"
        )
    }

    suspend fun completeEmailLinkSignIn(context: Context, email: String, link: String): Result<FirebaseUser> {
        val auth = getAuthOrNull(context)
            ?: return Result.failure(IllegalStateException("Firebase is not configured."))
        if (!auth.isSignInWithEmailLink(link)) {
            return Result.failure(IllegalArgumentException("Invalid Firebase email sign-in link."))
        }
        return try {
            val res = auth.signInWithEmailLink(email.trim().lowercase(), link).await()
            val user = res.user ?: return Result.failure(IllegalStateException("Email link sign-in failed."))
            upsertUserRecord(context, user)
            Result.success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsertUserRecord(
        context: Context,
        firebaseUser: FirebaseUser,
        preferredLanguage: String = "en",
        astrologySystem: String = "sidereal",
        ayanamsa: String = "Chitra Paksha (Lahiri)",
        houseSystem: String = "Whole Sign (Bhavartha)",
        preferredChartStyle: String = "north"
    ): Result<Unit> {
        val db = getFirestoreOrNull(context)
            ?: return Result.failure(IllegalStateException("Firestore database unavailable."))
        val uid = firebaseUser.uid.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Authenticated UID missing."))
        val docPath = "$COLLECTION_USERS/$uid"
        val userDocRef = db.collection(COLLECTION_USERS).document(uid)

        return try {
            val existingSnap = userDocRef.get().await()
            val displayName = (firebaseUser.displayName?.trim()?.takeIf { it.isNotEmpty() } ?: "Cosmic Seeker")
                .take(80)
            val emailVal = firebaseUser.email?.trim()?.takeIf { it.isNotEmpty() }?.take(160)
            val phoneVal = firebaseUser.phoneNumber?.trim()?.takeIf { it.isNotEmpty() }?.take(32)

            if (!existingSnap.exists()) {
                val createMap = mapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to displayName,
                    "email" to emailVal,
                    "phone" to phoneVal,
                    "avatarUrl" to firebaseUser.photoUrl?.toString()?.take(1024),
                    "notificationsEnabled" to true,
                    "analyticsConsent" to false,
                    "preferredLanguage" to preferredLanguage.take(16).ifBlank { "en" },
                    "astrologySystem" to astrologySystem.take(24).ifBlank { "sidereal" },
                    "ayanamsa" to ayanamsa.take(64).ifBlank { "Chitra Paksha (Lahiri)" },
                    "houseSystem" to houseSystem.take(48).ifBlank { "Whole Sign (Bhavartha)" },
                    "preferredChartStyle" to preferredChartStyle.take(24).ifBlank { "north" },
                    "platform" to "android",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userDocRef.set(createMap).await()
            } else {
                // Partial update preserving immutable `userId`, `createdAt`, and user-customized displayName
                val existingName = existingSnap.getString("displayName")?.trim()
                val updateMap = mapOf<String, Any?>(
                    "displayName" to if (existingName.isNullOrBlank()) displayName else null,
                    "email" to emailVal,
                    "phone" to if (existingSnap.getString("phone").isNullOrBlank()) phoneVal else null,
                    "platform" to "android",
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                userDocRef.update(updateMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateUserPreferences(
        context: Context,
        preferredLanguage: String? = null,
        astrologySystem: String? = null,
        ayanamsa: String? = null,
        houseSystem: String? = null,
        preferredChartStyle: String? = null,
        displayName: String? = null,
        phone: String? = null,
        gender: String? = null,
        avatarUrl: String? = null,
        notificationsEnabled: Boolean? = null,
        analyticsConsent: Boolean? = null
    ): Result<Unit> {
        var docPath = COLLECTION_USERS
        return try {
            val uid = requireUserId(context)
            val db = getFirestore(context)
            docPath = "$COLLECTION_USERS/$uid"
            val docRef = db.collection(COLLECTION_USERS).document(uid)
            val cleanName = displayName?.trim()?.takeIf { it.isNotEmpty() }?.take(80)
            if (cleanName != null) {
                try {
                    val req = UserProfileChangeRequest.Builder().setDisplayName(cleanName).build()
                    getAuthOrNull(context)?.currentUser?.updateProfile(req)?.await()
                } catch (_: Exception) {
                }
            }
            val updates = mapOf<String, Any?>(
                "displayName" to cleanName,
                "phone" to phone?.trim()?.take(32),
                "gender" to gender?.trim()?.take(32),
                "avatarUrl" to avatarUrl?.trim()?.take(1024),
                "notificationsEnabled" to notificationsEnabled,
                "analyticsConsent" to analyticsConsent,
                "preferredLanguage" to preferredLanguage?.trim()?.takeIf { it.length >= 2 }?.take(16),
                "astrologySystem" to astrologySystem?.trim()?.takeIf { it.isNotEmpty() }?.take(24),
                "ayanamsa" to ayanamsa?.trim()?.takeIf { it.isNotEmpty() }?.take(64),
                "houseSystem" to houseSystem?.trim()?.takeIf { it.isNotEmpty() }?.take(48),
                "preferredChartStyle" to preferredChartStyle?.trim()?.takeIf { it.isNotEmpty() }?.take(24),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncBirthProfile(context: Context, uid: String, profile: BirthProfile): Result<Unit> {
        var docPath = "$COLLECTION_USERS/$uid/$SUBCOLLECTION_PROFILES/${profile.id}"
        return try {
            val authedUid = requireUserId(context)
            check(authedUid == uid) { "Signed-in user mismatch; refusing cross-user write." }
            val safeId = sanitizeDocId(profile.id, "profile")
            val db = getFirestore(context)
            val docRef = db.collection(COLLECTION_USERS)
                .document(authedUid)
                .collection(SUBCOLLECTION_PROFILES)
                .document(safeId)
            docPath = docRef.path

            val name = profile.name.trim().ifBlank { "Family Member" }.take(80)
            val relation = profile.relation.trim().ifBlank { "Other" }.take(40)
            val birthDate = profile.birthDate.trim().ifBlank { "1996-09-12" }.take(20)
            val birthTime = profile.birthTime.trim().ifBlank { "14:30" }.take(12)
            val birthPlace = profile.birthPlace.trim().ifBlank { "New Delhi, India" }.take(160)
            val lat = profile.latitude.coerceIn(-90.0, 90.0)
            val lon = profile.longitude.coerceIn(-180.0, 180.0)
            val tz = profile.timezone.trim().ifBlank { "Asia/Kolkata" }.take(64)
            val gender = profile.gender?.trim()?.takeIf { it.isNotBlank() }?.take(32)

            val snap = docRef.get().await()
            if (!snap.exists()) {
                val createPayload = mapOf<String, Any?>(
                    "userId" to authedUid,
                    "name" to name,
                    "relation" to relation,
                    "birthDate" to birthDate,
                    "birthTime" to birthTime,
                    "birthPlace" to birthPlace,
                    "latitude" to lat,
                    "longitude" to lon,
                    "timezone" to tz,
                    "gender" to gender,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf<String, Any?>(
                    "name" to name,
                    "relation" to relation,
                    "birthDate" to birthDate,
                    "birthTime" to birthTime,
                    "birthPlace" to birthPlace,
                    "latitude" to lat,
                    "longitude" to lon,
                    "timezone" to tz,
                    "gender" to gender,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBirthProfileFromCloud(context: Context, uid: String, profileId: String): Result<Unit> {
        var docPath = "$COLLECTION_USERS/$uid/$SUBCOLLECTION_PROFILES/$profileId"
        return try {
            val authedUid = requireUserId(context)
            check(authedUid == uid) { "Signed-in user mismatch; refusing cross-user delete." }
            val safeId = sanitizeDocId(profileId, "profile")
            val db = getFirestore(context)
            val docRef = db.collection(COLLECTION_USERS)
                .document(authedUid)
                .collection(SUBCOLLECTION_PROFILES)
                .document(safeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeFamilyProfiles(context: Context, userId: String): Flow<List<BirthProfile>> = flow {
        val authedUid = requireUserId(context)
        check(authedUid == userId) { "Signed-in user mismatch for profile stream." }
        val db = getFirestore(context)
        val path = "$COLLECTION_USERS/$authedUid/$SUBCOLLECTION_PROFILES"
        emitAll(
            db.collection(COLLECTION_USERS)
                .document(authedUid)
                .collection(SUBCOLLECTION_PROFILES)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FamilyProfileDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { it.toBirthProfile() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && getAuthOrNull(context)?.currentUser?.uid == authedUid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveCalculation(
        context: Context,
        calculationType: String,
        title: String,
        summary: String,
        profileName: String,
        birthDate: String? = null
    ): Result<String> {
        var docPath = "$COLLECTION_USERS/$SUBCOLLECTION_CALCULATIONS"
        return try {
            val uid = requireUserId(context)
            val db = getFirestore(context)
            val calcRef = db.collection(COLLECTION_USERS)
                .document(uid)
                .collection(SUBCOLLECTION_CALCULATIONS)
                .document()
            docPath = calcRef.path

            val payload = mapOf<String, Any?>(
                "userId" to uid,
                "calculationType" to calculationType.trim().ifBlank { "kundli" }.take(60),
                "title" to title.trim().ifBlank { "Astrological Reading" }.take(140),
                "summary" to summary.trim().ifBlank { "Saved calculation summary" }.take(1000),
                "profileName" to profileName.trim().ifBlank { "Cosmic Seeker" }.take(80),
                "birthDate" to birthDate?.trim()?.takeIf { it.isNotEmpty() }?.take(20),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            calcRef.set(payload).await()
            Result.success(calcRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeCalculations(context: Context, userId: String, maxRecords: Long = 25): Flow<List<SavedCalculationDoc>> = flow {
        val authedUid = requireUserId(context)
        check(authedUid == userId) { "Signed-in user mismatch for calculations stream." }
        val db = getFirestore(context)
        val path = "$COLLECTION_USERS/$authedUid/$SUBCOLLECTION_CALCULATIONS"
        emitAll(
            db.collection(COLLECTION_USERS)
                .document(authedUid)
                .collection(SUBCOLLECTION_CALCULATIONS)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(maxRecords)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedCalculationDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && getAuthOrNull(context)?.currentUser?.uid == authedUid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun deleteCalculation(context: Context, calculationId: String): Result<Unit> {
        var docPath = "$COLLECTION_USERS/$SUBCOLLECTION_CALCULATIONS/$calculationId"
        return try {
            val uid = requireUserId(context)
            val safeId = sanitizeDocId(calculationId, "calc")
            val db = getFirestore(context)
            val docRef = db.collection(COLLECTION_USERS)
                .document(uid)
                .collection(SUBCOLLECTION_CALCULATIONS)
                .document(safeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveChatSession(
        context: Context,
        sessionId: String,
        sessionType: String,
        specialistId: String,
        title: String,
        messagesJson: String,
        messageCount: Int
    ): Result<Unit> {
        var docPath = "$COLLECTION_USERS/$SUBCOLLECTION_CHAT_SESSIONS/$sessionId"
        return try {
            val uid = requireUserId(context)
            val safeId = sanitizeDocId(sessionId, "chat")
            val db = getFirestore(context)
            val docRef = db.collection(COLLECTION_USERS)
                .document(uid)
                .collection(SUBCOLLECTION_CHAT_SESSIONS)
                .document(safeId)
            docPath = docRef.path

            val safeType = if (sessionType == "consultant_chat") "consultant_chat" else "ai_chat"
            val safeSpecialist = specialistId.trim().ifBlank { "vedic-master" }.take(64)
            val safeTitle = title.trim().ifBlank { "Vedic Reading" }.take(140)
            val safeJson = messagesJson.ifBlank { "[]" }.take(50_000)
            val safeCount = messageCount.coerceIn(0, 500)

            val snap = docRef.get().await()
            if (!snap.exists()) {
                val createPayload = mapOf<String, Any>(
                    "userId" to uid,
                    "sessionType" to safeType,
                    "specialistId" to safeSpecialist,
                    "title" to safeTitle,
                    "messagesJson" to safeJson,
                    "messageCount" to safeCount,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(createPayload).await()
            } else {
                val updatePayload = mapOf<String, Any>(
                    "sessionType" to safeType,
                    "specialistId" to safeSpecialist,
                    "title" to safeTitle,
                    "messagesJson" to safeJson,
                    "messageCount" to safeCount,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun loadChatSessions(
        context: Context,
        sessionType: String? = null,
        maxRecords: Long = 20
    ): Result<List<ChatSessionDoc>> {
        var path = "$COLLECTION_USERS/$SUBCOLLECTION_CHAT_SESSIONS"
        return try {
            val uid = requireUserId(context)
            val db = getFirestore(context)
            path = "$COLLECTION_USERS/$uid/$SUBCOLLECTION_CHAT_SESSIONS"
            val query = db.collection(COLLECTION_USERS)
                .document(uid)
                .collection(SUBCOLLECTION_CHAT_SESSIONS)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(maxRecords)
            val snap = query.get().await()
            val docs = snap.toObjects(
                ChatSessionDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).filter { sessionType == null || it.sessionType == sessionType }
            Result.success(docs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun deleteChatSession(context: Context, sessionId: String): Result<Unit> {
        var docPath = "$COLLECTION_USERS/$SUBCOLLECTION_CHAT_SESSIONS/$sessionId"
        return try {
            val uid = requireUserId(context)
            val safeId = sanitizeDocId(sessionId, "chat")
            val db = getFirestore(context)
            val docRef = db.collection(COLLECTION_USERS)
                .document(uid)
                .collection(SUBCOLLECTION_CHAT_SESSIONS)
                .document(safeId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    data class CloudUserBundle(
        val userProfile: UserProfile,
        val astrologySystem: String,
        val ayanamsa: String,
        val houseSystem: String,
        val preferredChartStyle: String,
        val analyticsConsent: Boolean
    )

    suspend fun loadUserBundleFromFirestore(
        context: Context,
        firebaseUser: FirebaseUser
    ): CloudUserBundle? {
        val db = getFirestoreOrNull(context) ?: return null
        val uid = firebaseUser.uid.ifBlank { return null }
        val userDocPath = "$COLLECTION_USERS/$uid"
        return try {
            val userSnap = try {
                db.collection(COLLECTION_USERS).document(uid).get().await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.GET, userDocPath)
                null
            }
            val userDoc = userSnap?.toObject(
                UserProfileDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )

            val profilesPath = "$COLLECTION_USERS/$uid/$SUBCOLLECTION_PROFILES"
            val profilesSnap = try {
                db.collection(COLLECTION_USERS)
                    .document(uid)
                    .collection(SUBCOLLECTION_PROFILES)
                    .get()
                    .await()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.LIST, profilesPath)
                null
            }

            val loadedProfiles = profilesSnap?.toObjects(
                FamilyProfileDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )?.map { it.toBirthProfile() } ?: emptyList()

            val primary = loadedProfiles.firstOrNull() ?: SeedData.INITIAL_GUEST_PROFILE.copy(
                id = "profile_default_self",
                name = userDoc?.displayName?.ifBlank { null }
                    ?: firebaseUser.displayName?.ifBlank { null }
                    ?: "Cosmic Seeker"
            )
            val savedList = if (loadedProfiles.isNotEmpty()) loadedProfiles else listOf(primary)
            val lang = LanguageCode.entries.find { it.code == userDoc?.preferredLanguage } ?: LanguageCode.EN
            val profile = UserProfile(
                id = uid,
                name = userDoc?.displayName?.ifBlank { null }
                    ?: firebaseUser.displayName?.ifBlank { null }
                    ?: primary.name,
                email = firebaseUser.email ?: userDoc?.email.orEmpty(),
                phone = userDoc?.phone?.ifBlank { firebaseUser.phoneNumber.orEmpty() }.orEmpty(),
                gender = userDoc?.gender.orEmpty(),
                avatar = userDoc?.avatarUrl ?: firebaseUser.photoUrl?.toString(),
                birthProfile = primary,
                savedProfiles = savedList,
                language = lang,
                planTier = PlanTier.FREE,
                isPremium = false,
                isAdFree = false,
                subscriptionPlan = "free",
                notificationsEnabled = userDoc?.notificationsEnabled ?: true,
                isEmailVerified = firebaseUser.isEmailVerified
            )
            CloudUserBundle(
                userProfile = profile,
                astrologySystem = userDoc?.astrologySystem?.ifBlank { "sidereal" } ?: "sidereal",
                ayanamsa = userDoc?.ayanamsa?.ifBlank { "Chitra Paksha (Lahiri)" } ?: "Chitra Paksha (Lahiri)",
                houseSystem = userDoc?.houseSystem?.ifBlank { "Whole Sign (Bhavartha)" } ?: "Whole Sign (Bhavartha)",
                preferredChartStyle = userDoc?.preferredChartStyle?.ifBlank { "north" } ?: "north",
                analyticsConsent = userDoc?.analyticsConsent ?: false
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, userDocPath)
            null
        }
    }

    suspend fun loadUserStateFromFirestore(
        context: Context,
        firebaseUser: FirebaseUser
    ): UserProfile? = loadUserBundleFromFirestore(context, firebaseUser)?.userProfile

    suspend fun signOut(context: Context) {
        withContext(NonCancellable) {
            try {
                if (isFirebaseConfigured(context)) {
                    withTimeoutOrNull(400L) {
                        try {
                            CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
                        } catch (e: Exception) {
                            Log.w(TAG, "Failed to clear credential state: ${e.message}")
                        }
                    }
                }
            } finally {
                try {
                    getAuthOrNull(context)?.signOut()
                } catch (_: Throwable) {
                }
            }
        }
    }

    sealed class DeleteCloudOutcome {
        data object Deleted : DeleteCloudOutcome()
        data object NoCloudAccount : DeleteCloudOutcome()
        data class RequiresRecentLogin(val providerIds: List<String>, val message: String) : DeleteCloudOutcome()
        data class Error(val message: String) : DeleteCloudOutcome()
    }

    fun currentUserProviderIds(context: Context): List<String> {
        return getAuthOrNull(context)?.currentUser?.providerData
            ?.map { it.providerId }
            ?.filter { it.isNotBlank() && it != "firebase" }
            .orEmpty()
    }

    suspend fun reauthenticateWithPassword(context: Context, password: String): Result<Unit> {
        val currentUser = getAuthOrNull(context)?.currentUser
            ?: return Result.failure(IllegalStateException("No signed-in user."))
        val email = currentUser.email?.trim()
            ?: return Result.failure(IllegalStateException("No email linked to this account."))
        if (password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your password."))
        }
        return try {
            val cred = EmailAuthProvider.getCredential(email, password)
            currentUser.reauthenticate(cred).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reauthenticateWithGoogle(activity: Activity): Result<Unit> {
        val currentUser = getAuthOrNull(activity)?.currentUser
            ?: return Result.failure(IllegalStateException("No signed-in user."))
        val webClientId = try {
            activity.getString(R.string.default_web_client_id)
        } catch (_: Exception) {
            ""
        }
        if (webClientId.isBlank()) {
            return Result.failure(IllegalStateException("Google Sign-In configuration missing."))
        }
        return try {
            val credentialManager = CredentialManager.create(activity)
            val googleOption = GetSignInWithGoogleOption.Builder(serverClientId = webClientId).build()
            val request = GetCredentialRequest.Builder().addCredentialOption(googleOption).build()
            val result = credentialManager.getCredential(activity, request)
            val cred = result.credential
            if (cred !is CustomCredential || cred.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                return Result.failure(IllegalStateException("Unexpected Google credential response."))
            }
            val googleCred = GoogleIdTokenCredential.createFrom(cred.data)
            val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
            currentUser.reauthenticate(firebaseCred).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Deletes user Firestore subcollections & root document, then deletes FirebaseAuth user.
     * Pre-checks recent auth age & catches FirebaseAuthRecentLoginRequiredException cleanly.
     */
    suspend fun deleteAccountDetailed(context: Context): DeleteCloudOutcome {
        val auth = getAuthOrNull(context)
        val currentUser = auth?.currentUser
        val db = getFirestoreOrNull(context)
        val providers = currentUserProviderIds(context)

        if (auth == null || currentUser == null) {
            if (isFirebaseConfigured(context)) {
                withTimeoutOrNull(400L) {
                    try {
                        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
                    } catch (_: Throwable) {
                    }
                }
            }
            return DeleteCloudOutcome.NoCloudAccount
        }

        val uid = currentUser.uid
        return try {
            // Check token age proactively so we do not wipe Firestore if Auth delete will reject
            val tokenResult = try {
                currentUser.getIdToken(false).await()
            } catch (_: Exception) {
                null
            }
            val authAgeSeconds = tokenResult?.authTimestamp?.let { ts ->
                (System.currentTimeMillis() / 1000L) - ts
            } ?: 0L
            if (authAgeSeconds > 240L) {
                return DeleteCloudOutcome.RequiresRecentLogin(
                    providerIds = providers,
                    message = "For your security, please verify your recent sign-in before deleting your account."
                )
            }

            if (db != null) {
                val userDocRef = db.collection(COLLECTION_USERS).document(uid)
                val profiles = userDocRef.collection(SUBCOLLECTION_PROFILES).get().await()
                profiles.documents.forEach { it.reference.delete().await() }
                val calcs = userDocRef.collection(SUBCOLLECTION_CALCULATIONS).get().await()
                calcs.documents.forEach { it.reference.delete().await() }
                val chatSessions = userDocRef.collection(SUBCOLLECTION_CHAT_SESSIONS).get().await()
                chatSessions.documents.forEach { it.reference.delete().await() }
                userDocRef.delete().await()
            }
            currentUser.delete().await()
            withContext(NonCancellable) {
                withTimeoutOrNull(400L) {
                    try {
                        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
                    } catch (_: Throwable) {
                    }
                }
            }
            DeleteCloudOutcome.Deleted
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            DeleteCloudOutcome.RequiresRecentLogin(
                providerIds = providers,
                message = "Please re-authenticate to confirm permanent account deletion."
            )
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "$COLLECTION_USERS/$uid")
            DeleteCloudOutcome.Error(e.localizedMessage ?: "Account deletion failed.")
        }
    }

    suspend fun deleteAccount(context: Context): Result<Boolean> {
        return when (val out = deleteAccountDetailed(context)) {
            is DeleteCloudOutcome.Deleted -> Result.success(true)
            is DeleteCloudOutcome.NoCloudAccount -> Result.success(false)
            is DeleteCloudOutcome.RequiresRecentLogin -> Result.failure(IllegalStateException(out.message))
            is DeleteCloudOutcome.Error -> Result.failure(IllegalStateException(out.message))
        }
    }

    suspend fun sendEmailVerification(context: Context): Result<Unit> {
        val currentUser = getAuthOrNull(context)?.currentUser
            ?: return Result.failure(IllegalStateException("No signed-in user."))
        return try {
            currentUser.sendEmailVerification().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun reloadCurrentUser(context: Context): Result<FirebaseUser?> {
        val auth = getAuthOrNull(context)
            ?: return Result.failure(IllegalStateException("Firebase Auth is not initialized."))
        val current = auth.currentUser ?: return Result.success(null)
        return try {
            current.reload().await()
            Result.success(auth.currentUser)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun isCurrentUserEmailVerified(context: Context): Boolean {
        return getAuthOrNull(context)?.currentUser?.isEmailVerified ?: false
    }

    suspend fun signInWithEmailPassword(context: Context, email: String, password: String): Result<FirebaseUser> {
        val auth = getAuthOrNull(context)
            ?: return Result.failure(IllegalStateException("Firebase Auth is not initialized."))
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter both email and password."))
        }
        return try {
            val result = auth.signInWithEmailAndPassword(cleanEmail, password).await()
            val user = result.user ?: return Result.failure(IllegalStateException("Sign in returned no user."))
            upsertUserRecord(context, user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUpWithEmailPassword(context: Context, name: String, email: String, password: String, confirmPassword: String): Result<FirebaseUser> {
        val auth = getAuthOrNull(context)
            ?: return Result.failure(IllegalStateException("Firebase Auth is not initialized."))
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter your name."))
        }
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Password must be at least 6 characters long."))
        }
        if (password != confirmPassword) {
            return Result.failure(IllegalArgumentException("Passwords do not match."))
        }
        return try {
            val result = auth.createUserWithEmailAndPassword(cleanEmail, password).await()
            val user = result.user ?: return Result.failure(IllegalStateException("Registration returned no user."))
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(cleanName)
                .build()
            user.updateProfile(profileUpdates).await()
            upsertUserRecord(context, user, preferredLanguage = "en")
            try {
                user.sendEmailVerification().await()
            } catch (verErr: Exception) {
                Log.w(TAG, "Non-fatal email verification send warning: ${verErr.message}")
            }
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendPasswordReset(context: Context, email: String): Result<Unit> {
        val auth = getAuthOrNull(context)
            ?: return Result.failure(IllegalStateException("Firebase Auth is not initialized."))
        val cleanEmail = email.trim().lowercase()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        return try {
            auth.sendPasswordResetEmail(cleanEmail).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
