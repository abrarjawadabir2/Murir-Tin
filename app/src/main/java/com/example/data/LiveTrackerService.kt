package com.example.data

import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.*
import java.util.concurrent.TimeUnit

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

object LiveTrackerService {
    private const val TAG = "LiveTrackerService"

    private val _liveBuses = MutableStateFlow<List<BusLocation>>(emptyList())
    val liveBuses: StateFlow<List<BusLocation>> = _liveBuses.asStateFlow()

    private var activeWebSocket: WebSocket? = null
    private val client = OkHttpClient.Builder()
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(10, TimeUnit.SECONDS)
        .connectTimeout(10, TimeUnit.SECONDS)
        .build()

    private var trackerScope: CoroutineScope? = null
    private var simulationJob: Job? = null
    private var isWebSocketConnected = false

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val listType = Types.newParameterizedType(List::class.java, BusLocation::class.java)
    private val adapter = moshi.adapter<List<BusLocation>>(listType)

    // Pre-calculated coordinates along the Dhaka route stops for high-fidelity interpolation
    private val routeCorridors = mapOf(
        "A-50" to listOf(
            Pair(23.8188, 90.3644), // Mirpur 12
            Pair(23.8069, 90.3687), // Mirpur 10
            Pair(23.7972, 90.3725), // Kazipara
            Pair(23.7561, 90.3872), // Farmgate
            Pair(23.7383, 90.3958), // Shahbagh
            Pair(23.7330, 90.4172)  // Motijheel
        ),
        "B-22" to listOf(
            Pair(23.8759, 90.3795), // Uttara
            Pair(23.7561, 90.3872), // Farmgate
            Pair(23.7383, 90.3958), // Shahbagh
            Pair(23.7330, 90.4172)  // Motijheel
        ),
        "S-105" to listOf(
            Pair(23.7383, 90.3958), // Shahbagh
            Pair(23.7330, 90.4172)  // Motijheel
        ),
        "X-301" to listOf(
            Pair(23.7561, 90.3872), // Farmgate
            Pair(23.8069, 90.3687)  // Mirpur 10
        )
    )

    // Keep track of interpolation indexes for local running buses
    private val activeSimulatedBuses = mutableListOf<SimulatedBusState>()

    private class SimulatedBusState(
        val busId: String,
        val busPlate: String,
        val routeNumber: String,
        val corridor: List<Pair<Double, Double>>,
        var currentSegment: Int = 0,
        var progress: Double = 0.0, // 0.0 to 1.0 within segment
        var direction: Int = 1 // 1 for forward, -1 for backward
    )

    init {
        // Initialize 4 simulation buses matching the app dataset
        activeSimulatedBuses.add(SimulatedBusState("bus-1", "Dhaka Metro-Ba-11-7362", "A-50", routeCorridors["A-50"]!!, 0, 0.0))
        activeSimulatedBuses.add(SimulatedBusState("bus-2", "Dhaka Metro-Ba-12-8924", "B-22", routeCorridors["B-22"]!!, 1, 0.3))
        activeSimulatedBuses.add(SimulatedBusState("bus-3", "Dhaka Metro-Ba-15-4029", "S-105", routeCorridors["S-105"]!!, 0, 0.6))
        activeSimulatedBuses.add(SimulatedBusState("bus-4", "Dhaka Metro-Ba-18-9912", "X-301", routeCorridors["X-301"]!!, 0, 0.1))

        startSimulation()
    }

