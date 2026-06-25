package com.example.data

import retrofit2.http.*
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class LocationDto(
    val id: Long,
    val official_name: String,
    val bangla_name: String?,
    val english_name: String?,
    val common_name: String?,
    val division_id: Long?,
    val district_id: Long?,
    val upazila: String?,
    val thana: String?,
    val area: String?,
    val latitude: Double,
    val longitude: Double,
    val location_type: String,
    val popularity_score: Int,
    val source: String
)

data class LocationSearchResponse(
    val q: String,
    val results: List<LocationDto>,
    val typo_corrected: Boolean,
    val did_you_mean: String?,
    val google_fallback_eligible: Boolean,
    val is_short: Boolean? = false
)

data class LocationSuggestionsResponse(
    val suggestions: List<LocationDto>
)

data class GoogleAutocompletePredictionDto(
    val placeId: String,
    val description: String,
    val mainText: String
)

data class GoogleAutocompleteResponse(
    val predictions: List<GoogleAutocompletePredictionDto>
)

data class GooglePlaceDetailsDto(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val formattedAddress: String
)

data class GooglePlaceDetailsResponse(
    val result: GooglePlaceDetailsDto
)

data class LocationSelectRequest(
    val location_id: Long?,
    val search_text: String?
)

interface LocationService {
    @GET("api/locations/search")
    suspend fun searchLocations(
        @Query("q") query: String?,
        @Query("division") division: String? = null,
        @Query("district") district: String? = null
    ): LocationSearchResponse

    @GET("api/locations/suggestions")
    suspend fun getSuggestions(
        @Query("q") query: String
    ): LocationSuggestionsResponse

    @GET("api/locations/popular")
    suspend fun getPopular(
        @Query("district") district: String? = null
    ): List<LocationDto>

    @GET("api/locations/recent")
    suspend fun getRecent(): List<LocationDto>

    @POST("api/locations/select")
    suspend fun selectLocation(
        @Body request: LocationSelectRequest
    ): GeneralMessageResponse

    @GET("api/google/places/autocomplete")
    suspend fun getGoogleAutocomplete(
        @Query("q") query: String,
        @Query("sessionToken") sessionToken: String
    ): GoogleAutocompleteResponse

    @GET("api/google/places/details")
    suspend fun getGoogleDetails(
        @Query("placeId") placeId: String,
        @Query("sessionToken") sessionToken: String
    ): GooglePlaceDetailsResponse

    @GET("api/locations/search")
    suspend fun findLocationsByCity(
        @Query("city") city: String,
        @Query("q") query: String
    ): List<AppLocation>

    @GET("api/locations/google-search")
    suspend fun findGoogleLocationsByCity(
        @Query("city") city: String,
        @Query("q") query: String
    ): List<AppLocation>
}

object LocationRetrofitClient {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val service: LocationService
        get() = Retrofit.Builder()
            .baseUrl(DynamicApiConfig.baseUrl)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(LocationService::class.java)
}

