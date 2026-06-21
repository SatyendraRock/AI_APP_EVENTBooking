package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.viewmodel.FestivalViewModel
import com.example.model.ScheduleSlot
import com.example.components.*
import com.example.model.Artist
import com.example.model.FestivalData
import com.example.model.TicketTier
import com.example.ui.theme.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = ObsidianBlack
                ) { innerPadding ->
                    FestivalLandingPage(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun FestivalLandingPage(modifier: Modifier = Modifier) {
    val viewModel: FestivalViewModel = viewModel()
    val loggedInUser by viewModel.currentUser.collectAsState()
    
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    
    // Bottom Sheet transaction parameters
    var selectedCheckoutTier by remember { mutableStateOf<TicketTier?>(null) }
    
    // Bottom navigation selection tracker (calculates approximate viewing index)
    val firstVisibleIndex by remember { derivedStateOf { listState.firstVisibleItemIndex } }
    
    var showUserProfileCabinet by remember { mutableStateOf(false) }
    var showAdminPanel by remember { mutableStateOf(false) }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // Master Infinite animated Backdrop (Canvas palm trees, lasers, mountains)
        LiveConcertBackdropCanvas(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.65f) // Confines laser show to top half
        )
    
        // Backdrop bottom gradient shade overlay to blend background perfectly
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.66f)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, ObsidianBlack.copy(alpha = 0.85f), ObsidianBlack),
                        startY = 180f
                    )
                )
        )
    
        // Main responsive scrollable content list
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp) // Bottom padding for dock clearance
        ) {
            
            // ---------------- HEADER / HERO INTRO SECTION ----------------
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .widthIn(max = 600.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(28.dp))
                    
                    // Brand Badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(NeonPink.copy(alpha = 0.15f))
                            .border(1.dp, NeonPink.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(NeonCyan)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "OCTOBER 16-18, 2026 • PALM SPRINGS OUTDOORS",
                            color = NeonCyan,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
    
                    Spacer(modifier = Modifier.height(16.dp))
    
                    // Title Header with Glowing Neon Text Shadow Effect
                    Text(
                        text = "NEONOASIS",
                        color = Color.White,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 44.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 4.sp
                        ),
                        modifier = Modifier.drawBehind {
                            // Subtle neon pink drop glow path
                            drawCircle(
                                brush = Brush.radialGradient(listOf(NeonPink.copy(alpha = 0.35f), Color.Transparent)),
                                center = Offset(size.width / 2, size.height / 2),
                                radius = size.width * 0.6f
                            )
                        }
                    )
    
                    Text(
                        text = "MUSIC FESTIVAL",
                        color = NeonCyan,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 6.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
    
                    Spacer(modifier = Modifier.height(18.dp))
    
                    Text(
                        text = "California's immersive neon sunset celebration. Complete multi-sensory electronic arts experience under palm backdrops and laser-scanned starry skies.",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
    
                    Spacer(modifier = Modifier.height(20.dp))
    
                    // Live Ticker early bird countdown card
                    LiveCountdownTimer(
                        onClaimClick = {
                            selectedCheckoutTier = FestivalData.ticketTiers[0] // Select early bird
                        }
                    )
                }
            }
    
            // ---------------- SECTION 1: ARTIST LINEUP ----------------
            item {
                LineupBlock(
                    onArtistClick = { artist ->
                        // Feature anchor: clicking an artist triggers a custom toast/sheet simulation or bookings
                    }
                )
            }
    
            // ---------------- SECTION 2: SCHEDULE PLANNER ----------------
            item {
                ScheduleBlock(viewModel = viewModel)
            }
    
            // ---------------- SECTION 3: VENUE & PARKING NEON MAP ----------------
            item {
                InteractiveFestivalMap(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 600.dp)
                )
            }
    
            // ---------------- SECTION 4: GALLERY OVERVIEW ----------------
            item {
                GalleryBlock()
            }
    
            // ---------------- SECTION 5: CUSTOMER TESTIMONIALS ----------------
            item {
                TestimonialsBlock()
            }
    
            // ---------------- SECTION 6: FAQ ACCORDION ----------------
            item {
                FAQBlock()
            }
    
            // ---------------- SECTION 7: CALL-TO-ACTION TICKETS BOARD ----------------
            item {
                TicketingCTASection(
                    onTierSelect = { tier ->
                        selectedCheckoutTier = tier
                    }
                )
            }
        }
    
        // ---- TOP RIGHT FLOATING MEMBER PROFILE PORTAL CARD ----
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 16.dp, end = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(ObsidianBlack.copy(alpha = 0.85f))
                    .border(
                        width = 1.dp,
                        color = if (loggedInUser != null) NeonCyan else NeonPink,
                        shape = RoundedCornerShape(24.dp)
                    )
                    .clickable { showUserProfileCabinet = true }
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (loggedInUser != null) Icons.Default.VerifiedUser else Icons.Default.Lock,
                        contentDescription = "Membership",
                        tint = if (loggedInUser != null) NeonCyan else NeonPink,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (loggedInUser != null) loggedInUser!!.fullName.uppercase().substringBefore(" ") else "RAVER PORTAL",
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    
        // ---- FLOATING BARGAIN DOCK (Smooth control to sections!) ----
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp)
                .widthIn(max = 500.dp)
                .fillMaxWidth(0.92f)
        ) {
            FloatingNavDock(
                activeIndex = firstVisibleIndex,
                scope = scope,
                listState = listState
            )
        }
    
        // ---- MODAL DIALOG PORTAL FOR TICKETING INVOICES ----
        selectedCheckoutTier?.let { tier ->
            TicketCheckoutDialog(
                initialTier = tier,
                viewModel = viewModel,
                onDismissRequest = { selectedCheckoutTier = null }
            )
        }
    
        // ---- ACCOUNT PROFILE CABINET CABINET OVERLAY ----
        if (showUserProfileCabinet) {
            UserProfileCabinetDialog(
                viewModel = viewModel,
                onDismissRequest = { showUserProfileCabinet = false },
                onOpenAdminPanel = { showAdminPanel = true }
            )
        }
    
        // ---- SECURE CABINET ORGANIZER ADMIN PANEL ----
        if (showAdminPanel) {
            AdminPanelDialog(
                viewModel = viewModel,
                onDismissRequest = { showAdminPanel = false }
            )
        }
    }
}

