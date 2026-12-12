package com.veloraspa.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.veloraspa.app.data.UserDao
import com.veloraspa.app.data.UserEntity

@Database(
    entities = [
        Specialist::class,
        Favorite::class,
        ServiceEntity::class,
        BookingEntity::class,
        UserEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class VeloraDatabase : RoomDatabase() {

    abstract fun specialistDao(): SpecialistDao

    abstract fun favoriteDao(): FavoriteDao

    abstract fun serviceDao(): ServiceDao

    abstract fun bookingDao(): BookingDao

    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: VeloraDatabase? = null

        private fun ensureDefaultAdmin(db: SupportSQLiteDatabase) {
            db.execSQL(
                "UPDATE users SET role = 'admin', password = 'admin123' WHERE LOWER(email) = 'admin@veloraspa.com'"
            )
            db.execSQL(
                "INSERT INTO users (fullName, email, phone, password, role) " +
                        "SELECT 'Admin Manager', 'admin@veloraspa.com', '1234567890', 'admin123', 'admin' " +
                        "WHERE NOT EXISTS (SELECT 1 FROM users WHERE LOWER(email) = 'admin@veloraspa.com')"
            )
        }

        fun getDatabase(context: Context): VeloraDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VeloraDatabase::class.java,
                    "velora_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            ensureDefaultAdmin(db)
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            ensureDefaultAdmin(db)
                        }
                    })
                    .build().also { INSTANCE = it }
            }
    }
}