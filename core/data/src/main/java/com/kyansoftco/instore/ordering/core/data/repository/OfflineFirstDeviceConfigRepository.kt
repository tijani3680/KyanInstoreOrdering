package com.kyansoftco.instore.ordering.core.data.repository

import com.kyansoftco.instore.ordering.core.common.network.IoDispatcher
import com.kyansoftco.instore.ordering.core.data.exception.mapToAppException
import com.kyansoftco.instore.ordering.core.data.mapper.asEntity
import com.kyansoftco.instore.ordering.core.database.dao.DeviceDao
import com.kyansoftco.instore.ordering.core.database.dao.UserDao
import com.kyansoftco.instore.ordering.core.datastore.PreferencesDataSource
import com.kyansoftco.instore.ordering.core.domain.api.DeviceConfigRepository
import com.kyansoftco.instore.ordering.core.model.TaxCalculationMethod
import com.kyansoftco.instore.ordering.core.model.exception.AppException
import com.kyansoftco.instore.ordering.core.network.CoreNetworkDataSource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

internal class OfflineFirstDeviceConfigRepository @Inject constructor(
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    private val userDao: UserDao,
    private val deviceDao: DeviceDao,
    private val coreNetworkDataSource: CoreNetworkDataSource,
    private val preferencesDataSource: PreferencesDataSource,
) : DeviceConfigRepository {
    override suspend fun syncProfileConfig(): Result<Unit> = withContext(ioDispatcher) {
        coreNetworkDataSource.getProfileConfig()
            .mapCatching { response ->
                val method = TaxCalculationMethod.fromValue(response.taxCalculationMethod)
                    ?: TaxCalculationMethod.INCLUSIVE
                preferencesDataSource.saveTaxCalculationMethod(method)
            }
            .mapToAppException()
    }

    override suspend fun syncDeviceConfig(): Result<Unit> = withContext(ioDispatcher) {
        runCatching {
            // ۱. دریافت deviceId از پروفایل کاربر جاری
            val deviceId = userDao.getUserProfile().first()?.deviceId
                ?: throw AppException.DeviceNotConfiguredException()

            // ۲. دریافت اطلاعات دستگاه از سرور
            val deviceDto = coreNetworkDataSource.getDevice(deviceId).getOrThrow()

            val deviceEntity = deviceDto.asEntity()
            val connectionEntities = deviceDto.deviceConnectionsDto.map { connectionDto ->
                connectionDto.asEntity(parentDeviceId = deviceDto.deviceId, deviceEntity.deviceType)
            }

            // ۴. ذخیره همزمان دستگاه و اتصالات آن در ترنزاکشن
            deviceDao.saveFullDevice(
                device = deviceEntity,
                connections = connectionEntities,
            )
        }.mapToAppException()
    }

    override suspend fun validateDeviceDate(deviceDateTime: String): Result<Unit> =
        withContext(ioDispatcher) {
            coreNetworkDataSource.validateDeviceDate(deviceDateTime)
                .mapToAppException()
        }

    override suspend fun validateOperatorSession(): Result<Unit> = withContext(ioDispatcher) {
        coreNetworkDataSource.validateOperatorSession().mapToAppException()
    }

    override suspend fun endOperatorSession(): Result<Unit> = withContext(ioDispatcher) {
        coreNetworkDataSource.endOperatorSession().mapToAppException()
    }
}
