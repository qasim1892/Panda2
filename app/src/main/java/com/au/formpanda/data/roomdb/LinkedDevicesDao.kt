package com.au.formpanda.data.roomdb

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.au.formpanda.feature.linkeddevices.presentation.model.ActiveDeviceResponse

@Dao
interface LinkedDevicesDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun saveDevicesLocally(deviceResponse: List<ActiveDeviceResponse>)

    @Query("SELECT * FROM devices_table")
    fun getLocalDevices(): List<ActiveDeviceResponse>

    @Query("DELETE FROM devices_table")
    fun clearLocalDevicesTable()

    @Query("DELETE FROM devices_table where deviceId=:deviceId")
    fun clearLocalDeviceById(deviceId: String)

}