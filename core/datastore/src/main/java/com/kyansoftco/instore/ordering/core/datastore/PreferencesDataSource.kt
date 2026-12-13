package com.kyansoftco.instore.ordering.core.datastore

import androidx.datastore.core.DataStore
import com.kyansoftco.instore.ordering.core.datastore.mapper.asExternalModel
import com.kyansoftco.instore.ordering.core.datastore.mapper.asProto
import com.kyansoftco.instore.ordering.core.model.TaxCalculationMethod
import com.kyansoftco.instore.ordering.core.model.UserData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<UserPreferences>,
) {

    val userData: Flow<UserData> = dataStore.data.map { preferences ->
        UserData(
            serverBaseUrl = preferences.serverBaseUrl.ifEmpty { null },
            accessToken = preferences.accessToken.ifEmpty { null },
            deviceSession = preferences.deviceSession.ifEmpty { null },
            taxCalculationMethod = preferences.taxCalculationMethod.asExternalModel(),

        )
    }

    suspend fun saveServerBaseUrl(baseUrl: String) {
        dataStore.updateData { currentPreferences ->
            currentPreferences.toBuilder()
                .setServerBaseUrl(baseUrl)
                .build()
        }
    }

    suspend fun saveTokens(accessToken: String, deviceSession: String?) {
        dataStore.updateData { currentPreferences ->
            val builder = currentPreferences.toBuilder()
                .setAccessToken(accessToken)

            if (deviceSession != null) {
                builder.setDeviceSession(deviceSession)
            } else {
                builder.clearDeviceSession()
            }

            builder.build()
        }
    }

    suspend fun clearAccessToken() {
        dataStore.updateData { currentPreferences ->
            currentPreferences.toBuilder()
                .clearAccessToken()
                .build()
        }
    }

    suspend fun clearDeviceSession() {
        dataStore.updateData { currentPreferences ->
            currentPreferences.toBuilder()
                .clearDeviceSession()
                .build()
        }
    }

    suspend fun saveTaxCalculationMethod(method: TaxCalculationMethod) {
        dataStore.updateData { currentPreferences ->
            currentPreferences.toBuilder()
                .setTaxCalculationMethod(method.asProto())
                .build()
        }
    }
}
