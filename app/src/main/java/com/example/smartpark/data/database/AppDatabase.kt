
package com.example.smartpark.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.smartpark.data.dao.AccessRecordDao
import com.example.smartpark.data.dao.ParkingConfigurationDao
import com.example.smartpark.data.dao.VehicleDao
import com.example.smartpark.data.entity.AccessRecordEntity
import com.example.smartpark.data.entity.ParkingConfigurationEntity
import com.example.smartpark.data.entity.VehicleEntity

@Database(
    entities = [
        VehicleEntity::class,
        AccessRecordEntity::class,
        ParkingConfigurationEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun vehicleDao(): VehicleDao

    abstract fun accessRecordDao(): AccessRecordDao

    abstract fun parkingConfigurationDao(): ParkingConfigurationDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS access_records (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        plate TEXT NOT NULL,
                        entryDateTime TEXT NOT NULL,
                        exitDateTime TEXT,
                        parkingType TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_access_records_plate ON access_records(plate)"
                )

                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_access_records_exitDateTime ON access_records(exitDateTime)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE access_records ADD COLUMN isVisitor INTEGER NOT NULL DEFAULT 0"
                )

                db.execSQL(
                    "ALTER TABLE access_records ADD COLUMN visitorName TEXT"
                )

                db.execSQL(
                    "ALTER TABLE access_records ADD COLUMN visitReason TEXT"
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS parking_configuration (
                        id INTEGER NOT NULL PRIMARY KEY,
                        totalCapacity INTEGER NOT NULL,
                        commonSpaces INTEGER NOT NULL,
                        pcdSpaces INTEGER NOT NULL,
                        elderlySpaces INTEGER NOT NULL,
                        directorateSpaces INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE vehicles ADD COLUMN usesPcdSpace INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE vehicles ADD COLUMN usesElderlySpace INTEGER NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE vehicles ADD COLUMN usesDirectorateSpace INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smartpark_database"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5
                    )
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}
