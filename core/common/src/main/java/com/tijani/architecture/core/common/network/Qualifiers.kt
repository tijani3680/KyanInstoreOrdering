package com.tijani.architecture.core.common.network

import javax.inject.Qualifier

@Retention(AnnotationRetention.RUNTIME)
@Qualifier
annotation class ApplicationScope

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class IoDispatcher

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class DefaultDispatcher

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class MainOkHttpClient

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class AnonymousApi

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class CoreApi
