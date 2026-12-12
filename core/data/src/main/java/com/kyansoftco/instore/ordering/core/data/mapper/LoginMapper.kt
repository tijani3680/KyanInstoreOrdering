package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.database.entity.UserProfileEntity
import com.kyansoftco.instore.ordering.core.database.model.DeviceType
import com.kyansoftco.instore.ordering.core.model.LoginCredentials
import com.kyansoftco.instore.ordering.core.model.UserSession
import com.kyansoftco.instore.ordering.core.network.model.LoginRequestDto
import com.kyansoftco.instore.ordering.core.network.model.LoginResponseDto

internal fun LoginCredentials.asNetworkDto(): LoginRequestDto = LoginRequestDto(
    username = username,
    password = password,
    connectedDeviceName = deviceName,
    deviceId = deviceId,
    deviceSession = deviceSession,
    localDateTime = localDateTime,
)

internal fun LoginResponseDto.asExternalModel(): UserSession = UserSession(
    deviceId = deviceId,
    deviceType = UserSession.UserDeviceType.fromDeviceTypeValue(deviceType),
    deviceSession = deviceSession,
    deviceName = displayName,
    operatorId = operatorId,
    workerId = workerId,
    workerFullName = workerFullName,
    username = username,
    accessToken = accessToken,
    displayName = displayName,
    retailStoreId = retailStoreId,
    workstationId = workstationId,
    targetRetailStoreId = targetRetailStoreId,
    targetRetailStoreName = targetRetailStoreName,
)

internal fun UserSession.asEntity(): UserProfileEntity = UserProfileEntity(
    operatorId = operatorId,
    workerId = workerId,
    workerFullName = workerFullName,
    username = username,
    displayName = displayName,
    deviceId = deviceId,
    deviceName = deviceName,
    deviceType = deviceType.asEntity(),
    retailStoreId = retailStoreId,
    workstationId = workstationId,
    targetRetailStoreId = targetRetailStoreId,
    targetRetailStoreName = targetRetailStoreName,
)

internal fun UserProfileEntity.asExternalModel(): UserSession = UserSession(
    deviceId = deviceId,
    deviceType = deviceType.asExternalModel(),
    deviceSession = null,
    deviceName = deviceName,
    operatorId = operatorId,
    workerId = workerId,
    workerFullName = workerFullName,
    username = username,
    accessToken = "",
    displayName = displayName,
    retailStoreId = retailStoreId,
    workstationId = workstationId,
    targetRetailStoreId = targetRetailStoreId,
    targetRetailStoreName = targetRetailStoreName,
)

internal fun DeviceType.asExternalModel(): UserSession.UserDeviceType = when (this) {
    DeviceType.ANDROID -> UserSession.UserDeviceType.ANDROID
    DeviceType.KIOSK -> UserSession.UserDeviceType.KIOSK
    DeviceType.ANDROID_SEP_V1 -> UserSession.UserDeviceType.ANDROID_SEP_V1
    DeviceType.ANDROID_BEH_PARDAKHT_MELLAT_V1 -> UserSession.UserDeviceType.ANDROID_BEH_PARDAKHT_MELLAT_V1
}

internal fun UserSession.UserDeviceType.asEntity(): DeviceType = when (this) {
    UserSession.UserDeviceType.ANDROID -> DeviceType.ANDROID
    UserSession.UserDeviceType.KIOSK -> DeviceType.KIOSK
    UserSession.UserDeviceType.ANDROID_SEP_V1 -> DeviceType.ANDROID_SEP_V1
    UserSession.UserDeviceType.ANDROID_BEH_PARDAKHT_MELLAT_V1 -> DeviceType.ANDROID_BEH_PARDAKHT_MELLAT_V1
}
