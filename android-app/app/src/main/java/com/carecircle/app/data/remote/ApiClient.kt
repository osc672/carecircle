package com.carecircle.app.data.remote

import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {

    // Default Railway Production / Local fallback URL
    private var baseUrl: String = "https://carecircle-production-01b7f6ab.up.railway.app/"
    private var authToken: String? = null

    fun setAuthToken(token: String?) {
        authToken = token
    }

    fun setBaseUrl(url: String) {
        baseUrl = if (url.endsWith("/")) url else "$url/"
        retrofitInstance = null // Rebuild retrofit
    }

    private val authInterceptor = Interceptor { chain ->
        val original = chain.request()
        val requestBuilder = original.newBuilder()
            .header("Content-Type", "application/json")
            .header("Accept", "application/json")

        authToken?.let {
            requestBuilder.header("Authorization", "Bearer $it")
        }

        chain.proceed(requestBuilder.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private var retrofitInstance: Retrofit? = null

    private val customGson = com.google.gson.GsonBuilder()
        .registerTypeAdapter(Boolean::class.java, com.google.gson.JsonDeserializer { json, _, _ ->
            if (json == null || json.isJsonNull) false
            else if (json.isJsonPrimitive) {
                val p = json.asJsonPrimitive
                if (p.isBoolean) p.asBoolean
                else if (p.isNumber) p.asInt == 1
                else p.asString == "1" || p.asString.equals("true", ignoreCase = true)
            } else false
        })
        .registerTypeAdapter(java.lang.Boolean::class.java, com.google.gson.JsonDeserializer { json, _, _ ->
            if (json == null || json.isJsonNull) false
            else if (json.isJsonPrimitive) {
                val p = json.asJsonPrimitive
                if (p.isBoolean) p.asBoolean
                else if (p.isNumber) p.asInt == 1
                else p.asString == "1" || p.asString.equals("true", ignoreCase = true)
            } else false
        })
        .create()

    val apiService: CareCircleApiService
        get() {
            if (retrofitInstance == null) {
                retrofitInstance = Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create(customGson))
                    .build()
            }
            return retrofitInstance!!.create(CareCircleApiService::class.java)
        }
}
