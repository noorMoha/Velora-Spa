package com.veloraspa.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity)

    @Query("SELECT * FROM bookings ORDER BY date DESC, time DESC")
    fun getAllBookings(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE clientId = :clientId ORDER BY date DESC, time DESC")
    fun getBookingsByClient(clientId: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE status = :status ORDER BY date DESC, time DESC")
    fun getBookingsByStatus(status: String): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE id = :bookingId")
    fun getBookingById(bookingId: Int): Flow<BookingEntity?>

    // Status is one of BookingStatus: Confirmed / Completed / Cancelled
    @Query("UPDATE bookings SET status = :status WHERE id = :bookingId")
    suspend fun updateBookingStatus(bookingId: Int, status: String)


    @Query("SELECT COUNT(*) FROM bookings WHERE date = :today AND status != 'Cancelled'")
    fun getTodayBookingsCount(today: String): Flow<Int>


    @Query("SELECT COUNT(*) FROM bookings WHERE status = :status")
    fun getBookingsCountByStatus(status: String = "Pending"): Flow<Int>


    @Query(
        """
        SELECT s.id AS serviceId,
               s.name AS serviceName,
               s.category AS category,
               s.price AS price,
               COUNT(b.id) AS bookingCount
        FROM services s
        LEFT JOIN bookings b ON s.id = b.serviceId AND b.status != 'Cancelled'
        WHERE s.isActive = 1
        GROUP BY s.id
        ORDER BY bookingCount DESC, s.name ASC
        LIMIT :limit
        """
    )
    fun getPopularServices(limit: Int = 5): Flow<List<PopularServiceStat>>
}
data class PopularServiceStat(
    val serviceId: String,
    val serviceName: String,
    val category: String,
    val price: Double,
    val bookingCount: Int
)
