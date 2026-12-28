package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.Attachment
import com.example.data.model.BillSplit
import com.example.data.model.EbBill
import com.example.data.model.Home
import com.example.data.model.Meter
import com.example.data.model.MeterReading
import com.example.data.model.Payment

@Database(
    entities = [
        Home::class,
        Meter::class,
        MeterReading::class,
        EbBill::class,
        BillSplit::class,
        Payment::class,
        Attachment::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun ebDao(): EbDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "eb_split_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
