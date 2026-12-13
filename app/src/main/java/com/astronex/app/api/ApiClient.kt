package com.astronex.app.api

import com.astronex.app.BuildConfig
import com.astronex.app.model.BirthProfile
import com.astronex.app.model.NatalChart
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import java.io.BufferedReader
import java.io.IOException
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

class IapProtectedEndpointException(message: String) : IOException(message)

@JsonClass(generateAdapter = true)
data class ChatMessageDTO(
    @Json(name = "role") val role: String,
    @Json(name = "content") val content: String
)

@JsonClass(generateAdapter = true)
data class BirthProfileDTO(
    @Json(name = "name") val name: String,
    @Json(name = "birthDate") val birthDate: String,
    @Json(name = "birthTime") val birthTime: String,
    @Json(name = "birthPlace") val birthPlace: String,
    @Json(name = "latitude") val latitude: Double,
    @Json(name = "longitude") val longitude: Double,
    @Json(name = "timezone") val timezone: String
)

@JsonClass(generateAdapter = true)
data class PlanetPositionDTO(
    @Json(name = "name") val name: String,
    @Json(name = "sign") val sign: String,
    @Json(name = "house") val house: Int,
    @Json(name = "degree") val degree: Int,
    @Json(name = "minute") val minute: Int,
    @Json(name = "nakshatra") val nakshatra: String? = null,
    @Json(name = "isRetrograde") val isRetrograde: Boolean = false
)

@JsonClass(generateAdapter = true)
data class NatalChartContextDTO(
    @Json(name = "system") val system: String,
    @Json(name = "ayanamsa") val ayanamsa: Double,
    @Json(name = "ascendantSign") val ascendantSign: String,
    @Json(name = "midheavenSign") val midheavenSign: String,
    @Json(name = "planets") val planets: List<PlanetPositionDTO>
)

@JsonClass(generateAdapter = true)
data class AICompletionRequest(
    @Json(name = "messages") val messages: List<ChatMessageDTO>,
    @Json(name = "userLanguage") val userLanguage: String = "en",
    @Json(name = "useAstrologyContext") val useAstrologyContext: Boolean = true,
    @Json(name = "specialistId") val specialistId: String? = null,
    @Json(name = "specialistName") val specialistName: String? = null,
    @Json(name = "specialistSystemPrompt") val specialistSystemPrompt: String? = null,
    @Json(name = "intent") val intent: String? = null,
    @Json(name = "highThinkingEnabled") val highThinkingEnabled: Boolean = false,
    @Json(name = "activeProfile") val activeProfile: BirthProfileDTO? = null,
    @Json(name = "natalChart") val natalChart: NatalChartContextDTO? = null,
    @Json(name = "expertId") val expertId: String? = null
)

@JsonClass(generateAdapter = true)
data class AICompletionResponse(
    @Json(name = "message") val message: String? = null,
    @Json(name = "suggestions") val suggestions: List<String>? = null,
    @Json(name = "reasoning") val reasoning: String? = null,
    @Json(name = "confidence") val confidence: Double? = null,
    @Json(name = "intent") val intent: String? = null,
    @Json(name = "error") val error: String? = null
)

@JsonClass(generateAdapter = true)
data class ContactMessageRequest(
    @Json(name = "name") val name: String,
    @Json(name = "email") val email: String,
    @Json(name = "subject") val subject: String,
    @Json(name = "category") val category: String = "General Enquiries",
    @Json(name = "message") val message: String,
    @Json(name = "attachmentName") val attachmentName: String? = null,
    @Json(name = "attachmentSize") val attachmentSize: Int? = null
)

@JsonClass(generateAdapter = true)
data class PrivacyDeleteRequest(
    @Json(name = "name") val name: String,
    @Json(name = "email") val email: String,
    @Json(name = "requestType") val requestType: String = "delete_all_data",
    @Json(name = "message") val message: String? = null
)

@JsonClass(generateAdapter = true)
data class GenericApiResponse(
    @Json(name = "success") val success: Boolean = true,
    @Json(name = "message") val message: String? = null,
    @Json(name = "error") val error: String? = null
)

