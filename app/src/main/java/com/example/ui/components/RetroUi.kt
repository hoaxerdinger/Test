package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.WeatherType
import com.example.ui.theme.CrystalAbyss
import com.example.ui.theme.CrystalCyan
import com.example.ui.theme.PanelBorderGold
import com.example.ui.theme.PanelBorderLight
import com.example.ui.theme.PanelBorderShadow
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.TextIvory
import com.example.ui.theme.WindowBlueBottom
import com.example.ui.theme.WindowBlueTop
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Classic FF3-inspired blue gradient dialog window with double-pixel borders.
 */
@Composable
fun RetroWindow(
    modifier: Modifier = Modifier,
    title: String? = null,
    borderColor: Color = PanelBorderLight,
    accentColor: Color = PanelBorderGold,
    contentPadding: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(WindowBlueTop, WindowBlueBottom)
                )
            )
            .border(2.dp, borderColor, shape)
            .padding(2.dp)
            .border(1.dp, accentColor.copy(alpha = 0.72f), RoundedCornerShape(4.dp))
    ) {
        // SNES Corner Rivets
        val rivetMod = Modifier
            .padding(4.dp)
            .width(3.dp)
            .height(3.dp)
            .background(accentColor.copy(alpha = 0.85f))
        Box(modifier = rivetMod.align(Alignment.TopStart))
        Box(modifier = rivetMod.align(Alignment.TopEnd))
        Box(modifier = rivetMod.align(Alignment.BottomStart))
        Box(modifier = rivetMod.align(Alignment.BottomEnd))

        Column(modifier = Modifier.padding(contentPadding)) {
            if (!title.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(14.dp)
                            .background(accentColor)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        color = accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            content()
        }
    }
}

@Composable
fun RetroButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = WindowBlueTop,
    borderColor: Color = PanelBorderGold,
    textColor: Color = TextIvory,
    testTagValue: String = ""
) {
    val mod = if (testTagValue.isNotBlank()) modifier.testTag(testTagValue) else modifier
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = mod.heightIn(min = 48.dp),
        shape = RoundedCornerShape(5.dp),
        border = BorderStroke(1.5.dp, if (enabled) borderColor else borderColor.copy(alpha = 0.35f)),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = textColor,
            disabledContainerColor = CrystalAbyss.copy(alpha = 0.6f),
            disabledContentColor = textColor.copy(alpha = 0.4f)
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PixelBar(
    label: String,
    current: Int,
    max: Int,
    barColor: Color,
    modifier: Modifier = Modifier,
    showValues: Boolean = true
) {
    val fraction = if (max > 0) (current.toFloat() / max.toFloat()).coerceIn(0f, 1f) else 0f
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextIvory.copy(alpha = 0.85f)
            )
            if (showValues) {
                Text(
                    text = "$current/$max",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextIvory,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(9.dp)
                .background(PanelBorderShadow, RoundedCornerShape(2.dp))
                .border(1.dp, PanelBorderLight.copy(alpha = 0.65f), RoundedCornerShape(2.dp))
                .padding(1.5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxSize()
                    .background(barColor, RoundedCornerShape(1.dp))
            )
        }
    }
}

@Composable
fun RetroBadge(
    text: String,
    color: Color = CrystalCyan,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ClickableRetroCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    testTagValue: String = "",
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = if (selected) CrystalCyan else PanelBorderGold.copy(alpha = 0.55f)
    val baseMod = if (testTagValue.isNotBlank()) modifier.testTag(testTagValue) else modifier
    RetroWindow(
        modifier = baseMod
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick),
        borderColor = if (selected) CrystalCyan else PanelBorderLight.copy(alpha = 0.7f),
        accentColor = borderColor,
        contentPadding = 10.dp,
        content = content
    )
}

/**
 * Animated dynamic weather particle system overlay for both the World Map and Battle Arena.
 */
