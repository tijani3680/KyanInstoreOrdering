package com.kyansoftco.instore.ordering.core.data.provider

import com.kyansoftco.instore.ordering.core.datastore.PreferencesDataSource
import com.kyansoftco.instore.ordering.core.network.NetworkCredentialsProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DataStoreCredentialsProvider @Inject constructor(
    preferencesDataSource: PreferencesDataSource,
) : NetworkCredentialsProvider {

    override val serverBaseUrl: Flow<String?> = flow { "" }
//        preferencesDataSource.userData.map { it.serverBaseUrl }

    override val accessToken: Flow<String?> = flow { }
//        preferencesDataSource.userData.map { it.accessToken }
}
