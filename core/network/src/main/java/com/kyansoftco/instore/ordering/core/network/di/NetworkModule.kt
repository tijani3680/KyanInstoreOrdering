package com.kyansoftco.instore.ordering.core.network.di

import android.content.Context
import coil.ImageLoader
import coil.decode.SvgDecoder
import coil.util.DebugLogger
import com.kyansoftco.instore.ordering.core.common.network.AnonymousApi
import com.kyansoftco.instore.ordering.core.common.network.AuthenticatedApi
import com.kyansoftco.instore.ordering.core.common.network.MainOkHttpClient
import com.kyansoftco.instore.ordering.core.network.BuildConfig
import com.kyansoftco.instore.ordering.core.network.interceptor.AuthInterceptor
import com.kyansoftco.instore.ordering.core.network.interceptor.DynamicBaseUrlInterceptor
import com.kyansoftco.instore.ordering.core.network.interceptor.NetworkInspectorInterceptor
import com.kyansoftco.instore.ordering.core.network.interceptor.TokenExpiryInterceptor
import com.kyansoftco.instore.ordering.core.network.retrofit.api.AuthRetrofitApi
import com.kyansoftco.instore.ordering.core.network.retrofit.api.CoreRetrofitApi
import com.kyansoftco.instore.ordering.core.network.util.ImageUrlMapper
import com.pluto.plugins.network.interceptors.okhttp.PlutoOkhttpInterceptor
import dagger.Lazy
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Call.Factory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.OkHttpClient.Builder
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

private const val READ_TIMEOUT_MS = 8_000L
private const val WRITE_TIMEOUT_MS = 8_000L
private const val CONNECT_TIMEOUT_MS = 10_000L
private const val PING_INTERVAL_MS = 8_000L

// Placeholder URL required by Retrofit (overridden dynamically by DynamicBaseUrlInterceptor)
private const val DUMMY_BASE_URL = "https://localhost/"

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    @Provides
    @Singleton
    fun provideNetworkJson(): Json =
        Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
            explicitNulls = true
        }

    /**
     * Base OkHttpClient configured with default timeouts and debug loggers.
     */
    @Provides
    @Singleton
    @MainOkHttpClient
    fun provideMainOkHttpClient(
        networkInspectorInterceptor: NetworkInspectorInterceptor,
    ): OkHttpClient =
        Builder()
            .retryOnConnectionFailure(true)
            .readTimeout(READ_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .writeTimeout(WRITE_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .connectTimeout(CONNECT_TIMEOUT_MS, TimeUnit.MILLISECONDS)
            .pingInterval(PING_INTERVAL_MS, TimeUnit.MILLISECONDS)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(PlutoOkhttpInterceptor)
                } else {
                    addInterceptor(networkInspectorInterceptor)
                }
            }
            .build()

    /**
     * Unauthenticated OkHttpClient used for public endpoints (e.g. login, device config).
     */
    @Provides
    @Singleton
    @AnonymousApi
    fun provideAnonymousOkHttpClient(
        @MainOkHttpClient okHttpClient: OkHttpClient,
        dynamicBaseUrlInterceptor: DynamicBaseUrlInterceptor,
    ): OkHttpClient =
        okHttpClient.newBuilder()
            .addInterceptor(dynamicBaseUrlInterceptor)
            .build()

    /**
     * Authenticated OkHttpClient used for protected endpoints.
     * Automatically adds Bearer token and listens for 401 Unauthorized responses.
     */
    @Provides
    @Singleton
    @AuthenticatedApi
    fun provideAuthenticatedOkHttpClient(
        @MainOkHttpClient okHttpClient: OkHttpClient,
        dynamicBaseUrlInterceptor: DynamicBaseUrlInterceptor,
        authInterceptor: AuthInterceptor,
        tokenExpiryInterceptor: TokenExpiryInterceptor,
    ): OkHttpClient =
        okHttpClient.newBuilder()
            .addInterceptor(dynamicBaseUrlInterceptor)
            .addInterceptor(authInterceptor)
            .addInterceptor(tokenExpiryInterceptor)
            .build()

    /**
     * Retrofit instance for unauthenticated endpoints.
     */
    @Provides
    @Singleton
    @AnonymousApi
    fun provideAnonymousRetrofit(
        @AnonymousApi okHttpClient: OkHttpClient,
        networkJson: Json,
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(DUMMY_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                networkJson.asConverterFactory("application/json".toMediaType()),
            )
            .build()

    /**
     * Retrofit instance for authenticated endpoints.
     */
    @Provides
    @Singleton
    @AuthenticatedApi
    fun provideAuthenticatedRetrofit(
        @AuthenticatedApi okHttpClient: OkHttpClient,
        networkJson: Json,
    ): Retrofit =
        Retrofit.Builder()
            .baseUrl(DUMMY_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                networkJson.asConverterFactory("application/json".toMediaType()),
            )
            .build()

    /**
     * API service for authentication & public requests.
     */
    @Provides
    @Singleton
    fun provideAuthRetrofitApi(
        @AnonymousApi retrofit: Retrofit,
    ): AuthRetrofitApi = retrofit.create(AuthRetrofitApi::class.java)

    /**
     * Main API service for app-wide authenticated requests.
     */
    @Provides
    @Singleton
    fun provideCoreRetrofitApi(
        @AuthenticatedApi retrofit: Retrofit,
    ): CoreRetrofitApi = retrofit.create(CoreRetrofitApi::class.java)

    @Provides
    @Singleton
    fun provideCallFactory(
        @AuthenticatedApi okHttpClient: OkHttpClient,
    ): Factory = okHttpClient

    @Provides
    @Singleton
    fun provideImageLoader(
        okHttpCallFactory: Lazy<Factory>,
        imageUrlMapper: ImageUrlMapper,
        @ApplicationContext context: Context,
    ): ImageLoader =
        ImageLoader.Builder(context)
            .callFactory { okHttpCallFactory.get() }
            .components {
                add(imageUrlMapper)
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