@Composable
fun WeatherOverlay(
    weather: WeatherType,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "weather_anim")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "weather_phase"
    )
    val seeds = remember(weather) {
        val rng = Random(weather.ordinal * 997 + 42)
        List(36) {
            Triple(rng.nextFloat(), rng.nextFloat(), 0.5f + rng.nextFloat() * 0.9f)
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        when (weather) {
            WeatherType.CLEAR -> {
                seeds.take(14).forEachIndexed { idx, (sx, sy, speed) ->
                    val x = ((sx + phase * 0.08f * speed) % 1f) * w
                    val y = ((sy + sin((phase * 6.28f + idx).toDouble()).toFloat() * 0.04f + 1f) % 1f) * h
                    val s = 4f * speed
                    drawRect(
                        color = RoyalGold.copy(alpha = 0.34f),
                        topLeft = Offset(x, y),
                        size = androidx.compose.ui.geometry.Size(s, s)
                    )
                }
            }
            WeatherType.RAIN -> {
                drawRect(Color(0x181E3A8A))
                seeds.forEach { (sx, sy, speed) ->
                    val x = ((sx + phase * 0.25f * speed) % 1f) * w
                    val y = ((sy + phase * 1.15f * speed) % 1f) * h
                    drawLine(
                        color = Color(0x887DD3FC),
                        start = Offset(x, y),
                        end = Offset(x - 6f, y + 18f * speed),
                        strokeWidth = 2f
                    )
                }
            }
            WeatherType.THUNDERSTORM -> {
                val flash = (phase > 0.86f && phase < 0.90f) || (phase > 0.92f && phase < 0.94f)
                drawRect(if (flash) Color(0x44E0F2FE) else Color(0x280F172A))
                seeds.forEach { (sx, sy, speed) ->
                    val x = ((sx + phase * 0.45f * speed) % 1f) * w
                    val y = ((sy + phase * 1.45f * speed) % 1f) * h
                    drawLine(
                        color = Color(0xAA93C5FD),
                        start = Offset(x, y),
                        end = Offset(x - 10f, y + 22f * speed),
                        strokeWidth = 2.2f
                    )
                }
            }
            WeatherType.BLIZZARD -> {
                drawRect(Color(0x18BAE6FD))
                seeds.forEachIndexed { idx, (sx, sy, speed) ->
                    val drift = cos((phase * 6.28f + idx).toDouble()).toFloat() * 0.06f
                    val x = ((sx + phase * 0.35f * speed + drift + 1f) % 1f) * w
                    val y = ((sy + phase * 0.7f * speed) % 1f) * h
                    drawRect(
                        color = Color(0xCCFFFFFF),
                        topLeft = Offset(x, y),
                        size = androidx.compose.ui.geometry.Size(4f * speed, 4f * speed)
                    )
                }
            }
            WeatherType.SANDSTORM -> {
                drawRect(Color(0x2292400E))
                seeds.forEachIndexed { idx, (sx, sy, speed) ->
                    val x = ((sx + phase * 1.1f * speed) % 1f) * w
                    val y = ((sy + sin((phase * 6.28f + idx).toDouble()).toFloat() * 0.05f + 1f) % 1f) * h
                    drawRect(
                        color = Color(0x99FBBF24),
                        topLeft = Offset(x, y),
                        size = androidx.compose.ui.geometry.Size(10f * speed, 2.5f)
                    )
                }
            }
            WeatherType.STARFALL -> {
                drawRect(Color(0x22311B92))
                seeds.take(24).forEachIndexed { idx, (sx, sy, speed) ->
                    val x = ((sx - phase * 0.4f * speed + 1f) % 1f) * w
                    val y = ((sy + phase * 0.55f * speed) % 1f) * h
                    val starColor = if (idx % 2 == 0) CrystalCyan else Color(0xFFF472B6)
                    val s = 4f * speed
                    drawRect(
                        color = starColor.copy(alpha = 0.85f),
                        topLeft = Offset(x, y),
                        size = androidx.compose.ui.geometry.Size(s, s)
                    )
                    drawRect(
                        color = starColor.copy(alpha = 0.4f),
                        topLeft = Offset(x + s, y - s),
                        size = androidx.compose.ui.geometry.Size(s, s)
                    )
                }
            }
        }
    }
}
