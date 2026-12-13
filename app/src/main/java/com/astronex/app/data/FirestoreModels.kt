package com.astronex.app.data

import android.util.Log
import com.astronex.app.model.BirthProfile
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.coroutines.CancellationException
import org.json.JSONArray
import org.json.JSONObject

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val currentUser = try {
        Firebase.auth.currentUser
    } catch (_: Throwable) {
        null
    }

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

@androidx.annotation.Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val phone: String? = null,
    val gender: String? = null,
    val avatarUrl: String? = null,
    val notificationsEnabled: Boolean = true,
    val analyticsConsent: Boolean = false,
    val preferredLanguage: String = "en",
    val astrologySystem: String = "sidereal",
    val ayanamsa: String = "Chitra Paksha (Lahiri)",
    val houseSystem: String = "Whole Sign (Bhavartha)",
    val preferredChartStyle: String = "north",
    val platform: String = "android",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class FamilyProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val relation: String = "Self",
    val birthDate: String = "1996-09-12",
    val birthTime: String = "14:30",
    val birthPlace: String = "Varanasi, UP, India",
    val latitude: Double = 25.3176,
    val longitude: Double = 82.9739,
    val timezone: String = "Asia/Kolkata",
    val gender: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toBirthProfile(): BirthProfile = BirthProfile(
        id = id.ifBlank { "profile_${name.hashCode()}" },
        name = name.ifBlank { "Seeker" },
        relation = relation.ifBlank { "Self" },
        birthDate = birthDate.ifBlank { "1996-09-12" },
        birthTime = birthTime.ifBlank { "14:30" },
        birthPlace = birthPlace.ifBlank { "Varanasi, UP, India" },
        latitude = latitude.coerceIn(-90.0, 90.0),
        longitude = longitude.coerceIn(-180.0, 180.0),
        timezone = timezone.ifBlank { "Asia/Kolkata" },
        gender = gender?.takeIf { it.isNotBlank() }
    )
}

@androidx.annotation.Keep
@IgnoreExtraProperties
data class SavedCalculationDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val calculationType: String = "",
    val title: String = "",
    val summary: String = "",
    val profileName: String = "",
    val birthDate: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class ChatSessionDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sessionType: String = "ai_chat",
    val specialistId: String = "vedic-master",
    val title: String = "",
    val messagesJson: String = "[]",
    val messageCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
