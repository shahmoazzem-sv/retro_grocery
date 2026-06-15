package com.example.ui.componets

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.sound.RetroSound

// Backlight Colors derived from retro Nokia (Classic green, Orange/Amber, Nokia Blue, Siemens Red)
val LCD_GREEN_BG = Color(0xFFC4D5A4)
val LCD_GREEN_DARK = Color(0xFF2E3D17)

val LCD_ORANGE_BG = Color(0xFFFF9F00)
val LCD_ORANGE_DARK = Color(0xFF1A1000)

val LCD_BLUE_BG = Color(0xFF98C1D9)
val LCD_BLUE_DARK = Color(0xFF1D2D44)

val LCD_RED_BG = Color(0xFFF28482)
val LCD_RED_DARK = Color(0xFF3D161A)

@Composable
fun getRetroThemeColors(backlight: String): Pair<Color, Color> {
    return when (backlight.lowercase()) {
        "orange" -> Pair(LCD_ORANGE_BG, LCD_ORANGE_DARK)
        "blue" -> Pair(LCD_BLUE_BG, LCD_BLUE_DARK)
        "red" -> Pair(LCD_RED_BG, LCD_RED_DARK)
        else -> Pair(LCD_GREEN_BG, LCD_GREEN_DARK)
    }
}

// Custom 8x8 Pixel Arts
object PixelDesigns {

    const val GEAR = """
. . . X X . . .
. X . X X . X .
X X X . . X X X
X X . . . . X X
. X . . . . X .
X X X . . X X X
. X . X X . X .
. . . X X . . .
"""

    const val CART = """
. . . . . . . .
. . X . . . X .
. X X X X X X .
. X . X . X X .
. X X X X X X .
. . X X X X . .
. . . . . . . .
. . . . . . . .
"""

    const val NOTE = """
. . X X X X X .
. . X . . . X .
. . X X X X X .
. . X . . . X .
. . X . . . X .
. . X . . . X .
. . X X X X X .
. . . . . . . .
"""

    const val CHECKED = """
. . . . . . X .
. . . . . X X .
. . . . X X . .
. X . X X . . .
. X X X . . . .
. . X . . . . .
. . . . . . . .
. . . . . . . .
"""

    const val UNCHECKED = """
X X X X X X X X
X . . . . . . X
X . . . . . . X
X . . . . . . X
X . . . . . . X
X . . . . . . X
X . . . . . . X
X X X X X X X X
"""

    const val CHART = """
. . . . . X . .
. . . . X X . .
. . X . X X . .
. . X . X X . X
. X X . X X . X
. X X . X X . X
X X X X X X X X
. . . . . . . .
"""

    const val DRIVE = """
. . . X X . . .
. . X X X X . .
. X X X X X X .
X X X X X X X X
. X X . . X X .
. . X . . X . .
. . . . . . . .
. . . . . . . .
"""

    const val LOCK = """
. . X X X . . .
. X . . . X . .
. X . . . X . .
X X X X X X X .
X . . . . . X .
X . . . . . X .
X X X X X X X .
. . . . . . . .
"""

    const val REPORT = """
X X X X X X X X
X . . . . . . X
X . X X X X . X
X . . . . . . X
X . X X X . . X
X . . . . . . X
X X X X X X X X
. . . . . . . .
"""

    const val SOUND_ON = """
. . X . . . . .
. X X . . X . .
X X X . X . X .
X X X . . X . .
. X X . . . . .
. . X . . . . .
. . . . . . . .
. . . . . . . .
"""

    const val SOUND_OFF = """
. . X . . . . .
. X X . . . . .
X X X . . X . .
X X X . . . X .
. X X . . X . .
. . X . . . . .
. . . . . . . .
. . . . . . . .
"""

    const val BULLET_DASH = """
. . . . . . . .
. . . . . . . .
. X X X X X . .
. . . . . . . .
. . . . . . . .
. . . . . . . .
. . . . . . . .
. . . . . . . .
"""

    const val PLUS = """
. . . X . . . .
. . . X . . . .
. . X X X . . .
X X X X X X X .
. . X X X . . .
. . . X . . . .
. . . X . . . .
. . . . . . . .
"""

    const val GARBAGE = """
. . X X X X . .
. X X X X X X .
. . X . . X . .
. X X X X X X .
. X . X . X . X
. X . X . X . X
. X X X X X X .
. . . . . . . .
"""

    const val SCOOTER = """
. . . . . . . X X X . . . . .
. . . . . . . X . . X . . . .
. . . . . . . X . . . X . . .
. . . . . . . X . . . . . . .
. X X X X X X X X X X . . . .
X X X X X X X X X X X X X . .
X . . X X . . . . . X X . X .
X . X . X . . . . X . X . X .
. X X X . . . . . . X X X . .
"""

    const val PUFF = """
. . X X . .
. X X X X .
X X X X X X
. X X X X .
. . X X . .
"""
}

