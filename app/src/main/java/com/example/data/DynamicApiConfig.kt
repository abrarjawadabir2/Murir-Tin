package com.example.data

import kotlinx.coroutines.flow.MutableStateFlow

object DynamicApiConfig {
    // Current active AI Studio Dev App URL as the base URL
    val baseUrlState = MutableStateFlow("https://ais-dev-33vat5pem7vjvn2gmvbom7-785900183572.asia-east1.run.app/")

    var baseUrl: String
        get() = baseUrlState.value
        set(value) {
            val formattedValue = if (value.endsWith("/")) value else "$value/"
            baseUrlState.value = formattedValue
        }
}