@JsonClass(generateAdapter = true)
data class ChartApiResponse(
    @Json(name = "system") val system: String? = null,
    @Json(name = "ayanamsa") val ayanamsa: Double? = null,
    @Json(name = "ascendant") val ascendant: Map<String, Any>? = null,
    @Json(name = "planets") val planets: List<PlanetPositionDTO>? = null,
    @Json(name = "error") val error: String? = null
)

@JsonClass(generateAdapter = true)
data class TransitEventDTO(
    @Json(name = "id") val id: String? = null,
    @Json(name = "planet") val planet: String,
    @Json(name = "title") val title: String,
    @Json(name = "summary") val summary: String? = null,
    @Json(name = "impact") val impact: String? = null
)

@JsonClass(generateAdapter = true)
data class TransitsApiResponse(
    @Json(name = "transits") val transits: List<TransitEventDTO> = emptyList(),
    @Json(name = "error") val error: String? = null
)

@JsonClass(generateAdapter = true)
data class GeocodeResultDTO(
    @Json(name = "name") val name: String,
    @Json(name = "displayName") val displayName: String? = null,
    @Json(name = "latitude") val latitude: Double,
    @Json(name = "longitude") val longitude: Double,
    @Json(name = "timezone") val timezone: String? = null,
    @Json(name = "country") val country: String? = null
)

@JsonClass(generateAdapter = true)
data class GeocodeApiResponse(
    @Json(name = "results") val results: List<GeocodeResultDTO> = emptyList(),
    @Json(name = "error") val error: String? = null
)

@JsonClass(generateAdapter = true)
data class ReviewDTO(
    @Json(name = "id") val id: String,
    @Json(name = "author") val author: String,
    @Json(name = "location") val location: String? = null,
    @Json(name = "rating") val rating: Double = 5.0,
    @Json(name = "comment") val comment: String
)

@JsonClass(generateAdapter = true)
data class ReviewsApiResponse(
    @Json(name = "reviews") val reviews: List<ReviewDTO> = emptyList(),
    @Json(name = "averageRating") val averageRating: Double? = null
)

@JsonClass(generateAdapter = true)
data class EntitlementVerifyRequest(
    @Json(name = "platform") val platform: String = "android",
    @Json(name = "productId") val productId: String,
    @Json(name = "purchaseToken") val purchaseToken: String,
    @Json(name = "orderId") val orderId: String? = null,
    @Json(name = "userEmail") val userEmail: String? = null,
    @Json(name = "isAcknowledged") val isAcknowledged: Boolean = false,
    @Json(name = "isAutoRenewing") val isAutoRenewing: Boolean = false
)

@JsonClass(generateAdapter = true)
data class EntitlementVerifyResponse(
    @Json(name = "active") val active: Boolean = false,
    @Json(name = "isPremium") val isPremium: Boolean = false,
    @Json(name = "isAdFree") val isAdFree: Boolean = false,
    @Json(name = "planTier") val planTier: String? = null,
    @Json(name = "expiresAt") val expiresAt: String? = null,
    @Json(name = "error") val error: String? = null
)

@JsonClass(generateAdapter = true)
data class TranslateRequest(
    @Json(name = "text") val text: String,
    @Json(name = "targetLanguage") val targetLanguage: String,
    @Json(name = "sourceLanguage") val sourceLanguage: String = "en"
)

@JsonClass(generateAdapter = true)
data class TranslateResponse(
    @Json(name = "translatedText") val translatedText: String? = null,
    @Json(name = "targetLanguage") val targetLanguage: String? = null,
    @Json(name = "error") val error: String? = null
)

interface ApiService {
    @POST("/api/ai/chat")
    suspend fun sendAIChat(
        @Body request: AICompletionRequest
    ): Response<AICompletionResponse>

    @POST("/api/contact")
    suspend fun sendContactMessage(
        @Body request: ContactMessageRequest
    ): Response<GenericApiResponse>

