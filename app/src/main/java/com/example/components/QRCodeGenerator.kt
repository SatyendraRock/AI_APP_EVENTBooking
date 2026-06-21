package com.example.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPink
import com.example.ui.theme.ObsidianBlack
import kotlin.math.abs

@Composable
fun LaserQRCode(
    text: String,
    modifier: Modifier = Modifier,
    glowColor: Color = NeonCyan
) {
    Box(
        modifier = modifier
            .background(Color.Black)
            .border(1.5.dp, glowColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        val matrixSize = 17 // 17x17 grid size
        Canvas(
            modifier = Modifier
                .size(160.dp)
        ) {
            val cellWidth = size.width / matrixSize
            val cellHeight = size.height / matrixSize

            // 1. Fill entire Canvas with standard safe QR grid
            val deterministicHash = text.hashCode()

            for (row in 0 until matrixSize) {
                for (col in 0 until matrixSize) {
                    
                    // First, skip layout boundaries of Locator Boxes (top-left, top-right, bottom-left)
                    val isTopLeftBox = row < 6 && col < 6
                    val isTopRightBox = row < 6 && col >= (matrixSize - 6)
                    val isBottomLeftBox = row >= (matrixSize - 6) && col < 6
                    val isCenterBadge = row in 7..9 && col in 7..9

                    if (isTopLeftBox || isTopRightBox || isBottomLeftBox || isCenterBadge) {
                        continue
                    }

                    // For general coordinates, use a deterministic pseudo-random gen based on cell index and text hash
                    val seed = abs(deterministicHash xor (row * 313 + col * 97))
                    val drawCell = (seed % 3 == 0 || seed % 7 == 2)

                    if (drawCell) {
                        drawRect(
                            color = glowColor,
                            topLeft = Offset(col * cellWidth, row * cellHeight),
                            size = Size(cellWidth - 1f, cellHeight - 1f)
                        )
                    }
                }
            }

            // 2. Render 3 Corner Locator Finder Patterns
            fun drawLocatorBox(startCol: Int, startRow: Int) {
                val left = startCol * cellWidth
                val top = startRow * cellHeight
                
                // Outer Ring
                drawRect(
                    color = glowColor,
                    topLeft = Offset(left, top),
                    size = Size(cellWidth * 5, cellHeight * 5)
                )
                // Inner Negative Space Spacing
                drawRect(
                    color = Color.Black,
                    topLeft = Offset(left + cellWidth, top + cellHeight),
                    size = Size(cellWidth * 3, cellHeight * 3)
                )
                // Center Core Solid Box
                drawRect(
                    color = glowColor,
                    topLeft = Offset(left + cellWidth * 1.5f, top + cellHeight * 1.5f),
                    size = Size(cellWidth * 2f, cellHeight * 2f)
                )
            }

            drawLocatorBox(0, 0) // Top Left
            drawLocatorBox(matrixSize - 5, 0) // Top Right
            drawLocatorBox(0, matrixSize - 5) // Bottom Left

            // 3. Render glowing pink center brand star
            drawRect(
                color = NeonPink,
                topLeft = Offset((matrixSize / 2 - 1) * cellWidth, (matrixSize / 2 - 1) * cellHeight),
                size = Size(cellWidth * 3f, cellHeight * 3f)
            )
            drawRect(
                color = Color.White,
                topLeft = Offset((matrixSize / 2) * cellWidth, (matrixSize / 2) * cellHeight),
                size = Size(cellWidth, cellHeight)
            )
        }
    }
}
