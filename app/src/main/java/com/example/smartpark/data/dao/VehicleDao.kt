package com.example.smartpark.data.dao


import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.smartpark.data.entity.VehicleEntity

@Dao
interface VehicleDao {

    @Insert
    suspend fun insert(vehicle: VehicleEntity): Long

    @Update
    suspend fun update(vehicle: VehicleEntity)

    @Query("SELECT * FROM vehicles WHERE plate = :plate LIMIT 1")
    suspend fun findByPlate(plate: String): VehicleEntity?

    @Query("SELECT * FROM vehicles WHERE ownerName = :ownerName")
    suspend fun getVehiclesByOwner(ownerName: String): List<VehicleEntity>

    @Query(
        "SELECT COUNT(*) FROM vehicles " +
                "WHERE ownerName = :ownerName AND isActive = 1"
    )
    suspend fun countActiveVehicles(ownerName: String): Int

    @Query("SELECT * FROM vehicles ORDER BY model ASC")
    suspend fun getAllVehicles(): List<VehicleEntity>
}
