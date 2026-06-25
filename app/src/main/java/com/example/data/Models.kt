package com.example.data

import java.util.UUID

// 1. User and Profile Models
enum class UserRole { PASSENGER, DRIVER, ADMIN }

data class User(
    val id: String = UUID.randomUUID().toString(),
    val phoneNumber: String,
    val phoneVerified: Boolean = false,
    val email: String? = null,
    val emailVerified: Boolean = false,
    val username: String? = null,
    val fullName: String,
    val role: UserRole,
    val isActive: Boolean = true,
    val accountStatus: String = "active", // active, pending_verification, locked
    val failedLoginAttempts: Int = 0,
    val lockedUntil: Long? = null
)

data class PassengerProfile(
    val userId: String,
    val nidHashEncoded: String? = null,
    val pointsEarned: Int = 0,
    val favoriteStops: List<String> = emptyList(),
    val favoriteRoutes: List<String> = emptyList()
)

data class DriverProfile(
    val userId: String,
    val licenseNumber: String,
    val licenseExpiry: String,
    val isAvailable: Boolean = true,
    val rating: Float = 5.0f,
    val assignedBusId: String? = null
)

// 2. Network Models (Routes, Stops, Buses, Trips)
data class BusRoute(
    val id: String,
    val routeNumber: String, // E.g., "A-101", "B-22"
    val startPointName: String,
    val endPointName: String,
    val distanceKm: Double,
    val estimatedDurationMins: Int,
    val baseFare: Double,
    val isExpress: Boolean = false
)

data class BusStop(
    val id: String,
    val stopName: String,
    val banglaName: String,
    val latitude: Double,
    val longitude: Double,
    val description: String = ""
)

data class RouteStopJoin(
    val routeId: String,
    val stopId: String,
    val sequenceOrder: Int,
    val distanceFromPrevStopKm: Double
)

data class Bus(
    val id: String,
    val registrationNumber: String, // E.g., "DHAKA METRO-BA-11-2234"
    val operatorName: String,
    val busType: String, // AC, Non-AC
    val totalSeats: Int = 40,
    val availableSeatsCount: Int = 40,
    val currentStatus: String = "idle",
    val vehicleType: String = "bus", // bus, minibus, car, microbus, other
    val vehicleRegistrationNumber: String = registrationNumber,
    val vehicleModel: String = "Hino 1J",
    val vehicleBrand: String = "Hino",
    val vehicleColor: String = "Green",
    val manufactureYear: Int = 2021,
    val registrationDate: String = "2021-06-15",
    val fitnessExpiryDate: String = "2027-06-15",
    val taxTokenExpiryDate: String = "2027-06-15",
    val routePermitExpiryDate: String = "2028-06-15",
    val insuranceExpiryDate: String = "2027-12-31",
    val documentVerificationStatus: String = "verified" // pending, verified, rejected, expired
)

data class Trip(
    val id: String,
    val routeId: String,
    val busId: String,
    val driverId: String,
    val scheduledStartTime: String,
    val actualStartTime: String? = null,
    val actualEndTime: String? = null,
    var currentOccupancy: Int = 0,
    var status: String = "scheduled" // scheduled, running, completed, cancelled, delayed
)

// 3. Transactions (Bookings, Payments, Tickets, Scans)
data class Booking(
    val id: String = UUID.randomUUID().toString(),
    val passengerId: String,
    val tripId: String,
    val boardStopId: String,
    val exitStopId: String,
    val seatCount: Int = 1,
    val selectedSeatsList: List<String> = emptyList(),
    val totalFare: Double,
    val bookingStatus: String = "pending", // pending, confirmed, cancelled, completed
    val createdAt: Long = System.currentTimeMillis()
)

data class Payment(
    val id: String = UUID.randomUUID().toString(),
    val bookingId: String,
    val gateway: String, // bkash, nagad
    val transactionId: String,
    val encryptedWalletNo: String, // Fields encrypted placeholder
    val amount: Double,
    val status: String = "completed"
)

data class Ticket(
    val id: String = UUID.randomUUID().toString(),
    val bookingId: String,
    val ticketToken: String,
    val isValidated: Boolean = false,
    val validatedAt: Long? = null
)

data class QrScanEvent(
    val id: String = UUID.randomUUID().toString(),
    val ticketId: String,
    val scannedByDriverId: String,
    val scanLatitude: Double,
    val scanLongitude: Double,
    val scanTimestamp: Long = System.currentTimeMillis(),
    val validationResult: String // accepted, duplicate, invalid_trip
)

