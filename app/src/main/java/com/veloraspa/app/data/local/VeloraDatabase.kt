package com.veloraspa.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Specialist::class, Favorite::class, ServiceEntity::class, BookingEntity::class],
    version = 4,
    exportSchema = false
)
abstract class VeloraDatabase : RoomDatabase() {

    abstract fun specialistDao(): SpecialistDao

    abstract fun favoriteDao(): FavoriteDao

    abstract fun serviceDao(): ServiceDao

    abstract fun bookingDao(): BookingDao

    companion object {
        @Volatile
        private var INSTANCE: VeloraDatabase? = null

        fun getDatabase(context: Context): VeloraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VeloraDatabase::class.java,
                    "velora_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { INSTANCE = it }
            }
    }
}