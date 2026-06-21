package com.example.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.random.Random

// Beautiful glassmorphic background glass container with custom light border and soft inner glow
@Composable
fun GlassmorphicContainer(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 1.dp,
    borderColor: Color = Color.White.copy(alpha = 0.12f),
    backgroundColor: Color = GlossySurface.copy(alpha = 0.75f),
    elevation: Dp = 8.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = RoundedCornerShape(cornerRadius),
                clip = false,
                ambientColor = NeonPink.copy(alpha = 0.05f),
                spotColor = NeonCyan.copy(alpha = 0.08f)
            )
            .clip(RoundedCornerShape(cornerRadius))
            .background(backgroundColor)
            .border(borderWidth, borderColor, RoundedCornerShape(cornerRadius)),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

// Gorgeous glowing glassmorphic card with colored neon left accent stripe
@Composable
fun NeonAccentCard(
    modifier: Modifier = Modifier,
    accentColor: Color = NeonPink,
    backgroundColor: Color = GlossySurface.copy(alpha = 0.82f),
    content: @Composable ColumnScope.() -> Unit
) {
    Box(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(16.dp), clip = false)
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .drawBehind {
                // Draw subtle soft gradient ambient glow behind
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(0f, size.height / 2),
                        radius = size.width * 0.5f
                    )
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.35f),
                        Color.White.copy(alpha = 0.05f),
                        Color.Transparent
                    )
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(start = 4.dp) // Offset slightly for the left accent line
    ) {
        // Glowing side strip indicator
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .width(4.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(accentColor, accentColor.copy(alpha = 0.4f))
                    )
                )
        )
        
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            content()
        }
    }
}

