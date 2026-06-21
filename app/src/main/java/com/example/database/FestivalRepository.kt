package com.example.database

import kotlinx.coroutines.flow.Flow

class FestivalRepository(private val database: AppDatabase) {
    private val userDao = database.userDao()
    private val bookingDao = database.bookingDao()
    private val scheduleDao = database.scheduleSlotDao()

    // ---- Users ----
    suspend fun getUserByEmail(email: String): UserEntity? {
        return userDao.getUserByEmail(email)
    }

    suspend fun registerUser(user: UserEntity): Long {
        return userDao.insertUser(user)
    }

    fun getAllUsersFlow(): Flow<List<UserEntity>> {
        return userDao.getAllUsersFlow()
    }

    suspend fun updateUserAdminStatus(userId: Int, isAdmin: Boolean) {
        userDao.updateUserAdminStatus(userId, isAdmin)
    }

    suspend fun deleteUser(userId: Int) {
        userDao.deleteUser(userId)
    }

    // ---- Bookings ----
    fun getAllBookingsFlow(): Flow<List<BookingEntity>> {
        return bookingDao.getAllBookingsFlow()
    }

    fun getBookingsForUserFlow(userId: Int): Flow<List<BookingEntity>> {
        return bookingDao.getBookingsForUserFlow(userId)
    }

    suspend fun createBooking(booking: BookingEntity): Long {
        return bookingDao.insertBooking(booking)
    }

    suspend fun updateVerificationStatus(bookingId: Int, status: String) {
        bookingDao.updateVerificationStatus(bookingId, status)
    }

    suspend fun refundBooking(bookingId: Int) {
        bookingDao.refundBooking(bookingId)
    }

    suspend fun deleteBooking(bookingId: Int) {
        bookingDao.deleteBooking(bookingId)
    }

    // ---- Schedules ----
    fun getAllCustomSchedulesFlow(): Flow<List<ScheduleSlotEntity>> {
        return scheduleDao.getAllCustomSchedulesFlow()
    }

    suspend fun addCustomSchedule(schedule: ScheduleSlotEntity): Long {
        return scheduleDao.insertSchedule(schedule)
    }

    suspend fun deleteCustomSchedule(scheduleId: Int) {
        scheduleDao.deleteSchedule(scheduleId)
    }
}