    @POST("/api/privacy-request")
    suspend fun submitPrivacyRequest(
        @Body request: PrivacyDeleteRequest
    ): Response<GenericApiResponse>

    @GET("/api/astrology/chart")
    suspend fun getAstrologyChart(
        @Query("date") date: String,
        @Query("time") time: String,
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("system") system: String = "sidereal",
        @Query("ayanamsa") ayanamsa: String = "lahiri",
        @Query("houseSystem") houseSystem: String = "whole-sign"
    ): Response<ChartApiResponse>

    @GET("/api/astrology/transits")
    suspend fun getAstrologyTransits(
        @Query("moonSign") moonSign: String,
        @Query("moonDegree") moonDegree: Double
    ): Response<TransitsApiResponse>

    @GET("/api/geocode")
    suspend fun geocodeLocation(
        @Query("q") query: String
    ): Response<GeocodeApiResponse>

    @GET("/api/reviews")
    suspend fun getReviews(): Response<ReviewsApiResponse>

    @POST("/api/subscription/entitlement")
    suspend fun verifyEntitlement(
        @Body request: EntitlementVerifyRequest
    ): Response<EntitlementVerifyResponse>

    @POST("/api/translate")
    suspend fun translateContent(
        @Body request: TranslateRequest
    ): Response<TranslateResponse>
}

object ApiClient {
    // Exact Cloud Run deployment URLs from capacitor.config.ts / AstroRashi backend specification
    const val HOSTED_DEV_BASE_URL = "https://ais-dev-vjwo4kpzba4hbxlkcj47x2-317175059880.asia-southeast1.run.app"
    const val HOSTED_PRE_BASE_URL = "https://ais-pre-vjwo4kpzba4hbxlkcj47x2-317175059880.asia-southeast1.run.app"

    private val ALLOWED_HOSTS = setOf(
        "ais-dev-vjwo4kpzba4hbxlkcj47x2-317175059880.asia-southeast1.run.app",
        "ais-pre-vjwo4kpzba4hbxlkcj47x2-317175059880.asia-southeast1.run.app",
        "astrorashi.app",
        "www.astrorashi.app"
    )

    private val baseUrl: String = validateHostedUrl(HOSTED_PRE_BASE_URL)

    internal fun validateHostedUrl(url: String): String {
        val parsed = url.toHttpUrlOrNull()
            ?: throw IllegalArgumentException("Invalid hosted API URL.")
        require(parsed.scheme.equals("https", ignoreCase = true)) {
            "Insecure non-HTTPS endpoint rejected."
        }
        require(parsed.host in ALLOWED_HOSTS) {
            "Untrusted API host rejected: ${parsed.host}"
        }
        return url.trimEnd('/')
    }

