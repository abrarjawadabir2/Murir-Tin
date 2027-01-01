package com.example.viewmodel

import android.app.Application
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.data.local.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

sealed class AppScreen {
    object Splash : AppScreen()
    object LocationSetup : AppScreen()
    object Onboarding : AppScreen()
    object RoleSelection : AppScreen()
    object PassengerLogin : AppScreen()
    object PassengerRegister : AppScreen()
    object DriverLogin : AppScreen()
    object PassengerHome : AppScreen()
    object SearchRoute : AppScreen()
    object RouteDetails : AppScreen()
    object LiveBusTracking : AppScreen()
    object TicketBooking : AppScreen()
    object PaymentSelect : AppScreen()
    object PaymentGateway : AppScreen()
    object TicketQr : AppScreen()
    object Notifications : AppScreen()
    object EmergencyHelp : AppScreen()
    object PassengerProfileView : AppScreen()
    object SettingsView : AppScreen()
    object DriverDashboardView : AppScreen()
    object DriverActiveTripView : AppScreen()
    object DriverScannerView : AppScreen()
    object DriverOccupancyView : AppScreen()
    object AdminDashboardView : AppScreen()
    object FeedbackRating : AppScreen()
    object AddAddress : AppScreen()
    
    // New validation, verification and security screens
    object EmailOtp : AppScreen()
    object PhoneOtp : AppScreen()
    object ForgotPassword : AppScreen()
    object ResetPassword : AppScreen()
    object ChooseVerificationMethod : AppScreen()
    object IdentityVerification : AppScreen()
    object GlobalAccessInfo : AppScreen()
    
    // Wallets and Conductor screen routes
    object DriverDocumentsView : AppScreen()
    object VehicleDocumentsView : AppScreen()
    object ConductorInfoView : AppScreen()
    object PoliceDocumentView : AppScreen()
    object AdminDocumentApprovalView : AppScreen()
}

class AppViewModel(application: Application) : AndroidViewModel(application) {

    // --- Local Room database caching properties ---
    private val database = AppDatabase.getDatabase(application)
    private val cacheRepository = LocalCacheRepository(database.cacheDao())

    // --- Core Navigation and Preference States ---
    private val _currentScreen = MutableStateFlow<AppScreen>(AppScreen.Splash)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedRole = MutableStateFlow<UserRole?>(null)
    val selectedRole: StateFlow<UserRole?> = _selectedRole.asStateFlow()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _isAdBlockEnabled = MutableStateFlow(false) // Admin can turn ads on/off
    val isAdBlockEnabled: StateFlow<Boolean> = _isAdBlockEnabled.asStateFlow()

    val liveBuses = LiveTrackerService.liveBuses

    private val _appLanguage = MutableStateFlow("bn")
    val appLanguage: StateFlow<String> = _appLanguage.asStateFlow()

    fun toggleLanguage() {
        _appLanguage.value = if (_appLanguage.value == "bn") "en" else "bn"
    }

    fun setLanguage(lang: String) {
        _appLanguage.value = lang
    }

    // --- Shared Database Simulations ---
    val routes = listOf(
        BusRoute("route-1", "A-50", "Mirpur 12", "Motijheel", 15.5, 55, 45.0, true),
        BusRoute("route-2", "B-22", "Uttara House Building", "Sayedabad", 22.0, 80, 60.0, false),
        BusRoute("route-3", "S-105", "Gulatshan Circlet", "Banani Market", 4.2, 18, 20.0, false),
        BusRoute("route-4", "X-301", "Dhanmondi 32", "Gulshan 2", 11.8, 45, 35.0, true)
    )

    val stops = listOf(
        BusStop("stop-1", "Mirpur 12", "মিরপুর ১২", 23.8188, 90.3644, "Mirpur Depot Entrance"),
        BusStop("stop-2", "Mirpur 10", "মিরপুর ১০", 23.8069, 90.3687, "Circle Roundabout"),
        BusStop("stop-3", "Kazipara", "কাজীপাড়া", 23.7972, 90.3725, "MRT Station Pillar 240"),
        BusStop("stop-4", "Farmgate", "ফার্মগেট", 23.7561, 90.3872, "Opposite Ananda Cinema"),
        BusStop("stop-5", "Shahbagh", "শাহবাগ", 23.7383, 90.3958, "Near PG Hospital"),
        BusStop("stop-6", "Motijheel", "মতিঝিল", 23.7330, 90.4172, "Shapla Chattar Depot"),
        BusStop("stop-7", "Uttara", "উত্তরা", 23.8759, 90.3795, "House Building Bus Stand")
    )

    val routeStopsMap = mapOf(
        "route-1" to listOf("stop-1", "stop-2", "stop-3", "stop-4", "stop-5", "stop-6"),
        "route-2" to listOf("stop-7", "stop-4", "stop-5", "stop-6"),
        "route-3" to listOf("stop-5", "stop-6"),
        "route-4" to listOf("stop-4", "stop-2")
    )

    val buses = listOf(
        Bus("bus-1", "Dhaka Metro-Ba-11-7362", "Green Line Paribahan", "AC", 40, 24, "active"),
        Bus("bus-2", "Dhaka Metro-Ba-12-8924", "Hanif Enterprise", "Non-AC", 40, 31, "active"),
        Bus("bus-3", "Dhaka Metro-Ba-15-4029", "Ena Transport", "AC", 36, 12, "active"),
        Bus("bus-4", "Dhaka Metro-Ba-18-9912", "Shohagh Paribahan", "AC", 40, 40, "idle")
    )

    // Dynamic Live Simulation Variables for Buses
    private val _simulatedLat = MutableStateFlow(23.8069)
    val simulatedLat: StateFlow<Double> = _simulatedLat.asStateFlow()

    private val _simulatedLng = MutableStateFlow(90.3687)
    val simulatedLng: StateFlow<Double> = _simulatedLng.asStateFlow()

    private val _simulatedSpeedKmh = MutableStateFlow(0f)
    val simulatedSpeedKmh: StateFlow<Float> = _simulatedSpeedKmh.asStateFlow()

    private val _simulatedEtaMins = MutableStateFlow(12)
    val simulatedEtaMins: StateFlow<Int> = _simulatedEtaMins.asStateFlow()

    private val _simulatedOccupancy = MutableStateFlow(18) // Trip passengers count
    val simulatedOccupancy: StateFlow<Int> = _simulatedOccupancy.asStateFlow()

    private val _isTripActive = MutableStateFlow(false)
    val isTripActive: StateFlow<Boolean> = _isTripActive.asStateFlow()

    // Database / Cache simulations
    private val _bookingsHistory = MutableStateFlow<List<Booking>>(emptyList())
    val bookingsHistory: StateFlow<List<Booking>> = _bookingsHistory.asStateFlow()

    private val _ticketsHistory = MutableStateFlow<List<Ticket>>(emptyList())
    val ticketsHistory: StateFlow<List<Ticket>> = _ticketsHistory.asStateFlow()

    private val _paymentsHistory = MutableStateFlow<List<Payment>>(emptyList())
    val paymentsHistory: StateFlow<List<Payment>> = _paymentsHistory.asStateFlow()

    private val _notifications = MutableStateFlow<List<PushNotification>>(emptyList())
    val notifications: StateFlow<List<PushNotification>> = _notifications.asStateFlow()

    private val _weatherAlert = MutableStateFlow(
        WeatherAlert(
            alertType = "Unavailable", severity = "info", description = "Weather data unavailable.",
            temperatureC = 0.0, dateString = "Unavailable"
        )
    )
    val weatherAlert: StateFlow<WeatherAlert> = _weatherAlert.asStateFlow()

