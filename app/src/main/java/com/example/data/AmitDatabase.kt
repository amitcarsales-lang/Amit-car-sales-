package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CarModel::class,
        CarVariant::class,
        EngineSpec::class,
        CarColour::class,
        MonthlyOffer::class,
        CustomerQuestion::class,
        CustomerLead::class,
        TestDrive::class,
        DeliveryChecklist::class,
        PdiChecklist::class,
        AppNotification::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AmitDatabase : RoomDatabase() {
    abstract fun amitDao(): AmitDao

    companion object {
        @Volatile
        private var INSTANCE: AmitDatabase? = null

        fun getDatabase(context: Context): AmitDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AmitDatabase::class.java,
                    "amit_car_sales_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
