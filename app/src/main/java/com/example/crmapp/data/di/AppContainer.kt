package com.example.crmapp.data.di

import android.content.Context
import androidx.room.Room
import com.example.crmapp.data.local.AppDatabase
import com.example.crmapp.data.remote.CrmApiService
import com.example.crmapp.data.repository.CrmRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

interface AppContainer {
    val repository: CrmRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    private val baseUrl = "http://192.168.100.5:8080/"

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private val apiService: CrmApiService by lazy {
        retrofit.create(CrmApiService::class.java)
    }

    private val database: AppDatabase by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, "crm_database").build()
    }

    override val repository: CrmRepository by lazy {
        CrmRepository(apiService, database.crmDao())
    }
}
