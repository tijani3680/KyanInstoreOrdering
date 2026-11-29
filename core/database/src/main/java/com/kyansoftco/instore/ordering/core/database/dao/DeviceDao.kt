package com.kyansoftco.instore.ordering.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.kyansoftco.instore.ordering.core.database.entity.DeviceConnectionEntity
import com.kyansoftco.instore.ordering.core.database.entity.DeviceEntity
import com.kyansoftco.instore.ordering.core.database.model.HardwareLocationType
import com.kyansoftco.instore.ordering.core.database.model.HardwareType
import com.kyansoftco.instore.ordering.core.database.model.PosDeviceType
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {

    @Upsert
    suspend fun upsertDevice(device: DeviceEntity)

    @Upsert
    suspend fun upsertDeviceConnections(connections: List<DeviceConnectionEntity>)

    @Query("DELETE FROM device_connections WHERE deviceId = :deviceId")
    suspend fun clearConnectionsForDevice(deviceId: String)

    @Transaction
    suspend fun saveFullDevice(
        device: DeviceEntity,
        connections: List<DeviceConnectionEntity>,
    ) {
        upsertDevice(device)
        clearConnectionsForDevice(device.deviceId)
        upsertDeviceConnections(connections)
    }

    // ==========================================
    // QUERIES FOR CONNECTIONS / PERIPHERALS
    // ==========================================

    /**
     * دریافت تمام اتصالات یک دستگاه به صورت Flow
     */
    @Query("SELECT * FROM device_connections WHERE deviceId = :deviceId ORDER BY sequence ASC")
    fun getConnectionsFlow(deviceId: String): Flow<List<DeviceConnectionEntity>>

    /**
     * دریافت اتصالات بر اساس نوع سخت‌افزار (مثلاً فقط کارتخوان یا فقط پرینتر)
     * نکته: می‌توان نوع Enum را مستقیم پاس داد، Room به صورت خودکار آن را به Int تبدیل می‌کند.
     */
    @Query("SELECT * FROM device_connections WHERE deviceId = :deviceId AND hardwareType = :hardwareType ORDER BY sequence ASC")
    fun getConnectionsByTypeFlow(
        deviceId: String,
        hardwareType: HardwareType,
    ): Flow<List<DeviceConnectionEntity>>

    /**
     * دریافت تمام کارتخوان‌های یک دستگاه (Payment Terminals)
     */
    @Query("SELECT * FROM device_connections WHERE deviceId = :deviceId AND hardwareType = 'PAYMENT' ORDER BY sequence ASC")
    fun getPaymentConnectionsFlow(deviceId: String): Flow<List<DeviceConnectionEntity>>

    /**
     * دریافت تمام پرینترهای یک دستگاه (Printers)
     */
    @Query("SELECT * FROM device_connections WHERE deviceId = :deviceId AND hardwareType = 'PRINTER' ORDER BY sequence ASC")
    fun getPrinterConnectionsFlow(deviceId: String): Flow<List<DeviceConnectionEntity>>

    /**
     * دریافت اولین/اصلی‌ترین پرینتر دستگاه (یک مورد)
     */
    @Query("SELECT * FROM device_connections WHERE deviceId = :deviceId AND hardwareType = 'PRINTER' ORDER BY sequence ASC LIMIT 1")
    suspend fun getPrimaryPrinter(deviceId: String): DeviceConnectionEntity?

    /**
     * دریافت اولین/اصلی‌ترین دستگاه پز (یک مورد)
     */
    @Query("SELECT * FROM device_connections WHERE deviceId = :deviceId AND hardwareType = 'PAYMENT' ORDER BY sequence ASC LIMIT 1")
    suspend fun getPrimaryPaymentConnection(deviceId: String): DeviceConnectionEntity?

    /**
     * دریافت اتصالات ترکیبی بر اساس نوع سخت‌افزار و موقعیت (مثلا: کارتخوان توکار/Embedded)
     */
    @Query(
        """
        SELECT * FROM device_connections 
        WHERE deviceId = :deviceId 
          AND hardwareType = :hardwareType 
          AND hardwareLocationType = :locationType 
        ORDER BY sequence ASC
    """,
    )
    suspend fun getConnectionsByTypeAndLocation(
        deviceId: String,
        hardwareType: HardwareType,
        locationType: HardwareLocationType,
    ): List<DeviceConnectionEntity>

    @Query(
        """
    SELECT * FROM device_connections 
    WHERE deviceId = :deviceId 
      AND hardwareType = 'PAYMENT' 
      AND pos_posDeviceType = :posDeviceType 
    LIMIT 1
""",
    )
    suspend fun getPaymentConnectionByPosDeviceType(
        deviceId: String,
        posDeviceType: PosDeviceType,
    ): DeviceConnectionEntity?
}
