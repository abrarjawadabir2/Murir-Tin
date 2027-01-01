package com.example.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import retrofit2.http.GET

data class BusLocation(
    val busId: String,
    val busPlate: String,
    val routeNumber: String,
    val latitude: Double,
    val longitude: Double,
    val speedKmh: Double,
    val bearing: Float,
    val isCrowded: Boolean,
    val occupancyState: String, // "normal", "crowded", "empty"
    val lastUpdated: String = "Just now"
)

interface LiveBusApi {
    @GET("api/buses/live")
    suspend fun positions(): List<BusLocation>
}

object LiveTrackerService {
    private val api by lazy { TransitApi.service(LiveBusApi::class.java) }

    // Cold flow. The map starts polling only while visible and never invents a position.
    val liveBuses = flow {
        var waitMs = 10000L
        while (TransitApi.configured) {
            val buses = try {
                val rows = api.positions().filter {
                    it.latitude in -90.0..90.0 && it.longitude in -180.0..180.0 && it.speedKmh in 0.0..250.0
                }
                waitMs = 10000L
                rows
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                waitMs = (waitMs * 2).coerceAtMost(60000L)
                emptyList()
            }
            emit(buses)
            delay(waitMs)
        }
    }
}
