package com.veloraspa.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bookings",
    foreignKeys = [
        ForeignKey(
            entity = Specialist::class,
            parentColumns = ["id"],
            childColumns = ["specialistId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ServiceEntity::class,
            parentColumns = ["id"],
            childColumns = ["serviceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("specialistId"),
        Index("serviceId"),
        Index("clientId")
    ]
)
data class BookingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val clientId: String,
    val serviceId: String,
    val specialistId: Int,
    val date: String,
    val time: String,
    val status: String = "Confirmed"
)