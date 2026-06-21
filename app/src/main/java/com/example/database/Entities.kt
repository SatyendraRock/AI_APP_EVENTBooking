package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val email: String,
    val fullName: String,
    val passwordHash: String,
    val phone: String,
    val address: String,
    val isAdmin: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val ticketId: String, // format: NEO-2026-XXXXXX
    val userId: Int, // Refers to UserEntity.id
    val fullName: String,
    val email: String,
    val phone: String,
    val address: String,
    val ticketTierId: String, // early_bird, regular, vip_pass
    val pricePaid: Double,
    val idCardType: String, // Passport, State ID, Driver's License
    val idCardUri: String, // URI or description of mock image
    val verificationStatus: String, // PENDING, APPROVED, REJECTED
    val razorpayPaymentId: String, // pay_XYZ
    val razorpaySignature: String, // sig_XYZ
    val createdAt: Long = System.currentTimeMillis(),
    val isRefunded: Boolean = false
)

@Entity(tableName = "custom_schedules")
data class ScheduleSlotEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val day: Int, // 1, 2, or 3
    val stage: String,
    val time: String,
    val artistName: String,
    val subGenre: String,
    val isHeadliner: Boolean = false
)