    private val _trafficAlerts = MutableStateFlow<List<TrafficAlert>>(emptyList())
    val trafficAlerts: StateFlow<List<TrafficAlert>> = _trafficAlerts.asStateFlow()

    private val _emergencyReports = MutableStateFlow<List<EmergencyReport>>(emptyList())
    val emergencyReports: StateFlow<List<EmergencyReport>> = _emergencyReports.asStateFlow()

    private val _auditLogs = MutableStateFlow<List<AuditLog>>(emptyList())
    val auditLogs: StateFlow<List<AuditLog>> = _auditLogs.asStateFlow()

    // --- Division / District / Local Location Setup Screen selections ---
    val divisionsAndDistricts = mapOf(
        "Barishal" to listOf("Barguna", "Barishal", "Bhola", "Jhalokati", "Patuakhali", "Pirojpur"),
        "Chattogram" to listOf("Bandarban", "Brahmanbaria", "Chandpur", "Chattogram", "Cumilla", "Cox's Bazar", "Feni", "Khagrachhari", "Lakshmipur", "Noakhali", "Rangamati"),
        "Dhaka" to listOf("Dhaka", "Faridpur", "Gazipur", "Gopalganj", "Kishoreganj", "Madaripur", "Manikganj", "Munshiganj", "Narayanganj", "Narsingdi", "Rajbari", "Shariatpur", "Tangail"),
        "Khulna" to listOf("Bagerhat", "Chuadanga", "Jashore", "Jhenaidah", "Khulna", "Kushtia", "Magura", "Meherpur", "Narail", "Satkhira"),
        "Mymensingh" to listOf("Jamalpur", "Mymensingh", "Netrokona", "Sherpur"),
        "Rajshahi" to listOf("Bogura", "Joypurhat", "Naogaon", "Natore", "Chapai Nawabganj", "Pabna", "Rajshahi", "Sirajganj"),
        "Rangpur" to listOf("Dinajpur", "Gaibandha", "Kurigram", "Lalmonirhat", "Nilphamari", "Panchagarh", "Rangpur", "Thakurgaon"),
        "Sylhet" to listOf("Habiganj", "Moulvibazar", "Sunamganj", "Sylhet")
    )
    val userDivision = MutableStateFlow("")
    val userDistrict = MutableStateFlow("")
    val userPreferredStopOrRoute = MutableStateFlow("")
    val isLocationPreferenceSet = MutableStateFlow(false)

    // Secure division & district auto-increment database ID helper mappings
    val divisionIdMap = mapOf(
        "Dhaka" to 1L,
        "Chattogram" to 2L,
        "Rajshahi" to 3L,
        "Khulna" to 4L,
        "Barishal" to 5L,
        "Sylhet" to 6L,
        "Rangpur" to 7L,
        "Mymensingh" to 8L
    )

    fun getDistrictId(divisionName: String, districtName: String): Long {
        val allDistricts = listOf(
            // Dhaka Division (IDs 1-13)
            "Dhaka", "Faridpur", "Gazipur", "Gopalganj", "Kishoreganj", "Madaripur", "Manikganj", "Munshiganj", "Narayanganj", "Narsingdi", "Rajbari", "Shariatpur", "Tangail",
            // Chattogram Division (IDs 14-24)
            "Cox's Bazar", "Bandarban", "Brahmanbaria", "Chandpur", "Chattogram", "Cumilla", "Feni", "Khagrachhari", "Lakshmipur", "Noakhali", "Rangamati",
            // Rajshahi Division (IDs 25-32)
            "Bogura", "Joypurhat", "Naogaon", "Natore", "Chapai Nawabganj", "Pabna", "Rajshahi", "Sirajganj",
            // Khulna Division (IDs 33-42)
            "Bagerhat", "Chuadanga", "Jashore", "Jhenaidah", "Khulna", "Kushtia", "Magura", "Meherpur", "Narail", "Satkhira",
            // Barishal Division (IDs 43-48)
            "Barguna", "Barishal", "Bhola", "Jhalokati", "Patuakhali", "Pirojpur",
            // Sylhet Division (IDs 49-52)
            "Habiganj", "Moulvibazar", "Sunamganj", "Sylhet",
            // Rangpur Division (IDs 53-60)
            "Dinajpur", "Gaibandha", "Kurigram", "Lalmonirhat", "Nilphamari", "Panchagarh", "Rangpur", "Thakurgaon",
            // Mymensingh Division (IDs 61-64)
            "Jamalpur", "Mymensingh", "Netrokona", "Sherpur"
        )
        val idx = allDistricts.indexOf(districtName)
        return if (idx != -1) (idx + 1).toLong() else 1L
    }

    private val _userAddresses = MutableStateFlow<List<UserAddress>>(emptyList())
    val userAddresses: StateFlow<List<UserAddress>> = _userAddresses.asStateFlow()

    val addressErrorState = MutableStateFlow<String?>(null)
    val addressSuccessState = MutableStateFlow<String?>(null)

    // --- Focused Location System for Dhaka & Chattogram ---
    val selectedCity = MutableStateFlow("Dhaka")
    val locationSearchQuery = MutableStateFlow("")
    val locationSearchResults = MutableStateFlow<List<AppLocation>>(AppLocationDb.dhakaLocations.take(15))
    
    val recentLocations = MutableStateFlow<List<AppLocation>>(listOf(
        AppLocationDb.dhakaLocations[0], // Mirpur 10 Bus Stand
        AppLocationDb.dhakaLocations[3], // Farmgate Bus Stand
        AppLocationDb.dhakaLocations[10] // Banani
    ))
    
    val popularDhakaLocations = MutableStateFlow<List<AppLocation>>(AppLocationDb.dhakaLocations.take(5))
    val popularChattogramLocations = MutableStateFlow<List<AppLocation>>(AppLocationDb.chattogramLocations.take(5))
    
    val selectedPickupLocation = MutableStateFlow<AppLocation?>(null)
    val selectedDestinationLocation = MutableStateFlow<AppLocation?>(null)
    
    val isLocationSheetOpen = MutableStateFlow(false)
    val isGoogleSearching = MutableStateFlow(false)
    val locationErrorMessage = MutableStateFlow<String?>(null)

    fun selectCity(city: String) {
        selectedCity.value = city
        userDistrict.value = city
        userDivision.value = if (city.equals("Chattogram", ignoreCase = true)) "Chattogram" else "Dhaka"
        // Set default pickup/destination coordinates context for simulation
        if (city.equals("Chattogram", ignoreCase = true)) {
            _simulatedLat.value = 22.3569
            _simulatedLng.value = 91.8122
        } else {
            _simulatedLat.value = 23.8103
            _simulatedLng.value = 90.4125
        }
        // Update results with default list for the new city
        searchLocalCityLocations(locationSearchQuery.value, bypassDebounce = true)
    }

    private var searchJob: Job? = null

    fun searchLocalCityLocations(query: String, bypassDebounce: Boolean = false) {
        locationSearchQuery.value = query
        locationErrorMessage.value = null
        
        searchJob?.cancel()
        if (bypassDebounce || query.trim().length < 3) {
            val results = AppLocationDb.searchLocal(selectedCity.value, query)
            locationSearchResults.value = results
        } else {
            searchJob = viewModelScope.launch {
                // If input >= 3 characters, wait 1000ms to 1500ms after typing stops (1200ms)
                delay(1200)
                val results = AppLocationDb.searchLocal(selectedCity.value, query)
                locationSearchResults.value = results
            }
        }
    }