    /**
     * Attempts to build an authentic OkHttp WebSocket connection mapping the base REST endpoint
     */
    fun startRealtimeSubscription(baseUrl: String) {
        val wsUrl = when {
            baseUrl.startsWith("https://") -> baseUrl.replace("https://", "wss://")
            baseUrl.startsWith("http://") -> baseUrl.replace("http://", "ws://")
            else -> "ws://$baseUrl"
        }.trimEnd('/') + "/api/ws/gps"

        Log.d(TAG, "Initiating socket link to $wsUrl")
        
        // Cancel previous socket
        activeWebSocket?.close(1000, "Reconnecting subscription service")

        val request = Request.Builder()
            .url(wsUrl)
            .build()

        activeWebSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.i(TAG, "WebSocket handshake succeeded! Ready to stream telemetry.")
                isWebSocketConnected = true
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                try {
                    val incoming = adapter.fromJson(text)
                    if (incoming != null && incoming.isNotEmpty()) {
                        Log.d(TAG, "Received ${incoming.size} live coordinates updates via WebSocket")
                        _liveBuses.value = incoming
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Formatting issue in live GPS packet: ${e.message}")
                    // Fall back to manual split extraction if payload varies
                    parseRawCoordinates(text)
                }
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                isWebSocketConnected = false
                Log.w(TAG, "Subscription channel closed. Code: $code, Reason: $reason")
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                isWebSocketConnected = false
                Log.e(TAG, "Subscription connection interrupted, falling back to dynamic simulated GIS updates", t)
            }
        })
    }

    /**
     * Stop real-time WebSocket connection
     */
    fun stopRealtimeSubscription() {
        activeWebSocket?.close(1000, "Stopping subscription")
        activeWebSocket = null
        isWebSocketConnected = false
    }

    /**
     * Fallback manual simple parser in case of customized string structures
     */
    private fun parseRawCoordinates(text: String) {
        try {
            // E.g., raw stream like "bus-1:23.8188:90.3644,bus-2:23.7561:90.3872"
            val updates = mutableListOf<BusLocation>()
            text.split(",").forEach { record ->
                val parts = record.split(":")
                if (parts.size >= 3) {
                    val busId = parts[0]
                    val lat = parts[1].toDoubleOrNull() ?: 23.8103
                    val lng = parts[2].toDoubleOrNull() ?: 90.4125
                    val routeNum = when (busId) {
                        "bus-1" -> "A-50"
                        "bus-2" -> "B-22"
                        "bus-3" -> "S-105"
                        else -> "X-301"
                    }
                    val plate = when (busId) {
                        "bus-1" -> "Dhaka Metro-Ba-11-7362"
                        "bus-2" -> "Dhaka Metro-Ba-12-8924"
                        "bus-3" -> "Dhaka Metro-Ba-15-4029"
                        else -> "Dhaka Metro-Ba-18-9912"
                    }
                    updates.add(
                        BusLocation(
                            busId = busId,
                            busPlate = plate,
                            routeNumber = routeNum,
                            latitude = lat,
                            longitude = lng,
                            speedKmh = 35.0,
                            bearing = 145f,
                            isCrowded = false,
                            occupancyState = "normal"
                        )
                    )
                }
            }
            if (updates.isNotEmpty()) {
                _liveBuses.value = updates
            }
        } catch (ex: Exception) {
            Log.e(TAG, "Regex fail parsing custom incoming frame: ${ex.message}")
        }
    }

    /**
     * Launches high-frequency simulation loop to calculate beautiful coordinates updates along the Dhaka roads
     */
    fun startSimulation() {
        if (simulationJob != null && simulationJob?.isActive == true) return

        trackerScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
        simulationJob = trackerScope?.launch {
            while (isActive) {
                // Only run simulation updates if WebSocket is NOT receiving active live updates
                if (!isWebSocketConnected) {
                    val updatedList = activeSimulatedBuses.map { bus ->
                        // Calculate coordinates interpolation
                        val fromStop = bus.corridor[bus.currentSegment]
                        val toStop = bus.corridor[bus.currentSegment + 1]

                        val lat = fromStop.first + (toStop.first - fromStop.first) * bus.progress
                        val lng = fromStop.second + (toStop.second - fromStop.second) * bus.progress

                        // Calculate matching bearing (heading angle)
                        val angle = Math.atan2(toStop.second - fromStop.second, toStop.first - fromStop.first)
                        val angleDegrees = Math.toDegrees(angle).toFloat()
                        val bearing = (if (angleDegrees < 0) angleDegrees + 360f else angleDegrees)

                        // Update progress variable for next iteration
                        val stepSize = 0.05 // Adjust for faster/slower bus movement speed
                        bus.progress += stepSize * bus.direction

                        if (bus.progress >= 1.0) {
                            bus.progress = 0.0
                            if (bus.currentSegment + 2 < bus.corridor.size) {
                                bus.currentSegment++
                            } else {
                                // Reverse direction or loop back
                                bus.direction = -1
                                bus.progress = 1.0
                            }
                        } else if (bus.progress <= 0.0) {
                            bus.progress = 1.0
                            if (bus.currentSegment > 0) {
                                bus.currentSegment--
                            } else {
                                bus.direction = 1
                                bus.progress = 0.0
                            }
                        }

                        // Fluctuating Speed
                        val randomSpeed = 30.0 + (Math.random() * 25.0)
                        val isCrowded = bus.busId == "bus-1" || bus.busId == "bus-3"

                        BusLocation(
                            busId = bus.busId,
                            busPlate = bus.busPlate,
                            routeNumber = bus.routeNumber,
                            latitude = lat,
                            longitude = lng,
                            speedKmh = randomSpeed,
                            bearing = bearing,
                            isCrowded = isCrowded,
                            occupancyState = if (isCrowded) "crowded" else "normal"
                        )
                    }

                    _liveBuses.value = updatedList
                }

                // Simulate high-frequency 1.5 seconds ping subscription ticks
                delay(1500)
            }
        }
    }

    fun stopSimulation() {
        simulationJob?.cancel()
        simulationJob = null
        trackerScope = null
    }
}
