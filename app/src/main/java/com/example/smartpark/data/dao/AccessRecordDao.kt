
package com.example.smartpark.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.smartpark.data.entity.AccessRecordEntity

@Dao
interface AccessRecordDao {

    @Insert
    suspend fun insert(record: AccessRecordEntity): Long

    @Query(
        """
        SELECT * FROM access_records
        WHERE plate = :plate
        AND exitDateTime IS NULL
        ORDER BY id DESC
        LIMIT 1
        """
    )
    suspend fun findOpenRecord(plate: String): AccessRecordEntity?

    @Query(
        """
        UPDATE access_records
        SET exitDateTime = :exitDateTime
        WHERE id = :recordId
        AND exitDateTime IS NULL
        """
    )
    suspend fun registerExit(
        recordId: Long,
        exitDateTime: String
    ): Int

    @Query(
        """
        SELECT * FROM access_records
        ORDER BY id DESC
        """
    )
    suspend fun getAllRecords(): List<AccessRecordEntity>

    @Query(
        """
        SELECT COUNT(*) FROM access_records
        WHERE exitDateTime IS NULL
        """
    )
    suspend fun countVehiclesInside(): Int
}