object AppLocationDb {
    val dhakaLocations = listOf(
        AppLocation("dhaka-1", "Mirpur 10 Bus Stand", "Dhaka", "bus_stop", "Mirpur 10 Roundabout, Dhaka", 23.8069, 90.3687, listOf("mirpur ten", "mirpr", "mirpur 10")),
        AppLocation("dhaka-2", "Mirpur 1", "Dhaka", "area", "Mirpur 1, Dhaka", 23.8021, 90.3541, listOf("mirpr 1", "mirpur one")),
        AppLocation("dhaka-3", "Mirpur 12", "Dhaka", "bus_stop", "Mirpur 12 Terminal, Dhaka", 23.8188, 90.3644, listOf("mirpur twelve", "mirpr")),
        AppLocation("dhaka-4", "Farmgate Bus Stand", "Dhaka", "bus_stop", "Farmgate, Kazi Nazrul Islam Avenue, Dhaka", 23.7561, 90.3872, listOf("farmget", "farmgate stand")),
        AppLocation("dhaka-5", "Gabtoli Bus Terminal", "Dhaka", "bus_terminal", "Gabtoli, Dhaka", 23.7820, 90.3340, listOf("gabtoli terminal", "gabtoli")),
        AppLocation("dhaka-6", "Mohakhali Bus Terminal", "Dhaka", "bus_terminal", "Mohakhali, Dhaka", 23.7785, 90.4011, listOf("mohakhali", "mohakhali terminal")),
        AppLocation("dhaka-7", "Sayedabad Bus Terminal", "Dhaka", "bus_terminal", "Sayedabad, Dhaka", 23.7194, 90.4328, listOf("saydabad", "saydabad terminal")),
        AppLocation("dhaka-8", "Gulistan", "Dhaka", "area", "Gulistan Chowk, Dhaka", 23.7262, 90.4105, listOf("gulistan stand", "gulistan crossing")),
        AppLocation("dhaka-9", "Motijheel", "Dhaka", "area", "Motijheel C/A, Dhaka", 23.7330, 90.4172, listOf("motijil", "moti jheel")),
        AppLocation("dhaka-10", "Uttara", "Dhaka", "area", "Uttara Sector 3, Dhaka", 23.8759, 90.3795, listOf("uttora", "uttara sector")),
        AppLocation("dhaka-11", "Banani", "Dhaka", "area", "Banani, Dhaka", 23.7937, 90.4066, listOf("banani crossing", "banani")),
        AppLocation("dhaka-12", "Gulshan 1", "Dhaka", "area", "Gulshan 1 Circle, Dhaka", 23.7796, 90.4146, listOf("gulsan 1", "gulsan")),
        AppLocation("dhaka-13", "Gulshan 2", "Dhaka", "area", "Gulshan 2 Circle, Dhaka", 23.7925, 90.4150, listOf("gulsan 2")),
        AppLocation("dhaka-14", "Shahbagh", "Dhaka", "landmark", "Shahbagh Intersection, Dhaka", 23.7383, 90.3958, listOf("shahbag", "shahbag circle")),
        AppLocation("dhaka-15", "Dhanmondi 27", "Dhaka", "road", "Dhanmondi Road 27, Dhaka", 23.7542, 90.3756, listOf("dhanmondi")),
        AppLocation("dhaka-16", "New Market", "Dhaka", "market", "New Market, Dhaka", 23.7331, 90.3845, listOf("newmarket", "nilkhet")),
        AppLocation("dhaka-17", "Jatrabari", "Dhaka", "area", "Jatrabari Flyover, Dhaka", 23.7118, 90.4344, listOf("jatrabari stand", "jatrabari crossing")),
        AppLocation("dhaka-18", "Malibagh", "Dhaka", "area", "Malibagh Level Crossing, Dhaka", 23.7479, 90.4168, listOf("malibag")),
        AppLocation("dhaka-19", "Rampura", "Dhaka", "area", "Rampura Bridge, Dhaka", 23.7612, 90.4244, listOf("rampura bridge")),
        AppLocation("dhaka-20", "Badda", "Dhaka", "area", "Badda Link Road, Dhaka", 23.7744, 90.4258, listOf("badda link")),
        AppLocation("dhaka-21", "Kuril", "Dhaka", "area", "Kuril Flyover, Dhaka", 23.8180, 90.4200, listOf("kuril flyover")),
        AppLocation("dhaka-22", "Bashundhara", "Dhaka", "area", "Bashundhara R/A, Dhaka", 23.8135, 90.4278, listOf("bashundhara gate")),
        AppLocation("dhaka-23", "Airport", "Dhaka", "landmark", "Hazrat Shahjalal International Airport, Dhaka", 23.8433, 90.4028, listOf("airport terminal", "bimanbandar")),
        AppLocation("dhaka-24", "Mohammadpur", "Dhaka", "area", "Mohammadpur Bus Stand, Dhaka", 23.7588, 90.3592, listOf("mohammadpur")),
        AppLocation("dhaka-25", "Shyamoli", "Dhaka", "area", "Shyamoli Square, Dhaka", 23.7712, 90.3644, listOf("shyamoli")),
        AppLocation("dhaka-26", "Agargaon", "Dhaka", "area", "Agargaon Metro Station, Dhaka", 23.7770, 90.3768, listOf("agargaon metro")),
        AppLocation("dhaka-27", "Karwan Bazar", "Dhaka", "market", "Karwan Bazar C/A, Dhaka", 23.7505, 90.3933, listOf("kawran bazar")),
        AppLocation("dhaka-28", "Paltan", "Dhaka", "area", "Purana Paltan, Dhaka", 23.7311, 90.4116, listOf("paltan stand")),
        AppLocation("dhaka-29", "Kakrail", "Dhaka", "area", "Kakrail Mosque, Dhaka", 23.7397, 90.4083, listOf("kakrail")),
        AppLocation("dhaka-30", "Elephant Road", "Dhaka", "road", "Elephant Road Multiplan, Dhaka", 23.7377, 90.3831, listOf("elephant rd")),
        AppLocation("dhaka-31", "Science Lab", "Dhaka", "landmark", "Science Lab Crossing, Dhaka", 23.7380, 90.3794, listOf("sciencelab")),
        AppLocation("dhaka-32", "Moghbazar", "Dhaka", "area", "Moghbazar Flyover, Dhaka", 23.7486, 90.4031, listOf("mogbazar")),
        AppLocation("dhaka-33", "Tejgaon", "Dhaka", "area", "Tejgaon Industrial Area, Dhaka", 23.7634, 90.3989, listOf("tejgaon")),
        AppLocation("dhaka-34", "Hatirjheel", "Dhaka", "landmark", "Hatirjheel Circle, Dhaka", 23.7656, 90.4121, listOf("hatir jheel")),
        AppLocation("dhaka-35", "Basabo", "Dhaka", "area", "Basabo Tempu Stand, Dhaka", 23.7335, 90.4312, listOf("bashabo")),
        AppLocation("dhaka-36", "Khilgaon", "Dhaka", "area", "Khilgaon Taltola, Dhaka", 23.7461, 90.4283, listOf("khilgaon flyover")),
        AppLocation("dhaka-37", "Wari", "Dhaka", "area", "Wari street, Dhaka", 23.7188, 90.4194, listOf("wari")),
        AppLocation("dhaka-38", "Lalbagh", "Dhaka", "landmark", "Lalbagh Fort, Dhaka", 23.7189, 90.3881, listOf("lalbagh fort", "lalbag")),
        AppLocation("dhaka-39", "Keraniganj", "Dhaka", "area", "South Keraniganj, Dhaka", 23.6844, 90.3789, listOf("keranigonj"))
    )