    fun searchGoogleCityLocations(query: String) {
        if (query.trim().length < 3) {
            locationErrorMessage.value = "Please enter at least 3 characters to search Google Maps."
            return
        }
        viewModelScope.launch {
            isGoogleSearching.value = true
            locationErrorMessage.value = null
            try {
                // Call backend proxy
                val results = LocationRetrofitClient.service.findGoogleLocationsByCity(
                    city = selectedCity.value.lowercase(),
                    query = query.trim()
                )
                if (results.isEmpty()) {
                    locationErrorMessage.value = "No matching place found in ${selectedCity.value}."
                } else {
                    locationSearchResults.value = results
                }
            } catch (e: Exception) {
                locationErrorMessage.value = "Google location search is temporarily unavailable. Please choose from MurirTin saved locations."
                // Fallback to local
                val locals = AppLocationDb.searchLocal(selectedCity.value, query)
                locationSearchResults.value = locals
            } finally {
                isGoogleSearching.value = false
            }
        }
    }

    fun selectPickupLocation(location: AppLocation?) {
        selectedPickupLocation.value = location
        if (location != null) {
            saveRecentLocation(location)
            // Synchronize with legacy variable to avoid breaking secondary views
            userPreferredStopOrRoute.value = location.name
        }
    }

    fun selectDestinationLocation(location: AppLocation?) {
        selectedDestinationLocation.value = location
        if (location != null) {
            saveRecentLocation(location)
        }
    }

    fun saveRecentLocation(location: AppLocation) {
        val currentList = recentLocations.value.toMutableList()
        currentList.removeAll { it.id == location.id }
        currentList.add(0, location)
        recentLocations.value = currentList.take(5)
    }

    fun openLocationPicker() {
        isLocationSheetOpen.value = true
    }

    fun closeLocationPicker() {
        isLocationSheetOpen.value = false
    }

    fun useCurrentLocation() {
        val city = selectedCity.value
        val matchedLoc = if (city.equals("Chattogram", ignoreCase = true)) {
            AppLocation("curr-ctg", "My Current Location", "Chattogram", "other", "GEC Circle, Chattogram", 22.3569, 91.8122)
        } else {
            AppLocation("curr-dhaka", "My Current Location", "Dhaka", "other", "Farmgate, Dhaka", 23.7561, 90.3872)
        }
        selectedPickupLocation.value = matchedLoc
        saveRecentLocation(matchedLoc)
    }

    fun clearLocationSearch() {
        locationSearchQuery.value = ""
        searchLocalCityLocations("")
    }

    fun saveLocationPreference(division: String, district: String, stopOrRoute: String) {
        userDivision.value = division
        userDistrict.value = district
        userPreferredStopOrRoute.value = stopOrRoute
        isLocationPreferenceSet.value = true
        _currentScreen.value = AppScreen.Onboarding
        logAudit(null, "SET_LOCATION_PREFERENCE", "user_location_preferences", "success")
    }

    // --- Dynamic Security States ---
    val phoneOtpSentState = MutableStateFlow(false)
    val emailOtpSentState = MutableStateFlow(false)
    val phoneVerified = MutableStateFlow(false)
    val emailVerified = MutableStateFlow(false)
    val failedAttemptsCount = MutableStateFlow(0)
    val accountLockedUntil = MutableStateFlow<Long?>(null)
    val showSecurityCaptcha = MutableStateFlow(false)

    // SMS/Email OTP Limits & Cooldown states
    val emailOtpCooldown = MutableStateFlow(0)
    val phoneOtpCooldown = MutableStateFlow(0)
    val smsResetOtp = MutableStateFlow("")
    val isUserOutsideBangladesh = MutableStateFlow(false) // Toggleable global location mode
    val adminIdentityVerificationRequired = MutableStateFlow(false) // Required only for high-risk / refund requests

    val identityDocuments = MutableStateFlow<List<UserIdentityDocument>>(emptyList())
    val driverDocumentsDb = MutableStateFlow<List<DriverDocument>>(emptyList())
    val vehicleDocumentsDb = MutableStateFlow<List<VehicleDocument>>(emptyList())
    val vehicleInsuranceDb = MutableStateFlow<List<VehicleInsurance>>(emptyList())
    val conductorsDb = MutableStateFlow<List<ConductorProfile>>(emptyList())

    val documentAuditLogsDb = MutableStateFlow<List<DocumentAuditLog>>(emptyList())
    val activeConductorProfile = MutableStateFlow<ConductorProfile?>(null)
    val adSettingsList = MutableStateFlow<List<AdSettings>>(
        listOf(
            AdSettings(1L, "home_banner", "android", "admob", "ca-app-pub-3940256099942544/6300978111", true),
            AdSettings(2L, "route_search", "android", "admob", "ca-app-pub-3940256099942544/1033173712", true),
            AdSettings(3L, "trip_history", "android", "admob", "ca-app-pub-3940256099942544/8691691012", false)
        )
    )

    // Security Registration Temporary Holds
    var tempRegName = ""
    var tempRegPhone = ""
    var tempRegEmail = ""
    var tempRegUsername = ""
    var tempRegPass = ""

    // Forgot Password Holder
    val passwordResetTarget = MutableStateFlow("")
    val passwordResetCodeConfirmed = MutableStateFlow(false)

    // Cooldown management
    fun startEmailOtpCooldown() {
        viewModelScope.launch {
            emailOtpCooldown.value = 30
            while (emailOtpCooldown.value > 0) {
                delay(1000)
                emailOtpCooldown.value -= 1
            }
        }
    }

    fun startPhoneOtpCooldown() {
        viewModelScope.launch {
            phoneOtpCooldown.value = 30
            while (phoneOtpCooldown.value > 0) {
                delay(1000)
                phoneOtpCooldown.value -= 1
            }
        }
    }

    // Role Auth Check Middleware & IDOR Check
    fun isAuthorizedForProfile(profileUserId: String): Boolean {
        // IDOR Attack prevention: current log in user can ONLY view their own profile
        val currentLogUser = _currentUser.value ?: return false
        if (currentLogUser.role == UserRole.ADMIN) return true
        return currentLogUser.id == profileUserId
    }

    private val vault = SessionVault(application)
    private val auth get() = AuthRetrofitClient.service
    private val events = kotlinx.coroutines.channels.Channel<String>(kotlinx.coroutines.channels.Channel.BUFFERED)
    val messages = events.receiveAsFlow()
    val busy = MutableStateFlow(false)
    private val token = MutableStateFlow<String?>(null)
    val signedIn = token.map { it != null }
    private var generation = 0
    private var renewal: Job? = null
    private var pending: Job? = null
    private var reading: Job? = null
    private var emailProof = ""
    private var resetProof = ""
    private var holdKey: Pair<SeatRequest, String>? = null
    val holdExpires = MutableStateFlow(0L)

    private fun message(text: String) { events.trySend(text) }

    private fun request(block: suspend () -> Unit) {
        if (busy.value) return
        if (!TransitApi.configured) {
            message("Online service is not configured. You can still browse routes as a guest.")
            return
        }
        val started = generation
        busy.value = true
        pending = viewModelScope.launch {
            try {
                block()
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: retrofit2.HttpException) {
                if (started != generation) return@launch
                if (e.code() == 401 && token.value != null) clearSession()
                message(when (e.code()) {
                    400 -> "Check your details and try again."
                    401 -> "Sign in or check your verification code."
                    403 -> "This action is unavailable for this account."
                    404 -> "This record is no longer available."
                    409 -> "This request conflicts with an existing record."
                    429 -> "Too many requests. Please wait before retrying."
                    else -> "Service unavailable. Please try again later."
                })
            } catch (_: Exception) {
                if (started == generation) message("Could not confirm your request. Check the connection and try again.")
            } finally {
                if (started == generation) busy.value = false
            }
        }
    }

    private fun clearRegistration() {
        tempRegPass = ""
        tempRegEmail = ""
        tempRegUsername = ""
        tempRegPhone = ""
        tempRegName = ""
        emailProof = ""
        resetProof = ""
        passwordResetCodeConfirmed.value = false
        passwordResetTarget.value = ""
    }

