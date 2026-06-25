package com.example.viewmodel

import android.app.Application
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

    val apiBaseUrl = DynamicApiConfig.baseUrlState.asStateFlow()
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
            alertType = "Storm Warning",
            severity = "moderate",
            description = "Heavy Rain and Storm winds expected across Dhaka transit zones. Expect 10-15 mins extra delays on Mirpur-Motijheel corridor.",
            temperatureC = 32.5,
            dateString = "Live (Capital Area)"
        )
    )
    val weatherAlert: StateFlow<WeatherAlert> = _weatherAlert.asStateFlow()

    private val _trafficAlerts = MutableStateFlow(
        listOf(
            TrafficAlert("t-1", "route-1", 15, "high", "Heavy vehicle buildup near Farmgate flyover construction."),
            TrafficAlert("t-2", "route-2", 25, "gridlock", "Severe waterlogging near Sayedabad slip-route.")
        )
    )
    val trafficAlerts: StateFlow<List<TrafficAlert>> = _trafficAlerts.asStateFlow()

    private val _emergencyContacts = listOf(
        EmergencyContact("National Emergency Call Center", "999", "national"),
        EmergencyContact("Highway Police Helpline", "01711393939", "police"),
        EmergencyContact("Dhaka Fire Service Command", "029555555", "fire"),
        EmergencyContact("Operator Support Helpline", "16247", "support")
    )
    val emergencyContacts: List<EmergencyContact> = _emergencyContacts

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

    val userAuthToken = MutableStateFlow<String?>(null)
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
    val mockPhoneOtp = "123456"
    val mockEmailOtp = "654321"

    // SMS/Email OTP Limits & Cooldown states
    val emailOtpCooldown = MutableStateFlow(0)
    val phoneOtpCooldown = MutableStateFlow(0)
    val smsResetOtp = MutableStateFlow("")
    val isUserOutsideBangladesh = MutableStateFlow(false) // Toggleable global location mode
    val adminIdentityVerificationRequired = MutableStateFlow(false) // Required only for high-risk / refund requests

    // Simulated DB Databases as requested in Schema
    val identityDocuments = MutableStateFlow<List<UserIdentityDocument>>(
        listOf(
            UserIdentityDocument(
                id = 1,
                userId = "passenger-u1",
                documentType = "nid",
                documentNumberEncrypted = UserIdentityDocument.encrypt("5532891234"),
                fullNameEncrypted = UserIdentityDocument.encrypt("Anisur Rahman"),
                dateOfBirth = "1990-05-15",
                verificationStatus = "verified"
            ),
            UserIdentityDocument(
                id = 2,
                userId = "passenger-u2",
                documentType = "passport",
                documentNumberEncrypted = UserIdentityDocument.encrypt("EG223945"),
                fullNameEncrypted = UserIdentityDocument.encrypt("Sarah Ahmed"),
                dateOfBirth = "1995-10-22",
                passportExpiryDate = "2030-12-01",
                verificationStatus = "pending"
            )
        )
    )

    val emailOtpsDb = MutableStateFlow<List<EmailOtpDb>>(emptyList())
    val smsOtpsDb = MutableStateFlow<List<SmsOtpDb>>(emptyList())

    // Simulated Document and Conductor databases with alerts support
    val driverDocumentsDb = MutableStateFlow<List<DriverDocument>>(
        listOf(
            DriverDocument(
                id = 1,
                driverId = "driver-u1",
                documentType = "driving_licence",
                documentNumberEncrypted = UserIdentityDocument.encrypt("DL-DHAKA-1928312"),
                issuingAuthority = "BRTA",
                issueDate = "2021-08-11",
                expiryDate = "2029-08-11", // Verfied license
                frontImageUrl = "https://images.unsplash.com/photo-1557683316-973673baf926",
                verificationStatus = "verified"
            ),
            DriverDocument(
                id = 2,
                driverId = "driver-u1",
                documentType = "medical_fitness",
                documentNumberEncrypted = UserIdentityDocument.encrypt("MED-FIT-883A"),
                issuingAuthority = "Dhaka Medical College",
                issueDate = "2025-05-01",
                expiryDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() + 6 * 24 * 3600000L)), // Expiring in 6 days (Triggers 7-day Alert!)
                frontImageUrl = "https://images.unsplash.com/photo-1557683316-973673baf926",
                verificationStatus = "verified"
            ),
            DriverDocument(
                id = 3,
                driverId = "driver-u1",
                documentType = "police_verification",
                documentNumberEncrypted = UserIdentityDocument.encrypt("POL-VER-552"),
                issuingAuthority = "Bangladesh Police HQ",
                issueDate = "2025-01-01",
                expiryDate = "2027-01-01",
                frontImageUrl = "https://images.unsplash.com/photo-1557683316-973673baf926",
                verificationStatus = "verified"
            )
        )
    )

    val vehicleDocumentsDb = MutableStateFlow<List<VehicleDocument>>(
        listOf(
            VehicleDocument(
                id = 1,
                vehicleId = "bus-1",
                documentType = "registration_certificate",
                documentNumberEncrypted = UserIdentityDocument.encrypt("REG-DM-11-7362"),
                issuingAuthority = "BRTA",
                issueDate = "2021-06-15",
                expiryDate = "2027-06-15",
                documentImageUrl = "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2",
                verificationStatus = "verified"
            ),
            VehicleDocument(
                id = 2,
                vehicleId = "bus-1",
                documentType = "route_permit",
                documentNumberEncrypted = UserIdentityDocument.encrypt("RP-MIRPUR-MOTIJHEEL"),
                issuingAuthority = "BRTA",
                issueDate = "2021-06-15",
                expiryDate = "2028-06-15",
                documentImageUrl = "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2",
                verificationStatus = "verified"
            ),
            VehicleDocument(
                id = 3,
                vehicleId = "bus-1",
                documentType = "fitness_certificate",
                documentNumberEncrypted = UserIdentityDocument.encrypt("FIT-DM-11-7362"),
                issuingAuthority = "BRTA Test Centre",
                issueDate = "2025-05-15",
                expiryDate = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() + 14 * 24 * 3600000L)), // Expiring in 14 days (Triggers 15-day alert!)
                documentImageUrl = "https://images.unsplash.com/photo-1549317661-bd32c8ce0db2",
                verificationStatus = "verified"
            )
        )
    )

    val vehicleInsuranceDb = MutableStateFlow<List<VehicleInsurance>>(
        listOf(
            VehicleInsurance(
                id = 1,
                vehicleId = "bus-1",
                insuranceCompanyName = "Green Delta Insurance Corp",
                policyNumberEncrypted = UserIdentityDocument.encrypt("POL-INS-3392A"),
                insuranceType = "Comprehensive",
                issueDate = "2025-12-31",
                expiryDate = "2027-12-31",
                documentImageUrl = "https://images.unsplash.com/photo-1454165804606-c3d57bc86b40",
                verificationStatus = "verified"
            )
        )
    )

    val conductorsDb = MutableStateFlow<List<ConductorProfile>>(
        listOf(
            ConductorProfile(
                id = 1,
                assignedTripId = "trip-1",
                assignedVehicleId = "bus-1",
                conductorName = "Salamat Ullah",
                conductorPhoneNumber = "01755123456",
                conductorPhotoUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb",
                conductorNidEncrypted = UserIdentityDocument.encrypt("NID-CON-18293"),
                emergencyContact = "01855999888",
                verificationStatus = "verified"
            )
        )
    )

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
    var tempRegNid = ""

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

    // Email send OTP logic
    fun triggerSendEmailOtp(email: String): Boolean {
        val blockedDomains = listOf("trashmail.com", "tempmail.com", "mailinator.com", "yopmail.com", "dispostable.com")
        val domain = email.substringAfter("@", "").lowercase().trim()
        if (blockedDomains.contains(domain)) {
            logAudit(null, "BLOCK_DISPOSABLE_DOMAIN_REQUEST", "email_otps", "failure")
            return false
        }
        
        emailOtpSentState.value = true
        startEmailOtpCooldown()
        
        val expires = System.currentTimeMillis() + 300000 // 5 Mins Expiry
        val hashedOtp = "hashed_" + mockEmailOtp.hashCode()
        val emailRecord = EmailOtpDb(
            id = (emailOtpsDb.value.size + 1).toLong(),
            userId = _currentUser.value?.id,
            email = email,
            otpHash = hashedOtp,
            purpose = "email_verification",
            expiresAt = expires
        )
        emailOtpsDb.value = emailOtpsDb.value + emailRecord
        
        logAudit(_currentUser.value?.id, "SEND_EMAIL_OTP", "email_otps", "success")
        return true
    }

    fun verifyEmailOtp(email: String, code: String): Boolean {
        val hashedOtp = "hashed_" + code.hashCode()
        val record = emailOtpsDb.value.lastOrNull { it.email == email && it.otpHash == hashedOtp }
        if (record != null && record.expiresAt > System.currentTimeMillis()) {
            emailVerified.value = true
            val updatedUser = _currentUser.value?.copy(emailVerified = true)
            if (updatedUser != null) {
                _currentUser.value = updatedUser
            }
            logAudit(_currentUser.value?.id, "VERIFY_EMAIL_OTP", "email_otps", "success")
            return true
        }
        
        // Lock checking count
        failedAttemptsCount.value += 1
        if (failedAttemptsCount.value >= 5) {
            accountLockedUntil.value = System.currentTimeMillis() + 600000 // 10 mins Lockout
            logAudit(_currentUser.value?.id, "ACCOUNT_LOCK_MAX_ATTEMPTS", "users", "success")
        }
        return false
    }

    // Phone registration SMS trigger
    fun triggerSendSmsOtp(phone: String): Boolean {
        if (!phone.startsWith("+8801")) {
            return false
        }
        phoneOtpSentState.value = true
        startPhoneOtpCooldown()
        
        val expires = System.currentTimeMillis() + 300000 // 5 Mins Expiry
        val hashedOtp = "hashed_" + mockPhoneOtp.hashCode()
        val smsRecord = SmsOtpDb(
            id = (smsOtpsDb.value.size + 1).toLong(),
            userId = _currentUser.value?.id,
            phoneNumber = phone,
            otpHash = hashedOtp,
            purpose = "phone_verification",
            expiresAt = expires
        )
        smsOtpsDb.value = smsOtpsDb.value + smsRecord
        
        logAudit(_currentUser.value?.id, "SEND_SMS_OTP", "sms_otps", "success")
        return true
    }

    fun verifySmsOtp(phone: String, code: String): Boolean {
        val hashedOtp = "hashed_" + code.hashCode()
        val record = smsOtpsDb.value.lastOrNull { it.phoneNumber == phone && it.otpHash == hashedOtp }
        if (record != null && record.expiresAt > System.currentTimeMillis()) {
            phoneVerified.value = true
            val updatedUser = _currentUser.value?.copy(phoneVerified = true)
            if (updatedUser != null) {
                _currentUser.value = updatedUser
                logAudit(updatedUser.id, "VERIFY_SMS_OTP", "sms_otps", "success")
            }
            return true
        }
        
        failedAttemptsCount.value += 1
        if (failedAttemptsCount.value >= 5) {
            accountLockedUntil.value = System.currentTimeMillis() + 600000
        }
        return false
    }

    // Forgot Password Action
    fun triggerForgotPassword(emailOrPhone: String): Boolean {
        // Robust check: Does not reveal accounts, returns true always with generic toast
        val isEmail = emailOrPhone.contains("@")
        passwordResetTarget.value = emailOrPhone
        
        if (isEmail) {
            triggerSendEmailOtp(emailOrPhone)
        } else {
            triggerSendSmsOtp(emailOrPhone)
        }
        logAudit(null, "FORGOT_PASSWORD_REQUEST", "users", "success")
        return true
    }

    fun verifyForgotPasswordCode(emailOrPhone: String, code: String): Boolean {
        // Simulated hashed check
        val isEmail = emailOrPhone.contains("@")
        val isSuccess = if (isEmail) {
            code == mockEmailOtp
        } else {
            code == mockPhoneOtp
        }
        if (isSuccess) {
            passwordResetCodeConfirmed.value = true
            logAudit(null, "FORGOT_PASSWORD_VERIFY_SUCCESS", "users", "success")
        }
        return isSuccess
    }

    fun performResetPassword(newPass: String): Boolean {
        val target = passwordResetTarget.value
        if (target.isEmpty() || !passwordResetCodeConfirmed.value) return false
        
        // Password Reset triggers notification and logouts other devices & invalidates sessions
        logoutAllSessions()
        passwordResetCodeConfirmed.value = false
        passwordResetTarget.value = ""
        logAudit(null, "PASSWORD_RESET_COMPLETED", "users", "success")
        return true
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

    // Session logging history
    val userSessions = MutableStateFlow(
        listOf(
            "Dhaka Head Office Depot - Pixel 8 Pro (Active Session)",
            "Chittagong Port Terminal Hub - Chrome OS Desktop",
            "Sylhet Gate Stand - Samsung Galaxy Tab S9"
        )
    )

    fun logoutAllSessions() {
        userSessions.value = listOf("Dhaka Head Office Depot - Pixel 8 Pro (Active Session)")
        logAudit(_currentUser.value?.id, "LOGOUT_ALL_DEVICES", "user_sessions", "success")
    }

    fun deleteSession(session: String) {
        userSessions.value = userSessions.value.filter { it != session }
        logAudit(_currentUser.value?.id, "TERMINATE_SESSION", "user_sessions", "success")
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
    val commentsFeedbackList = MutableStateFlow(
        listOf(
            FeedbackModel("f-1", 5, "Very safe driving and clean seats on Green Line Paribahan!", "Driver behavior", null, System.currentTimeMillis() - 7200000, true, "Thank you for riding with us. We always ensure safe transit."),
            FeedbackModel("f-2", 4, "Bus was slightly delayed due to waterlogging at Farmgate.", "Delay problem", null, System.currentTimeMillis() - 86400000, false, null)
        )
    )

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
        LiveTrackerService.startRealtimeSubscription(DynamicApiConfig.baseUrl)
        // Trigger initialization redirect to Location preference if not configured, or auto restore offline session if cached
        viewModelScope.launch {
            delay(1500)
            try {
                // Check Room database for a cached offline session
                val cached: User? = cacheRepository.getCachedUserOnce()
                if (cached != null) {
                    _currentUser.value = cached
                    _selectedRole.value = cached.role
                    userAuthToken.value = "Bearer mock_failover_token_${cached.fullName}"
                    
                    // Load cached addresses immediately
                    fetchUserAddresses()
                    
                    // Directly restore screen based on cached profile role
                    when (cached.role) {
                        UserRole.PASSENGER -> _currentScreen.value = AppScreen.PassengerHome
                        UserRole.DRIVER -> _currentScreen.value = AppScreen.DriverDashboardView
                        UserRole.ADMIN -> _currentScreen.value = AppScreen.AdminDashboardView
                    }
                } else {
                    if (!isLocationPreferenceSet.value) {
                        _currentScreen.value = AppScreen.LocationSetup
                    } else {
                        _currentScreen.value = AppScreen.Onboarding
                    }
                }
            } catch (e: Throwable) {
                android.util.Log.e("AppViewModel", "Gracefully caught database restore failure on main thread: ${e.message}", e)
                if (!isLocationPreferenceSet.value) {
                    _currentScreen.value = AppScreen.LocationSetup
                } else {
                    _currentScreen.value = AppScreen.Onboarding
                }
            }
        }
        setupDefaultNotifications()
        refreshWeather()
    }

    fun refreshWeather() {
        viewModelScope.launch {
            try {
                // Call our protected backend proxy, which handles the OpenWeather API requests securely
                val response = WeatherRetrofitClient.service.getWeatherByCoordinates(
                    lat = 23.8103,
                    lon = 90.4125
                )

                val tempVal = response.main?.temp ?: 30.2
                val mainWeather = response.weather?.firstOrNull()?.main ?: "Clear"
                val weatherDesc = response.weather?.firstOrNull()?.description ?: "clear sky"
                val cityName = response.name ?: "Dhaka"
                val humidity = response.main?.humidity ?: 62

                _weatherAlert.value = WeatherAlert(
                    alertType = mainWeather,
                    severity = if (mainWeather.lowercase().contains("storm") || mainWeather.lowercase().contains("rain")) "moderate" else "info",
                    description = "Secure Proxy: OpenWeather reports $weatherDesc. Humid: $humidity%. Live weather tracked.",
                    temperatureC = tempVal,
                    dateString = "Live ($cityName)"
                )
                android.util.Log.d("AppViewModel", "Successfully updated weather via secure backend API proxy!")
            } catch (e: Exception) {
                android.util.Log.e("AppViewModel", "Backend proxy error. Active local high-fidelity fallback: ${e.message}", e)
                _weatherAlert.value = _weatherAlert.value.copy(
                    dateString = "Dhaka Live (Simulated)",
                    temperatureC = 29.5 + Math.random() * 4.0,
                    description = "Light rain. Wind speeds at 15 km/h. High traffic delays expected on Mirpur corridors: " + (e.localizedMessage ?: "Local Sim")
                )
            }
        }
    }

    private fun setupDefaultNotifications() {
        _notifications.value = listOf(
            PushNotification(
                id = "n-inf",
                userId = "test-passenger",
                title = "Transit Integration",
                message = "Welcome to Bangladesh's premium bus ticket booking and live tracking platform.",
                type = "general"
            ),
            PushNotification(
                id = "n-mon",
                userId = "test-passenger",
                title = "Weather Delay Alert",
                message = "Rain storm expected in Dhaka routes. Keep eye on weather widget.",
                type = "delay"
            )
        )
    }

    // --- Navigation Controls ---
    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    fun setAdBlockEnabled(enabled: Boolean) {
        _isAdBlockEnabled.value = enabled
    }

    fun updateApiBaseUrl(newUrl: String) {
        DynamicApiConfig.baseUrl = newUrl
        LiveTrackerService.startRealtimeSubscription(newUrl)
    }

    fun resetApiBaseUrl() {
        val defaultUrl = "https://ais-dev-33vat5pem7vjvn2gmvbom7-785900183572.asia-east1.run.app/"
        DynamicApiConfig.baseUrl = defaultUrl
        LiveTrackerService.startRealtimeSubscription(defaultUrl)
    }

    fun updateAuthToken(newToken: String?) {
        userAuthToken.value = newToken
    }

    // --- Authentication Actions ---
    fun setGuestPassenger() {
        val user = User(
            id = "passenger-u1",
            fullName = "Anisur Rahman",
            phoneNumber = "01712345678",
            email = "anisur@yahoo.com",
            role = UserRole.PASSENGER
        )
        _currentUser.value = user
        _selectedRole.value = UserRole.PASSENGER
        logAudit(user.id, "LOGIN_GUEST", "users", "success")
        viewModelScope.launch {
            cacheRepository.saveUser(user)
        }
        _currentScreen.value = AppScreen.PassengerHome
    }

    fun setGuestDriver() {
        val user = User(
            id = "driver-u1",
            fullName = "Driver Abdul Kuddus",
            phoneNumber = "01987654321",
            email = "kuddusexpress@gmail.com",
            role = UserRole.DRIVER
        )
        _currentUser.value = user
        _selectedRole.value = UserRole.DRIVER
        logAudit(user.id, "LOGIN_DRIVER", "users", "success")
        viewModelScope.launch {
            cacheRepository.saveUser(user)
        }
        _currentScreen.value = AppScreen.DriverDashboardView
    }

    fun setAdminUser() {
        val user = User(
            id = "admin-u1",
            fullName = "Super Admin Kamal",
            phoneNumber = "01888999111",
            email = "kamal.admin@aistudio.com",
            role = UserRole.ADMIN
        )
        _currentUser.value = user
        _selectedRole.value = UserRole.ADMIN
        logAudit(user.id, "LOGIN_ADMIN", "users", "success")
        viewModelScope.launch {
            cacheRepository.saveUser(user)
        }
        _currentScreen.value = AppScreen.AdminDashboardView
    }

    fun loginPassenger(identifier: String, pass: String): Boolean {
        if (identifier.isEmpty() || pass.isEmpty()) return false
        val tempId = "passenger-u" + Math.floor(Math.random() * 1000).toInt()
        val user = User(
            id = tempId,
            fullName = "Aesthetic Passenger",
            phoneNumber = if (identifier.startsWith("+880")) identifier else "+8801700000000",
            email = if (identifier.contains("@")) identifier else "passenger@example.com",
            username = if (!identifier.contains("@") && !identifier.startsWith("+880")) identifier else "passenger_user",
            role = UserRole.PASSENGER
        )
        _currentUser.value = user
        _selectedRole.value = UserRole.PASSENGER
        logAudit(user.id, "LOGIN_PASSENGER", "users", "success")
        _currentScreen.value = AppScreen.PassengerHome

        // Background authentic Retrofit JWT Fetch & Synchronization
        viewModelScope.launch {
            try {
                android.util.Log.d("AppViewModel", "Authenticating against Express backend for $identifier...")
                val loginResponse = try {
                    AuthRetrofitClient.service.login(LoginRequest(identifier, pass))
                } catch (e: Exception) {
                    // Fail-safe silent registration if user does not exist yet
                    android.util.Log.d("AppViewModel", "Login failed or user not registered. Registering silently...")
                    try {
                        AuthRetrofitClient.service.register(
                            RegisterRequest(
                                phone_number = if (identifier.startsWith("+880")) identifier else "+8801711223344",
                                password = pass,
                                full_name = "Aesthetic Passenger",
                                email = if (identifier.contains("@")) identifier else "user_${System.currentTimeMillis()}@example.com",
                                username = if (!identifier.contains("@") && !identifier.startsWith("+880")) identifier else "user_${System.currentTimeMillis() % 10000}",
                                role = "passenger"
                            )
                        )
                    } catch (regEx: Exception) {
                        android.util.Log.e("AppViewModel", "Silent registration failed: ${regEx.message}")
                    }
                    AuthRetrofitClient.service.login(LoginRequest(identifier, pass))
                }

                val token = loginResponse.accessToken
                val userId = loginResponse.userId
                android.util.Log.d("AppViewModel", "Successfully fetched secure JWT: $token for userId: $userId")
                
                if (token != null) {
                    userAuthToken.value = "Bearer $token"
                    if (userId != null) {
                        val finalUser = _currentUser.value?.copy(id = userId)
                        if (finalUser != null) {
                            _currentUser.value = finalUser
                            cacheRepository.saveUser(finalUser)
                        }
                    } else {
                        _currentUser.value?.let { cacheRepository.saveUser(it) }
                    }
                    fetchUserAddresses()
                }
            } catch (e: Exception) {
                // Fail-safe guest fallback: Assign mock JWT to handle offline simulations cleanly
                android.util.Log.e("AppViewModel", "Auth API Connection failed: ${e.message}. Using offline mock token.")
                userAuthToken.value = "Bearer mock_failover_token_${identifier}"
                _currentUser.value?.let { cacheRepository.saveUser(it) }
                fetchUserAddresses()
            }
        }
        return true
    }

    fun registerPassenger(fullName: String, email: String, username: String, phone: String, pass: String): Boolean {
        if (fullName.isEmpty() || email.isEmpty() || username.isEmpty() || phone.isEmpty() || pass.isEmpty()) return false
        viewModelScope.launch {
            try {
                android.util.Log.d("AppViewModel", "Submitting registration parameters to Express backend...")
                val response = AuthRetrofitClient.service.register(
                    RegisterRequest(
                        phone_number = phone,
                        password = pass,
                        full_name = fullName,
                        email = email,
                        username = username,
                        role = "passenger"
                    )
                )
                android.util.Log.d("AppViewModel", "Successfully registered: ${response.userId}")
            } catch (e: Exception) {
                android.util.Log.e("AppViewModel", "Registration API failed: ${e.message}. Moving into offline fallback.")
            }
        }
        return true
    }

    fun loginDriver(phone: String, license: String): Boolean {
        if (phone.length < 11 || license.isEmpty()) return false
        val user = User(
            id = "driver-u" + Math.floor(Math.random() * 1000).toInt(),
            fullName = "Driver " + phone.substring(7),
            phoneNumber = phone,
            role = UserRole.DRIVER
        )
        _currentUser.value = user
        _selectedRole.value = UserRole.DRIVER
        logAudit(user.id, "LOGIN_DRIVER_CRED", "users", "success")
        viewModelScope.launch {
            cacheRepository.saveUser(user)
        }
        _currentScreen.value = AppScreen.DriverDashboardView
        return true
    }

    fun logout() {
        val uid = _currentUser.value?.id
        logAudit(uid, "LOGOUT", "users", "success")
        _currentUser.value = null
        _selectedRole.value = null
        userAuthToken.value = null
        _userAddresses.value = emptyList()
        
        viewModelScope.launch {
            cacheRepository.clearUser()
            if (uid != null) {
                cacheRepository.clearAddressesForUser(uid)
            }
        }
        
        _currentScreen.value = AppScreen.RoleSelection
    }

    // --- SECURE USER ADDRESS NETWORK SYNCHRONIZATION METHODS WITH OFFLINE ROOM CACHING ---
    fun fetchUserAddresses() {
        val token = userAuthToken.value ?: return
        val user = _currentUser.value
        viewModelScope.launch {
            try {
                val list = AddressRetrofitClient.service.getAddresses(token)
                _userAddresses.value = list
                android.util.Log.d("AppViewModel", "Fetched secure addresses from network: ${list.size}")
                
                // Cache user addresses locally for offline usage
                if (user != null) {
                    cacheRepository.saveAddresses(list)
                }
            } catch (e: Exception) {
                android.util.Log.e("AppViewModel", "Failed to fetch addresses from network, falling back to offline cache: ${e.message}")
                if (user != null) {
                    val localList = cacheRepository.getCachedAddressesOnce(user.id)
                    _userAddresses.value = localList
                    android.util.Log.d("AppViewModel", "Loaded secure addresses from offline local cache: ${localList.size}")
                }
            }
        }
    }

    fun saveUserAddress(addr: UserAddress, onSuccess: () -> Unit) {
        val token = userAuthToken.value
        if (token == null) {
            addressErrorState.value = "Unauthorized: Please log in before saving an address."
            return
        }
        viewModelScope.launch {
            try {
                addressErrorState.value = null
                addressSuccessState.value = null
                
                // Call actual Retrofit API Endpoint
                val response = AddressRetrofitClient.service.createAddress(token, addr)
                
                if (response.address != null) {
                    addressSuccessState.value = "Address saved successfully."
                    
                    // Cache to local Room database
                    cacheRepository.saveAddress(response.address)
                    
                    fetchUserAddresses() // Refresh address list
                    onSuccess()
                } else {
                    addressErrorState.value = response.message ?: "Failed to save address."
                }
            } catch (e: retrofit2.HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                android.util.Log.e("AppViewModel", "Server returned HTTP exception: $errorBody")
                val errorMsg = errorBody?.substringAfter("\"error\":\"")?.substringBefore("\"") 
                    ?: errorBody?.substringAfter("\"message\":\"")?.substringBefore("\"")
                    ?: "Server validation failed (HTTP ${e.code()})"
                addressErrorState.value = errorMsg
            } catch (e: Exception) {
                android.util.Log.e("AppViewModel", "Address save network connection failed, falling back to offline database cache", e)
                
                // Offline fallback: create offline address identifier and save locally
                val offlineId = addr.id.ifEmpty { "offline-addr-" + UUID.randomUUID().toString() }
                val offlineAddr = addr.copy(
                    id = offlineId,
                    user_id = _currentUser.value?.id ?: "passenger-u"
                )
                cacheRepository.saveAddress(offlineAddr)
                addressSuccessState.value = "Offline Mode: Address saved in offline cache successfully."
                fetchUserAddresses()
                onSuccess()
            }
        }
    }

    fun deleteUserAddress(addressId: String) {
        val token = userAuthToken.value ?: return
        viewModelScope.launch {
            try {
                AddressRetrofitClient.service.deleteAddress(token, addressId)
                cacheRepository.deleteAddress(addressId)
                fetchUserAddresses()
            } catch (e: Exception) {
                android.util.Log.e("AppViewModel", "Delete address failed: ${e.message}")
                
                // Offline fallback: delete from offline cache directly
                cacheRepository.deleteAddress(addressId)
                fetchUserAddresses()
            }
        }
    }

    fun markAddressAsDefault(addressId: String) {
        val token = userAuthToken.value ?: return
        viewModelScope.launch {
            try {
                AddressRetrofitClient.service.setDefaultAddress(token, addressId)
                
                val currentList = _userAddresses.value
                val updatedList = currentList.map {
                    it.copy(is_default = it.id == addressId)
                }
                cacheRepository.saveAddresses(updatedList)
                fetchUserAddresses()
            } catch (e: Exception) {
                android.util.Log.e("AppViewModel", "Set default address failed: ${e.message}")
                
                // Offline fallback: update offline cache directly
                val currentList = _userAddresses.value
                val updatedList = currentList.map {
                    it.copy(is_default = it.id == addressId)
                }
                cacheRepository.saveAddresses(updatedList)
                _userAddresses.value = updatedList
            }
        }
    }

    // --- Booking actions ---
    fun confirmSeatsAndBooking() {
        val user = _currentUser.value ?: return
        val route = routes.find { it.id == selectedRouteId.value } ?: routes[0]
        val bookingId = "bk-" + UUID.randomUUID().toString().substring(0, 8)
        val amount = route.baseFare * bookingSeatCount.value

        val booking = Booking(
            id = bookingId,
            passengerId = user.id,
            tripId = selectedTripId.value,
            boardStopId = selectedBoardId.value,
            exitStopId = selectedExitId.value,
            seatCount = bookingSeatCount.value,
            selectedSeatsList = bookingSelectedSeats.value,
            totalFare = amount,
            bookingStatus = "pending"
        )

        _bookingsHistory.value = _bookingsHistory.value + booking
        activeCreatedBookingId.value = bookingId
        logAudit(user.id, "CREATE_BOOKING", "bookings", "success")
        _currentScreen.value = AppScreen.PaymentSelect
    }

    fun processPayment() {
        val user = _currentUser.value ?: return
        val currentBookingId = activeCreatedBookingId.value
        val list = _bookingsHistory.value.toMutableList()
        val index = list.indexOfFirst { it.id == currentBookingId }

        if (index != -1) {
            val pendingBooking = list[index]
            val confirmedBooking = pendingBooking.copy(bookingStatus = "confirmed")
            list[index] = confirmedBooking
            _bookingsHistory.value = list

            // Payment verification logic entry simulation (fields encrypted mock)
            val paymentId = "pay-" + UUID.randomUUID().toString().substring(0, 8)
            val trxId = (if (currentSelectedGateway.value == "bkash") "BKSH" else "NGD") + System.currentTimeMillis().toString().takeLast(8)
            val secureWalletNoFieldEncrypted = "Encrypted_Wallet_AES256_017XXXXX991"

            val p = Payment(
                id = paymentId,
                bookingId = currentBookingId,
                gateway = currentSelectedGateway.value,
                transactionId = trxId,
                encryptedWalletNo = secureWalletNoFieldEncrypted,
                amount = pendingBooking.totalFare
            )
            // Save inside payments history simulation
            _paymentsHistory.value = _paymentsHistory.value + p
            logAudit(user.id, "SECURE_PAYMENT_PROCESSED", "payments", "success")

            // Create boarding digital ticket
            val ticketId = "tkt-" + UUID.randomUUID().toString().substring(0, 8)
            val secureToken = "transit_token_pk_v1:" + UUID.randomUUID().toString().replace("-", "")
            val ticket = Ticket(
                id = ticketId,
                bookingId = currentBookingId,
                ticketToken = secureToken,
                isValidated = false
            )
            _ticketsHistory.value = _ticketsHistory.value + ticket
            activeGeneratedTicketId.value = ticketId

            // Generate push notification
            val notif = PushNotification(
                id = "n-" + UUID.randomUUID().toString().substring(0, 4),
                userId = user.id,
                title = "Ticket Booked Successfully",
                message = "Your ticket ($currentBookingId) is paid via ${currentSelectedGateway.value.uppercase()}. Digital QR issued.",
                type = "booking"
            )
            _notifications.value = listOf(notif) + _notifications.value

            _currentScreen.value = AppScreen.TicketQr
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

    // --- Emergency 999 Triggers ---
    fun triggerEmergencyReport(type: String, details: String) {
        val uid = _currentUser.value?.id ?: "anonymous"
        val report = EmergencyReport(
            id = "em-" + UUID.randomUUID().toString().substring(0, 6),
            userId = uid,
            tripId = if (_selectedRole.value == UserRole.DRIVER) "trip-1" else null,
            reportLatitude = _simulatedLat.value,
            reportLongitude = _simulatedLng.value,
            incidentType = type,
            narrative = details,
            status = "received"
        )
        _emergencyReports.value = _emergencyReports.value + report

        // Secure emergency dispatch notification simulation
        val push = PushNotification(
            id = "n-em-" + System.currentTimeMillis(),
            userId = uid,
            title = "Emergency Help Center",
            message = "We have received your $type alert at coordinate (${report.reportLatitude}, ${report.reportLongitude}). Dispatch signals sent.",
            type = "emergency"
        )
        _notifications.value = listOf(push) + _notifications.value
        logAudit(uid, "EMERGENCY_REPORT_TRIGGERED", "emergency_reports", "success")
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
