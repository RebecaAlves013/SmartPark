
package com.example.smartpark.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.smartpark.data.entity.ParkingConfigurationEntity

@Dao
interface ParkingConfigurationDao {

    @Query("SELECT * FROM parking_configuration WHERE id = 1")
    suspend fun getConfiguration(): ParkingConfigurationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveConfiguration(
        configuration: ParkingConfigurationEntity
    )
}
