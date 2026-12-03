
package com.example.smartpark.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "access_records",
    indices = [
        Index(value = ["plate"]),
        Index(value = ["exitDateTime"])
    ]
)
data class AccessRecordEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val plate: String,

    val entryDateTime: String,

    val exitDateTime: String? = null,

    val parkingType: String,

    val isVisitor: Boolean = false,

    val visitorName: String? = null,

    val visitReason: String? = null
)
