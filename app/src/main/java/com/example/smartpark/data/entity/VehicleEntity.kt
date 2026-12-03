package com.example.smartpark.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vehicles",
    indices = [
        Index(value = ["plate"], unique = true)
    ]
)
data class VehicleEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val ownerName: String,

    val plate: String,

    val model: String,

    val color: String,

    val type: String,

    val isActive: Boolean = true,

    val isTemporary: Boolean = false,

    val temporaryType: String? = null,

    val startDate: String? = null,

    val endDate: String? = null,

    val usesPcdSpace: Boolean = false,

    val usesElderlySpace: Boolean = false,

    val usesDirectorateSpace: Boolean = false
)