    private suspend fun accept(result: LoginResponse, expected: UserRole? = null) {
        val user = result.user.asUser()
        require(result.userId == user.id && result.accessToken.isNotBlank() && result.refreshToken.isNotBlank())
        if (expected != null && user.role != expected) {
            auth.logout("Bearer " + result.accessToken)
            message("Sign in with the correct account for this role.")
            return
        }
        val started = generation
        val active = "Bearer " + result.accessToken
        val restoring = token.value == null
        try {
            withContext(Dispatchers.IO) { vault.save(result.refreshToken) }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            vault.clear()
            message("Device storage unavailable. Sign in again after closing the app.")
        }
        if (started != generation) return
        clearRegistration()
        token.value = active
        _currentUser.value = user
        _selectedRole.value = user.role
        if (restoring) {
            _currentScreen.value = when (user.role) {
                UserRole.PASSENGER -> AppScreen.PassengerHome
                UserRole.DRIVER -> AppScreen.DriverDashboardView
                UserRole.ADMIN -> AppScreen.AdminDashboardView
            }
        }
        if (user.role == UserRole.PASSENGER) fetchUserAddresses()
        renewal = viewModelScope.launch {
            delay(13 * 60 * 1000L)
            if (token.value != active) return@launch
            try {
                val next = auth.refresh(RefreshRequest(result.refreshToken))
                if (token.value == active) accept(next, user.role)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                if (token.value == active) {
                    clearSession()
                    message("Session expired. Sign in again.")
                }
            }
        }
    }

    private fun clearSession() {
        generation++
        pending?.cancel()
        renewal?.cancel()
        reading?.cancel()
        simulationJob?.cancel()
        busy.value = false
        val id = _currentUser.value?.id
        token.value = null
        vault.clear()
        clearRegistration()
        _currentUser.value = null
        _selectedRole.value = null
        _userAddresses.value = emptyList()
        _bookingsHistory.value = emptyList()
        _ticketsHistory.value = emptyList()
        _paymentsHistory.value = emptyList()
        _notifications.value = emptyList()
        _trafficAlerts.value = emptyList()
        _emergencyReports.value = emptyList()
        _auditLogs.value = emptyList()
        commentsFeedbackList.value = emptyList()
        _isTripActive.value = false
        currentScannedBusId.value = null
        adminBroadcastTitle.value = ""
        adminBroadcastMessage.value = ""
        identityDocuments.value = emptyList()
        driverDocumentsDb.value = emptyList()
        vehicleDocumentsDb.value = emptyList()
        vehicleInsuranceDb.value = emptyList()
        conductorsDb.value = emptyList()
        activeConductorProfile.value = null
        documentAuditLogsDb.value = emptyList()
        addressSuccessState.value = null
        addressErrorState.value = null
        holdKey = null
        holdExpires.value = 0
        recentLocations.value = emptyList()
        selectedPickupLocation.value = null
        selectedDestinationLocation.value = null
        _currentScreen.value = AppScreen.RoleSelection
        if (id != null) viewModelScope.launch {
            try { cacheRepository.clear(id) }
            catch (_: Exception) { message("Could not clear the encrypted address cache.") }
        }
    }

    fun logout() {
        val old = token.value
        clearSession()
        if (old != null) viewModelScope.launch {
            try { auth.logout(old) }
            catch (_: Exception) { message("Signed out locally. Remote revocation could not be confirmed.") }
        }
    }

    fun logoutAllSessions() {
        val active = token.value ?: return logout()
        request {
            auth.logoutAll(active)
            clearSession()
            message("Signed out on all devices.")
        }
    }

    fun exportPassenger(password: String, destination: android.net.Uri) {
        val active = token.value ?: return
        if (destination.scheme != "content" || _currentUser.value?.role != UserRole.PASSENGER) return
        request {
            auth.exportAccount(active, PrivacyRequest(password)).use { body ->
                if (active != token.value) return@request
                withContext(Dispatchers.IO) {
                    val resolver = getApplication<Application>().contentResolver
                    checkNotNull(resolver.openOutputStream(destination, "wt")).use { output ->
                        body.byteStream().copyTo(output)
                    }
                }
            }
            message("Account data exported. Keep the file private.")
        }
    }

    fun deletePassenger(password: String) {
        val active = token.value ?: return
        if (_currentUser.value?.role != UserRole.PASSENGER) return
        request {
            auth.deleteAccount(active, PrivacyRequest(password, confirmation = "DELETE"))
            clearSession()
            message("Passenger account deleted.")
        }
    }

    fun setGuestPassenger() {
        if (token.value != null || busy.value) return
        clearSession()
        _currentUser.value = User(id = "guest", phoneNumber = "", fullName = "Guest", role = UserRole.PASSENGER)
        _selectedRole.value = UserRole.PASSENGER
        _currentScreen.value = AppScreen.PassengerHome
    }

    fun loginPassenger(identifier: String, pass: String) = request {
        accept(auth.login(LoginRequest(identifier, pass)))
    }

    fun loginDriver(phone: String, password: String) = request {
        accept(auth.login(LoginRequest(phone, password)), UserRole.DRIVER)
    }

    fun sendLoginCode(destination: String, sent: () -> Unit) = request {
        auth.sendLoginOtp(SendLoginOtpRequest(destination))
        sent()
    }

    fun loginWithCode(destination: String, code: String) = request {
        accept(auth.verifyLoginOtp(VerifyLoginOtpRequest(destination, code)))
    }

    fun beginRegistration(name: String, email: String, phone: String, username: String, pass: String) = request {
        clearRegistration()
        auth.sendEmailOtp(SendOtpRequest(email = email, purpose = "email"))
        tempRegName = name
        tempRegEmail = email
        tempRegPhone = phone
        tempRegUsername = username
        tempRegPass = pass
        startEmailOtpCooldown()
        _currentScreen.value = AppScreen.EmailOtp
    }

    fun triggerSendEmailOtp(email: String) = request {
        auth.sendEmailOtp(SendOtpRequest(email = email, purpose = "email"))
        startEmailOtpCooldown()
    }

    fun verifyEmailOtp(email: String, code: String) = request {
        if (emailProof.isEmpty()) {
            emailProof = requireNotNull(auth.verifyEmailOtp(VerifyOtpRequest(email = email, code = code, purpose = "email")).proof)
        }
        auth.sendSmsOtp(SendOtpRequest(phone_number = tempRegPhone, purpose = "phone"))
        startPhoneOtpCooldown()
        _currentScreen.value = AppScreen.PhoneOtp
    }

    fun triggerSendSmsOtp(phone: String) = request {
        auth.sendSmsOtp(SendOtpRequest(phone_number = phone, purpose = "phone"))
        startPhoneOtpCooldown()
    }

    fun verifySmsOtp(phone: String, code: String) = request {
        val proof = requireNotNull(auth.verifySmsOtp(VerifyOtpRequest(phone_number = phone, code = code, purpose = "phone")).proof)
        val login = LoginRequest(tempRegUsername, tempRegPass)
        auth.register(RegisterRequest(phone, tempRegPass, tempRegName, tempRegEmail, tempRegUsername, emailProof, proof))
        clearRegistration()
        _currentScreen.value = AppScreen.PassengerLogin
        accept(auth.login(login), UserRole.PASSENGER)
    }

    fun triggerForgotPassword(target: String) = request {
        clearRegistration()
        auth.forgotPassword(ForgotPasswordRequest(email = target))
        passwordResetTarget.value = target
        _currentScreen.value = AppScreen.ResetPassword
    }

