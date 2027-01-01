package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object TransitApi {
    val configured = BuildConfig.API_ORIGIN != "https://unconfigured.invalid"
    val moshi: Moshi by lazy { Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build() }
    private val retrofit by lazy {
        val http = OkHttpClient.Builder()
            .followRedirects(false)
            .followSslRedirects(false)
            .retryOnConnectionFailure(false)
            .connectTimeout(8, TimeUnit.SECONDS)
            .callTimeout(18, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                if (!configured || !chain.request().url.isHttps) throw IOException("Service not configured")
                chain.proceed(chain.request())
            }.build()
        Retrofit.Builder().baseUrl(BuildConfig.API_ORIGIN + "/")
            .client(http).addConverterFactory(MoshiConverterFactory.create(moshi)).build()
    }

    fun <T> service(type: Class<T>): T = retrofit.create(type)
}
