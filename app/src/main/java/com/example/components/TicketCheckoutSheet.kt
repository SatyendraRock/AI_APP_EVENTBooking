package com.example.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.FestivalData
import com.example.model.TicketTier
import com.example.ui.theme.*
import com.example.viewmodel.FestivalViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketCheckoutDialog(
    initialTier: TicketTier,
    viewModel: FestivalViewModel,
    onDismissRequest: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val controller = LocalSoftwareKeyboardController.current

    // Session user details
    val loggedInUser by viewModel.currentUser.collectAsState()

    // Ticket selection parameters
    var selectedTier by remember { mutableStateOf(initialTier) }
    var quantity by remember { mutableIntStateOf(1) }
    
    // Billing fields (Prefilled if logged in)
    var holderName by remember { mutableStateOf(loggedInUser?.fullName ?: "") }
    var holderEmail by remember { mutableStateOf(loggedInUser?.email ?: "") }
    var holderPhone by remember { mutableStateOf(loggedInUser?.phone ?: "") }
    var holderAddress by remember { mutableStateOf(loggedInUser?.address ?: "") }

    // ID verification choices
    var idCardType by remember { mutableStateOf("Passport") }
    var isUploadingId by remember { mutableStateOf(false) }
    var uploadedIdName by remember { mutableStateOf<String?>(null) }
    var idPreviewCode by remember { mutableStateOf<Int?>(null) }

    // Checkout screens tracking state
    // "INFO" -> "RAZORPAY_GATEWAY" -> "CONFIRMED"
    var checkoutStep by remember { mutableStateOf("INFO") }
    
    // RazorPay choices & loading
    var selectedPayMethod by remember { mutableStateOf("UPI") }
    val upiHandles = listOf("@oksbi", "@okaxis", "@paytm", "@raver")
    var selectedUpiSuffix by remember { mutableStateOf("@oksbi") }
    var upiCoreInput by remember { mutableStateOf("") }
    
    var cardNumber by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCvv by remember { mutableStateOf("") }

    var paymentProgressMessage by remember { mutableStateOf("") }
    var isProcessingPayment by remember { mutableStateOf(false) }
    var billingErrorMessage by remember { mutableStateOf("") }

    // Invoice calculation
    val ticketPrice = selectedTier.price
    val baseSubtotal = ticketPrice * quantity
    val governmentSurcharges = baseSubtotal * 0.08 // 8% Desert County recreation fee
    val generalTaxes = baseSubtotal * 0.095 // 9.5% Entertainment Tax
    val finalGrandTotal = baseSubtotal + governmentSurcharges + generalTaxes

    // Post booking receipts
    var finalBookingCode by remember { mutableStateOf("") }
    var razorpayTxnId by remember { mutableStateOf("") }

    // Prefill billing fields if login profile switches in background
    LaunchedEffect(loggedInUser) {
        loggedInUser?.let {
            if (holderName.isEmpty()) holderName = it.fullName
            if (holderEmail.isEmpty()) holderEmail = it.email
            if (holderPhone.isEmpty()) holderPhone = it.phone
            if (holderAddress.isEmpty()) holderAddress = it.address
        }
    }

    Dialog(
        onDismissRequest = { if (!isProcessingPayment) onDismissRequest() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBlack.copy(alpha = 0.96f))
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
                            imageVector = Icons.Default.LocalActivity,
                            contentDescription = "Access",
                            tint = selectedTier.hexColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = when (checkoutStep) {
                                "INFO" -> "SECURE DESERT CHECKOUT"
                                "RAZORPAY_GATEWAY" -> "RAZORPAY SECURE GATEWAY"
                                else -> "BOOKING SECURED!"
                            },
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                        )
                    }

                    if (checkoutStep != "RAZORPAY_GATEWAY") {
                        IconButton(
                            onClick = onDismissRequest,
                            modifier = Modifier.background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp))
                        ) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }

                Divider(color = GlassBorder.copy(alpha = 0.3f), modifier = Modifier.padding(bottom = 16.dp))

                when (checkoutStep) {
                    "INFO" -> {
                        // ---- STEP 1: FORM INFORMATION AND TIER SELECTION ----

                        if (loggedInUser == null) {
                            // Suggest login warning
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NeonPink.copy(alpha = 0.12f))
                                    .border(1.dp, NeonPink, RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                                    .padding(bottom = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(imageVector = Icons.Default.Info, contentDescription = "Alert", tint = NeonPink)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("ANONYMOUS CHECKOUT LIMITATION", color = NeonPink, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        Text("Please sign-in or register first to store ticket history in your personal pass cabinet.", color = TextPrimary, fontSize = 11.sp)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(18.dp))
                        }

                        // 1. Selector of Ticket Tier
                        Text(
                            text = "SELECT ACCESS LEVEL",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FestivalData.ticketTiers.forEach { tier ->
                                val isSelected = tier.id == selectedTier.id
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) tier.hexColor.copy(alpha = 0.12f) else GlassBorder.copy(alpha = 0.15f))
                                        .border(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) tier.hexColor else GlassBorder.copy(alpha = 0.3f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .clickable { selectedTier = tier }
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(text = tier.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Text(text = tier.availabilityTag, color = if (isSelected) tier.hexColor else TextSecondary, fontSize = 11.sp)
                                        }
                                        Text(
                                            text = "$${tier.price.toInt()} USD",
                                            color = if (isSelected) tier.hexColor else TextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            }
                        }

                        // 2. Quantity selector
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(text = "QUANTITY", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text(text = "Raver limits: max 1 ticket per government verified ID card", color = TextSecondary, fontSize = 11.sp)
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                IconButton(
                                    onClick = { if (quantity > 1) quantity-- },
                                    enabled = quantity > 1,
                                    modifier = Modifier.background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(20.dp))
                                ) {
                                    Icon(imageVector = Icons.Default.Remove, contentDescription = "Desc", tint = Color.White)
                                }
                                Text(
                                    text = "$quantity",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                                IconButton(
                                    onClick = { if (quantity < 1) quantity++ }, // Lock to 1 to comply strictly with ID requirement
                                    enabled = false, // Keep locked to 1 since each booking needs unique ID verification
                                    modifier = Modifier.background(Color.White.copy(alpha = 0.04f), RoundedCornerShape(20.dp))
                                ) {
                                    Icon(imageVector = Icons.Default.Add, contentDescription = "Inc", tint = TextMuted)
                                }
                            }
                        }

                        // 3. Billing form questions
                        Text(
                            text = "BILLING & COMPLIANCE DATA",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )

                        // Full name
                        Text(text = "FULL NAME (matching Government ID)*", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = holderName,
                            onValueChange = { holderName = it },
                            placeholder = { Text("e.g. Sterling Archer", color = TextMuted, fontSize = 13.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = selectedTier.hexColor,
                                unfocusedBorderColor = GlassBorder,
                                focusedContainerColor = GlassBorder.copy(alpha = 0.15f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.01f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            singleLine = true
                        )

                        // Email Card
                        Text(text = "SECURE REGISTERED EMAIL*", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = holderEmail,
                            onValueChange = { holderEmail = it },
                            placeholder = { Text("e.g. raver@neonoasis.com", color = TextMuted, fontSize = 13.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = selectedTier.hexColor,
                                unfocusedBorderColor = GlassBorder,
                                focusedContainerColor = GlassBorder.copy(alpha = 0.15f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.01f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                        )

                        // Phone Number
                        Text(text = "CONTACT PHONE NUMBER*", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = holderPhone,
                            onValueChange = { holderPhone = it },
                            placeholder = { Text("e.g. +1 (760) 555-8293", color = TextMuted, fontSize = 13.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = selectedTier.hexColor,
                                unfocusedBorderColor = GlassBorder,
                                focusedContainerColor = GlassBorder.copy(alpha = 0.15f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.01f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                        )

                        // Physical address
                        Text(text = "SHIPPING ADDRESS (for physical RFID wristband)*", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = holderAddress,
                            onValueChange = { holderAddress = it },
                            placeholder = { Text("e.g. Suite 204, Sunset Blvd, Palm Springs, CA", color = TextMuted, fontSize = 13.sp) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = TextPrimary,
                                focusedBorderColor = selectedTier.hexColor,
                                unfocusedBorderColor = GlassBorder,
                                focusedContainerColor = GlassBorder.copy(alpha = 0.15f),
                                unfocusedContainerColor = Color.White.copy(alpha = 0.01f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            maxLines = 2
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // 4. Secure Gov ID Upload Zone
                        Text(
                            text = "GOVERNMENT COMPLIANCE ID UPLOADER",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        // Choice of document
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.04f))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf("Passport", "Driver's License", "State ID").forEach { doc ->
                                val isSelected = doc == idCardType
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isSelected) selectedTier.hexColor.copy(alpha = 0.12f) else Color.Transparent)
                                        .border(
                                            1.dp,
                                            if (isSelected) selectedTier.hexColor else Color.Transparent,
                                            RoundedCornerShape(6.dp)
                                        )
                                        .clickable { idCardType = doc }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = doc, color = if (isSelected) Color.White else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Decorative Upload Box with Interactive Simulation
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.02f))
                                .border(1.dp, GlassBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .clickable {
                                    coroutineScope.launch {
                                        isUploadingId = true
                                        delay(1500) // Simulate scanning scan lines
                                        uploadedIdName = "${idCardType.uppercase().replace(" ", "_")}_SECURE_${(1000..9999).random()}.PNG"
                                        idPreviewCode = (1..3).random() // Select sunset style 1, 2, or 3
                                        isUploadingId = false
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isUploadingId) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = selectedTier.hexColor, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Simulating Secure Holographic ID OCR upload...", color = TextSecondary, fontSize = 11.sp)
                                }
                            } else if (uploadedIdName != null) {
                                // Render a beautiful customized simulator ID
                                Box(
                                    modifier = Modifier
                                        .padding(10.dp)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            Brush.linearGradient(
                                                colors = when (idPreviewCode) {
                                                    1 -> listOf(Color(0xFF03031A), Color(0xFF1E0F3C))
                                                    2 -> listOf(Color(0xFF021B1B), Color(0xFF0D413F))
                                                    else -> listOf(Color(0xFF2C0B18), Color(0xFF5A142D))
                                                }
                                            )
                                        )
                                        .border(1.dp, selectedTier.hexColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.AdminPanelSettings,
                                                    contentDescription = "Chip",
                                                    tint = selectedTier.hexColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "VERIFIED VERIFIABLE ID",
                                                    color = Color.White,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    letterSpacing = 0.5.sp
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(text = "HOLDER: ${holderName.ifBlank { "STERLING HUNTER" }.uppercase()}", color = TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            Text(text = "DOC: $uploadedIdName", color = TextSecondary, fontSize = 8.sp, fontFamily = FontFamily.Monospace)
                                        }

                                        Box(
                                            modifier = Modifier
                                                .size(46.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(Color.White.copy(alpha = 0.1f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Face,
                                                contentDescription = "Photo",
                                                tint = selectedTier.hexColor.copy(alpha = 0.8f)
                                            )
                                        }
                                    }
                                }
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.CloudUpload,
                                        contentDescription = "Cloud Upload Icon",
                                        tint = selectedTier.hexColor,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text("SELECT & UPLOAD GOVERNMENT ID", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Secure scanner reads passport details locally on-device.", color = TextSecondary, fontSize = 10.sp)
                                }
                            }
                        }

                        // Informative disclaimer
                        Spacer(modifier = Modifier.height(14.dp))
                        
                        // Invoice pricing breakdown
                        Text(
                            text = "ORDER BILLING INVOICE",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Standard $quantity x ${selectedTier.name}", color = TextSecondary, fontSize = 12.sp)
                            Text("$${baseSubtotal.toInt()} USD", color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Desert County Event County Fee (8.0%)", color = TextSecondary, fontSize = 12.sp)
                            Text("$${String.format("%.2f", governmentSurcharges)} USD", color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("California Entertainment Tax (9.5%)", color = TextSecondary, fontSize = 12.sp)
                            Text("$${String.format("%.2f", generalTaxes)} USD", color = Color.White, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }
                        
                        Divider(color = GlassBorder.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 8.dp))

                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("TOTAL AMOUNT DUE", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("$${String.format("%.2f", finalGrandTotal)} USD", color = selectedTier.hexColor, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace)
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        if (billingErrorMessage.isNotEmpty()) {
                            Text(text = billingErrorMessage, color = NeonPink, fontSize = 12.sp, modifier = Modifier.padding(bottom = 12.dp))
                        }

                        // CTA action button to transition validation to RazorPay
                        Button(
                            onClick = {
                                if (loggedInUser == null) {
                                    billingErrorMessage = "Authentication Required: Please sign-in or register first to store tickets in the database."
                                    return@Button
                                }
                                if (holderName.isBlank() || holderEmail.isBlank() || holderPhone.isBlank() || holderAddress.isBlank()) {
                                    billingErrorMessage = "Incomplete Form: Complete all billing contact parameters first."
                                    return@Button
                                }
                                if (uploadedIdName == null) {
                                    billingErrorMessage = "Security Hold: Upload government-issued passport/license to pass security gate."
                                    return@Button
                                }
                                billingErrorMessage = ""
                                checkoutStep = "RAZORPAY_GATEWAY"
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = selectedTier.hexColor),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text("CONTINUE TO SECURE RAZORPAY", color = ObsidianBlack, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    "RAZORPAY_GATEWAY" -> {
                        // ---- STEP 2: HIGH-FIDELITY SIMULATED RAZORPAY MODAL GATEWAY ----
                        
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(DeepObsidian)
                                .border(1.5.dp, Color(0xFF0052FF), RoundedCornerShape(16.dp)) // Razorpay signature blue
                                .padding(20.dp)
                        ) {
                            if (isProcessingPayment) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 34.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(color = Color(0xFF0052FF))
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Text(
                                        text = paymentProgressMessage,
                                        color = Color.White,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Communicating with banks secure servers...",
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(top = 4.dp)
                                    )
                                }
                            } else {
                                Column {
                                    // RazorPay header
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(Color(0xFF0052FF))
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "razorpay secure",
                                                    color = Color.White,
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                            }
                                            Text("MERCHANT: NEONOASIS RESORTS", color = TextSecondary, fontSize = 10.sp)
                                        }

                                        Text(
                                            text = "$${String.format("%.2f", finalGrandTotal)}",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // Payment tabs (UPI vs CARD)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White.copy(alpha = 0.04f))
                                            .padding(2.dp)
                                    ) {
                                        listOf("UPI", "CARD").forEach { method ->
                                            val isAct = selectedPayMethod == method
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(if (isAct) Color(0xFF0052FF).copy(alpha = 0.15f) else Color.Transparent)
                                                    .border(1.dp, if (isAct) Color(0xFF0052FF) else Color.Transparent, RoundedCornerShape(6.dp))
                                                    .clickable { selectedPayMethod = method }
                                                    .padding(vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(text = method, color = if (isAct) Color.White else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    when (selectedPayMethod) {
                                        "UPI" -> {
                                            Text(text = "ENTER UPI HANDLE *", color = TextSecondary, fontSize = 10.sp)
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                OutlinedTextField(
                                                    value = upiCoreInput,
                                                    onValueChange = { upiCoreInput = it },
                                                    placeholder = { Text("e.g. success", color = TextMuted) },
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedTextColor = Color.White,
                                                        unfocusedTextColor = TextPrimary,
                                                        focusedBorderColor = Color(0xFF0052FF)
                                                    ),
                                                    modifier = Modifier.weight(1.2f),
                                                    singleLine = true
                                                )
                                                
                                                Spacer(modifier = Modifier.width(6.dp))

                                                // Suffix spinner
                                                Box(
                                                    modifier = Modifier
                                                        .weight(0.8f)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color.White.copy(alpha = 0.05f))
                                                        .clickable {
                                                            val currIndex = upiHandles.indexOf(selectedUpiSuffix)
                                                            val nextIdx = (currIndex + 1) % upiHandles.size
                                                            selectedUpiSuffix = upiHandles[nextIdx]
                                                        }
                                                        .padding(14.dp),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(text = selectedUpiSuffix, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                                }
                                            }
                                            Text("Selected handle address: $upiCoreInput$selectedUpiSuffix", color = TextMuted, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                                        }
                                        "CARD" -> {
                                            Text(text = "16-DIGIT CREDIT CARD*", color = TextSecondary, fontSize = 10.sp)
                                            OutlinedTextField(
                                                value = cardNumber,
                                                onValueChange = { if (it.length <= 16) cardNumber = it },
                                                placeholder = { Text("4111 2222 3333 4444", color = TextMuted) },
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedTextColor = Color.White,
                                                    unfocusedTextColor = TextPrimary,
                                                    focusedBorderColor = Color(0xFF0052FF)
                                                ),
                                                modifier = Modifier.fillMaxWidth(),
                                                singleLine = true,
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                            )

                                            Spacer(modifier = Modifier.height(10.dp))

                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Column(Modifier.weight(1f)) {
                                                    Text(text = "EXPIRY DATE (MM/YY)", color = TextSecondary, fontSize = 10.sp)
                                                    OutlinedTextField(
                                                        value = cardExpiry,
                                                        onValueChange = { if (it.length <= 5) cardExpiry = it },
                                                        placeholder = { Text("12/29", color = TextMuted) },
                                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0052FF)),
                                                        singleLine = true
                                                    )
                                                }
                                                Column(Modifier.weight(1f)) {
                                                    Text(text = "SECURE CVV", color = TextSecondary, fontSize = 10.sp)
                                                    OutlinedTextField(
                                                        value = cardCvv,
                                                        onValueChange = { if (it.length <= 3) cardCvv = it },
                                                        placeholder = { Text("***", color = TextMuted) },
                                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF0052FF)),
                                                        singleLine = true,
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(24.dp))

                                    // Pay button
                                    Button(
                                        onClick = {
                                            coroutineScope.launch {
                                                isProcessingPayment = true
                                                paymentProgressMessage = "Initializing authentic verification process..."
                                                delay(1200)
                                                paymentProgressMessage = "RazorPay talking to Desert recreation authorization gateways..."
                                                delay(1200)
                                                paymentProgressMessage = "Finalizing electronic ledger balance allocations..."
                                                delay(1000)

                                                // Generate payment reference keys
                                                val suffixHex = (10000..99999).random() 
                                                val testPayId = "pay_${selectedPayMethod.first()}${suffixHex}N8z"
                                                val testSigId = "sig_RzP${suffixHex}Xyz9"

                                                viewModel.bookTicket(
                                                    fullName = holderName,
                                                    email = holderEmail,
                                                    phone = holderPhone,
                                                    address = holderAddress,
                                                    ticketTierId = selectedTier.id,
                                                    pricePaid = finalGrandTotal,
                                                    idCardType = idCardType,
                                                    idCardUri = uploadedIdName ?: "PASSPORT",
                                                    paymentId = testPayId,
                                                    signature = testSigId
                                                ) { success, msg ->
                                                    isProcessingPayment = false
                                                    if (success) {
                                                        razorpayTxnId = testPayId
                                                        // Extract code pattern
                                                        finalBookingCode = msg.substringAfter("Ticket ID ").substringBefore(" generated")
                                                        checkoutStep = "CONFIRMED"
                                                    } else {
                                                        billingErrorMessage = msg
                                                        checkoutStep = "INFO"
                                                    }
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0052FF)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Text(
                                            text = "PAY $${String.format("%.2f", finalGrandTotal)} USD",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))

                                    // Cancel back out secure gateway
                                    Text(
                                        text = "Cancel and return to checkout form",
                                        color = TextSecondary,
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp)
                                            .clickable { checkoutStep = "INFO" }
                                    )
                                }
                            }
                        }
                    }

                    "CONFIRMED" -> {
                        // ---- STEP 3: TRANSACTION REGISTERED SUCCESSFULLY ----
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(RoundedCornerShape(30.dp))
                                    .background(NeonCyan.copy(alpha = 0.15f))
                                    .border(2.dp, NeonCyan, RoundedCornerShape(30.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Default.Check, contentDescription = "Succeed", tint = NeonCyan, modifier = Modifier.size(34.dp))
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "TICKET BOOKING CONFIRMED",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = "Your digital wristband pass has been secured in local database cabinets.",
                                color = TextSecondary,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 4.dp, bottom = 18.dp)
                            )

                            // Glass Ticket Stub Display
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(GlossySurface)
                                    .border(1.dp, selectedTier.hexColor.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                    .padding(18.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                                    Text(text = "NEONOASIS 2026", color = selectedTier.hexColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                    Text(text = selectedTier.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // Dynamic QR Code Canvas component
                                    LaserQRCode(
                                        text = finalBookingCode,
                                        modifier = Modifier.size(130.dp),
                                        glowColor = selectedTier.hexColor
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Text(text = "TICKET UNIQUE ID", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    Text(text = finalBookingCode, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)

                                    Spacer(modifier = Modifier.height(14.dp))

                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column {
                                            Text("HOLDER NAME", color = TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            Text(holderName.uppercase(), color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("RP PAYMENT ID", color = TextMuted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                            Text(razorpayTxnId, color = TextPrimary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = "Shipping & wristbands schedules will be processed soon to $holderAddress. Keep your government physical ID handy for verification check.",
                                color = TextMuted,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = onDismissRequest,
                                colors = ButtonDefaults.buttonColors(containerColor = selectedTier.hexColor)
                            ) {
                                Text("GO TO WRISTBAND DASHBOARD", color = ObsidianBlack, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
