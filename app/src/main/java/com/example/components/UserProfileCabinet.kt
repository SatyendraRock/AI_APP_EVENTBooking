package com.example.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.database.BookingEntity
import com.example.ui.theme.*
import com.example.viewmodel.FestivalViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileCabinetDialog(
    viewModel: FestivalViewModel,
    onDismissRequest: () -> Unit,
    onOpenAdminPanel: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    
    // Core reactive states from ViewModel
    val loggedInUser by viewModel.currentUser.collectAsState()
    val myTickets by viewModel.userBookings.collectAsState()
    val otpCodeSent by viewModel.otpCode.collectAsState()
    val otpStatusNotice by viewModel.otpStatusMessage.collectAsState()

    // Portal view: "AUTH" or "PROFILE"
    var cabinetView by remember { mutableStateOf(if (loggedInUser == null) "AUTH" else "PROFILE") }
    
    // Auth mode: "LOGIN" or "REGISTER" or "FORGOT"
    var authMode by remember { mutableStateOf("LOGIN") }

    // Auth Form inputs
    var inputEmail by remember { mutableStateOf("") }
    var inputPassword by remember { mutableStateOf("") }
    var inputName by remember { mutableStateOf("") }
    var inputPhone by remember { mutableStateOf("") }
    var inputAddress by remember { mutableStateOf("") }
    
    // OTP related states
    var enteredOtpCode by remember { mutableStateOf("") }
    var isSendingOtpCode by remember { mutableStateOf(false) }
    var otpSucceeded by remember { mutableStateOf(false) }

    var authErrorMessage by remember { mutableStateOf("") }
    var showScanPassTicketId by remember { mutableStateOf<String?>(null) }

    // Reactively switch layout when loggedInUser state is changed
    LaunchedEffect(loggedInUser) {
        cabinetView = if (loggedInUser == null) "AUTH" else "PROFILE"
    }

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack.copy(alpha = 0.95f))
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Header row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "UserProfile",
                            tint = NeonPink,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (cabinetView == "AUTH") "RAVER ACCESS PORTAL" else "OASIS MEMBERSHIP CABINET",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }

                    IconButton(
                        onClick = onDismissRequest,
                        modifier = Modifier.background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Divider(color = GlassBorder.copy(alpha = 0.3f), modifier = Modifier.padding(bottom = 16.dp))

                if (cabinetView == "AUTH") {
                    // ---- ATHENTICATION AND OTP PORTAL ----
                    
                    Text(
                        text = "Join California's immersive music network first to access instant ticket tracking wallets and local festival directories.",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(bottom = 18.dp)
                    )

                    // Login / Registration Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.04f))
                            .padding(4.dp)
                    ) {
                        listOf("LOGIN", "REGISTER", "FORGOT PASSWORD").forEach { mode ->
                            val isSelected = authMode == mode
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isSelected) NeonPink.copy(alpha = 0.12f) else Color.Transparent)
                                    .border(1.dp, if (isSelected) NeonPink else Color.Transparent, RoundedCornerShape(6.dp))
                                    .clickable {
                                        authMode = mode
                                        authErrorMessage = ""
                                        viewModel.clearOtp()
                                        enteredOtpCode = ""
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mode,
                                    color = if (isSelected) Color.White else TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Input Forms depending on Auth Choice
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Email Field - Always there
                        Text("EMAIL ACCOUNT*", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = inputEmail,
                            onValueChange = { inputEmail = it },
                            placeholder = { Text("e.g. raver@neonoasis.com", color = TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                focusedBorderColor = NeonPink
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )

                        // Register fields
                        if (authMode == "REGISTER") {
                            Text("FULL NAME (matching legal ID)*", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = inputName,
                                onValueChange = { inputName = it },
                                placeholder = { Text("Sterling Hunter", color = TextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )

                            Text("PHONE NUMBER*", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = inputPhone,
                                onValueChange = { inputPhone = it },
                                placeholder = { Text("+1 (760) 555-8293", color = TextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                            )

                            Text("DELIVERY ADDRESS*", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = inputAddress,
                                onValueChange = { inputAddress = it },
                                placeholder = { Text("Palm Springs Residential Quad, CA", color = TextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Password field (Exclude Forgot Mode)
                        if (authMode != "FORGOT PASSWORD") {
                            Text(
                                text = if (authMode == "REGISTER") "CHOOSE SECURE PASSWORD*" else "SECRET PASSWORD*",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            OutlinedTextField(
                                value = inputPassword,
                                onValueChange = { inputPassword = it },
                                placeholder = { Text("********", color = TextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonPink),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                            )
                        }

                        // ---- HIGH-FIDELITY EMAIL OTP ZONE ----
                        if (otpCodeSent != null) {
                            // Render flash warning alert box stating simulated OTP delivery
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NeonCyan.copy(alpha = 0.12f))
                                    .border(1.dp, NeonCyan, RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = otpStatusNotice,
                                    color = NeonCyan,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    lineHeight = 16.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text("ENTER 6-DIGIT SECURITY OTP CODE*", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = enteredOtpCode,
                                onValueChange = { if (it.length <= 6) enteredOtpCode = it },
                                placeholder = { Text("Type code e.g. 123456", color = TextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonCyan),
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                            )
                        } else if (authMode == "REGISTER" || authMode == "FORGOT PASSWORD") {
                            // Button to send OTP code
                            Button(
                                onClick = {
                                    if (inputEmail.isBlank() || !inputEmail.contains("@")) {
                                        authErrorMessage = "Error: Input a valid email handle address first."
                                        return@Button
                                    }
                                    authErrorMessage = ""
                                    coroutineScope.launch {
                                        isSendingOtpCode = true
                                        delay(1000)
                                        viewModel.triggerSimulatedOtp(inputEmail)
                                        isSendingOtpCode = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                if (isSendingOtpCode) {
                                    CircularProgressIndicator(color = ObsidianBlack, modifier = Modifier.size(16.dp))
                                } else {
                                    Text("SEND VERIFICATION OTP", color = ObsidianBlack, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }

                        if (authErrorMessage.isNotEmpty()) {
                            Text(text = authErrorMessage, color = NeonPink, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Submit CTA Button
                        Button(
                            onClick = {
                                if (inputEmail.isBlank() || (authMode != "FORGOT PASSWORD" && inputPassword.isBlank())) {
                                    authErrorMessage = "Warning: Enter all necessary credentials before continuing."
                                    return@Button
                                }
                                
                                // Process based on selections
                                if (authMode == "LOGIN") {
                                    // Quick log in verify
                                    viewModel.loginUser(inputEmail, inputPassword) { ok, msg ->
                                        if (!ok) {
                                            authErrorMessage = msg
                                        } else {
                                            authErrorMessage = ""
                                        }
                                    }
                                } else if (authMode == "REGISTER") {
                                    if (enteredOtpCode.isBlank()) {
                                        authErrorMessage = "Validation Pending: Authenticate OTP first before registering."
                                        return@Button
                                    }
                                    if (enteredOtpCode != otpCodeSent) {
                                        authErrorMessage = "Security Error: OTP entered is incorrect. Verify again."
                                        return@Button
                                    }
                                    viewModel.registerNewUser(
                                        email = inputEmail,
                                        fullName = inputName,
                                        phone = inputPhone,
                                        address = inputAddress,
                                        passwordHash = inputPassword
                                    ) { ok, msg ->
                                        if (!ok) authErrorMessage = msg
                                    }
                                } else {
                                    // Forgot Password reset
                                    if (enteredOtpCode.isBlank() || enteredOtpCode != otpCodeSent) {
                                        authErrorMessage = "Security Failure: Input the correct 6-digit OTP code."
                                        return@Button
                                    }
                                    viewModel.resetPassword(inputEmail, inputPassword.ifBlank { "newpass123" }) { ok, msg ->
                                        if (ok) {
                                            authMode = "LOGIN"
                                            authErrorMessage = "Credentials Updated! Log in with your new password token."
                                            viewModel.clearOtp()
                                        } else {
                                            authErrorMessage = msg
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonPink),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text(
                                text = when (authMode) {
                                    "LOGIN" -> "UNLOCK ACCESSIBILITY KEY"
                                    "REGISTER" -> "SIGN UP & AGREE POLICY"
                                    else -> "SAVE NEW PASS CREDS"
                                },
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Predefined testing account indicators
                    Spacer(modifier = Modifier.height(34.dp))
                    Text(text = "EVALUATION CREDENTIALS", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.02f))
                            .border(1.dp, GlassBorder.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Standard Organizers (Admin Portal access):", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("Email: admin@neonoasis.com  |  Password: admin123", color = ElectricGold, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            Divider(color = GlassBorder.copy(alpha = 0.1f), modifier = Modifier.padding(vertical = 4.dp))
                            Text("Regular Attendee Raver profile:", color = TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("Email: raver1@neonoasis.com  |  Password: raver123", color = NeonCyan, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                } else {
                    // ---- PROFILE / DASHBOARD SYSTEM ----
                    
                    val me = loggedInUser!!
                    
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // User summary card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(GlossySurface)
                                .border(1.dp, NeonPink.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(CircleShape)
                                        .background(Brush.radialGradient(listOf(NeonPink, VelvetPurple))),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = me.fullName.take(1).uppercase(), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column {
                                    Text(text = me.fullName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                                    Text(text = me.email, color = TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                                        if (me.isAdmin) {
                                            NeonBadge(text = "OFFICIAL ORGANIZER", color = ElectricGold)
                                        } else {
                                            NeonBadge(text = "VERIFIED ATTENDEE", color = NeonCyan)
                                        }
                                    }
                                }
                            }
                        }

                        // If user is Admin, enable Central Navigation control!
                        if (me.isAdmin) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ElectricViolet.copy(alpha = 0.15f))
                                    .border(1.dp, ElectricViolet, RoundedCornerShape(12.dp))
                                    .clickable {
                                        onDismissRequest()
                                        onOpenAdminPanel()
                                    }
                                    .padding(14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(imageVector = Icons.Default.AdminPanelSettings, contentDescription = "Admin", tint = Color.White)
                                    Text("OPEN CENTRAL ORGANIZER BOARD", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Identification Compliance Overview
                        Text(
                            text = "COMPLIANCE VERIFICATION STATUS",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        // If user has bookings, check first booking status
                        val primaryBooking = myTickets.firstOrNull { !it.isRefunded }
                        if (primaryBooking != null) {
                            val status = primaryBooking.verificationStatus
                            val isApproved = status == "APPROVED"
                            val isRejected = status == "REJECTED"
                            val statusColor = if (isApproved) NeonCyan else if (isRejected) NeonPink else ElectricGold

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(statusColor.copy(alpha = 0.08f))
                                    .border(1.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                    .padding(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column {
                                        Text(text = "Security Hologram Certificate:", color = TextSecondary, fontSize = 11.sp)
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                                            Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(statusColor))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(text = "STATUS: $status", color = statusColor, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                        }
                                        Text(text = "Document: ${primaryBooking.idCardUri}", color = TextMuted, fontSize = 9.sp)
                                    }

                                    Icon(
                                        imageVector = if (isApproved) Icons.Default.VerifiedUser else if (isRejected) Icons.Default.GppBad else Icons.Default.GppMaybe,
                                        contentDescription = "Shield",
                                        tint = statusColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        } else {
                            Text(text = "No active billing profiles or uploaded passport. Security status cleared.", color = TextMuted, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // ---- TICKET WRISTBANDS WALLET CAROUSEL ----
                        Text(
                            text = "MY WALLET WRISTBANDS (${myTickets.count { !it.isRefunded }})",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        val activeTickets = myTickets.filter { !it.isRefunded }
                        if (activeTickets.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(130.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.02f))
                                    .border(1.dp, GlassBorder.copy(alpha = 0.15f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(imageVector = Icons.Default.ConfirmationNumber, contentDescription = "Empty Ticket", tint = TextMuted, modifier = Modifier.size(28.dp))
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("NO ACTIVE MUSIC TICKET PASSES", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Secure yours down at the access section of landing.", color = TextMuted, fontSize = 10.sp)
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                activeTickets.forEach { tk ->
                                    val isVip = tk.ticketTierId == "vip_pass"
                                    val tierColor = if (isVip) ElectricGold else if (tk.ticketTierId == "early_bird") NeonPink else NeonCyan
                                    
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(GlossySurface)
                                            .border(1.dp, tierColor.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                            .padding(14.dp)
                                    ) {
                                        Column {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(text = "OCTOBER 16 - 18, 2026", color = tierColor, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                                    Text(text = tk.ticketTierId.uppercase().replace("_", " "), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                                }

                                                NeonBadge(text = if (isVip) "VIP LOUNGE" else "GA ENTRY", color = tierColor)
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(text = "TICKET UNIQUE ID", color = TextMuted, fontSize = 8.sp)
                                                    Text(text = tk.ticketId, color = TextPrimary, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                                }

                                                // Clean scan button to open Canvas QR code
                                                Button(
                                                    onClick = { showScanPassTicketId = tk.ticketId },
                                                    colors = ButtonDefaults.buttonColors(containerColor = tierColor.copy(alpha = 0.15f)),
                                                    border = androidx.compose.foundation.BorderStroke(1.dp, tierColor),
                                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Icon(imageVector = Icons.Default.QrCode, contentDescription = "Scan", tint = tierColor, modifier = Modifier.size(13.dp))
                                                        Text("SCAN PASS", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                                    }
                                                }
                                            }

                                            Divider(color = GlassBorder.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 10.dp))

                                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                                Text(text = "Paid: $${tk.pricePaid.toInt()} USD", color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                                Text(
                                                    text = "Request Order Refund & Void",
                                                    color = NeonPink,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.clickable {
                                                        viewModel.cancelTicketAndRefund(tk.id)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Logout button
                        Spacer(modifier = Modifier.height(34.dp))
                        Button(
                            onClick = { viewModel.logout() },
                            colors = ButtonDefaults.buttonColors(containerColor = GlassBorder),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .widthIn(min = 200.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(imageVector = Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                                Text("LOG OUT MEMBERSHIP", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }

        // ---- NESTED SCANNING MODAL OVERLAY FOR PASS TICKETS ----
        showScanPassTicketId?.let { tkCode ->
            Dialog(onDismissRequest = { showScanPassTicketId = null }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(DeepObsidian)
                        .border(1.5.dp, NeonCyan, RoundedCornerShape(20.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "WRISTBAND QR ID GATEWAY",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        Text(
                            text = "Present this glowing laser matrix to access stage gates.",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 18.dp)
                        )

                        // Procedural Canvas QR
                        LaserQRCode(
                            text = tkCode,
                            modifier = Modifier.size(170.dp),
                            glowColor = NeonCyan
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Text(
                            text = tkCode,
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = { showScanPassTicketId = null },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan)
                        ) {
                            Text("DONE SCANNED", color = ObsidianBlack, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
