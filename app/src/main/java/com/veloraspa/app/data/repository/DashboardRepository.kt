package com.veloraspa.app.data.repository

import com.veloraspa.app.data.local.BookingDao
import com.veloraspa.app.data.local.PopularServiceStat
import com.veloraspa.app.data.local.SpecialistDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


data class DashboardStats(
    val todayBookingsCount: Int = 0,
    val pendingBookingsCount: Int = 0,
    val activeSpecialistsCount: Int = 0,
    val popularServices: List<PopularServiceStat> = emptyList()
)

class DashboardRepository(
    private val bookingDao: BookingDao,
    private val specialistDao: SpecialistDao
) {


    private fun getTodayDateString(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Date())
    }

    fun getTodayBookingsCount(today: String = getTodayDateString()): Flow<Int> {
        return bookingDao.getTodayBookingsCount(today)
    }

    fun getPendingBookingsCount(status: String = "Pending"): Flow<Int> {
        return bookingDao.getBookingsCountByStatus(status)
    }

    fun getActiveSpecialistsCount(): Flow<Int> {
        return specialistDao.getActiveSpecialistsCount()
    }

    fun getPopularServices(limit: Int = 5): Flow<List<PopularServiceStat>> {
        return bookingDao.getPopularServices(limit)
    }


    fun getDashboardStats(
        today: String = getTodayDateString(),
        pendingStatus: String = "Pending",
        popularLimit: Int = 5
    ): Flow<DashboardStats> {
        return combine(
            bookingDao.getTodayBookingsCount(today),
            bookingDao.getBookingsCountByStatus(pendingStatus),
            specialistDao.getActiveSpecialistsCount(),
            bookingDao.getPopularServices(popularLimit)
        ) { todayCount, pendingCount, activeSpecialists, popularList ->
            DashboardStats(
                todayBookingsCount = todayCount,
                pendingBookingsCount = pendingCount,
                activeSpecialistsCount = activeSpecialists,
                popularServices = popularList
            )
        }
    }
}