package com.astronex.app.data

import android.content.Context
import android.location.Geocoder
import android.os.Build
import com.astronex.app.model.CityLocation
import java.net.URLEncoder
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume
import kotlin.math.round
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray

data class PlaceSearchOutcome(
    val results: List<CityLocation>,
    val isOfflineFallback: Boolean
)

/**
 * Location autocomplete & geocoding service backed by:
 * 1. Curated local Vedic city catalog (48+ cities) for instant zero-latency matches
 * 2. Native Android Geocoder when present on device
 * 3. OpenStreetMap Nominatim HTTPS endpoint via OkHttp as cloud fallback
 */
object PlaceAutocompleteService {

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(4, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
            .build()
    }

    suspend fun searchPlaces(
        context: Context,
        query: String
    ): PlaceSearchOutcome = withContext(Dispatchers.IO) {
        val clean = query.trim()
        val localMatches = AstrologyCalculator.searchCities(clean)
        if (clean.length < 2) {
            return@withContext PlaceSearchOutcome(
                results = AstrologyCalculator.POPULAR_CITIES.take(10),
                isOfflineFallback = true
            )
        }

        val remoteResults = mutableListOf<CityLocation>()

        // 1. Try Android platform Geocoder if available
        if (Geocoder.isPresent()) {
            val geocoded = geocodeWithPlatform(context, clean)
            remoteResults.addAll(geocoded)
        }

        // 2. If Geocoder returned sparse results (e.g. emulator without Google Play geocoder), query Nominatim HTTPS
        if (remoteResults.isEmpty()) {
            remoteResults.addAll(searchNominatim(clean))
        }

        val merged = (localMatches.filter {
            it.name.contains(clean, ignoreCase = true) ||
                it.displayLabel.contains(clean, ignoreCase = true)
        } + remoteResults)
            .distinctBy { "${it.name.lowercase()}_${it.country.lowercase()}" }
            .take(10)

        if (merged.isNotEmpty()) {
            PlaceSearchOutcome(
                results = merged,
                isOfflineFallback = remoteResults.isEmpty()
            )
        } else {
            PlaceSearchOutcome(
                results = localMatches,
                isOfflineFallback = true
            )
        }
    }

    private suspend fun geocodeWithPlatform(context: Context, query: String): List<CityLocation> {
        return try {
            val geocoder = Geocoder(context, Locale.getDefault())
            val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocationName(query, 6) { list ->
                        if (cont.isActive) cont.resume(list)
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocationName(query, 6) ?: emptyList()
            }

            addresses.mapIndexedNotNull { idx, addr ->
                val city = addr.locality ?: addr.subAdminArea ?: addr.featureName ?: return@mapIndexedNotNull null
                val region = addr.adminArea ?: ""
                val country = addr.countryName ?: ""
                val tz = estimateTimezone(addr.countryCode, addr.longitude)
                CityLocation(
                    id = "geo_${idx}_${city.lowercase().replace(" ", "_")}",
                    name = city,
                    stateOrRegion = region.ifBlank { country },
                    country = country.ifBlank { region },
                    latitude = addr.latitude,
                    longitude = addr.longitude,
                    timezone = tz.first,
                    utcOffsetHours = tz.second
                )
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun searchNominatim(query: String): List<CityLocation> {
        return try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val req = Request.Builder()
                .url("https://nominatim.openstreetmap.org/search?q=$encoded&format=json&addressdetails=1&limit=6")
                .header("User-Agent", "AstroRashiAndroid/1.0 (support@astrorashi.app)")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val body = resp.body?.string() ?: return emptyList()
                val arr = JSONArray(body)
                val out = mutableListOf<CityLocation>()
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val lat = item.optString("lat").toDoubleOrNull() ?: continue
                    val lon = item.optString("lon").toDoubleOrNull() ?: continue
                    val addr = item.optJSONObject("address")
                    val city = addr?.optString("city")?.takeIf { it.isNotBlank() }
                        ?: addr?.optString("town")?.takeIf { it.isNotBlank() }
                        ?: addr?.optString("village")?.takeIf { it.isNotBlank() }
                        ?: addr?.optString("state_district")?.takeIf { it.isNotBlank() }
                        ?: item.optString("display_name").split(",").firstOrNull()?.trim()
                        ?: continue
                    val state = addr?.optString("state")?.takeIf { it.isNotBlank() } ?: ""
                    val country = addr?.optString("country")?.takeIf { it.isNotBlank() } ?: ""
                    val countryCode = addr?.optString("country_code")?.uppercase()
                    val tz = estimateTimezone(countryCode, lon)
                    out.add(
                        CityLocation(
                            id = "osm_${i}_${city.lowercase().replace(" ", "_")}",
                            name = city,
                            stateOrRegion = state.ifBlank { country },
                            country = country.ifBlank { state },
                            latitude = lat,
                            longitude = lon,
                            timezone = tz.first,
                            utcOffsetHours = tz.second
                        )
                    )
                }
                out
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun estimateTimezone(countryCode: String?, longitude: Double): Pair<String, Double> {
        return when (countryCode?.uppercase()) {
            "IN" -> "Asia/Kolkata" to 5.5
            "NP" -> "Asia/Kathmandu" to 5.75
            "PK" -> "Asia/Karachi" to 5.0
            "BD" -> "Asia/Dhaka" to 6.0
            "LK" -> "Asia/Colombo" to 5.5
            "AE" -> "Asia/Dubai" to 4.0
            "SA" -> "Asia/Riyadh" to 3.0
            "SG" -> "Asia/Singapore" to 8.0
            "GB" -> "Europe/London" to 0.0
            else -> {
                val hours = round(longitude / 15.0)
                val offsetSign = if (hours >= 0) "+" else "-"
                val absH = kotlin.math.abs(hours.toInt())
                val tzId = TimeZone.getAvailableIDs((hours * 3600000.0).toInt()).firstOrNull()
                    ?: "GMT$offsetSign$absH"
                tzId to hours
            }
        }
    }
}