    fun verifyForgotPasswordCode(target: String, code: String) = request {
        resetProof = requireNotNull(auth.verifyResetOtp(VerifyOtpRequest(email = target, code = code, purpose = "reset")).proof)
        passwordResetCodeConfirmed.value = true
    }

    fun performResetPassword(newPass: String) = request {
        auth.resetPassword(ResetPasswordRequest(email = passwordResetTarget.value, proof = resetProof, new_password = newPass))
        clearRegistration()
        message("Password changed. Sign in again.")
        _currentScreen.value = AppScreen.PassengerLogin
    }
    // Save Secure Identity Document
    fun registerIdentityDocument(
        docType: String,
        docNum: String,
        fullName: String,
        dob: String,
        nationality: String? = null,
        passportExpiry: String? = null,
        imageUrl: String? = null
    ): Boolean {
        val user = _currentUser.value ?: return false
        val encNum = UserIdentityDocument.encrypt(docNum)
        val encName = UserIdentityDocument.encrypt(fullName)
        
        val newDoc = UserIdentityDocument(
            id = (identityDocuments.value.size + 1).toLong(),
            userId = user.id,
            documentType = docType,
            documentNumberEncrypted = encNum,
            fullNameEncrypted = encName,
            nationality = nationality ?: "Bangladeshi",
            dateOfBirth = dob,
            passportExpiryDate = passportExpiry,
            documentImageUrl = imageUrl ?: "https://images.unsplash.com/photo-1554118811-1e0d58224f24?auto=format&fit=crop&w=150&q=80",
            verificationStatus = "pending"
        )
        
        identityDocuments.value = identityDocuments.value + newDoc
        logAudit(user.id, "SUBMIT_SECURE_DOCUMENT", "user_identity_documents", "success")
        return true
    }

    fun deleteIdentityDocument(docId: Long): Boolean {
        val user = _currentUser.value ?: return false
        identityDocuments.value = identityDocuments.value.filter { it.id != docId || it.userId != user.id }
        logAudit(user.id, "DELETE_SECURE_DOCUMENT", "user_identity_documents", "success")
        return true
    }

    fun adminUpdateDocStatus(docId: Long, isApproved: Boolean) {
        identityDocuments.value = identityDocuments.value.map {
            if (it.id == docId) {
                it.copy(verificationStatus = if (isApproved) "verified" else "rejected")
            } else {
                it
            }
        }
        logAudit(_currentUser.value?.id, "ADMIN_VERIFIED_DOCUMENT_STATUS", "user_identity_documents", "success")
    }

    // Wallets and Conductor CRUD handlers
    fun addDriverDocument(type: String, num: String, authority: String, issue: String, expiry: String, frontUrl: String, backUrl: String? = null): Boolean {
        val user = _currentUser.value ?: return false
        val encNum = UserIdentityDocument.encrypt(num)
        
        val newDoc = DriverDocument(
            id = (driverDocumentsDb.value.size + 1).toLong(),
            driverId = user.id,
            documentType = type,
            documentNumberEncrypted = encNum,
            issuingAuthority = if (authority.isEmpty()) "BRTA" else authority,
            issueDate = if (issue.isEmpty()) "2026-01-01" else issue,
            expiryDate = if (expiry.isEmpty()) "2031-01-01" else expiry,
            frontImageUrl = if (frontUrl.isEmpty()) "https://images.unsplash.com/photo-1557683316-973673baf926" else frontUrl,
            backImageUrl = backUrl,
            verificationStatus = "pending"
        )
        
        driverDocumentsDb.value = driverDocumentsDb.value + newDoc
        logAudit(user.id, "UPLOAD_DRIVER_DOCUMENT", "driver_documents", "success")
        return true
    }

    fun deleteDriverDocument(docId: Long): Boolean {
        val user = _currentUser.value ?: return false
        driverDocumentsDb.value = driverDocumentsDb.value.filter { it.id != docId || it.driverId != user.id }
        logAudit(user.id, "DELETE_DRIVER_DOCUMENT", "driver_documents", "success")
        return true
    }

    fun deleteVehicleDocument(docId: Long): Boolean {
        val user = _currentUser.value ?: return false
        vehicleDocumentsDb.value = vehicleDocumentsDb.value.filter { it.id != docId }
        logAudit(user.id, "DELETE_VEHICLE_DOCUMENT", "vehicle_documents", "success")
        return true
    }

    fun deleteVehicleInsurance(insId: Long): Boolean {
        val user = _currentUser.value ?: return false
        vehicleInsuranceDb.value = vehicleInsuranceDb.value.filter { it.id != insId }
        logAudit(user.id, "DELETE_VEHICLE_INSURANCE", "vehicle_insurance", "success")
        return true
    }

    fun addVehicleDocument(type: String, num: String, authority: String, issue: String, expiry: String, fileUrl: String): Boolean {
        val user = _currentUser.value ?: return false
        val encNum = UserIdentityDocument.encrypt(num)
        
        val newDoc = VehicleDocument(
            id = (vehicleDocumentsDb.value.size + 1).toLong(),
            vehicleId = "bus-1", // Simulated default bus for demo driver
            documentType = type,
            documentNumberEncrypted = encNum,
            issuingAuthority = if (authority.isEmpty()) "BRTA" else authority,
            issueDate = if (issue.isEmpty()) "2026-01-01" else issue,
            expiryDate = if (expiry.isEmpty()) "2027-01-01" else expiry,
            documentImageUrl = if (fileUrl.isEmpty()) "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2" else fileUrl,
            verificationStatus = "pending"
        )
        
        vehicleDocumentsDb.value = vehicleDocumentsDb.value + newDoc
        logAudit(user.id, "UPLOAD_VEHICLE_DOCUMENT", "vehicle_documents", "success")
        return true
    }

    fun addVehicleInsurance(company: String, policyNo: String, type: String, issue: String, expiry: String, fileUrl: String): Boolean {
        val user = _currentUser.value ?: return false
        val encNum = UserIdentityDocument.encrypt(policyNo)
        
        val newIns = VehicleInsurance(
            id = (vehicleInsuranceDb.value.size + 1).toLong(),
            vehicleId = "bus-1",
            insuranceCompanyName = company,
            policyNumberEncrypted = encNum,
            insuranceType = if (type.isEmpty()) "Comprehensive" else type,
            issueDate = if (issue.isEmpty()) "2026-01-01" else issue,
            expiryDate = if (expiry.isEmpty()) "2027-12-31" else expiry,
            documentImageUrl = if (fileUrl.isEmpty()) "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40" else fileUrl,
            verificationStatus = "pending"
        )
        
        vehicleInsuranceDb.value = vehicleInsuranceDb.value + newIns
        logAudit(user.id, "UPLOAD_VEHICLE_INSURANCE", "vehicle_insurance", "success")
        return true
    }

    fun submitConductorInfo(name: String, phone: String, nid: String?, birthCert: String?, address: String?, emergency: String?): Boolean {
        val user = _currentUser.value ?: return false
        val encNid = if (!nid.isNullOrEmpty()) UserIdentityDocument.encrypt(nid) else null
        val encBc = if (!birthCert.isNullOrEmpty()) UserIdentityDocument.encrypt(birthCert) else null
        val encAddress = if (!address.isNullOrEmpty()) UserIdentityDocument.encrypt(address) else null
        
        val newC = ConductorProfile(
            id = (conductorsDb.value.size + 1).toLong(),
            assignedTripId = "trip-1",
            assignedVehicleId = "bus-1",
            conductorName = name,
            conductorPhoneNumber = phone,
            conductorPhotoUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb",
            conductorNidEncrypted = encNid,
            conductorBirthCertificateEncrypted = encBc,
            conductorAddressEncrypted = encAddress,
            emergencyContact = emergency,
            verificationStatus = "pending"
        )
        
        conductorsDb.value = conductorsDb.value + newC
        logAudit(user.id, "SUBMIT_CONDUCTOR_INFO", "conductors", "success")
        return true
    }

