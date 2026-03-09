package com.bettinganalytics.di

import android.content.Context
import com.bettinganalytics.data.api.BettingApiService
import com.bettinganalytics.data.db.BettingDatabase
import com.bettinganalytics.data.repository.TipsRepository
import com.bettinganalytics.ui.viewmodel.TipsViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

val appModule = module {
    // Database
    single { BettingDatabase.getInstance(androidContext()) }
    single { get<BettingDatabase>().tipDao() }

    // Network
    single { provideOkHttpClient() }
    single { provideRetrofit(get()) }
    single { get<Retrofit>().create(BettingApiService::class.java) }

    // Repository
    single { TipsRepository(get(), get()) }

    // ViewModel
    viewModel { TipsViewModel(get()) }
}

fun provideOkHttpClient(): OkHttpClient {
    val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    return OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
}

fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
    return Retrofit.Builder()
        .baseUrl("https://3000-ixydivot7fnto1t6k5tgq-cb8d4dce.us1.manus.computer/")
        .addConverterFactory(GsonConverterFactory.create())
        .client(okHttpClient)
        .build()
}
