package com.veloraspa.app.data.repository

import com.veloraspa.app.data.local.BookingDao
import com.veloraspa.app.data.local.BookingEntity

class BookingRepository(private val bookingDao: BookingDao) {
    suspend fun insertBooking(booking: BookingEntity) {
        bookingDao.insertBooking(booking)
    }
}