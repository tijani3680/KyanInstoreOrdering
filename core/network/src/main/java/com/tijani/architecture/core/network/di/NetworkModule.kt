package com.tijani.architecture.core.network.di

import android.content.Context
import coil.ImageLoader
import coil.decode.SvgDecoder
import coil.util.DebugLogger
import com.tijani.architecture.core.common.network.AnonymousApi
import com.tijani.architecture.core.common.network.MainOkHttpClient
import com.tijani.architecture.core.network.BuildConfig
import com.tijani.architecture.core.network.retrofit.RetrofitNetworkApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

private const val READ_TIMEOUT_MS = 8_000L
private const val WRITE_TIMEOUT_MS = 8_000L
private const val CONNECT_TIMEOUT_MS = 10_000L
private const val PING_INTERVAL_MS = 8_000L

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    @Provides
    @Singleton
    fun provideNetworkJson(): Json =
        Json {
            ignoreUnknownKeys = true
        }

    @Provides
    @Singleton
    @MainOkHttpClient
    fun provideMainOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .retryOnConnectionFailure(true)
            .readTimeout(READ_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .writeTimeout(WRITE_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .connectTimeout(CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .pingInterval(PING_INTERVAL_MS, TimeUnit.MILLISECONDS)
            .build()

    @Provides
    @AnonymousApi
    fun provideAnonymousOkHttpClient(
        @MainOkHttpClient okHttpClient: OkHttpClient,
    ): OkHttpClient =
        okHttpClient
            .newBuilder()
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BODY
                        },
                    )
                }
            }
            .build()

    @Provides
    @Singleton
    @AnonymousApi
    fun provideAnonymousRetrofit(
        @AnonymousApi okHttpClient: OkHttpClient,
        networkJson: Json,
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BACKEND_URL)
            .client(okHttpClient)
            .addConverterFactory(
                networkJson.asConverterFactory(
                    "application/json".toMediaType(),
                ),
            )
            .build()

    @Provides
    @Singleton
    fun provideRetrofitNetworkApi(
        @AnonymousApi retrofit: Retrofit,
    ): RetrofitNetworkApi =
        retrofit.create(RetrofitNetworkApi::class.java)

    @Provides
    @Singleton
    fun provideCallFactory(
        @MainOkHttpClient okHttpClient: OkHttpClient,
    ): Call.Factory = okHttpClient

    @Provides
    @Singleton
    fun provideImageLoader(
        okHttpCallFactory: dagger.Lazy<Call.Factory>,
        @ApplicationContext context: Context,
    ): ImageLoader =
        ImageLoader.Builder(context)
            .callFactory { okHttpCallFactory.get() }
            .components {
                add(SvgDecoder.Factory())
            }
            .respectCacheHeaders(false)
            .apply {
                if (BuildConfig.DEBUG) {
                    logger(DebugLogger())
                }
            }
            .build()
}
