
package com.example.smartpark.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "parking_configuration")
data class ParkingConfigurationEntity(

    @PrimaryKey
    val id: Int = 1,

    val totalCapacity: Int = 0,

    val commonSpaces: Int = 0,

    val pcdSpaces: Int = 0,

    val elderlySpaces: Int = 0,

    val directorateSpaces: Int = 0
)
