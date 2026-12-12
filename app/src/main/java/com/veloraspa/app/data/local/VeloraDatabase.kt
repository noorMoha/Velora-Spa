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
    version = 7,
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

        private fun ensureDefaultUsers(db: SupportSQLiteDatabase) {
            db.execSQL(
                "UPDATE users SET role = 'admin', password = 'admin123' WHERE LOWER(email) = 'admin@veloraspa.com'"
            )
            db.execSQL(
                "INSERT INTO users (fullName, email, phone, password, role) " +
                        "SELECT 'Admin Manager', 'admin@veloraspa.com', '1234567890', 'admin123', 'admin' " +
                        "WHERE NOT EXISTS (SELECT 1 FROM users WHERE LOWER(email) = 'admin@veloraspa.com')"
            )

            db.execSQL(
                "UPDATE users SET role = 'customer', password = 'customer123' WHERE LOWER(email) = 'customer@veloraspa.com'"
            )
            db.execSQL(
                "INSERT INTO users (fullName, email, phone, password, role) " +
                        "SELECT 'Velora Customer', 'customer@veloraspa.com', '0500000000', 'customer123', 'customer' " +
                        "WHERE NOT EXISTS (SELECT 1 FROM users WHERE LOWER(email) = 'customer@veloraspa.com')"
            )
        }

        private fun ensureDefaultServices(db: SupportSQLiteDatabase) {
            val servicesSql = listOf(
                """
                INSERT OR IGNORE INTO services (id, name, category, price, duration, description, isActive)
                VALUES (
                    '1',
                    'Signature Massage',
                    'Massage',
                    120.0,
                    '60 min',
                    'Full-body relaxation massage with warm botanical oils',
                    1
                )
                """.trimIndent(),
                """
                INSERT OR IGNORE INTO services (id, name, category, price, duration, description, isActive)
                VALUES (
                    '2',
                    'Rose Facial',
                    'Facials',
                    95.0,
                    '45 min',
                    'Soothing rose extract facial for soft radiant skin',
                    1
                )
                """.trimIndent(),
                """
                INSERT OR IGNORE INTO services (id, name, category, price, duration, description, isActive)
                VALUES (
                    '3',
                    'Warm Bamboo Massage',
                    'Massage',
                    140.0,
                    '60 min',
                    'Deep tension relief using smooth warm bamboo strokes',
                    1
                )
                """.trimIndent(),
                """
                INSERT OR IGNORE INTO services (id, name, category, price, duration, description, isActive)
                VALUES (
                    '4',
                    'HydraFacial Glow',
                    'Facials',
                    110.0,
                    '50 min',
                    'Deep hydration and gentle resurfacing facial treatment',
                    1
                )
                """.trimIndent(),
                """
                INSERT OR IGNORE INTO services (id, name, category, price, duration, description, isActive)
                VALUES (
                    '5',
                    'Botanical Hair Repair',
                    'Hair',
                    85.0,
                    '45 min',
                    'Nourishing hair mask to restore smoothness and shine',
                    1
                )
                """.trimIndent(),
                """
                INSERT OR IGNORE INTO services (id, name, category, price, duration, description, isActive)
                VALUES (
                    '6',
                    'Scalp & Silk Gloss',
                    'Hair',
                    90.0,
                    '40 min',
                    'Calming scalp massage with lightweight silk conditioning',
                    1
                )
                """.trimIndent(),
                """
                INSERT OR IGNORE INTO services (id, name, category, price, duration, description, isActive)
                VALUES (
                    '7',
                    'Herbal Body Scrub',
                    'Body',
                    115.0,
                    '50 min',
                    'Gentle exfoliating body scrub for smooth skin texture',
                    1
                )
                """.trimIndent(),
                """
                INSERT OR IGNORE INTO services (id, name, category, price, duration, description, isActive)
                VALUES (
                    '8',
                    'Body Tone Renewal',
                    'Body',
                    130.0,
                    '60 min',
                    'Revitalizing body care treatment for firm, refreshed skin',
                    1
                )
                """.trimIndent()
            )

            servicesSql.forEach { sql ->
                db.execSQL(sql)
            }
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
                            ensureDefaultUsers(db)
                            ensureDefaultServices(db)
                        }

                        override fun onOpen(db: SupportSQLiteDatabase) {
                            super.onOpen(db)
                            ensureDefaultUsers(db)
                            ensureDefaultServices(db)
                        }
                    })
                    .build().also { INSTANCE = it }
            }
    }
}