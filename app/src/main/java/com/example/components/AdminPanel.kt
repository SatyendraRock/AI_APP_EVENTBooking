package com.example.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.database.BookingEntity
import com.example.database.ScheduleSlotEntity
import com.example.database.UserEntity
import com.example.ui.theme.*
import com.example.viewmodel.FestivalViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelDialog(
    viewModel: FestivalViewModel,
    onDismissRequest: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    // Observe active states reactively from SQLite
    val usersList by viewModel.allUsers.collectAsState()
    val bookingsList by viewModel.allBookings.collectAsState()
    val customEventsList by viewModel.customSchedules.collectAsState()

    // Secondary sub-tab view state
    // "ANALYTICS" -> "COMPLIANCE_ID" -> "COORDINATOR" -> "ATTENDEES" -> "LEDGERS"
    var activeAdminTab by remember { mutableStateOf("ANALYTICS") }

    // Forms for custom Event Coordination insertion
    var newSlotDay by remember { mutableIntStateOf(1) }
    var newSlotStage by remember { mutableStateOf("Mirage Main Stage") }
    val stageNames = listOf("Mirage Main Stage", "Pulse Dome", "Oasis Garden")
    var newSlotTime by remember { mutableStateOf("09:00 PM - 10:15 PM") }
    var newSlotArtist by remember { mutableStateOf("") }
    var newSlotGenre by remember { mutableStateOf("Acid Ambient Space") }
    var newSlotHeadline by remember { mutableStateOf(false) }
    var coordSuccessMsg by remember { mutableStateOf("") }

    // Calculate core analytical aggregates
    val activeBookings = bookingsList.filter { !it.isRefunded }
    val netRevenue = activeBookings.sumOf { it.pricePaid }
    val totalAttendeesCount = usersList.size
    val totalTicketsCount = activeBookings.size
    val pendingVerificationsCount = activeBookings.count { it.verificationStatus == "PENDING" }

    // Ticket sales counts for analytics graph
    val earlyBirdQty = activeBookings.count { it.ticketTierId == "early_bird" }
    val regularQty = activeBookings.count { it.ticketTierId == "regular" }
    val vipQty = activeBookings.count { it.ticketTierId == "vip_pass" }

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
                    .padding(18.dp)
            ) {
                // Main Header Title Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.SettingsSuggest,
                            contentDescription = "Admin Systems",
                            tint = ElectricGold,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "NEON CENTRAL ORGANIZER BOARD",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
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

                Divider(color = GlassBorder.copy(alpha = 0.3f), modifier = Modifier.padding(bottom = 14.dp))

                // Modern sliding Horizontal Admin Category Navbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("ANALYTICS", "COMPLIANCE ID", "COORDINATOR", "ATTENDEES", "LEDGERS").forEach { tab ->
                        val isAct = activeAdminTab == tab
                        val activeColor = if (tab == "COMPLIANCE ID" && pendingVerificationsCount > 0) NeonPink else ElectricGold
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isAct) activeColor.copy(alpha = 0.12f) else GlassBorder.copy(alpha = 0.1f))
                                .border(
                                    width = 1.dp,
                                    color = if (isAct) activeColor else GlassBorder.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { activeAdminTab = tab }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = when (tab) {
                                        "COMPLIANCE ID" -> "ID DESK"
                                        "COORDINATOR" -> "EVENTS"
                                        "ATTENDEES" -> "RAVERS"
                                        "LEDGERS" -> "SALES"
                                        else -> "SUMMARY"
                                    },
                                    color = if (isAct) Color.White else TextSecondary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                if (tab == "COMPLIANCE ID" && pendingVerificationsCount > 0) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 2.dp)
                                            .size(6.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(NeonPink)
                                    )
                                }
                            }
                        }
                    }
                }

                when (activeAdminTab) {
                    "ANALYTICS" -> {
                        // ---- TAB 1: EXECUTIVE ANALYTICAL DASHBOARD OVERVIEW ----
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Gross Turnover Card
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, NeonCyan.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = GlossySurface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("GROSS TURNOVER", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Text("$${String.format("%.2f", netRevenue)}", color = NeonCyan, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
                                    Text("Simulated Razorpay payments", color = TextSecondary, fontSize = 9.sp, modifier = Modifier.padding(top = 2.dp))
                                }
                            }

                            // ID Verification Backlog
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, NeonPink.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = GlossySurface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("COMPLIANCE HOLD", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Text("$pendingVerificationsCount PENDING", color = NeonPink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
                                    Text("Requires profile passport verification", color = TextSecondary, fontSize = 9.sp, modifier = Modifier.padding(top = 2.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Total Active Registrants
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, ElectricGold.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = GlossySurface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("REGISTERED RAVERS", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Text("$totalAttendeesCount MEMBERS", color = ElectricGold, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("Stored safely in database", color = TextSecondary, fontSize = 9.sp)
                                }
                            }

                            // Tickets issued
                            Card(
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, GlassBorder, RoundedCornerShape(12.dp)),
                                colors = CardDefaults.cardColors(containerColor = GlossySurface)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("TICKETS ACTIVE", color = TextMuted, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Text("$totalTicketsCount WRISTBANDS", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("Unique digital signature links", color = TextSecondary, fontSize = 9.sp)
                                }
                            }
                        }

                        // HIGH-FIDELITY CUSTOM CANVAS SALES TIERS CHART
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Text(
                            text = "LIVE TICKET DISTRIBUTION DISTRIBUTION",
                            color = TextMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, GlassBorder.copy(alpha = 0.4f), RoundedCornerShape(16.dp)),
                            colors = CardDefaults.cardColors(containerColor = DeepObsidian)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Tiers Volume Index", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Real-Time SQLite", color = ElectricGold, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Plotted Canvas bar chart represents early_bird, regular, and vip quantities!
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(140.dp)
                                ) {
                                    val canvasW = size.width
                                    val canvasH = size.height

                                    val labels = listOf("EARLY BIRD", "REGULAR", "VIP PASS")
                                    val quantVals = listOf(earlyBirdQty, regularQty, vipQty)
                                    val maxVal = (quantVals.maxOrNull() ?: 1).coerceAtLeast(3)

                                    val colors = listOf(NeonPink, NeonCyan, ElectricGold)
                                    val colWidth = canvasW / 6f
                                    val spacing = canvasW / 4.5f

                                    // Draw horizontal guidelines
                                    val linesCount = 4
                                    for (i in 0 until linesCount) {
                                        val lineY = (canvasH / (linesCount - 1)) * i
                                        drawLine(
                                            color = GlassBorder.copy(alpha = 0.2f),
                                            start = Offset(0f, lineY),
                                            end = Offset(canvasW, lineY),
                                            strokeWidth = 1f
                                        )
                                    }

                                    // Draw Bars
                                    for (index in quantVals.indices) {
                                        val qty = quantVals[index]
                                        val heightRatio = qty.toFloat() / maxVal
                                        val barHeight = (canvasH * 0.75f) * heightRatio
                                        val barX = spacing * (index + 0.6f)
                                        val barY = (canvasH * 0.82f) - barHeight

                                        // Draw Glow background
                                        drawRoundRect(
                                            color = colors[index].copy(alpha = 0.3f),
                                            topLeft = Offset(barX - 8f, barY),
                                            size = Size(colWidth + 16f, barHeight + 6f),
                                            cornerRadius = CornerRadius(8f, 8f)
                                        )

                                        // Draw filled main indicator
                                        drawRoundRect(
                                            color = colors[index],
                                            topLeft = Offset(barX, barY),
                                            size = Size(colWidth, barHeight),
                                            cornerRadius = CornerRadius(6f, 6f)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Legends
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    listOf(
                                        Triple("Early (35% OFF)", earlyBirdQty, NeonPink),
                                        Triple("General GA", regularQty, NeonCyan),
                                        Triple("Sunrise VIP", vipQty, ElectricGold)
                                    ).forEach { data ->
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(data.third))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${data.first}: ${data.second}",
                                                color = TextPrimary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "COMPLIANCE ID" -> {
                        // ---- TAB 2: COMPLIANCE ID OFFICE QUEUE ----
                        
                        Text(
                            text = "SECURITY ID REGISTRATION COMPLIANCE",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Text(
                            text = "Verify legal document names against details provided on order invoice to dispatch fast-track wristbands safely.",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        val pendingBookings = bookingsList.filter { it.verificationStatus == "PENDING" && !it.isRefunded }

                        if (pendingBookings.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.02f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(imageVector = Icons.Default.TaskAlt, contentDescription = "Clear", tint = NeonCyan, modifier = Modifier.size(34.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("COMPLIANCE BACKLOG CLEARED", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("Attendee documents verified. Excellent work!", color = TextSecondary, fontSize = 11.sp)
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                pendingBookings.forEach { booking ->
                                    val accentColor = if (booking.ticketTierId == "vip_pass") ElectricGold else if (booking.ticketTierId == "early_bird") NeonPink else NeonCyan
                                    
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(GlossySurface)
                                            .border(1.dp, GlassBorder.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                            .padding(14.dp)
                                    ) {
                                        Column {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Column {
                                                    Text(text = "Order Holder:", color = TextMuted, fontSize = 9.sp)
                                                    Text(text = booking.fullName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                                                }
                                                NeonBadge(text = booking.idCardType, color = accentColor)
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                Column {
                                                    Text("SECURE CONTACT DATA", color = TextMuted, fontSize = 8.sp)
                                                    Text(booking.email, color = TextPrimary, fontSize = 11.sp)
                                                    Text(booking.phone, color = TextPrimary, fontSize = 11.sp, modifier = Modifier.padding(top = 2.dp))
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(RoundedCornerShape(4.dp))
                                                        .background(accentColor.copy(alpha = 0.1f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(imageVector = Icons.Default.Portrait, contentDescription = "Passport", tint = accentColor)
                                                }
                                            }

                                            Divider(color = GlassBorder.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 12.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                // Reject Button
                                                Button(
                                                    onClick = { viewModel.approveOrRejectID(booking.id, false) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = NeonPink.copy(alpha = 0.15f)),
                                                    border = androidx.compose.foundation.BorderStroke(1.dp, NeonPink),
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Icon(imageVector = Icons.Default.Cancel, contentDescription = "Reject", tint = NeonPink, modifier = Modifier.size(13.dp))
                                                        Text("REJECT ID", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }

                                                // Approve Button
                                                Button(
                                                    onClick = { viewModel.approveOrRejectID(booking.id, true) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                                                    modifier = Modifier.weight(1f),
                                                    shape = RoundedCornerShape(8.dp)
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Verify", tint = ObsidianBlack, modifier = Modifier.size(13.dp))
                                                        Text("APPROVE", color = ObsidianBlack, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "COORDINATOR" -> {
                        // ---- TAB 3: SCHEDULES COORDINATOR DESK ----
                        
                        Text(
                            text = "STAGE LINE-UP & SHOWS COORDINATION",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Text(
                            text = "Dynamically inject new schedule slots to Mirage stages. Live changes render right on the raver's schedule feed.",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        // Program schedule Form Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(GlossySurface)
                                .border(1.dp, GlassBorder.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                                .padding(16.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("COORDINATOR SLOTS FORM", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                                // Day spinner selection
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("SELECT ROAD DAY: ", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.weight(1.1f))
                                    Row(modifier = Modifier.weight(0.9f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(1, 2, 3).forEach { day ->
                                            val isS = newSlotDay == day
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(if (isS) ElectricGold else Color.White.copy(alpha = 0.05f))
                                                    .clickable { newSlotDay = day },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = "D$day", color = if (isS) ObsidianBlack else Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                // Stage spinner
                                Text("STAGE FORUM*", color = TextSecondary, fontSize = 11.sp)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White.copy(alpha = 0.04f))
                                        .padding(2.dp)
                                ) {
                                    stageNames.forEach { st ->
                                        val isS = newSlotStage == st
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(if (isS) Color.White.copy(alpha = 0.1f) else Color.Transparent)
                                                .clickable { newSlotStage = st }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(text = st.substringBefore(" Stage"), color = if (isS) Color.White else TextSecondary, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }

                                // Artist name
                                Text("ARTIST / DEEJAY IDENTITY*", color = TextSecondary, fontSize = 11.sp)
                                OutlinedTextField(
                                    value = newSlotArtist,
                                    onValueChange = { newSlotArtist = it },
                                    placeholder = { Text("e.g. Luttrell Live", color = TextMuted) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricGold),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                // Time frame
                                Text("TIME PERIOD*", color = TextSecondary, fontSize = 11.sp)
                                OutlinedTextField(
                                    value = newSlotTime,
                                    onValueChange = { newSlotTime = it },
                                    placeholder = { Text("08:00 PM - 09:30 PM", color = TextMuted) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricGold),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                // Genres
                                Text("GENRES / TONE*", color = TextSecondary, fontSize = 11.sp)
                                OutlinedTextField(
                                    value = newSlotGenre,
                                    onValueChange = { newSlotGenre = it },
                                    placeholder = { Text("Deep Melodic House", color = TextMuted) },
                                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = ElectricGold),
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true
                                )

                                // Headliner check
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                    Checkbox(
                                        checked = newSlotHeadline,
                                        onCheckedChange = { newSlotHeadline = it },
                                        colors = CheckboxDefaults.colors(checkedColor = ElectricGold)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Marked as Stage Headliner slot (highlighted neon pink)", color = TextPrimary, fontSize = 11.sp)
                                }

                                if (coordSuccessMsg.isNotEmpty()) {
                                    Text(text = coordSuccessMsg, color = NeonCyan, fontSize = 11.sp)
                                }

                                Button(
                                    onClick = {
                                        if (newSlotArtist.isBlank()) {
                                            coordSuccessMsg = "Error: Input artist identity details first."
                                            return@Button
                                        }
                                        viewModel.addNewScheduleSlot(
                                            day = newSlotDay,
                                            stage = newSlotStage,
                                            time = newSlotTime,
                                            artistName = newSlotArtist,
                                            subGenre = newSlotGenre,
                                            isHeadliner = newSlotHeadline
                                        )
                                        coordSuccessMsg = "Coordinator Alert: Dynamic slot added successfully to database!"
                                        newSlotArtist = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = ElectricGold),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("INJECT STAGE SLOT", color = ObsidianBlack, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        // Listing of current custom custom events slots
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(text = "CURRENT INJECTED COORDINATOR SLOTS (${customEventsList.size})", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        
                        if (customEventsList.isEmpty()) {
                            Text("No dynamic schedules currently overriding static system structures.", color = TextMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                                customEventsList.forEach { evt ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(GlossySurface)
                                            .border(1.dp, GlassBorder.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text("DAY ${evt.day} | ${evt.stage.uppercase()}", color = ElectricGold, fontSize = 8.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                                Text("${evt.artistName} (${evt.subGenre})", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text(evt.time, color = TextSecondary, fontSize = 10.sp)
                                            }

                                            IconButton(onClick = { viewModel.removeScheduleSlot(evt.id) }) {
                                                Icon(imageVector = Icons.Default.DeleteForever, contentDescription = "Wipe", tint = NeonPink)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "ATTENDEES" -> {
                        // ---- TAB 4: ACTIVE RAVER ATTENDEES REGISTRY ----
                        
                        Text(
                            text = "MEMBERSHIP RECORD REGISTRATION DESK (${usersList.size})",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            usersList.forEach { raver ->
                                val activeAdmin = raver.isAdmin
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GlossySurface)
                                        .border(1.dp, GlassBorder.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column {
                                                Text(raver.fullName, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                                                Text(raver.email, color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                                            }

                                            NeonBadge(
                                                text = if (activeAdmin) "ORGANIZER" else "ATTENDEE",
                                                color = if (activeAdmin) ElectricGold else NeonCyan
                                            )
                                        }

                                        Divider(color = GlassBorder.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 10.dp))

                                        Text(text = "Raver Phone: ${raver.phone}", color = TextSecondary, fontSize = 10.sp)
                                        Text(text = "Address: ${raver.address}", color = TextSecondary, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            // Toggle Admin role
                                            Button(
                                                onClick = { viewModel.toggleUserAdminRole(raver.id, !activeAdmin) },
                                                colors = ButtonDefaults.buttonColors(containerColor = GlassBorder.copy(alpha = 0.5f)),
                                                modifier = Modifier.weight(1.2f),
                                                shape = RoundedCornerShape(6.dp),
                                                contentPadding = PaddingValues(vertical = 4.dp, horizontal = 8.dp)
                                            ) {
                                                Text(
                                                    text = if (activeAdmin) "Revoke Admin Power" else "Promote to Organizer",
                                                    color = Color.White,
                                                    fontSize = 10.sp
                                                )
                                            }

                                            // Ban attendee
                                            Button(
                                                onClick = { viewModel.banAttendee(raver.id) },
                                                colors = ButtonDefaults.buttonColors(containerColor = NeonPink.copy(alpha = 0.12f)),
                                                modifier = Modifier.weight(0.8f),
                                                shape = RoundedCornerShape(6.dp),
                                                contentPadding = PaddingValues(vertical = 4.dp, horizontal = 8.dp)
                                            ) {
                                                Text("Ban / Delete", color = NeonPink, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "LEDGERS" -> {
                        // ---- TAB 5: SECURE LEDGER SALES AUDITING ----
                        
                        Text(
                            text = "TICKETING WALLET TRANSACTION RESERVES",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            bookingsList.forEach { item ->
                                val isRef = item.isRefunded
                                val statusColor = if (isRef) TextMuted else if (item.ticketTierId == "vip_pass") ElectricGold else NeonCyan
                                
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GlossySurface)
                                        .border(
                                            width = 1.dp,
                                            color = if (isRef) GlassBorder.copy(alpha = 0.2f) else statusColor.copy(alpha = 0.3f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column {
                                                Text(
                                                    text = "Tkt ID: ${item.ticketId}",
                                                    color = if (isRef) TextMuted else Color.White,
                                                    fontSize = 12.sp,
                                                    fontFamily = FontFamily.Monospace,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(text = "Payer: ${item.fullName}", color = TextSecondary, fontSize = 10.sp)
                                            }

                                            if (isRef) {
                                                NeonBadge(text = "REFUNDED / VOID", color = TextMuted)
                                            } else {
                                                NeonBadge(text = "SUCCESS $${item.pricePaid.toInt()}", color = statusColor)
                                            }
                                        }

                                        Divider(color = GlassBorder.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 10.dp))

                                        Text(text = "RazorPay Signature: ${item.razorpaySignature}", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                        Text(text = "RazorPay Payment ID: ${item.razorpayPaymentId}", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                                        Text(text = "Dest. Address: ${item.address}", color = TextSecondary, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))

                                        if (!isRef) {
                                            Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
                                                Button(
                                                    onClick = { viewModel.cancelTicketAndRefund(item.id) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = NeonPink.copy(alpha = 0.1f)),
                                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                                    shape = RoundedCornerShape(6.dp)
                                                ) {
                                                    Text("Manual Reverse & Cash Refund", color = NeonPink, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}