    val chattogramLocations = listOf(
        AppLocation("ctg-1", "GEC Circle", "Chattogram", "landmark", "GEC Circle, CDA Avenue, Chattogram", 22.3569, 91.8122, listOf("gec", "gec crossing")),
        AppLocation("ctg-2", "Chattogram New Market", "Chattogram", "market", "New Market, Kotwali, Chattogram", 22.3331, 91.8315, listOf("ctg newmarket", "new market ctg")),
        AppLocation("ctg-3", "Bahaddarhat Bus Terminal", "Chattogram", "bus_terminal", "Bahaddarhat Arakan Road, Chattogram", 22.3694, 91.8444, listOf("bohodderhat", "bahaddarhat", "bahaddar hat")),
        AppLocation("ctg-4", "Oxygen Mor", "Chattogram", "bus_stop", "Oxygen Intersection, Chattogram", 22.3996, 91.8211, listOf("oxygen", "oxygen crossing")),
        AppLocation("ctg-5", "Agrabad", "Chattogram", "area", "Agrabad C/A, Chattogram", 22.3275, 91.8016, listOf("agrabad", "agrabad commercial area")),
        AppLocation("ctg-6", "Lalkhan Bazar", "Chattogram", "area", "Lalkhan Bazar, Chattogram", 22.3486, 91.8153, listOf("lalkhanbazar")),
        AppLocation("ctg-7", "Muradpur", "Chattogram", "area", "Muradpur Crossing, Chattogram", 22.3681, 91.8322, listOf("muradpur")),
        AppLocation("ctg-8", "2 No Gate", "Chattogram", "landmark", "Biplob Udyan 2 No Gate, Chattogram", 22.3621, 91.8225, listOf("dui nombor gate", "2 number gate")),
        AppLocation("ctg-9", "Chawkbazar", "Chattogram", "market", "Chawkbazar Circle, Chattogram", 22.3524, 91.8344, listOf("chawkbazar")),
        AppLocation("ctg-10", "Anderkilla", "Chattogram", "area", "Anderkilla Shahi Jame Masjid, Chattogram", 22.3414, 91.8378, listOf("anderkilla")),
        AppLocation("ctg-11", "Kazir Dewri", "Chattogram", "area", "Kazir Dewri VIP Road, Chattogram", 22.3448, 91.8197, listOf("kazir dewri")),
        AppLocation("ctg-12", "Dampara", "Chattogram", "bus_stop", "Dampara Police Lines, Chattogram", 22.3521, 91.8080, listOf("dampara")),
        AppLocation("ctg-13", "AK Khan", "Chattogram", "bus_stop", "AK Khan Circle, Dhaka-Chittagong Hwy, Chattogram", 22.3651, 91.7792, listOf("ak khan", "a k khan")),
        AppLocation("ctg-14", "Alankar Mor", "Chattogram", "bus_stop", "Alankar Intersection, Chattogram", 22.3592, 91.7711, listOf("alankar", "alankar crossing")),
        AppLocation("ctg-15", "EPZ", "Chattogram", "area", "CEPZ Core Area, Chattogram", 22.2889, 91.7878, listOf("epz")),
        AppLocation("ctg-16", "Patenga", "Chattogram", "landmark", "Patenga Sea Beach, Chattogram", 22.2289, 91.7816, listOf("patenga beach", "patenga")),
        AppLocation("ctg-17", "Halishahar", "Chattogram", "area", "Halishahar Housing Estate, Chattogram", 22.3283, 91.7761, listOf("halishohor", "halishahar")),
        AppLocation("ctg-18", "Pahartali", "Chattogram", "area", "Pahartali Railway Station, Chattogram", 22.3601, 91.7956, listOf("pahartali")),
        AppLocation("ctg-19", "Foy’s Lake", "Chattogram", "landmark", "Foy's Lake Park Road, Chattogram", 22.3725, 91.7931, listOf("foys lake", "foyslake")),
        AppLocation("ctg-20", "Tigerpass", "Chattogram", "landmark", "Tigerpass Intersection, Chattogram", 22.3392, 91.8086, listOf("tiger pass")),
        AppLocation("ctg-21", "Kotwali", "Chattogram", "area", "Kotwali Circle, Chattogram", 22.3341, 91.8350, listOf("kotwali")),
        AppLocation("ctg-22", "Karnaphuli", "Chattogram", "landmark", "Karnaphuli Third Bridge, Chattogram", 22.3278, 91.8489, listOf("karnaphuli Bridge")),
        AppLocation("ctg-23", "Chittagong University", "Chattogram", "university", "CU Campus, Hathazari, Chattogram", 22.4716, 91.7878, listOf("cu", "chittagong university")),
        AppLocation("ctg-24", "Chittagong Medical College", "Chattogram", "hospital", "Chittagong Medical Hospital Road, Chattogram", 22.3591, 91.8295, listOf("cmc", "chittagong medical")),
        AppLocation("ctg-25", "WASA Mor", "Chattogram", "landmark", "WASA Circle, Chattogram", 22.3533, 91.8158, listOf("wasa")),
        AppLocation("ctg-26", "Bayezid", "Chattogram", "area", "Bayezid Bostami Road, Chattogram", 22.3831, 91.8105, listOf("bayezhid", "bayezid")),
        AppLocation("ctg-27", "CDA Avenue", "Chattogram", "road", "CDA Avenue main, Chattogram", 22.3596, 91.8213, listOf("cda avenue")),
        AppLocation("ctg-28", "Jubilee Road", "Chattogram", "road", "Jubilee Road shop area, Chattogram", 22.3411, 91.8294, listOf("jubilee rd")),
        AppLocation("ctg-29", "Port Area", "Chattogram", "area", "Chittagong Port Authority Circle, Chattogram", 22.3167, 91.7916, listOf("port area", "port")),
        AppLocation("ctg-30", "Sitakunda", "Chattogram", "area", "Sitakunda Bazar, Chattogram", 22.6280, 91.6611, listOf("sitakund")),
        AppLocation("ctg-31", "Hathazari", "Chattogram", "area", "Hathazari Crossing, Chattogram", 22.5080, 91.8089, listOf("hathazari")),
        AppLocation("ctg-32", "Raozan", "Chattogram", "area", "Raozan Sadar, Chattogram", 22.5330, 91.9167, listOf("raozan")),
        AppLocation("ctg-33", "Boalkhali", "Chattogram", "area", "Boalkhali Thana on south bank, Chattogram", 22.3611, 91.9213, listOf("boalkhali"))
    )

