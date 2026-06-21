package com.example.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalActivity
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import java.util.Locale

@Composable
fun LiveCountdownTimer(
    modifier: Modifier = Modifier,
    onClaimClick: () -> Unit
) {
    // 2 hours early bird timer in seconds = 7200 seconds
    var secondsLeft by remember { mutableIntStateOf(7200) }

    // Coroutine to count down every second
    LaunchedEffect(key1 = true) {
        while (secondsLeft > 0) {
            delay(1000L)
            secondsLeft--
        }
    }

    // Format remaining time into HH:MM:SS
    val hours = secondsLeft / 3600
    val minutes = (secondsLeft % 3600) / 60
    val seconds = secondsLeft % 60
    
    val hoursStr = String.format(Locale.US, "%02d", hours)
    val minutesStr = String.format(Locale.US, "%02d", minutes)
    val secondsStr = String.format(Locale.US, "%02d", seconds)

    // Pulse animation for critical urgency state
    val infiniteTransition = rememberInfiniteTransition(label = "urgency_pulse")
    val ambientAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = EaseInOutCirc),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    GlassmorphicContainer(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        borderWidth = 1.dp,
        borderColor = if (secondsLeft < 1800) NeonPink.copy(alpha = ambientAlpha) else Color.White.copy(alpha = 0.15f),
        backgroundColor = GlossySurface.copy(alpha = 0.88f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Urgency Badge Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (secondsLeft < 1800) NeonPink.copy(alpha = 0.2f) else NeonCyan.copy(alpha = 0.1f)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = "Timer",
                    tint = if (secondsLeft < 1800) NeonPink else NeonCyan,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (secondsLeft < 1800) "CRITICAL: EARLY BIRD TICKET OFFER CLOSING!" else "EARLY BIRD SPECIAL TIER ACTIVE",
                    color = if (secondsLeft < 1800) NeonPink else NeonCyan,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Large Digital Countdown Timer
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Hours Box
                TimeDigitSegment(value = hoursStr, label = "HRS", color = NeonCyan)
                Text(":", color = Color.White.copy(alpha = 0.6f), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                // Minutes Box
                TimeDigitSegment(value = minutesStr, label = "MIN", color = NeonCyan)
                Text(":", color = Color.White.copy(alpha = 0.6f), fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                // Seconds Box
                TimeDigitSegment(value = secondsStr, label = "SEC", color = NeonPink)
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Call to action info
            Text(
                text = "Secure your 3-Day Palm Springs Pass starting at just $229 instead of standard $349. Offer reserved ONLY for the first 2 hours of launch.",
                color = TextSecondary,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.padding(horizontal = 12.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Direct interactive claiming action button
            NeonGradientButton(
                onClick = onClaimClick,
                text = "CLAIM 35% EARLY BIRD DISCOUNT",
                modifier = Modifier.fillMaxWidth(0.9f),
                colors = listOf(NeonPink, Color(0xFF6B11FF))
            )

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocalActivity,
                    contentDescription = "Ticket",
                    tint = ElectricGold,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Free early entry, official beach towel & custom RFID wristband included.",
                    color = TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun TimeDigitSegment(
    value: String,
    label: String,
    color: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .shadow(4.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.05f))
                .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                .padding(horizontal = 18.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = value,
                color = color,
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            color = TextSecondary,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.75.sp
        )
    }
}
