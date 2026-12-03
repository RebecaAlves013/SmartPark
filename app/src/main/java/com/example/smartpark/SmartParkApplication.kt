
package com.example.smartpark

import android.app.Application
import com.example.smartpark.data.database.AppDatabase
import com.example.smartpark.data.repository.VehicleRepository

class SmartParkApplication : Application() {

    val database by lazy {
        AppDatabase.getDatabase(this)
    }

    val vehicleRepository by lazy {
        VehicleRepository(
            vehicleDao = database.vehicleDao(),
            accessRecordDao = database.accessRecordDao(),
            parkingConfigurationDao = database.parkingConfigurationDao()
        )
    }
}