    internal val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    // Never log request/response bodies (PII: emails, birth profiles, AI chat prompts)
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
    }

    internal val iapGatewayInterceptor = Interceptor { chain ->
        val request = chain.request()
        val response = chain.proceed(request)
        val contentType = response.header("Content-Type").orEmpty()
        val isHtmlResponse = contentType.contains("text/html", ignoreCase = true)
        if (isHtmlResponse) {
            val peek = response.peekBody(2048).string()
            response.close()
            val reason = if (peek.contains("Cookie Check", ignoreCase = true)) {
                "Hosted endpoint requires Google IAP browser Cookie Check authentication."
            } else {
                "Hosted endpoint returned HTML instead of JSON API payload."
            }
            throw IapProtectedEndpointException(reason)
        }
        response
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(iapGatewayInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)

    internal fun buildClientWithCustomOkHttp(customUrl: String, client: OkHttpClient = okHttpClient): ApiService {
        return Retrofit.Builder()
            .baseUrl(customUrl.trimEnd('/') + "/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(ApiService::class.java)
    }

    fun buildRequestContext(
        profile: BirthProfile,
        chart: NatalChart
    ): Pair<BirthProfileDTO, NatalChartContextDTO> {
        val profileDto = BirthProfileDTO(
            name = profile.name,
            birthDate = profile.birthDate,
            birthTime = profile.birthTime,
            birthPlace = profile.birthPlace,
            latitude = profile.latitude,
            longitude = profile.longitude,
            timezone = profile.timezone
        )
        val chartDto = NatalChartContextDTO(
            system = chart.system,
            ayanamsa = chart.ayanamsa,
            ascendantSign = chart.ascendant.sign,
            midheavenSign = chart.midheaven.sign,
            planets = chart.planets.map { p ->
                PlanetPositionDTO(
                    name = p.name,
                    sign = p.sign,
                    house = p.house,
                    degree = p.degree,
                    minute = p.minute,
                    nakshatra = p.nakshatra?.name,
                    isRetrograde = p.isRetrograde
                )
            }
        )
        return profileDto to chartDto
    }

    /**
     * Streams AI astrology response via Firebase AI Logic (`Firebase.ai` + App Check) when Firebase is
     * initialized, or falls back to the legacy hosted `/api/ai/chat` HTTP/SSE transport if configured
     * for non-Firebase test environments.
     */
    suspend fun streamAIChat(
        request: AICompletionRequest,
        verifiedProfile: BirthProfile? = null,
        verifiedChart: NatalChart? = null,
        onToken: suspend (String) -> Unit
    ): AICompletionResponse? {
        if (GeminiAstrologyService.isFirebaseAiAvailable()) {
            return GeminiAstrologyService.streamChat(
                request = request,
                verifiedProfile = verifiedProfile,
                verifiedChart = verifiedChart,
                onToken = onToken
            )
        }
        return streamAIChatOverHttp(request, onToken)
    }

    internal suspend fun streamAIChatOverHttp(
        request: AICompletionRequest,
        onToken: suspend (String) -> Unit
    ): AICompletionResponse? = withContext(Dispatchers.IO) {
        val adapter = moshi.adapter(AICompletionRequest::class.java)
        val jsonBody = adapter.toJson(request)
            .toRequestBody("application/json; charset=utf-8".toMediaType())

        val httpReq = Request.Builder()
            .url("${baseUrl}/api/ai/chat")
            .post(jsonBody)
            .header("Accept", "text/event-stream, application/json")
            .build()

        okHttpClient.newCall(httpReq).execute().use { response ->
            if (!response.isSuccessful) return@withContext null
            val body = response.body ?: return@withContext null
            val contentType = response.header("Content-Type").orEmpty()

            if (contentType.contains("text/event-stream", ignoreCase = true)) {
                val fullText = StringBuilder()
                val suggestions = mutableListOf<String>()
                BufferedReader(InputStreamReader(body.byteStream())).use { reader ->
                    var line: String?
                    while (reader.readLine().also { line = it } != null) {
                        val trimmed = line!!.trim()
                        if (!trimmed.startsWith("data:")) continue
                        val payload = trimmed.removePrefix("data:").trim()
                        if (payload == "[DONE]" || payload.isEmpty()) continue
                        try {
                            val obj = JSONObject(payload)
                            val delta = obj.optString("token")
                                .ifEmpty { obj.optString("delta") }
                                .ifEmpty { obj.optString("text") }
                                .ifEmpty { obj.optString("message") }
                            if (delta.isNotEmpty()) {
                                fullText.append(delta)
                                withContext(Dispatchers.Main) { onToken(delta) }
                            }
                            obj.optJSONArray("suggestions")?.let { arr ->
                                for (i in 0 until arr.length()) {
                                    arr.optString(i).takeIf { it.isNotBlank() }?.let { suggestions.add(it) }
                                }
                            }
                        } catch (_: Exception) {
                            fullText.append(payload)
                            withContext(Dispatchers.Main) { onToken(payload) }
                        }
                    }
                }
                if (fullText.isEmpty()) null else AICompletionResponse(
                    message = fullText.toString(),
                    suggestions = suggestions.takeIf { it.isNotEmpty() }
                )
            } else {
                val raw = body.string()
                moshi.adapter(AICompletionResponse::class.java).fromJson(raw)
            }
        }
    }
}