// Premium animated concert lights and starry desert sky drawn entirely programmatically in Canvas
@Composable
fun LiveConcertBackdropCanvas(modifier: Modifier = Modifier) {
    // Star animations
    val infiniteTransition = rememberInfiniteTransition(label = "music_backdrop")
    
    // Laser rotation and sweep paths
    val laserSweep1 by infiniteTransition.animateFloat(
        initialValue = -15f,
        targetValue = 35f,
        animationSpec = infiniteRepeatable(
            animation = tween(4500, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_1"
    )
    val laserSweep2 by infiniteTransition.animateFloat(
        initialValue = 45f,
        targetValue = -5f,
        animationSpec = infiniteRepeatable(
            animation = tween(5500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "laser_2"
    )
    val crowdHeightBob by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutLinearInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crowd_bob"
    )
    
    // Twinkling stars seed list
    val stars = remember {
        List(40) {
            Offset(
                x = Random.nextFloat(),
                y = Random.nextFloat() * 0.7f // Top 70% of sky
            )
        }
    }
    
    val starsTwinkle by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_twinkle"
    )

    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height

        // 1. Draw Space Gradient Backplane
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    ObsidianBlack,
                    DeepObsidian,
                    GlossySurface.copy(alpha = 0.95f),
                    DeepObsidian
                )
            )
        )

        // 2. Draw Stars
        stars.forEachIndexed { index, star ->
            val scale = if (index % 2 == 0) starsTwinkle else (1.3f - starsTwinkle)
            val sizeRadius = (1.5f + (index % 4) * 0.8f) * scale
            drawCircle(
                color = Color.White.copy(alpha = (0.25f + (index % 3) * 0.25f) * scale),
                radius = sizeRadius,
                center = Offset(star.x * width, star.y * height)
            )
        }

        // 3. Draw Neon Palm Springs Mountain Silhouettes (Backdrop)
        val mountainPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, height * 0.45f)
            lineTo(width * 0.15f, height * 0.38f)
            lineTo(width * 0.32f, height * 0.48f)
            lineTo(width * 0.45f, height * 0.41f)
            lineTo(width * 0.58f, height * 0.52f)
            lineTo(width * 0.72f, height * 0.39f)
            lineTo(width * 0.88f, height * 0.46f)
            lineTo(width, height * 0.42f)
            lineTo(width, height * 0.75f)
            lineTo(0f, height * 0.75f)
            close()
        }
        drawPath(
            path = mountainPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF1F1235),
                    DeepObsidian.copy(alpha = 0.95f)
                )
            )
        )
        // Accent peak glow
        drawPath(
            path = mountainPath,
            color = Color(0xFF6B11FF).copy(alpha = 0.15f),
            style = Stroke(width = 2.dp.toPx())
        )

        // 4. Draw Ambient Stage Glow (Sun/Horizon)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(VelvetPurple.copy(alpha = 0.35f), Color.Transparent),
                center = Offset(width * 0.5f, height * 0.62f),
                radius = width * 0.4f
            ),
            radius = width * 0.4f,
            center = Offset(width * 0.5f, height * 0.62f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(NeonPink.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(width * 0.5f, height * 0.62f),
                radius = width * 0.2f
            ),
            radius = width * 0.2f,
            center = Offset(width * 0.5f, height * 0.62f)
        )

        // 5. Draw Sweeping Neon Stage Laser Beams
        // Laser 1 (Neon Pink) from Bottom Left
        val laserPivot1 = Offset(width * 0.15f, height * 0.65f)
        val laserTargetX1 = width * 0.5f + (laserSweep1 / 100f) * width
        val laserTargetY1 = 0f
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(NeonPink, Color.Transparent),
                start = laserPivot1,
                end = Offset(laserTargetX1, laserTargetY1)
            ),
            start = laserPivot1,
            end = Offset(laserTargetX1, laserTargetY1),
            strokeWidth = 6.dp.toPx()
        )
        // Laser core
        drawLine(
            color = Color.White,
            start = laserPivot1,
            end = Offset(laserTargetX1, laserTargetY1),
            strokeWidth = 1.5.dp.toPx()
        )

        // Laser 2 (Neon Cyan) from Bottom Right
        val laserPivot2 = Offset(width * 0.85f, height * 0.65f)
        val laserTargetX2 = width * 0.5f - (laserSweep2 / 100f) * width
        val laserTargetY2 = 0f
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(NeonCyan, Color.Transparent),
                start = laserPivot2,
                end = Offset(laserTargetX2, laserTargetY2)
            ),
            start = laserPivot2,
            end = Offset(laserTargetX2, laserTargetY2),
            strokeWidth = 6.dp.toPx()
        )
        // Laser core
        drawLine(
            color = Color.White,
            start = laserPivot2,
            end = Offset(laserTargetX2, laserTargetY2),
            strokeWidth = 1.5.dp.toPx()
        )

        // Laser 3 & 4 (Electric Violet & Gold center beams)
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(ElectricViolet, Color.Transparent),
                start = Offset(width * 0.5f, height * 0.65f),
                end = Offset(width * 0.35f + (laserSweep2 * 0.8f).dp.toPx(), 0f)
            ),
            start = Offset(width * 0.5f, height * 0.65f),
            end = Offset(width * 0.35f + (laserSweep2 * 0.8f).dp.toPx(), 0f),
            strokeWidth = 4.dp.toPx()
        )
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(ElectricGold, Color.Transparent),
                start = Offset(width * 0.5f, height * 0.65f),
                end = Offset(width * 0.65f - (laserSweep1 * 0.8f).dp.toPx(), 0f)
            ),
            start = Offset(width * 0.5f, height * 0.65f),
            end = Offset(width * 0.65f - (laserSweep1 * 0.8f).dp.toPx(), 0f),
            strokeWidth = 4.dp.toPx()
        )

        // 6. Draw Simulated Holographic Palm Trees outlines
        drawPalmOutline(Offset(width * 0.08f, height * 0.72f), height * 0.16f, NeonPink.copy(alpha = 0.4f))
        drawPalmOutline(Offset(width * 0.92f, height * 0.72f), height * 0.17f, NeonCyan.copy(alpha = 0.4f))

        // 7. Draw Electric Concert Crowd Silhouette (at bottom base)
        val crowdBaselineY = height * 0.75f
        val bobBase = crowdHeightBob.dp.toPx()
        
        val crowdPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, height)
            lineTo(0f, crowdBaselineY - 10f)
            
            // Draw series of rounded heads / jumping crowd hands
            var currentX = 0f
            val spacing = width / 18f
            for (i in 0..18) {
                val bob = if (i % 2 == 0) bobBase else (6f - bobBase)
                val peakY = crowdBaselineY - 25f - (indexModulation(i) * 15f) - bob
                val midX = currentX + (spacing / 2f)
                val endX = currentX + spacing
                
                // Head bezier curves
                quadraticTo(midX, peakY - 12f, endX, peakY)
                
                // Draw some raised arms bobs occasionally
                if (i % 3 == 0) {
                    quadraticTo(endX + 3f, peakY - 35f - bob, endX + 8f, peakY - 5f)
                }
                
                currentX = endX
            }
            lineTo(width, height)
            close()
        }
        drawPath(
            path = crowdPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFF0F0B1E),
                    ObsidianBlack
                )
            )
        )
        // Fine neon ambient rim lighting on the crowd heads
        drawPath(
            path = crowdPath,
            brush = Brush.verticalGradient(
                colors = listOf(NeonPink.copy(alpha = 0.5f), Color.Transparent)
            ),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

private fun indexModulation(index: Int): Float {
    return when (index % 5) {
        0 -> 1.2f
        1 -> 0.4f
        2 -> 1.5f
        3 -> 0.8f
        else -> 0.2f
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPalmOutline(
    basePos: Offset,
    palmHeight: Float,
    neonColor: Color
) {
    val pxWidth = 3.dp.toPx()
    val trunkPath = androidx.compose.ui.graphics.Path().apply {
        moveTo(basePos.x, basePos.y)
        // Wave trunk slightly left/right
        cubicTo(
            basePos.x + 8f, basePos.y - palmHeight * 0.3f,
            basePos.x - 12f, basePos.y - palmHeight * 0.6f,
            basePos.x - 5f, basePos.y - palmHeight
        )
    }
    
    // Draw Trunk line
    drawPath(
        path = trunkPath,
        color = neonColor,
        style = Stroke(width = pxWidth)
    )
    
    // Draw Palm Fronds (leaves) spreading from the top
    val top = Offset(basePos.x - 5f, basePos.y - palmHeight)
    val frondCount = 6
    for (i in 0 until frondCount) {
        val angleFactor = (i - (frondCount - 1) / 2f) * 0.4f
        val frondPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(top.x, top.y)
            quadraticTo(
                top.x + (angleFactor * palmHeight * 0.6f), top.y - palmHeight * 0.15f,
                top.x + (angleFactor * palmHeight * 0.9f), top.y + palmHeight * 0.12f
            )
        }
        drawPath(
            path = frondPath,
            color = neonColor,
            style = Stroke(width = pxWidth * 0.8f)
        )
    }
}

// Gorgeous High-Converting Button styled with neon horizontal background linear gradients
@Composable
fun NeonGradientButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(NeonPink, NeonCyan),
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(24.dp),
                clip = false,
                ambientColor = colors.first().copy(alpha = 0.4f),
                spotColor = colors.last().copy(alpha = 0.4f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.horizontalGradient(
                    colors = if (enabled) colors else listOf(
                        Color.Gray.copy(alpha = 0.5f),
                        Color.DarkGray.copy(alpha = 0.5f)
                    )
                )
            )
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            style = textStyle.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        )
    }
}

// Neon border translucent button (Secondary/Ghost action button)
@Composable
fun NeonBorderButton(
    onClick: () -> Unit,
    text: String,
    modifier: Modifier = Modifier,
    neonColor: Color = NeonCyan,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge
) {
    Box(
        modifier = modifier
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(listOf(neonColor, neonColor.copy(alpha = 0.2f))),
                shape = RoundedCornerShape(24.dp)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            style = textStyle.copy(
                fontWeight = FontWeight.Bold,
                color = neonColor
            )
        )
    }
}

// Reusable tag styled inside high-contrast transparent background
@Composable
fun NeonBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.15f))
            .border(0.5.dp, color.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            fontSize = 9.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = color,
            letterSpacing = 0.75.sp
        )
    }
}