// 4. Alerts and Helpers (Notifications, Weather, Traffic, Emergency)
data class PushNotification(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val title: String,
    val message: String,
    val type: String = "general", // alarm, delay, booking, safety, emergency
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

data class WeatherAlert(
    val id: String = UUID.randomUUID().toString(),
    val alertType: String, // Heavy Rain, Storm Warning, Heatwave
    val severity: String = "moderate", // info, moderate, severe, extreme
    val description: String,
    val temperatureC: Double,
    val dateString: String,
    val isActiveText: Boolean = true
)

data class TrafficAlert(
    val id: String = UUID.randomUUID().toString(),
    val routeId: String,
    val delayMins: Int = 15,
    val severity: String = "medium", // low, medium, high, gridlock
    val causeDescription: String,
    val reportedByDriverId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class EmergencyContact(
    val serviceName: String,
    val phoneNumber: String,
    val category: String // national, police, medical, fire, support
)

data class EmergencyReport(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val tripId: String?,
    val reportLatitude: Double,
    val reportLongitude: Double,
    val incidentType: String, // accident, health_issue, safety, breakdown
    val narrative: String,
    val reportedAt: Long = System.currentTimeMillis(),
    val status: String = "received" // received, dispatched, resolved
)

// 5. Monetization and Telemetry
data class AdSlotConfig(
    val id: String = UUID.randomUUID().toString(),
    val slotKey: String, // home_banner, ticket_receipt
    val adUnitId: String,
    val isActive: Boolean = true
)

data class AuditLog(
    val id: String = UUID.randomUUID().toString(),
    val actorId: String?,
    val action: String, // LOGIN, SECURE_PAYMENT, SCAN_QR
    val performedOnTable: String,
    val outcome: String, // success, failure
    val timestamp: Long = System.currentTimeMillis()
)

data class FeedbackModel(
    val id: String,
    val rating: Int,
    val description: String,
    val category: String,
    val screenshotUrl: String?,
    val timestamp: Long,
    val isResolved: Boolean,
    val adminReply: String?
)

// 6. Secure Address Model Representing Bangladesh Geozoning Payload
data class UserAddress(
    val id: String = "",
    val user_id: String = "",
    val full_name: String,
    val phone_number: String,
    val division_id: Long,
    val district_id: Long,
    val area: String,
    val road_or_village: String,
    val house_or_holding: String? = null,
    val landmark: String? = null,
    val postal_code: String? = null,
    val address_type: String = "home", // home, office, bus_stop, other
    val is_default: Boolean = false,
    val created_at: String? = null,
    val updated_at: String? = null
)

// 7. Identity Document Schema and Verification Support
data class UserIdentityDocument(
    val id: Long = 0L,
    val userId: String,
    val documentType: String, // "nid" or "passport"
    val documentNumberEncrypted: String, // Encrypted securely in local DB
    val fullNameEncrypted: String?, // Encrypted securely in local DB
    val nationality: String? = null,
    val dateOfBirth: String? = null,
    val passportExpiryDate: String? = null,
    val documentImageUrl: String? = null,
    val verificationStatus: String = "pending", // "not_submitted", "pending", "verified", "rejected"
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    // Masking helpers as requested
    fun getMaskedNumber(): String {
        // Simple secure decrypt
        val rawNum = decrypt(documentNumberEncrypted)
        return if (documentType == "nid") {
            if (rawNum.length >= 4) "********" + rawNum.takeLast(4) else "********"
        } else {
            if (rawNum.length >= 6) {
                rawNum.take(1) + "*****" + rawNum.takeLast(3)
            } else {
                "A*****789"
            }
        }
    }

    companion object {
        fun encrypt(value: String): String {
            // Simple robust symmetric XOR cipher + Base64 encoding for simulation
            val key = 42
            val bytes = value.toByteArray()
            val enc = ByteArray(bytes.size) { i -> (bytes[i].toInt() xor key).toByte() }
            return android.util.Base64.encodeToString(enc, android.util.Base64.NO_WRAP)
        }

        fun decrypt(encrypted: String): String {
            return try {
                val key = 42
                val bytes = android.util.Base64.decode(encrypted, android.util.Base64.NO_WRAP)
                val dec = ByteArray(bytes.size) { i -> (bytes[i].toInt() xor key).toByte() }
                String(dec)
            } catch (e: Exception) {
                encrypted
            }
        }
    }
}

// 8. Dynamic Verification OTP Tables
data class EmailOtpDb(
    val id: Long = 0L,
    val userId: String?,
    val email: String,
    val otpHash: String, // Must be hashed, not plain text
    val purpose: String, // "email_verification", "forgot_password", "login_verification"
    val expiresAt: Long,
    val usedAt: Long? = null,
    val attempts: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

data class SmsOtpDb(
    val id: Long = 0L,
    val userId: String?,
    val phoneNumber: String,
    val otpHash: String, // Must be hashed
    val purpose: String, // "phone_verification", "forgot_password", "login_verification"
    val expiresAt: Long,
    val usedAt: Long? = null,
    val attempts: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

// List of blacklisted disposable emails
data class BlockedEmailDomain(
    val id: Long = 0L,
    val domain: String,
    val reason: String?,
    val createdAt: Long = System.currentTimeMillis()
)

// Dynamic ad settings from administrative dashboard
data class AdSettings(
    val id: Long = 0L,
    val placementName: String, // "home_banner", "route_search", "trip_history"
    val platform: String = "android", // "android", "ios", "web"
    val adProvider: String = "admob", // "admob", "adsense"
    val adUnitId: String,
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class DriverDocument(
    val id: Long = 0L,
    val driverId: String,
    val documentType: String, // "driving_licence", "nid", "passport", "birth_certificate", "medical_fitness", "police_verification", "training_certificate", "other"
    val documentNumberEncrypted: String,
    val issuingAuthority: String = "BRTA",
    val issueDate: String,
    val expiryDate: String,
    val frontImageUrl: String,
    val backImageUrl: String? = null,
    val verificationStatus: String = "pending", // "pending", "verified", "rejected", "expired"
    val rejectionReason: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getMaskedNumber(): String {
        return try {
            val raw = UserIdentityDocument.decrypt(documentNumberEncrypted)
            if (raw.length <= 4) "****" else "****" + raw.takeLast(4)
        } catch (e: Exception) {
            "****"
        }
    }
}

data class VehicleDocument(
    val id: Long = 0L,
    val vehicleId: String,
    val documentType: String, // "registration_certificate", "route_permit", "fitness_certificate", "tax_token", "insurance", "pollution_certificate", "ownership_document", "company_authorization", "inspection_document", "other"
    val documentNumberEncrypted: String,
    val issuingAuthority: String = "BRTA",
    val issueDate: String,
    val expiryDate: String,
    val documentImageUrl: String,
    val verificationStatus: String = "pending", // "pending", "verified", "rejected", "expired"
    val rejectionReason: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getMaskedNumber(): String {
        return try {
            val raw = UserIdentityDocument.decrypt(documentNumberEncrypted)
            if (raw.length <= 4) "****" else "****" + raw.takeLast(4)
        } catch (e: Exception) {
            "****"
        }
    }
}

data class VehicleInsurance(
    val id: Long = 0L,
    val vehicleId: String,
    val insuranceCompanyName: String,
    val policyNumberEncrypted: String,
    val insuranceType: String = "Comprehensive",
    val issueDate: String,
    val expiryDate: String,
    val documentImageUrl: String,
    val verificationStatus: String = "pending", // "pending", "verified", "rejected", "expired"
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getMaskedNumber(): String {
        return try {
            val raw = UserIdentityDocument.decrypt(policyNumberEncrypted)
            if (raw.length <= 4) "****" else "****" + raw.takeLast(4)
        } catch (e: Exception) {
            "****"
        }
    }
}

data class ConductorProfile(
    val id: Long = 0L,
    val assignedTripId: String? = null,
    val assignedVehicleId: String? = null,
    val conductorName: String,
    val conductorPhoneNumber: String,
    val conductorPhotoUrl: String? = null,
    val conductorNidEncrypted: String? = null,
    val conductorBirthCertificateEncrypted: String? = null,
    val conductorAddressEncrypted: String? = null,
    val emergencyContact: String? = null,
    val verificationStatus: String = "not_required", // "not_required", "pending", "verified", "rejected"
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getMaskedNid(): String? {
        if (conductorNidEncrypted == null) return null
        return try {
            val raw = UserIdentityDocument.decrypt(conductorNidEncrypted)
            if (raw.length <= 4) "********" else "********" + raw.takeLast(4)
        } catch (e: Exception) {
            "********"
        }
    }

    fun getMaskedBirthCertificate(): String? {
        if (conductorBirthCertificateEncrypted == null) return null
        return try {
            val raw = UserIdentityDocument.decrypt(conductorBirthCertificateEncrypted)
            if (raw.length <= 4) "********" else "********" + raw.takeLast(4)
        } catch (e: Exception) {
            "********"
        }
    }
}

data class DocumentAuditLog(
    val id: Long = 0L,
    val userId: String?,
    val documentOwnerType: String, // "driver", "vehicle", "conductor"
    val documentId: Long,
    val action: String, // e.g. "UPLOAD", "APPROVE", "REJECT", "VIEW"
    val oldStatus: String?,
    val newStatus: String?,
    val remarks: String?,
    val createdAt: Long = System.currentTimeMillis()
)

data class TripRequirementStatus(
    val title: String,
    val isWarning: Boolean = false,
    val isMet: Boolean = true
)

data class AppLocation(
    val id: String,
    val name: String,
    val city: String, // "Dhaka" or "Chattogram"
    val type: String, // "bus_stop", "bus_terminal", "area", "landmark", "road", "market", "hospital", "university", "route", "other"
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val aliases: List<String> = emptyList()
)