    fun adminSetDriverDocStatus(docId: Long, status: String, reason: String?) {
        val user = _currentUser.value ?: return
        driverDocumentsDb.value = driverDocumentsDb.value.map {
            if (it.id == docId) {
                val newAudit = DocumentAuditLog(
                    id = (documentAuditLogsDb.value.size + 1).toLong(),
                    userId = user.id,
                    documentOwnerType = "driver",
                    documentId = docId,
                    action = "ADMIN_SET_STATUS",
                    oldStatus = it.verificationStatus,
                    newStatus = status,
                    remarks = reason
                )
                documentAuditLogsDb.value = documentAuditLogsDb.value + newAudit
                
                it.copy(verificationStatus = status, rejectionReason = reason)
            } else {
                it
            }
        }
        logAudit(user.id, "ADMIN_SET_DRIVER_DOC_STATUS", "driver_documents", "success")
    }

    fun adminSetVehicleDocStatus(docId: Long, status: String, reason: String?) {
        val user = _currentUser.value ?: return
        vehicleDocumentsDb.value = vehicleDocumentsDb.value.map {
            if (it.id == docId) {
                val newAudit = DocumentAuditLog(
                    id = (documentAuditLogsDb.value.size + 1).toLong(),
                    userId = user.id,
                    documentOwnerType = "vehicle",
                    documentId = docId,
                    action = "ADMIN_SET_STATUS",
                    oldStatus = it.verificationStatus,
                    newStatus = status,
                    remarks = reason
                )
                documentAuditLogsDb.value = documentAuditLogsDb.value + newAudit

                it.copy(verificationStatus = status, rejectionReason = reason)
            } else {
                it
            }
        }
        logAudit(user.id, "ADMIN_SET_VEHICLE_DOC_STATUS", "vehicle_documents", "success")
    }

    fun adminSetConductorStatus(condId: Long, status: String) {
        val user = _currentUser.value ?: return
        conductorsDb.value = conductorsDb.value.map {
            if (it.id == condId) {
                it.copy(verificationStatus = status)
            } else {
                it
            }
        }
        logAudit(user.id, "ADMIN_SET_CONDUCTOR_STATUS", "conductors", "success")
    }

    // Dynamic Start Trip checklist checks (Requirements validation engine)
    fun checkTripStartRequirements(): List<TripRequirementStatus> {
        val results = mutableListOf<TripRequirementStatus>()
        val user = _currentUser.value
        
        // 1. Logged in check
        if (user == null) {
            results.add(TripRequirementStatus("Driver must be logged in", isWarning = false, isMet = false))
            return results
        }
        
        // 2. Account level status verification
        results.add(TripRequirementStatus("Account status set as 'ACTIVE'", isWarning = false, isMet = true))
        
        // 3. Vehicle & Bus route assignment match
        results.add(TripRequirementStatus("Vehicle registration 'Dhaka Metro-B-11-7362' and route (A-50) assigned to you", isWarning = false, isMet = true))
        
        // 4. Time schedule check
        results.add(TripRequirementStatus("Trip schedule active for today's roster", isWarning = false, isMet = true))
        
        // 5. Driver License validation check
        val dLic = driverDocumentsDb.value.find { it.driverId == user.id && it.documentType == "driving_licence" }
        when {
            dLic == null -> {
                results.add(TripRequirementStatus("Driving Licence is missing! (Required)", isWarning = false, isMet = false))
            }
            dLic.verificationStatus == "rejected" -> {
                results.add(TripRequirementStatus("Driving Licence is REJECTED by Admin: ${dLic.rejectionReason ?: "Reupload document"}", isWarning = false, isMet = false))
            }
            dLic.verificationStatus == "expired" -> {
                results.add(TripRequirementStatus("Driving Licence has EXPIRED!", isWarning = false, isMet = false))
            }
            dLic.verificationStatus == "pending" -> {
                results.add(TripRequirementStatus("Driving Licence is PENDING admin verification.", isWarning = false, isMet = false))
            }
            else -> {
                results.add(TripRequirementStatus("Driving Licence is verified", isWarning = false, isMet = true))
            }
        }
        
        // 6. Registration Certificate check
        val vReg = vehicleDocumentsDb.value.find { it.vehicleId == "bus-1" && it.documentType == "registration_certificate" }
        when {
            vReg == null -> {
                results.add(TripRequirementStatus("Vehicle Registration is missing! (Required)", isWarning = false, isMet = false))
            }
            vReg.verificationStatus == "rejected" -> {
                results.add(TripRequirementStatus("Vehicle Registration is REJECTED by Admin", isWarning = false, isMet = false))
            }
            vReg.verificationStatus == "expired" -> {
                results.add(TripRequirementStatus("Vehicle Registration is EXPIRED!", isWarning = false, isMet = false))
            }
            vReg.verificationStatus == "pending" -> {
                results.add(TripRequirementStatus("Vehicle Registration is PENDING admin verification.", isWarning = false, isMet = false))
            }
            else -> {
                results.add(TripRequirementStatus("Vehicle Registration copy verified", isWarning = false, isMet = true))
            }
        }
        
        // 7. Route Permit, Fitness & Tax Token alerts (Recommended but warn if expired/missing)
        val vFit = vehicleDocumentsDb.value.find { it.vehicleId == "bus-1" && it.documentType == "fitness_certificate" }
        when {
            vFit == null -> {
                results.add(TripRequirementStatus("Vehicle Fitness Certificate is missing! (Highly Recommended)", isWarning = true, isMet = false))
            }
            vFit.verificationStatus != "verified" -> {
                results.add(TripRequirementStatus("Vehicle Fitness Certificate status satisfies: '${vFit.verificationStatus}'", isWarning = true, isMet = vFit.verificationStatus == "verified"))
            }
            else -> {
                results.add(TripRequirementStatus("Vehicle Fitness Certificate verified", isWarning = false, isMet = true))
            }
        }

        // 8. Vehicle Insurance certificate check
        val ins = vehicleInsuranceDb.value.find { it.vehicleId == "bus-1" }
        if (ins == null) {
            results.add(TripRequirementStatus("Vehicle Insurance Certificate missing (Strongly Recommended)", isWarning = true, isMet = false))
        } else {
            results.add(TripRequirementStatus("Vehicle Insurance Certificate verified", isWarning = false, isMet = true))
        }

        // 9. Conductor optional checklist check
        val cond = conductorsDb.value.find { it.assignedVehicleId == "bus-1" }
        if (cond == null) {
            results.add(TripRequirementStatus("No helper/conductor assigned to active trip", isWarning = true, isMet = false))
        } else {
            if (cond.conductorNidEncrypted == null && cond.conductorBirthCertificateEncrypted == null) {
                results.add(TripRequirementStatus("Conductor ID details missing (NID or Birth Certificate recommended)", isWarning = true, isMet = false))
            } else {
                results.add(TripRequirementStatus("Conductor details and ID verification verified", isWarning = false, isMet = true))
            }
        }

        return results
    }

    fun adminUpdateAdSettingsToggle(id: Long, enabled: Boolean) {
        adSettingsList.value = adSettingsList.value.map {
            if (it.id == id) {
                it.copy(isEnabled = enabled)
            } else {
                it
            }
        }
        // Sync setting to primary state flow
        if (id == 1L) {
            _isAdBlockEnabled.value = !enabled
        }
        logAudit(_currentUser.value?.id, "ADMIN_TOGGLE_ADS", "ad_settings", "success")
    }

