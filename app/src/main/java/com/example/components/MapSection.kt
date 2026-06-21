package com.example.components

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class MapZone(
    val id: String,
    val name: String,
    val type: String, // "Stage" or "Parking" or "Entrance"
    val info: String,
    val walkTime: String,
    val capacity: String,
    val color: Color,
    val x: Float, // Relative map center X (0 to 1)
    val y: Float  // Relative map center Y (0 to 1)
)

@Composable
fun InteractiveFestivalMap(modifier: Modifier = Modifier) {
    val zones = listOf(
        MapZone(
            id = "mirage_stage",
            name = "MIRAGE MAIN STAGE",
            type = "CONCERT STAGE",
            info = "Palm Springs' epic centerpiece. Features massive towering LED portals and 3D volumetric soundscapes.",
            walkTime = "Main Entry (5 min walk)",
            capacity = "55,000 Cap",
            color = NeonPink,
            x = 0.5f,
            y = 0.28f
        ),
        MapZone(
            id = "pulse_dome",
            name = "THE PULSE DOME",
            type = "TECHNO DOMED SANCTUARY",
            info = "Fully sealed 360-degree digital projection dome. Heartbeat of underground acid techno.",
            walkTime = "Stage 1 (3 min walk)",
            capacity = "22,000 Cap",
            color = NeonCyan,
            x = 0.23f,
            y = 0.52f
        ),
        MapZone(
            id = "oasis_garden",
            name = "OASIS CHILL GARDEN",
            type = "AMBIENT SOUND FOREST",
            info = "Luminescent plant trails, ambient beats, organic food trucks, and comfortable zen hammocks.",
            walkTime = "Stage 1 (8 min walk)",
            capacity = "15,000 Cap",
            color = Color(0xFFA333FF),
            x = 0.77f,
            y = 0.55f
        ),
        MapZone(
            id = "general_parking",
            name = "PARKING LOT G (GA)",
            type = "GENERAL PARKING LOT",
            info = "Extensive multi-lane solar panel carport zones. Quick shuttle lines connect directly to the main entry.",
            walkTime = "To gates (15 min walk)",
            capacity = "12,000 Slots",
            color = ElectricGold,
            x = 0.35f,
            y = 0.82f
        ),
        MapZone(
            id = "vip_parking",
            name = "SUNRISE VIP LOT V",
            type = "VIP EXPRESS STAND PARKING",
            info = "Adjacent to the main gates and fast lanes. Features priority electric car charging docks.",
            walkTime = "To gates (2 min walk)",
            capacity = "2,500 Slots",
            color = Color(0xFF00FF87),
            x = 0.65f,
            y = 0.84f
        )
    )

    var selectedZone by remember { mutableStateOf(zones[0]) }

    Column(modifier = modifier.fillMaxWidth()) {
        // Map Heading Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = "Map Icon",
                tint = NeonCyan,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "INTERACTIVE EVENT NEON-MAP",
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            )
        }

        Text(
            text = "Explore the Palm Springs site layout. Tap map hotspots or selective shortcuts to view walking durations, stage features, and secure fast-track parking.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 1. Fully interactive custom Vector Map Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, GlassBorder, RoundedCornerShape(16.dp))
                .background(GlossySurface.copy(alpha = 0.5f))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Grid background representing futuristic laser scanner maps
                val gridLines = 10
                for (i in 1..gridLines) {
                    val lineY = (h / gridLines) * i
                    drawLine(
                        color = Color.White.copy(alpha = 0.03f),
                        start = Offset(0f, lineY),
                        end = Offset(w, lineY),
                        strokeWidth = 1f
                    )
                    val lineX = (w / gridLines) * i
                    drawLine(
                        color = Color.White.copy(alpha = 0.03f),
                        start = Offset(lineX, 0f),
                        end = Offset(lineX, h),
                        strokeWidth = 1f
                    )
                }

                // Outer perimeter of the Ranch Ground
                drawRect(
                    color = GlassBorder.copy(alpha = 0.3f),
                    style = Stroke(width = 2.dp.toPx())
                )

                // Render connection pathways (Walking paths)
                val pathColor = Color.White.copy(alpha = 0.15f)
                val strokePath = Stroke(width = 3.dp.toPx(), pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f))
                
                // Draw paths joining the zones to general entrance (center node at (0.5, 0.7))
                val mainEntrance = Offset(w * 0.5f, h * 0.68f)
                
                // Entrance circle marker
                drawCircle(color = Color.White.copy(alpha = 0.5f), radius = 6f, center = mainEntrance)
                
                // Draw path to Mirage Stage
                drawLine(brush = Brush.linearGradient(listOf(pathColor, NeonPink.copy(alpha = 0.3f))), start = mainEntrance, end = Offset(w * 0.5f, h * 0.28f), strokeWidth = strokePath.width, pathEffect = strokePath.pathEffect)
                // Draw path to Pulse Dome
                drawLine(brush = Brush.linearGradient(listOf(pathColor, NeonCyan.copy(alpha = 0.3f))), start = mainEntrance, end = Offset(w * 0.23f, h * 0.52f), strokeWidth = strokePath.width, pathEffect = strokePath.pathEffect)
                // Draw path to Oasis Garden
                drawLine(brush = Brush.linearGradient(listOf(pathColor, Color(0xFFA333FF).copy(alpha = 0.3f))), start = mainEntrance, end = Offset(w * 0.77f, h * 0.55f), strokeWidth = strokePath.width, pathEffect = strokePath.pathEffect)
                // Draw path to General Parking
                drawLine(brush = Brush.linearGradient(listOf(pathColor, ElectricGold.copy(alpha = 0.3f))), start = mainEntrance, end = Offset(w * 0.35f, h * 0.82f), strokeWidth = strokePath.width, pathEffect = strokePath.pathEffect)
                // Draw path to VIP Parking
                drawLine(brush = Brush.linearGradient(listOf(pathColor, Color(0xFF00FF87).copy(alpha = 0.3f))), start = mainEntrance, end = Offset(w * 0.65f, h * 0.84f), strokeWidth = strokePath.width, pathEffect = strokePath.pathEffect)

                // Highlight selected zone sweep radius ring
                drawCircle(
                    color = selectedZone.color.copy(alpha = 0.12f),
                    radius = 35.dp.toPx(),
                    center = Offset(selectedZone.x * w, selectedZone.y * h)
                )
                drawCircle(
                    color = selectedZone.color.copy(alpha = 0.25f),
                    radius = (20.dp.toPx() + (System.currentTimeMillis() % 1000) / 100f),
                    center = Offset(selectedZone.x * w, selectedZone.y * h),
                    style = Stroke(width = 1.dp.toPx())
                )

                // Draw solid zone core indicators
                zones.forEach { zone ->
                    val dotCenter = Offset(zone.x * w, zone.y * h)
                    val isSelected = zone.id == selectedZone.id
                    val outerCircleRadius = if (isSelected) 10.dp.toPx() else 7.dp.toPx()
                    val innerCircleRadius = if (isSelected) 5.dp.toPx() else 3.1f.dp.toPx()

                    // Glow circle
                    drawCircle(
                        color = zone.color.copy(alpha = if (isSelected) 0.6f else 0.2f),
                        radius = outerCircleRadius,
                        center = dotCenter
                    )
                    // Core point
                    drawCircle(
                        color = if (isSelected) Color.White else zone.color,
                        radius = innerCircleRadius,
                        center = dotCenter
                    )
                }
            }

            // Clickable Transparent Overlays mapped onto actual zone nodes for exact touch targets
            zones.forEach { zone ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            // Map bounds directly to padding offsets
                            .offset(
                                x = (zone.x * 100f).coerceAtLeast(0f).coerceAtMost(95f).let { percent ->
                                    // Calculate relative coordinate based on standard 360-dp approximate box layout width safely
                                    (percent * 2.8f).dp
                                },
                                y = (zone.y * 100f).coerceAtLeast(0f).coerceAtMost(95f).let { percent ->
                                    (percent * 1.95f).dp
                                }
                            )
                            .size(46.dp)
                            .clip(RoundedCornerShape(23.dp))
                            .clickable {
                                selectedZone = zone
                            }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Click shortcuts layout (Horizontal Filter pills)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            zones.forEach { zone ->
                val isSelected = zone.id == selectedZone.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isSelected) zone.color.copy(alpha = 0.2f) else GlassBorder.copy(alpha = 0.2f)
                        )
                        .border(
                            1.dp,
                            if (isSelected) zone.color else GlassBorder.copy(alpha = 0.5f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { selectedZone = zone }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (zone.type.contains("STAGE")) "STAGE" else "PARKING",
                        fontSize = 9.sp,
                        fontFamily = FontFamily.Monospace,
                        color = if (isSelected) zone.color else TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 3. Highlighted Dynamic Details Card (Smooth switching animation)
        GlassmorphicContainer(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 16.dp,
            borderColor = selectedZone.color.copy(alpha = 0.3f),
            backgroundColor = GlossySurface.copy(alpha = 0.9f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = selectedZone.type,
                            color = selectedZone.color,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = selectedZone.name,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Direct Interactive Map Action Badge
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (selectedZone.type.contains("PARKING")) Icons.Default.LocalParking else Icons.Default.PinDrop,
                            contentDescription = "Status",
                            tint = selectedZone.color,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = selectedZone.capacity,
                            color = TextPrimary,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = selectedZone.info,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )

                Divider(
                    color = GlassBorder.copy(alpha = 0.3f),
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                // Footer travel metrics row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Navigation,
                            contentDescription = "Travel",
                            tint = selectedZone.color,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = selectedZone.walkTime,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Simulated Route Direction
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(selectedZone.color.copy(alpha = 0.1f))
                            .clickable { }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "GET GPS ROUTE",
                            color = selectedZone.color,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
