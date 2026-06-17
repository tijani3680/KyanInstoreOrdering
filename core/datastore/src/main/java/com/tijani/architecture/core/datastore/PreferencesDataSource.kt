package com.tijani.architecture.core.datastore

import androidx.datastore.core.DataStore
import com.tijani.architecture.core.model.IpInfo
import com.tijani.architecture.core.model.UserData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<UserPreferences>,
) {

    val userData: Flow<UserData> = dataStore.data.map { preferences ->
        val ipInfo = IpInfo(
            country = preferences.ipInfo.country.ifEmpty { null },
            query = preferences.ipInfo.query.ifEmpty { null },
        )

        UserData(
            ipInfo = ipInfo,
            stringTest = preferences.stringTest,
            booleanTest = preferences.booleanTest,
            longTest = preferences.longTest,
        )
    }

    suspend fun saveIpInfo(ipInfo: IpInfo) {
        dataStore.updateData { currentPreferences ->
            currentPreferences.toBuilder()
                .setIpInfo(
                    IpInfoProto.newBuilder()
                        .setCountry(ipInfo.country.orEmpty())
                        .setQuery(ipInfo.query.orEmpty())
                        .build(),
                )
                .build()
        }
    }

    suspend fun saveStringTest(value: String) {
        dataStore.updateData { currentPreferences ->
            currentPreferences.toBuilder()
                .setStringTest(value)
                .build()
        }
    }

    suspend fun saveBooleanTest(value: Boolean) {
        dataStore.updateData { currentPreferences ->
            currentPreferences.toBuilder()
                .setBooleanTest(value)
                .build()
        }
    }

    suspend fun saveLongTest(value: Long) {
        dataStore.updateData { currentPreferences ->
            currentPreferences.toBuilder()
                .setLongTest(value)
                .build()
        }
    }
}