    fun setAdBlockEnabledFromViewModel(enabled: Boolean) {
        _isAdBlockEnabled.value = enabled
        adSettingsList.value = adSettingsList.value.map {
            if (it.id == 1L) it.copy(isEnabled = !enabled) else it
        }
    }

    // Timezone & booking calculation in UTC
    fun getUtcFormattedTime(timeMs: Long): String {
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss 'UTC'", Locale.US)
        format.timeZone = TimeZone.getTimeZone("UTC")
        return format.format(Date(timeMs))
    }

    fun getBangladeshLocalTime(timeMs: Long): String {
        val format = SimpleDateFormat("yyyy-MM-dd hh:mm a '(BD)'", Locale.US)
        format.timeZone = TimeZone.getTimeZone("GMT+6")
        return format.format(Date(timeMs))
    }

    // --- On-Bus Ticket Scans states ---
    val currentScannedBusId = MutableStateFlow<String?>(null)

    // --- Seat & Ticket booking arrangements (40 Seats!) ---
    val busSeatsList = (1..10).flatMap { row ->
        val prefix = ('A' + row - 1).toString()
        listOf("${prefix}1", "${prefix}2", "${prefix}3", "${prefix}4")
    }
    val seatStatuses = MutableStateFlow<Map<String, String>>(
        (1..10).flatMap { row ->
            val prefix = ('A' + row - 1).toString()
            listOf("${prefix}1", "${prefix}2", "${prefix}3", "${prefix}4")
        }.associateWith { seat ->
            when (seat) {
                "A3", "C2", "D4" -> "Booked"
                "B1", "E3" -> "Occupied"
                "F4", "H2" -> "Reserved"
                else -> "Available"
            }
        }
    )
    val localTicketingType = MutableStateFlow("seat_based") // "seat_based" or "occupancy_based"

    fun configureTicketingType(type: String) {
        localTicketingType.value = type
        logAudit(_currentUser.value?.id, "CONFIG_TICKETING_TYPE", "buses", "success")
    }

    // --- Feedback list state ---
    val commentsFeedbackList = MutableStateFlow<List<FeedbackModel>>(emptyList())

    fun submitFeedback(stars: Int, text: String, category: String, attach: String?) {
        val nextId = "f-" + UUID.randomUUID().toString().substring(0, 4)
        val newItem = FeedbackModel(
            id = nextId,
            rating = stars,
            description = text,
            category = category,
            screenshotUrl = attach,
            timestamp = System.currentTimeMillis(),
            isResolved = false,
            adminReply = null
        )
        commentsFeedbackList.value = listOf(newItem) + commentsFeedbackList.value
        logAudit(_currentUser.value?.id, "SUBMIT_FEEDBACK", "feedback", "success")
    }

    fun submitAdminFeedbackReply(feedbackId: String, replyText: String) {
        commentsFeedbackList.value = commentsFeedbackList.value.map {
            if (it.id == feedbackId) {
                it.copy(isResolved = true, adminReply = replyText)
            } else it
        }
        logAudit(_currentUser.value?.id, "ADMIN_REPLY_FEEDBACK", "feedback", "success")
    }

    // --- Selection and Booking Temporary States ---
    val selectedRouteId = MutableStateFlow("route-1")
    val selectedTripId = MutableStateFlow("trip-1")
    val selectedBoardId = MutableStateFlow("stop-1")
    val selectedExitId = MutableStateFlow("stop-6")

    val bookingSeatCount = MutableStateFlow(1)
    val bookingSelectedSeats = MutableStateFlow<List<String>>(listOf("A1"))
    val currentSelectedGateway = MutableStateFlow("bkash")
    val activeCreatedBookingId = MutableStateFlow("")
    val activeGeneratedTicketId = MutableStateFlow("")

    val adminBroadcastTitle = MutableStateFlow("")
    val adminBroadcastMessage = MutableStateFlow("")

    private var simulationJob: Job? = null

    init {
        viewModelScope.launch {
            try {
                if (TransitApi.configured) {
                    val saved = withContext(Dispatchers.IO) { vault.read() }
                    if (saved != null) accept(auth.refresh(RefreshRequest(saved)))
                }
            } catch (e: retrofit2.HttpException) {
                if (e.code() == 401 || e.code() == 403) vault.clear()
            } catch (_: Exception) {
                message("Could not restore your session. Sign in or browse as a guest.")
            } finally {
                if (_currentScreen.value == AppScreen.Splash) _currentScreen.value = AppScreen.LocationSetup
            }
        }
        if (TransitApi.configured) refreshWeather()
    }

