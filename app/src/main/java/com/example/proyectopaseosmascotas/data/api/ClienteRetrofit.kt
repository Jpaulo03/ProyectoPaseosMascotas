package com.example.proyectopaseosmascotas.data.api

import android.content.Context
import com.example.proyectopaseosmascotas.data.preferences.PreferenciasManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ClienteRetrofit {
    private const val BASE_URL = "https://apimascotas.jmacboy.com/api/"

    fun inicializar(context: Context) {
        PreferenciasManager.inicializar(context)
    }

    private val interceptorAuth = Interceptor { chain ->
        val token = PreferenciasManager.obtenerTokenAuth()

        val constructorSolicitud = chain.request().newBuilder()
        if (!token.isNullOrEmpty()) {
            constructorSolicitud.addHeader("Authorization", "Bearer $token")
        }
        constructorSolicitud.addHeader("Accept", "application/json")

        chain.proceed(constructorSolicitud.build())
    }

    private val interceptorLog = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(interceptorAuth)
        .addInterceptor(interceptorLog)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    fun obtenerOkHttpClient(): OkHttpClient = okHttpClient

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val servicioApi: ServicioApi by lazy { retrofit.create(ServicioApi::class.java) }
}