    private val typoMapping = mapOf(
        "mirpr" to "Mirpur",
        "mirpur ten" to "Mirpur 10",
        "farmget" to "Farmgate",
        "motijil" to "Motijheel",
        "uttora" to "Uttara",
        "gulsan" to "Gulshan",
        "gabtoli" to "Gabtoli",
        "saydabad" to "Sayedabad",
        "ctg" to "Chattogram",
        "chittagong" to "Chattogram",
        "gec" to "GEC Circle",
        "bohodderhat" to "Bahaddarhat",
        "bahaddar hat" to "Bahaddarhat",
        "agrabad" to "Agrabad",
        "muradpur" to "Muradpur",
        "ak khan" to "AK Khan",
        "patenga" to "Patenga",
        "halishohor" to "Halishahar"
    )

    fun correctTypos(query: String): String {
        var corrected = query.trim().lowercase()
        typoMapping.forEach { (typo, replacement) ->
            if (corrected.contains(typo)) {
                corrected = corrected.replace(typo, replacement.lowercase())
            }
        }
        return corrected
    }

    fun searchLocal(city: String, query: String): List<AppLocation> {
        val masterList = if (city.equals("Chattogram", ignoreCase = true)) chattogramLocations else dhakaLocations
        if (query.isBlank()) return masterList.take(15)
        
        val cleanedQuery = correctTypos(query).trim().lowercase()
        
        return masterList.filter { loc ->
            loc.name.lowercase().contains(cleanedQuery) ||
            loc.address.lowercase().contains(cleanedQuery) ||
            loc.type.lowercase().contains(cleanedQuery) ||
            loc.aliases.any { it.lowercase().contains(cleanedQuery) }
        }
    }
}

