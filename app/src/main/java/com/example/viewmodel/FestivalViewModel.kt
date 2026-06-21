package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.database.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

class FestivalViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: FestivalRepository

    // ---- STATE MANAGEMENT ----
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    // Authentication Helper Screens
    private val _otpCode = MutableStateFlow<String?>(null)
    val otpCode: StateFlow<String?> = _otpCode.asStateFlow()

    private val _otpStatusMessage = MutableStateFlow("")
    val otpStatusMessage: StateFlow<String> = _otpStatusMessage.asStateFlow()

    // State flow lists from Repository
    val allUsers: StateFlow<List<UserEntity>>
    val allBookings: StateFlow<List<BookingEntity>>
    val customSchedules: StateFlow<List<ScheduleSlotEntity>>

    // User's private bookings
    val userBookings: StateFlow<List<BookingEntity>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = FestivalRepository(database)

        // Setup reactive stream flows
        allUsers = repository.getAllUsersFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        allBookings = repository.getAllBookingsFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        customSchedules = repository.getAllCustomSchedulesFlow()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        userBookings = _currentUser
            .flatMapLatest { user ->
                if (user != null) {
                    repository.getBookingsForUserFlow(user.id)
                } else {
                    flowOf(emptyList())
                }
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

        // Seed default records on first launch
        seedInitialDatabase()
    }

    private fun seedInitialDatabase() {
        viewModelScope.launch {
            // Check if admin user exists, if not register seeds
            val existingAdmin = repository.getUserByEmail("admin@neonoasis.com")
            if (existingAdmin == null) {
                // 1. Seed Accounts
                val adminId = repository.registerUser(
                    UserEntity(
                        email = "admin@neonoasis.com",
                        fullName = "Neon Admin",
                        passwordHash = "admin123",
                        phone = "+1 (760) 555-0199",
                        address = "Mirage Main Stage Control Center, Palm Springs, CA",
                        isAdmin = true
                    )
                )

                val user1Id = repository.registerUser(
                    UserEntity(
                        email = "raver1@neonoasis.com",
                        fullName = "Marcus Koz Landry",
                        passwordHash = "raver123",
                        phone = "+1 (213) 555-8831",
                        address = "42 Silicon Glen, Los Angeles, CA",
                        isAdmin = false
                    )
                )

                val user2Id = repository.registerUser(
                    UserEntity(
                        email = "vip@neonoasis.com",
                        fullName = "Seraphina Vance",
                        passwordHash = "vip123",
                        phone = "+1 (415) 555-4032",
                        address = "Penthouse Suite, Sunset Plaza, San Francisco, CA",
                        isAdmin = false
                    )
                )

                // 2. Seed Bookings
                repository.createBooking(
                    BookingEntity(
                        ticketId = "NEO-2026-X83921",
                        userId = user1Id.toInt(),
                        fullName = "Marcus Koz Landry",
                        email = "raver1@neonoasis.com",
                        phone = "+1 (213) 555-8831",
                        address = "42 Silicon Glen, Los Angeles, CA",
                        ticketTierId = "regular",
                        pricePaid = 349.0,
                        idCardType = "Driver's License",
                        idCardUri = "MOCK_DRIVERS_LICENSE_OK",
                        verificationStatus = "APPROVED",
                        razorpayPaymentId = "pay_N8z18dJg0K8aB1",
                        razorpaySignature = "sig_N8z18dJg0K8aB1"
                    )
                )

                repository.createBooking(
                    BookingEntity(
                        ticketId = "NEO-2026-V98322",
                        userId = user2Id.toInt(),
                        fullName = "Seraphina Vance",
                        email = "vip@neonoasis.com",
                        phone = "+1 (415) 555-4032",
                        address = "Penthouse Suite, Sunset Plaza, San Francisco, CA",
                        ticketTierId = "vip_pass",
                        pricePaid = 799.0,
                        idCardType = "Passport",
                        idCardUri = "MOCK_PASSPORT_PENDING",
                        verificationStatus = "PENDING",
                        razorpayPaymentId = "pay_N92k1dLp1X9aK2",
                        razorpaySignature = "sig_N92k1dLp1X9aK2"
                    )
                )

                // 3. Seed Custom Schedule
                repository.addCustomSchedule(
                    ScheduleSlotEntity(
                        day = 1,
                        stage = "Oasis Garden",
                        time = "11:15 PM - 12:30 AM",
                        artistName = "Luttrell",
                        subGenre = "Anjunadeep Progressive",
                        isHeadliner = false
                    )
                )
            }
        }
    }

    // ---- AUTHENTICATION INTERFACES ----

    // Generate random 6-digit simulated OTP and notify in-app
    fun triggerSimulatedOtp(email: String) {
        val randomOtp = (100000..999999).random().toString()
        _otpCode.value = randomOtp
        _otpStatusMessage.value = "SIMULATED EMAIL NOTIFICATION: Security code is $randomOtp. Please enter it to complete authentication."
    }

    fun clearOtp() {
        _otpCode.value = null
        _otpStatusMessage.value = ""
    }

    fun loginUser(email: String, passwordHash: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserByEmail(email)
            if (user != null && user.passwordHash == passwordHash) {
                _currentUser.value = user
                _isLoggedIn.value = true
                onResult(true, "Signed in successfully as ${user.fullName}!")
            } else {
                onResult(false, "Invalid credentials. Please verify your email and pass-token.")
            }
        }
    }

    fun registerNewUser(
        email: String,
        fullName: String,
        phone: String,
        address: String,
        passwordHash: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val existing = repository.getUserByEmail(email)
            if (existing != null) {
                onResult(false, "This email is already registered.")
                return@launch
            }

            val newUser = UserEntity(
                email = email,
                fullName = fullName,
                phone = phone,
                address = address,
                passwordHash = passwordHash,
                isAdmin = false
            )
            repository.registerUser(newUser)
            
            // Auto login after registration
            val logged = repository.getUserByEmail(email)
            if (logged != null) {
                _currentUser.value = logged
                _isLoggedIn.value = true
                onResult(true, "Raver profile created successfully! Welcome to Oasis.")
            } else {
                onResult(false, "Failed to register profile. Please retry.")
            }
        }
    }

    fun resetPassword(email: String, newPasswordHash: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val user = repository.getUserByEmail(email)
            if (user == null) {
                onResult(false, "No profile registered under this email.")
                return@launch
            }
            val updated = user.copy(passwordHash = newPasswordHash)
            repository.registerUser(updated) // REPLACE conflict inserts updated
            onResult(true, "Token credential reset successfully. Please proceed to login!")
        }
    }

    fun logout() {
        viewModelScope.launch {
            _currentUser.value = null
            _isLoggedIn.value = false
            clearOtp()
        }
    }

    // ---- BOOKING INTERFACES (RAZORPAY SIMULATION included) ----
    fun bookTicket(
        fullName: String,
        email: String,
        phone: String,
        address: String,
        ticketTierId: String,
        pricePaid: Double,
        idCardType: String,
        idCardUri: String,
        paymentId: String,
        signature: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val user = _currentUser.value
            if (user == null) {
                onResult(false, "Please login first before finalizing purchase.")
                return@launch
            }

            // Generate ticket ID in modern event format
            val uniqueSuffix = UUID.randomUUID().toString().replace("-", "").take(6).uppercase()
            val ticketId = "NEO-2026-$uniqueSuffix"

            val booking = BookingEntity(
                ticketId = ticketId,
                userId = user.id,
                fullName = fullName,
                email = email,
                phone = phone,
                address = address,
                ticketTierId = ticketTierId,
                pricePaid = pricePaid,
                idCardType = idCardType,
                idCardUri = idCardUri,
                verificationStatus = "PENDING", // Verified by Admin later
                razorpayPaymentId = paymentId,
                razorpaySignature = signature
            )

            val id = repository.createBooking(booking)
            if (id > 0) {
                onResult(true, "Purchase complete! Ticket ID $ticketId generated on digital wristband pass.")
            } else {
                onResult(false, "Failed to persist transaction receipt. Payment fully validated but database rejected insert.")
            }
        }
    }

    fun cancelTicketAndRefund(bookingId: Int) {
        viewModelScope.launch {
            repository.refundBooking(bookingId)
        }
    }

    // ---- ADMINISTRATIVE CONTROL STATS ----

    fun approveOrRejectID(bookingId: Int, approve: Boolean) {
        viewModelScope.launch {
            val status = if (approve) "APPROVED" else "REJECTED"
            repository.updateVerificationStatus(bookingId, status)
        }
    }

    fun toggleUserAdminRole(userId: Int, makeAdmin: Boolean) {
        viewModelScope.launch {
            repository.updateUserAdminStatus(userId, makeAdmin)
            // Refresh currentUser state if they modified their own account
            val me = _currentUser.value
            if (me != null && me.id == userId) {
                _currentUser.value = me.copy(isAdmin = makeAdmin)
            }
        }
    }

    fun banAttendee(userId: Int) {
        viewModelScope.launch {
            repository.deleteUser(userId)
            val me = _currentUser.value
            if (me != null && me.id == userId) {
                logout()
            }
        }
    }

    fun deleteBookingReceipt(bookingId: Int) {
        viewModelScope.launch {
            repository.deleteBooking(bookingId)
        }
    }

    fun addNewScheduleSlot(day: Int, stage: String, time: String, artistName: String, subGenre: String, isHeadliner: Boolean) {
        viewModelScope.launch {
            repository.addCustomSchedule(
                ScheduleSlotEntity(
                    day = day,
                    stage = stage,
                    time = time,
                    artistName = artistName,
                    subGenre = subGenre,
                    isHeadliner = isHeadliner
                )
            )
        }
    }

    fun removeScheduleSlot(scheduleId: Int) {
        viewModelScope.launch {
            repository.deleteCustomSchedule(scheduleId)
        }
    }
}