// ---------------- LINEUP COMPOSE LAYOUT ----------------
@Composable
fun LineupBlock(
    onArtistClick: (Artist) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Heading
        SectionHeader(
            icon = Icons.Default.QueueMusic,
            title = "THE ARTIST LINEUP",
            tag = "OCTOBER 16 - 18, 2026"
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Headliners Title
        Text(
            text = "MAIN HEADLINERS",
            color = NeonPink,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Giant Headliner cards (Horizontal Grid of 3)
        val headliners = FestivalData.artists.filter { it.isHeadliner }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            headliners.forEach { headliner ->
                GlassmorphicContainer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clickable { onArtistClick(headliner) },
                    cornerRadius = 16.dp,
                    borderColor = NeonPink.copy(alpha = 0.25f),
                    backgroundColor = GlossySurface.copy(alpha = 0.9f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Graphic Neon Initials Circle Avatar
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(32.dp))
                                .background(Brush.radialGradient(headliner.gradientColors)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = headliner.name.split(" ").firstOrNull()?.take(1) ?: "",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = headliner.name,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                NeonBadge(text = "HEADLINER", color = NeonPink)
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = headliner.genre, color = TextSecondary, fontSize = 12.sp)
                            Text(text = "${headliner.day.let { "DAY $it" }} • ${headliner.time} • ${headliner.stage}", color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Co-Headliners Header
        Text(
            text = "CO-HEADLINERS",
            color = NeonCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 2.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Sub-headliner grids
        val coHeadliners = FestivalData.artists.filter { it.isCoHeadliner }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            coHeadliners.forEach { artist ->
                NeonAccentCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onArtistClick(artist) },
                    accentColor = NeonCyan
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = artist.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text(text = "${artist.day.let { "DAY $it" }} • ${artist.time} • ${artist.stage}", color = TextSecondary, fontSize = 11.sp)
                        }
                        
                        NeonBadge(text = artist.genre.split(" ").first(), color = NeonCyan)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Main artists scroll wrapping
        Text(
            text = "COSMIC ROAD RUSH • FULL LINEUP ACTS",
            color = TextMuted,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 10.dp)
        )

        // Elegant flow row of general artists
        val generalArtists = FestivalData.artists.filter { !it.isHeadliner && !it.isCoHeadliner }
        FlowRowLayout(
            modifier = Modifier.fillMaxWidth(),
            spacing = 8.dp
        ) {
            generalArtists.forEach { artist ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(GlassBorder.copy(alpha = 0.2f))
                        .clickable { onArtistClick(artist) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = artist.name,
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

// Custom flow row layout helper
@Composable
fun FlowRowLayout(
    modifier: Modifier = Modifier,
    spacing: androidx.compose.ui.unit.Dp = 8.dp,
    content: @Composable () -> Unit
) {
    androidx.compose.ui.layout.Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        var rowWidth = 0
        var rowHeight = 0
        var width = 0
        var height = 0
        val placeables = measurables.map { measurable ->
            val placeable = measurable.measure(constraints)
            if (rowWidth + placeable.width > constraints.maxWidth) {
                width = maxOf(width, rowWidth)
                height += rowHeight + spacing.roundToPx()
                rowWidth = placeable.width
                rowHeight = placeable.height
            } else {
                rowWidth += placeable.width + spacing.roundToPx()
                rowHeight = maxOf(rowHeight, placeable.height)
            }
            placeable
        }
        width = maxOf(width, rowWidth)
        height += rowHeight

        layout(width, height) {
            var x = 0
            var y = 0
            var maxRowH = 0
            placeables.forEach { placeable ->
                if (x + placeable.width > constraints.maxWidth) {
                    x = 0
                    y += maxRowH + spacing.roundToPx()
                    maxRowH = placeable.height
                }
                placeable.placeRelative(x, y)
                x += placeable.width + spacing.roundToPx()
                maxRowH = maxOf(maxRowH, placeable.height)
            }
        }
    }
}

// ---------------- SCHEDULE SUMMARY BLOCK ----------------
@Composable
fun ScheduleBlock(viewModel: FestivalViewModel) {
    var selectedDay by remember { mutableStateOf(1) }
    val stages = listOf("Mirage Main Stage", "Pulse Dome", "Oasis Garden")
    var expandedStage by remember { mutableStateOf("Mirage Main Stage") }
    
    val customSchedules by viewModel.customSchedules.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionHeader(
            icon = Icons.Default.Event,
            title = "THE EVENT RADAR",
            tag = "PROGRAM SCHEDULES"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Selectable Days Tabs Selector (Dual state)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.04f))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            for (day in 1..3) {
                val isSelected = (day == selectedDay)
                val color = if (day == 1) NeonPink else if (day == 2) NeonCyan else ElectricGold
                val textDate = if (day == 1) "FRI OCT 16" else if (day == 2) "SAT OCT 17" else "SUN OCT 18"
                
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) color.copy(alpha = 0.16f) else Color.Transparent)
                        .border(
                            1.dp,
                            if (isSelected) color else Color.Transparent,
                            RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedDay = day }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "DAY $day",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isSelected) color else TextPrimary
                        )
                        Text(
                            text = textDate,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            color = if (isSelected) TextPrimary else TextMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Selectable Stage Accordion Rows
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            stages.forEach { stageName ->
                val isExpanded = (expandedStage == stageName)
                val stageColor = if (stageName.contains("Mirage")) NeonPink else if (stageName.contains("Pulse")) NeonCyan else Color(0xFFA333FF)
                
                GlassmorphicContainer(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 14.dp,
                    borderColor = if (isExpanded) stageColor.copy(alpha = 0.4f) else GlassBorder.copy(alpha = 0.2f),
                    backgroundColor = GlossySurface.copy(alpha = 0.88f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedStage = if (isExpanded) "" else stageName }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(stageColor)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = stageName.uppercase(),
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp
                                )
                            }

                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Expand Status",
                                tint = TextSecondary
                            )
                        }

                        // Sliding transition of the slots inside expanded stage
                        AnimatedVisibility(
                            visible = isExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier.padding(top = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val staticSlots = FestivalData.scheduleByDayAndStage[selectedDay]?.get(stageName) ?: emptyList()
                                val dbSlots = customSchedules.filter { it.day == selectedDay && it.stage == stageName }
                                val mergedSlots = staticSlots + dbSlots.map {
                                    ScheduleSlot(
                                        time = it.time,
                                        artistName = it.artistName,
                                        subGenre = it.subGenre,
                                        isHeadliner = it.isHeadliner
                                    )
                                }

                                mergedSlots.forEach { slot ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.White.copy(alpha = 0.02f))
                                            .padding(10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(0.7f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Schedule,
                                                contentDescription = "Time",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = slot.time,
                                                color = TextPrimary,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Column(
                                            horizontalAlignment = Alignment.End,
                                            modifier = Modifier.weight(1.3f)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = slot.artistName,
                                                    color = if (slot.isHeadliner) stageColor else Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp
                                                )
                                                if (slot.isHeadliner) {
                                                    NeonBadge(text = "CLOSER", color = stageColor)
                                                }
                                            }
                                            Text(text = slot.subGenre, color = TextSecondary, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------- GALLERY OVERVIEW ----------------
@Composable
fun GalleryBlock() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionHeader(
            icon = Icons.Default.PhotoLibrary,
            title = "AUDIO-VISUAL ATOM",
            tag = "FESTIVAL GALLERY OVERLAYS"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Multi-image list
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FestivalData.galleryImages.forEachIndexed { index, item ->
                val gradientColors = if (index % 2 == 0) listOf(NeonPink, VelvetPurple) else listOf(NeonCyan, Color(0xFF6B11FF))
                
                GlassmorphicContainer(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    backgroundColor = GlossySurface.copy(alpha = 0.85f),
                    borderColor = GlassBorder.copy(alpha = 0.3f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Symbolic beautiful graphic box mimicking actual image rendering with beautiful vector linear backgrounds
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.linearGradient(gradientColors))
                                .drawBehind {
                                    // Simulated geometric light trails
                                    val sizeW = size.width
                                    val sizeH = size.height
                                    for (i in 0..4) {
                                        drawLine(
                                            color = Color.White.copy(alpha = 0.12f),
                                            start = Offset(0f, sizeH * (0.2f * i)),
                                            end = Offset(sizeW, sizeH - sizeH * (0.2f * i)),
                                            strokeWidth = 3f
                                        )
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "IMAGE PREVIEW",
                                color = Color.White.copy(alpha = 0.7f),
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = item.first,
                            color = if (index % 2 == 0) NeonPink else NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = item.second,
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }
    }
}

// ---------------- TESTIMONIALS BLOCK ----------------
@Composable
fun TestimonialsBlock() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionHeader(
            icon = Icons.Default.ChatBubble,
            title = "RAVER SENTIMENTS",
            tag = "HISTORIC REVIEWS"
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Stacked Cards with dynamic profiles
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FestivalData.testimonials.forEach { item ->
                GlassmorphicContainer(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    borderColor = Color.White.copy(alpha = 0.08f),
                    backgroundColor = GlossySurface.copy(alpha = 0.8f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            // Avatar Gradient Initial
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Brush.radialGradient(item.avatarGradient)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = item.name.take(1),
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(text = item.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(text = item.role, color = TextMuted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            // Rating stars
                            Row {
                                for (star in 1..item.rating) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Star",
                                        tint = ElectricGold,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = "\"${item.comment}\"",
                            color = TextSecondary,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }
            }
        }
    }
}

// ---------------- FAQ ACCORDION BLOCK ----------------
@Composable
fun FAQBlock() {
    // Accordion expand/collapse status map
    var expandedIndex by remember { mutableStateOf<String?>("2") } // Pre-expand Q2 early bird

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionHeader(
            icon = Icons.Default.Info,
            title = "DESERT HANDBOOK",
            tag = "FREQUENTLY ASKED QUESTIONS"
        )

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FestivalData.faqItems.forEach { item ->
                val isOpen = item.id == expandedIndex
                
                GlassmorphicContainer(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 14.dp,
                    borderColor = if (isOpen) NeonCyan.copy(alpha = 0.4f) else GlassBorder.copy(alpha = 0.15f),
                    backgroundColor = GlossySurface.copy(alpha = 0.8f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedIndex = if (isOpen) null else item.id }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.question,
                                color = if (isOpen) NeonCyan else Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(0.9f)
                            )
                            Icon(
                                imageVector = if (isOpen) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Expand Status",
                                tint = if (isOpen) NeonCyan else TextMuted,
                                modifier = Modifier.weight(0.1f)
                            )
                        }

                        AnimatedVisibility(
                            visible = isOpen,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(modifier = Modifier.padding(top = 10.dp)) {
                                Text(
                                    text = item.answer,
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------- TICKETING / BILLING BOARD ----------------
@Composable
fun TicketingCTASection(
    onTierSelect: (TicketTier) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionHeader(
            icon = Icons.Default.LocalActivity,
            title = "SECURE YOUR ACCESS",
            tag = "TICKET PASS OPTIONS"
        )

        Spacer(modifier = Modifier.height(18.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FestivalData.ticketTiers.forEach { tier ->
                val highlightColor = tier.hexColor
                
                GlassmorphicContainer(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    borderColor = highlightColor.copy(alpha = 0.4f),
                    backgroundColor = GlossySurface.copy(alpha = 0.95f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        // Badge layout for popular card
                        if (tier.isPopular) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(highlightColor.copy(alpha = 0.2f))
                                    .border(1.dp, highlightColor, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "MOST POPULAR",
                                    color = highlightColor,
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = tier.name,
                            color = highlightColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            Text(
                                text = "$${tier.price.toInt()}",
                                color = Color.White,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "USD",
                                color = TextSecondary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        Text(
                            text = tier.availabilityTag,
                            color = highlightColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        Divider(color = GlassBorder.copy(alpha = 0.3f), modifier = Modifier.padding(bottom = 16.dp))

                        // Benefits lists
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(bottom = 20.dp)
                        ) {
                            tier.benefits.forEach { benefit ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Check",
                                        tint = highlightColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = benefit,
                                        color = TextPrimary,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }

                        // Buy dynamic button
                        NeonGradientButton(
                            onClick = { onTierSelect(tier) },
                            text = if (tier.id == "early_bird") "CLAIM 35% OFF EARLY BIRD" else "BOOK ACCESS PASS",
                            colors = listOf(highlightColor, Color(0xFF6B11FF)),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        // Space Brand footer
        Spacer(modifier = Modifier.height(34.dp))

        Text(
            text = "☆ NEONOASIS FESTIVAL 2026 ☆",
            color = Color.White.copy(alpha = 0.5f),
            fontSize = 10.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
        Text(
            text = "Official California music brand celebration. Multi-sensory soundboards, high-density lighting. All simulated rights reserved.",
            color = TextMuted,
            fontSize = 9.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 2.dp, start = 12.dp, end = 12.dp)
        )
    }
}

// ---------------- FLOATING BOTTOM BAR DOCK ----------------
@Composable
fun FloatingNavDock(
    activeIndex: Int,
    scope: CoroutineScope,
    listState: LazyListState
) {
    val navItems = listOf(
        Pair(Icons.Default.Home, "Oasis"),
        Pair(Icons.Default.QueueMusic, "Lineup"),
        Pair(Icons.Default.Event, "Radar"),
        Pair(Icons.Default.Map, "Map"),
        Pair(Icons.Default.LocalActivity, "Passes")
    )
    
    // We want to map these 5 Items to items indexes inside our LazyColumn
    val mappedIndexes = listOf(0, 1, 2, 3, 7)

    GlassmorphicContainer(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp),
        cornerRadius = 28.dp,
        borderWidth = 1.dp,
        borderColor = Color.White.copy(alpha = 0.16f),
        backgroundColor = GlossySurface.copy(alpha = 0.88f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEachIndexed { i, item ->
                val targetIndexInLazyColumn = mappedIndexes[i]
                
                // Determine active navigation highlight logic
                val isSelected = when (i) {
                    0 -> activeIndex == 0
                    1 -> activeIndex == 1
                    2 -> activeIndex == 2
                    3 -> activeIndex == 3
                    4 -> activeIndex >= 4 // Capture ticketing card near bottom
                    else -> false
                }
                
                val itemColor = if (isSelected) NeonCyan else Color.White.copy(alpha = 0.45f)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable {
                            scope.launch {
                                // Dynamic smooth animate transition scroller
                                listState.animateScrollToItem(targetIndexInLazyColumn)
                            }
                        }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = item.first,
                        contentDescription = item.second,
                        tint = itemColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.second.uppercase(),
                        color = itemColor,
                        fontSize = 8.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

// ---------------- HEADER TEXT HELPER IN COCONUT ----------------
@Composable
fun SectionHeader(
    icon: ImageVector,
    title: String,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Section Icon",
                tint = NeonPink,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title.uppercase(),
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = tag,
            fontSize = 9.sp,
            color = NeonCyan,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    }
}