@Composable
fun PixelIcon(
    design: String,
    darkColor: Color,
    modifier: Modifier = Modifier,
    pixelSizeDp: Dp = 2.dp
) {
    val lines = remember(design) {
        design.trimIndent().lines().filter { it.isNotBlank() }
    }
    val gridHeight = lines.size
    val gridWidth = if (gridHeight > 0) lines[0].replace(" ", "").length else 0

    Canvas(
        modifier = modifier.size(
            width = pixelSizeDp * gridWidth,
            height = pixelSizeDp * gridHeight
        )
    ) {
        val pixelWidthPx = pixelSizeDp.toPx()
        val pixelHeightPx = pixelSizeDp.toPx()

        for (r in 0 until gridHeight) {
            val line = lines[r].replace(" ", "")
            for (c in 0 until line.length) {
                if (line[c].uppercaseChar() == 'X') {
                    drawRect(
                        color = darkColor,
                        topLeft = Offset(c * pixelWidthPx, r * pixelHeightPx),
                        size = Size(pixelWidthPx, pixelHeightPx)
                    )
                }
            }
        }
    }
}

// 8x8 Pixel-art Loading Diskette Animation Component
@Composable
fun PixelSyncAnimation(darkColor: Color, modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "SyncRotate")
    val frameIndex by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = { it }),
            repeatMode = RepeatMode.Restart
        ),
        label = "Frame"
    )

    // Rotating mini disc
    val f0 = """
. . X X X X . .
. X . . . . X .
X . . X X . . X
X . X X X X . X
X . X X X X . X
X . . X X . . X
. X . . . . X .
. . X X X X . .
"""
    val f1 = """
. . X X X X . .
. X . . X . X .
X . . X X . . X
X . X X X X . X
X . X X X X . X
X . . X X . . X
. X . X . . X .
. . X X X X . .
"""
    val f2 = """
. . X X X X . .
. X . . . . X .
X . . X X . . X
X X X X X X X X
X X X X X X X X
X . . X X . . X
. X . . . . X .
. . X X X X . .
"""
    val f3 = """
. . X X X X . .
. X . . X . X .
X . . X X . . X
X . X X X X . X
X . X X X X . X
X . . X X . . X
. X . X . . X .
. . X X X X . .
"""

    val frames = listOf(f0, f1, f2, f3)
    val activeFrame = frames[frameIndex.toInt().coerceIn(0, 3)]

    PixelIcon(design = activeFrame, darkColor = darkColor, modifier = modifier, pixelSizeDp = 4.dp)
}

// Custom 8-bit Block Border drawing block
@Composable
fun RetroBlockBox(
    backlightColor: Color,
    darkColor: Color,
    modifier: Modifier = Modifier,
    borderWidth: Dp = 3.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .background(backlightColor)
            .drawRetroBorder(darkColor, borderWidth)
            .padding(borderWidth + 6.dp)
    ) {
        content()
    }
}

@Composable
fun GeometricCard(
    backlightColor: Color,
    darkColor: Color,
    modifier: Modifier = Modifier,
    shadowOffset: Dp = 3.dp,
    borderWidth: Dp = 2.dp,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier) {
        // Shadow layer
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(start = shadowOffset, top = shadowOffset)
                .background(darkColor)
        )
        // Foreground layer
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = shadowOffset, bottom = shadowOffset)
                .background(backlightColor)
                .border(borderWidth, darkColor)
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            content()
        }
    }
}

// Extension to draw custom thick block border
fun Modifier.drawRetroBorder(color: Color, width: Dp) = this.drawBehind {
    val thickness = width.toPx()
    // Retro block border (outer rim with 1 pixel nested gap)
    drawRect(
        color = color,
        topLeft = Offset.Zero,
        size = this.size,
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = thickness)
    )
}

@Composable
fun RetroTactileButton(
    text: String,
    backlightColor: Color,
    darkColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .background(darkColor) // acts as the button 3D bottom bevel shadow
            .padding(bottom = 4.dp, end = 4.dp) // creates relief
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                RetroSound.playClick()
                onClick()
            }
            .background(backlightColor)
            .border(2.dp, darkColor)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text.uppercase(),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            color = darkColor,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun RetroIconButton(
    design: String,
    backlightColor: Color,
    darkColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .background(darkColor)
            .padding(bottom = 3.dp, end = 3.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null
            ) {
                RetroSound.playClick()
                onClick()
            }
            .background(backlightColor)
            .border(2.dp, darkColor)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        PixelIcon(design = design, darkColor = darkColor, pixelSizeDp = 2.dp)
    }
}

// This draws the borderless full screen retro display with no physical casing or side white border
@Composable
fun NokiaBezelCasing(
    backlightColor: String,
    onBacklightToggle: (String) -> Unit,
    onSoundToggle: () -> Unit,
    isSoundOn: Boolean,
    onDriveToggle: () -> Unit,
    isDriveConnected: Boolean,
    content: @Composable () -> Unit
) {
    val themePair = getRetroThemeColors(backlightColor)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(themePair.first) // Phosphor glow fills the entire display! No borders!
            .padding(8.dp)
    ) {
        content()
    }
}