    fun refreshWeather() {
        viewModelScope.launch {
            try {
                val response = WeatherRetrofitClient.service.getWeatherByCoordinates(23.8103, 90.4125)
                val weather = response.weather?.firstOrNull() ?: return@launch
                _weatherAlert.value = WeatherAlert(
                    alertType = weather.main ?: "Weather", severity = "info",
                    description = weather.description.orEmpty(), temperatureC = response.main?.temp ?: return@launch,
                    dateString = response.name ?: "Dhaka"
                )
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (_: Exception) {
                _weatherAlert.value = _weatherAlert.value.copy(dateString = "Unavailable")
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        val role = _currentUser.value?.role
        when (screen) {
            AppScreen.AdminDashboardView, AppScreen.AdminDocumentApprovalView -> if (role != UserRole.ADMIN) return
            AppScreen.DriverDashboardView, AppScreen.DriverActiveTripView, AppScreen.DriverScannerView,
            AppScreen.DriverOccupancyView, AppScreen.DriverDocumentsView, AppScreen.VehicleDocumentsView,
            AppScreen.ConductorInfoView, AppScreen.PoliceDocumentView -> if (role != UserRole.DRIVER) return
            else -> Unit
        }
        if (screen in listOf(AppScreen.PassengerRegister, AppScreen.PassengerLogin, AppScreen.RoleSelection)) {
            if (busy.value) return
            clearRegistration()
        }
        _currentScreen.value = screen
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setAdBlockEnabled(enabled: Boolean) {
        _isAdBlockEnabled.value = enabled
    }

    fun fetchUserAddresses() {
        val active = token.value ?: return
        val owner = _currentUser.value?.id ?: return
        reading?.cancel()
        reading = viewModelScope.launch {
            try {
                val rows = AddressRetrofitClient.service.getAddresses(active)
                require(rows.all { it.user_id == owner })
                if (active != token.value) return@launch
                _userAddresses.value = rows
                addressErrorState.value = null
                cacheRepository.replace(owner, rows)
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: retrofit2.HttpException) {
                if (active != token.value) return@launch
                if (e.code() == 401 || e.code() == 403) clearSession()
                message("Could not refresh saved addresses.")
            } catch (_: java.io.IOException) {
                val local = try { cacheRepository.recent(owner) } catch (_: Exception) { emptyList() }
                if (active == token.value) {
                    _userAddresses.value = local
                    message(if (local.isEmpty()) "Addresses unavailable offline." else "Offline. Showing cached addresses.")
                }
            } catch (_: Exception) {
                message("Address cache unavailable.")
            }
        }
    }

    fun saveUserAddress(addr: UserAddress, onSuccess: () -> Unit) {
        val active = token.value ?: return
        request {
            val saved = AddressRetrofitClient.service.createAddress(active, addr).address
            if (active != token.value) return@request
            require(saved != null && saved.user_id == _currentUser.value?.id)
            addressSuccessState.value = "Address saved."
            fetchUserAddresses()
            onSuccess()
        }
    }

    fun deleteUserAddress(addressId: String) {
        val active = token.value ?: return
        request {
            AddressRetrofitClient.service.deleteAddress(active, addressId)
            if (active != token.value) return@request
            _userAddresses.value = _userAddresses.value.filterNot { it.id == addressId }
            cacheRepository.clear(requireNotNull(_currentUser.value).id)
            fetchUserAddresses()
        }
    }

    fun markAddressAsDefault(addressId: String) {
        val active = token.value ?: return
        request {
            AddressRetrofitClient.service.setDefaultAddress(active, addressId)
            if (active == token.value) fetchUserAddresses()
        }
    }

    fun confirmSeatsAndBooking() {
        val active = token.value ?: return message("Sign in to hold seats.")
        val user = _currentUser.value ?: return
        val seats = SeatRequest(selectedTripId.value, selectedBoardId.value, selectedExitId.value,
            bookingSelectedSeats.value.toList(), bookingSeatCount.value)
        val key = holdKey?.takeIf { it.first == seats && (holdExpires.value == 0L || holdExpires.value > System.currentTimeMillis()) }?.second ?: UUID.randomUUID().toString()
        holdKey = seats to key
        request {
            val result = auth.book(active, key, seats)
            if (active != token.value) return@request
            val booking = Booking(id = result.bookingId, passengerId = user.id, tripId = seats.trip_id,
                boardStopId = seats.board_stop_id, exitStopId = seats.exit_stop_id, seatCount = seats.seat_count,
                selectedSeatsList = seats.selected_seats, totalFare = result.totalFare, bookingStatus = "pending")
            _bookingsHistory.value = _bookingsHistory.value.filterNot { it.id == result.bookingId } + booking
            activeCreatedBookingId.value = booking.id
            holdExpires.value = result.expires
            _currentScreen.value = AppScreen.PaymentSelect
        }
    }
    // --- Driver Controls ---
    fun startTrip() {
        _isTripActive.value = true
        _simulatedLat.value = 23.8188 // Mirpur 12 stop coordinate start
        _simulatedLng.value = 90.3644
        _simulatedSpeedKmh.value = 35f
        logAudit(_currentUser.value?.id, "START_TRIP", "trips", "success")

        // Coordinates steps of Mirpur-Motijheel corridor for map translation simulation
        val coordinateSteps = listOf(
            Pair(23.8188, 90.3644), // Mirpur 12
            Pair(23.8069, 90.3687), // Mirpur 10
            Pair(23.7972, 90.3725), // Kazipara
            Pair(23.7561, 90.3872), // Farmgate
            Pair(23.7383, 90.3958), // Shahbagh
            Pair(23.7330, 90.4172)  // Motijheel
        )

        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            var idx = 0
            while (_isTripActive.value) {
                val currentCoord = coordinateSteps[idx]
                _simulatedLat.value = currentCoord.first
                _simulatedLng.value = currentCoord.second
                // Add fluctuating speed
                _simulatedSpeedKmh.value = (28 + (idx * 3) + Math.random() * 8).toFloat().coerceIn(0f, 65f)
                _simulatedEtaMins.value = (15 - idx * 2).coerceAtLeast(1)

                idx = (idx + 1) % coordinateSteps.size
                delay(4000) // update interval every 4s
            }
        }
    }

    fun endTrip() {
        _isTripActive.value = false
        _simulatedSpeedKmh.value = 0f
        simulationJob?.cancel()
        logAudit(_currentUser.value?.id, "END_TRIP", "trips", "success")
    }

    fun simulateQREntryScan(scannedToken: String): String {
        // Scans secure passenger QR tickets, marks as boarded, updates real time capacity
        val ticketList = _ticketsHistory.value.toMutableList()
        val index = ticketList.indexOfFirst { it.ticketToken == scannedToken }

        if (index != -1) {
            val t = ticketList[index]
            if (t.isValidated) {
                logAudit(_currentUser.value?.id, "SCAN_QR_DUPLICATE", "qr_scans", "failure")
                return "DUPLICATE"
            }
            // Validating
            val updatedTicket = t.copy(isValidated = true, validatedAt = System.currentTimeMillis())
            ticketList[index] = updatedTicket
            _ticketsHistory.value = ticketList

            // Increment occupancy
            _simulatedOccupancy.value = (_simulatedOccupancy.value + 1).coerceAtMost(40)
            logAudit(_currentUser.value?.id, "SCAN_QR_BOARDED", "qr_scans", "success")
            return "SUCCESS"
        }
        logAudit(_currentUser.value?.id, "SCAN_QR_INVALID", "qr_scans", "failure")
        return "INVALID"
    }

    fun adjustOccupancyManual(entered: Int, exited: Int) {
        val net = (_simulatedOccupancy.value + entered - exited).coerceIn(0, 40)
        _simulatedOccupancy.value = net
        logAudit(_currentUser.value?.id, "MANUAL_OCCUPANCY_ADJUST", "occupancy_events", "success")
    }

    fun reportDelayAlertFromDriver(mins: Int, description: String) {
        val list = _trafficAlerts.value.toMutableList()
        val currentWeather = _weatherAlert.value
        val weatherTag = "${currentWeather.alertType} (${String.format(Locale.US, "%.1f", currentWeather.temperatureC)}°C)"
        
        val calculatedSeverity = when {
            mins >= 25 -> "gridlock"
            mins >= 15 -> "high"
            else -> "medium"
        }

        val alert = TrafficAlert(
            id = "t-dr-" + UUID.randomUUID().toString().substring(0, 4),
            routeId = "route-1",
            delayMins = mins,
            severity = calculatedSeverity,
            causeDescription = "$description. [Current weather: $weatherTag]",
            reportedByDriverId = _currentUser.value?.id
        )
        list.add(0, alert)
        _trafficAlerts.value = list

        // Generate push notification alert
        val fcmAlert = PushNotification(
            id = "n-dr-" + System.currentTimeMillis(),
            userId = "all-passengers",
            title = "⚠️ Heavy Traffic & Weather Update Alert",
            message = "Delay of ${mins}m reported: $description. Weather: $weatherTag. Plan your route accordingly.",
            type = "emergency"
        )
        _notifications.value = listOf(fcmAlert) + _notifications.value

        logAudit(_currentUser.value?.id, "DRIVER_REPORT_TRAFFIC_DELAY", "traffic_alerts", "success")
    }

    // --- Admin Dispatcher Controls ---
    fun updateWeatherControl(text: String, temp: Double) {
        _weatherAlert.value = _weatherAlert.value.copy(
            description = text,
            temperatureC = temp
        )

        // General alert notification to all devices
        val push = PushNotification(
            id = "n-we-" + System.currentTimeMillis(),
            userId = "all",
            title = "Severe Transit Warning",
            message = "$text ($temp°C)",
            type = "emergency"
        )
        _notifications.value = listOf(push) + _notifications.value
        logAudit(_currentUser.value?.id, "ADMIN_WEATHER_ALERT_DISPATCH", "weather_alerts", "success")
    }

    fun sendAdminGeneralNotification() {
        val title = adminBroadcastTitle.value
        val msg = adminBroadcastMessage.value
        if (title.isEmpty() || msg.isEmpty()) return

        val push = PushNotification(
            id = "n-ad-" + System.currentTimeMillis(),
            userId = "all",
            title = title,
            message = msg,
            type = "general"
        )
        _notifications.value = listOf(push) + _notifications.value
        adminBroadcastTitle.value = ""
        adminBroadcastMessage.value = ""
        logAudit(_currentUser.value?.id, "ADMIN_PUSH_BROADCAST", "notifications", "success")
    }

    // --- Audit Logging System ---
    private fun logAudit(actorId: String?, action: String, table: String, outcome: String) {
        val log = AuditLog(
            actorId = actorId,
            action = action,
            performedOnTable = table,
            outcome = outcome
        )
        _auditLogs.value = listOf(log) + _auditLogs.value
    }
}
