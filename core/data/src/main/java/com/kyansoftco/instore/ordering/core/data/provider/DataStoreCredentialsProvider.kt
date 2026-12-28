package com.kyansoftco.instore.ordering.core.data.provider

import com.kyansoftco.instore.ordering.core.datastore.PreferencesDataSource
import com.kyansoftco.instore.ordering.core.network.NetworkCredentialsProvider
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DataStoreCredentialsProvider @Inject constructor(preferencesDataSource: PreferencesDataSource) : NetworkCredentialsProvider {

    override val serverBaseUrl: Flow<String?> =
        preferencesDataSource.userData.map { it.serverBaseUrl }

    override val accessToken: Flow<String?> = preferencesDataSource.userData.map { it.accessToken }
}
