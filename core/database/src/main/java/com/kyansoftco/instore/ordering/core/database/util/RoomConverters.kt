package com.kyansoftco.instore.ordering.core.database.util

import androidx.room.TypeConverter
import com.kyansoftco.instore.ordering.core.database.model.DeviceType
import com.kyansoftco.instore.ordering.core.database.model.HardwareLocationType
import com.kyansoftco.instore.ordering.core.database.model.HardwareType
import com.kyansoftco.instore.ordering.core.database.model.PosCommunicationProtocol
import com.kyansoftco.instore.ordering.core.database.model.PosDeviceType
import com.kyansoftco.instore.ordering.core.model.cart.CartItemSource
import java.math.BigDecimal

class RoomConverters {

    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? {
        return value?.toPlainString()
    }

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? {
        return value?.let { BigDecimal(it) } ?: BigDecimal.ZERO
    }

    // DeviceType
    @TypeConverter
    fun fromDeviceType(deviceType: DeviceType): String = deviceType.name

    @TypeConverter
    fun toDeviceType(value: String): DeviceType =
        runCatching { DeviceType.valueOf(value) }.getOrDefault(DeviceType.KIOSK)

    // HardwareType
    @TypeConverter
    fun fromHardwareType(type: HardwareType): String = type.name

    @TypeConverter
    fun toHardwareType(value: String): HardwareType =
        runCatching { HardwareType.valueOf(value) }.getOrDefault(HardwareType.UNKNOWN)

    // HardwareLocationType
    @TypeConverter
    fun fromHardwareLocationType(location: HardwareLocationType): String = location.name

    @TypeConverter
    fun toHardwareLocationType(value: String): HardwareLocationType =
        runCatching { HardwareLocationType.valueOf(value) }.getOrDefault(HardwareLocationType.UNKNOWN)

    // PosDeviceType
    @TypeConverter
    fun fromPosDeviceType(type: PosDeviceType): String = type.name

    @TypeConverter
    fun toPosDeviceType(value: String): PosDeviceType =
        runCatching { PosDeviceType.valueOf(value) }.getOrDefault(PosDeviceType.UNKNOWN)

    // PosCommunicationProtocol
    @TypeConverter
    fun fromPosCommunicationProtocol(protocol: PosCommunicationProtocol): String = protocol.name

    @TypeConverter
    fun toPosCommunicationProtocol(value: String): PosCommunicationProtocol =
        runCatching { PosCommunicationProtocol.valueOf(value) }.getOrDefault(
            PosCommunicationProtocol.UNKNOWN,
        )

    //  CartItemSource

    @TypeConverter
    fun fromCartItemSource(cartItemSource: CartItemSource): String = cartItemSource.name

    @TypeConverter
    fun toCartItemSource(value: String): CartItemSource =
        runCatching { CartItemSource.valueOf(value) }.getOrDefault(CartItemSource.LOCAL)
}
