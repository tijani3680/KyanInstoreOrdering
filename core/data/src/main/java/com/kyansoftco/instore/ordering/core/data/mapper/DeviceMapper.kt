package com.kyansoftco.instore.ordering.core.data.mapper

import com.kyansoftco.instore.ordering.core.database.entity.DeviceConnectionEntity
import com.kyansoftco.instore.ordering.core.database.entity.DeviceEntity
import com.kyansoftco.instore.ordering.core.database.model.DeviceType
import com.kyansoftco.instore.ordering.core.database.model.HardwareLocationType
import com.kyansoftco.instore.ordering.core.database.model.HardwareType
import com.kyansoftco.instore.ordering.core.database.model.PosDeviceType
import com.kyansoftco.instore.ordering.core.database.model.PosNetworkConfigEmbedded
import com.kyansoftco.instore.ordering.core.model.PaymentMethod
import com.kyansoftco.instore.ordering.core.model.PaymentMethodCategory
import com.kyansoftco.instore.ordering.core.model.PaymentTerminalType
import com.kyansoftco.instore.ordering.core.network.model.DeviceConnectionDto
import com.kyansoftco.instore.ordering.core.network.model.DeviceInfoResponseDto

internal fun DeviceInfoResponseDto.asEntity(): DeviceEntity =
    DeviceEntity(
        deviceId = deviceId,
        retailStoreId = retailStoreId.toLong(),
        deviceName = deviceName,
        deviceType = DeviceType.fromValue(deviceType),
        isActive = isActive,
        description = description,
    )

internal fun DeviceConnectionDto.asEntity(parentDeviceId: String, deviceType: DeviceType): DeviceConnectionEntity {
    return DeviceConnectionEntity(
        deviceId = deviceId ?: parentDeviceId,
        sequence = sequence,
        hardwareType = HardwareType.fromValue(connectionType),
        hardwareLocationType = HardwareLocationType.fromValue(location),
        connectionName = connectionName,
        tenderId = tenderId?.toLong(),
        tenderName = tenderName,
        virtualWalletId = virtualWalletId,
        rawConnectionString = connectionRaw,
        posConfig = PosNetworkConfigEmbedded.fromConnectionString(connectionRaw, deviceType),
    )
}

internal fun DeviceConnectionEntity.asExternalModel(): PaymentMethod {
    val category = resolveCategory(hardwareType = hardwareType, virtualWalletId = virtualWalletId)

    val displayTitle = connectionName
        ?: tenderName
        ?: if (hardwareType == HardwareType.PAYMENT) "کارتخوان بانکی" else "پرداخت اینترنتی"

    val terminalType = when (posConfig.posDeviceType) {
        PosDeviceType.SAMAN_LINUX -> PaymentTerminalType.SAMAN_POS
        PosDeviceType.SAMAN_SMART_POS -> PaymentTerminalType.SAMAN_SMART_POS
        PosDeviceType.UNKNOWN -> PaymentTerminalType.UNKNOWN
        PosDeviceType.BEH_PARDAKHT_MELLAT_SMART_POS -> PaymentTerminalType.BEH_PARDAKHT_MELLAT_SMART_POS
    }
    val displaySubtitle = when (category) {
        PaymentMethodCategory.POS_TERMINAL -> posTerminalSubtitle(terminalType, posConfig.ipAddress)
        PaymentMethodCategory.WALLET -> "پرداخت سریع از طریق اعتباری/کیف پول"
        PaymentMethodCategory.ONLINE_QR -> "اسکن کد QR یا درگاه آنلاین"
    }

    return PaymentMethod(
        id = id.toString(),
        tenderId = tenderId,
        category = category,
        terminalType = terminalType,
        title = displayTitle,
        subtitle = displaySubtitle,
        isEnabled = true,
    )
}

/**
 * Subtitle for a POS_TERMINAL payment method. SAMAN_POS is a network device and
 * should always have an IP — a null IP there means a real configuration problem,
 * so it gets an explicit warning instead of a blank subtitle. SAMAN_SMART_POS is
 * an Android-based terminal that doesn't use a network IP at all, so a null IP
 * there is expected and gets a normal descriptive label, not a warning.
 */
private fun posTerminalSubtitle(terminalType: PaymentTerminalType, ipAddress: String?): String =
    when (terminalType) {
        PaymentTerminalType.SAMAN_POS ->
            ipAddress
                ?.let { ip -> "IP: $ip" }
                ?: "آدرس IP دستگاه تنظیم نشده است"

        PaymentTerminalType.SAMAN_SMART_POS -> "دستگاه کارتخوان هوشمند اندرویدی"

        PaymentTerminalType.UNKNOWN ->
            ipAddress
                ?.let { ip -> "IP: $ip" }
                ?: "کارتخوان بانکی"

        PaymentTerminalType.BEH_PARDAKHT_MELLAT_SMART_POS -> "دستگاه کارتخوان هوشمند اندرویدی"
    }

private fun resolveCategory(
    hardwareType: HardwareType,
    virtualWalletId: String?,
): PaymentMethodCategory {
    return when {
        !virtualWalletId.isNullOrBlank() -> PaymentMethodCategory.WALLET
        hardwareType == HardwareType.PAYMENT -> PaymentMethodCategory.POS_TERMINAL
        else -> PaymentMethodCategory.ONLINE_QR
    }
}

internal fun PaymentTerminalType.toPosDeviceType(): PosDeviceType = when (this) {
    PaymentTerminalType.SAMAN_POS -> PosDeviceType.SAMAN_LINUX
    PaymentTerminalType.SAMAN_SMART_POS -> PosDeviceType.SAMAN_SMART_POS
    else -> PosDeviceType.UNKNOWN
}
