package com.parkrunner.app.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.parkrunner.app.data.MedalType
import com.parkrunner.app.data.Park
import com.parkrunner.app.ui.theme.AmberAccent
import com.parkrunner.app.ui.theme.AmberSoftBg
import com.parkrunner.app.ui.theme.ForestOnPrimaryContainer
import com.parkrunner.app.ui.theme.ForestPrimary
import com.parkrunner.app.ui.theme.ForestPrimaryContainer
import com.parkrunner.app.ui.theme.LightOutlineVariant
import com.parkrunner.app.ui.theme.LightSurfaceLowest
import com.parkrunner.app.ui.theme.LightSurfaceVariant
import com.parkrunner.app.ui.theme.MapFog
import com.parkrunner.app.ui.theme.MapFogStroke
import com.parkrunner.app.ui.theme.MapParkDeep
import com.parkrunner.app.ui.theme.MapParkLight
import com.parkrunner.app.ui.theme.MapRoad
import com.parkrunner.app.ui.theme.MapWater
import com.parkrunner.app.ui.theme.SuccessGreen
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun InteractiveParkMapCanvas(
    parks: List<Park>,
    onParkClick: (Park) -> Unit,
    onRecenterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "gps_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 2.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f)),
        color = Color(0xFFEFF3F1)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val mapW = constraints.maxWidth.toFloat()
            val mapH = constraints.maxHeight.toFloat()

            // Base vector topographic map
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Subtle background grid
                drawRect(color = Color(0xFFEDF2F0))

                // River flowing through Cedar District
                val riverPath = Path().apply {
                    moveTo(0f, h * 0.22f)
                    cubicTo(w * 0.32f, h * 0.14f, w * 0.56f, h * 0.56f, w, h * 0.44f)
                }
                drawPath(riverPath, color = MapWater, style = Stroke(width = 26f, cap = StrokeCap.Round))

                // Discovered Park zones
                drawRoundRect(
                    color = MapParkDeep,
                    topLeft = Offset(w * 0.14f, h * 0.28f),
                    size = Size(w * 0.28f, h * 0.24f),
                    cornerRadius = CornerRadius(32f, 32f)
                )
                drawRoundRect(
                    color = MapParkLight,
                    topLeft = Offset(w * 0.54f, h * 0.12f),
                    size = Size(w * 0.28f, h * 0.24f),
                    cornerRadius = CornerRadius(36f, 36f)
                )
                drawRoundRect(
                    color = MapParkDeep.copy(alpha = 0.85f),
                    topLeft = Offset(w * 0.10f, h * 0.60f),
                    size = Size(w * 0.24f, h * 0.26f),
                    cornerRadius = CornerRadius(28f, 28f)
                )
                drawRoundRect(
                    color = MapParkLight,
                    topLeft = Offset(w * 0.36f, h * 0.68f),
                    size = Size(w * 0.26f, h * 0.22f),
                    cornerRadius = CornerRadius(28f, 28f)
                )

                // Streets
                drawLine(MapRoad, Offset(0f, h * 0.52f), Offset(w, h * 0.50f), strokeWidth = 10f)
                drawLine(MapRoad, Offset(w * 0.46f, 0f), Offset(w * 0.44f, h), strokeWidth = 10f)
                drawLine(MapRoad.copy(alpha = 0.85f), Offset(w * 0.08f, 0f), Offset(w * 0.26f, h), strokeWidth = 6f)
                drawLine(MapRoad.copy(alpha = 0.85f), Offset(0f, h * 0.82f), Offset(w, h * 0.78f), strokeWidth = 6f)

                // Dashed running trail loops inside Cedar Ridge & Meadow Park
                val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                drawOval(
                    color = ForestPrimary.copy(alpha = 0.45f),
                    topLeft = Offset(w * 0.18f, h * 0.33f),
                    size = Size(w * 0.20f, h * 0.14f),
                    style = Stroke(width = 3.5f, pathEffect = dash)
                )
                drawOval(
                    color = AmberAccent.copy(alpha = 0.65f),
                    topLeft = Offset(w * 0.58f, h * 0.16f),
                    size = Size(w * 0.20f, h * 0.15f),
                    style = Stroke(width = 3.5f, pathEffect = dash)
                )

                // Fog-of-war cloud overlay around undiscovered parks
                parks.filter { !it.isDiscovered }.forEach { park ->
                    val cx = w * park.mapX
                    val cy = h * park.mapY
                    drawCircle(
                        color = MapFog.copy(alpha = 0.92f),
                        radius = w * 0.145f,
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        color = MapFog.copy(alpha = 0.90f),
                        radius = w * 0.11f,
                        center = Offset(cx - w * 0.06f, cy + h * 0.04f)
                    )
                    drawCircle(
                        color = MapFog.copy(alpha = 0.90f),
                        radius = w * 0.10f,
                        center = Offset(cx + w * 0.06f, cy - h * 0.04f)
                    )
                    drawCircle(
                        color = MapFogStroke.copy(alpha = 0.55f),
                        radius = w * 0.145f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2.5f, pathEffect = dash)
                    )
                }

                // User pulsing GPS marker at Cedar District center
                val userCenter = Offset(w * 0.45f, h * 0.51f)
                drawCircle(
                    color = ForestPrimary.copy(alpha = pulseAlpha),
                    radius = 18f * pulseScale,
                    center = userCenter
                )
                drawCircle(color = Color.White, radius = 14f, center = userCenter)
                drawCircle(color = ForestPrimary, radius = 9f, center = userCenter)
            }

            // Interactive park pins
            parks.forEach { park ->
                val pinSizePx = with(androidx.compose.ui.platform.LocalDensity.current) { 36.dp.toPx() }
                val offsetX = (mapW * park.mapX - pinSizePx / 2f).roundToInt()
                val offsetY = (mapH * park.mapY - pinSizePx / 2f).roundToInt()

                val pinBg = when {
                    !park.isDiscovered -> Color(0xFF5A656B)
                    park.medal == MedalType.GOLD -> AmberAccent
                    park.isVisited -> SuccessGreen
                    else -> ForestPrimary
                }

                Box(
                    modifier = Modifier
                        .offset { IntOffset(offsetX, offsetY) }
                        .clickable { onParkClick(park) },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = pinBg,
                        border = BorderStroke(2.dp, Color.White),
                        shadowElevation = 4.dp,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            when {
                                !park.isDiscovered -> Text(
                                    "?",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                park.medal == MedalType.GOLD -> Icon(
                                    Icons.Filled.EmojiEvents,
                                    contentDescription = park.name,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                else -> Icon(
                                    Icons.Filled.Park,
                                    contentDescription = park.name,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Recenter button
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .size(38.dp)
                    .clickable { onRecenterClick() },
                shape = CircleShape,
                color = LightSurfaceLowest,
                shadowElevation = 3.dp,
                border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.6f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = "Recenter GPS",
                        tint = ForestPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Map Legend pill (bottom-left)
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                shape = RoundedCornerShape(999.dp),
                color = LightSurfaceLowest.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(SuccessGreen, "Visited")
                    Spacer(Modifier.width(8.dp))
                    LegendDot(Color(0xFF5A656B), "Unvisited")
                    Spacer(Modifier.width(8.dp))
                    LegendDot(AmberAccent, "Award")
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            color = ForestPrimary
        )
    }
}

@Composable
fun FogLockedParkBanner(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(172.dp),
        shape = RoundedCornerShape(16.dp),
        color = MapFog,
        border = BorderStroke(1.dp, MapFogStroke.copy(alpha = 0.35f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(color = Color.White.copy(alpha = 0.35f), radius = w * 0.25f, center = Offset(w * 0.2f, h * 0.3f))
                drawCircle(color = Color.White.copy(alpha = 0.3f), radius = w * 0.28f, center = Offset(w * 0.8f, h * 0.7f))
                drawCircle(
                    color = MapFogStroke.copy(alpha = 0.4f),
                    radius = 96f,
                    center = Offset(w / 2f, h / 2f),
                    style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = CircleShape,
                    color = ForestPrimary.copy(alpha = 0.9f),
                    border = BorderStroke(3.dp, Color.White),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = "Locked park",
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = LightSurfaceLowest.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = "FOG-COVERED PARK",
                        style = MaterialTheme.typography.labelSmall,
                        color = ForestPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HexCrestBadge(
    primaryColor: Color,
    secondaryColor: Color,
    icon: ImageVector,
    size: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val outerR = this.size.minDimension * 0.48f
            val innerR = this.size.minDimension * 0.39f

            // Glow halo
            drawCircle(
                color = secondaryColor.copy(alpha = 0.18f),
                radius = outerR * 1.05f,
                center = Offset(cx, cy)
            )

            // Outer hexagon
            val hexPath = Path().apply {
                for (i in 0 until 6) {
                    val angle = (PI / 3.0) * i - (PI / 2.0)
                    val x = cx + outerR * cos(angle).toFloat()
                    val y = cy + outerR * sin(angle).toFloat()
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
                close()
            }
            drawPath(
                path = hexPath,
                brush = Brush.linearGradient(listOf(primaryColor, primaryColor.copy(alpha = 0.85f)))
            )
            drawPath(
                path = hexPath,
                color = secondaryColor,
                style = Stroke(width = 6f)
            )

            // Inner ring
            drawCircle(
                color = secondaryColor.copy(alpha = 0.35f),
                radius = innerR,
                center = Offset(cx, cy),
                style = Stroke(width = 2.5f)
            )
        }
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(size * 0.42f)
        )
    }
}

@Composable
fun ActiveRunRouteProgress(
    progressFraction: Float,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        val w = size.width
        val h = size.height
        val y = h * 0.55f
        val startX = 24f
        val endX = w - 24f
        val span = endX - startX
        val runnerX = startX + span * progressFraction.coerceIn(0f, 1f)

        // Track background
        drawLine(
            color = LightSurfaceVariant,
            start = Offset(startX, y),
            end = Offset(endX, y),
            strokeWidth = 14f,
            cap = StrokeCap.Round
        )

        // Completed track
        drawLine(
            color = ForestPrimary,
            start = Offset(startX, y),
            end = Offset(runnerX, y),
            strokeWidth = 14f,
            cap = StrokeCap.Round
        )

        // Start gate dot
        drawCircle(color = SuccessGreen, radius = 9f, center = Offset(startX, y))

        // Finish gate flag ring
        drawCircle(color = AmberAccent, radius = 12f, center = Offset(endX, y))
        drawCircle(color = Color.White, radius = 5f, center = Offset(endX, y))

        // Runner indicator
        drawCircle(color = AmberAccent.copy(alpha = 0.28f), radius = 22f, center = Offset(runnerX, y))
        drawCircle(color = Color.White, radius = 13f, center = Offset(runnerX, y))
        drawCircle(color = ForestPrimary, radius = 8f, center = Offset(runnerX, y))
    }
}

@Composable
fun WelcomeMapIllustration(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(250.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFEAF0EE),
        border = BorderStroke(1.dp, LightOutlineVariant.copy(alpha = 0.7f))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // River
            val river = Path().apply {
                moveTo(0f, h * 0.26f)
                cubicTo(w * 0.35f, h * 0.14f, w * 0.65f, h * 0.68f, w, h * 0.56f)
            }
            drawPath(river, color = MapWater, style = Stroke(width = 30f, cap = StrokeCap.Round))

            // Revealed parks
            drawRoundRect(
                color = MapParkDeep,
                topLeft = Offset(w * 0.10f, h * 0.38f),
                size = Size(w * 0.32f, h * 0.32f),
                cornerRadius = CornerRadius(32f, 32f)
            )
            drawRoundRect(
                color = MapParkLight,
                topLeft = Offset(w * 0.50f, h * 0.12f),
                size = Size(w * 0.28f, h * 0.28f),
                cornerRadius = CornerRadius(28f, 28f)
            )

            // Trail dash
            val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
            drawLine(
                color = ForestPrimary,
                start = Offset(w * 0.26f, h * 0.54f),
                end = Offset(w * 0.64f, h * 0.28f),
                strokeWidth = 5f,
                pathEffect = dash
            )

            // Fog clouds hiding park 3
            drawCircle(color = MapFog, radius = 64f, center = Offset(w * 0.74f, h * 0.70f))
            drawCircle(color = MapFog, radius = 48f, center = Offset(w * 0.64f, h * 0.76f))
            drawCircle(color = MapFog, radius = 46f, center = Offset(w * 0.84f, h * 0.66f))
            drawCircle(
                color = MapFogStroke.copy(alpha = 0.55f),
                radius = 64f,
                center = Offset(w * 0.74f, h * 0.70f),
                style = Stroke(width = 2.5f, pathEffect = dash)
            )

            // Discovered pin
            drawCircle(color = Color.White, radius = 22f, center = Offset(w * 0.26f, h * 0.54f))
            drawCircle(color = SuccessGreen, radius = 16f, center = Offset(w * 0.26f, h * 0.54f))

            // Amber award pin
            drawCircle(color = Color.White, radius = 22f, center = Offset(w * 0.64f, h * 0.28f))
            drawCircle(color = AmberAccent, radius = 16f, center = Offset(w * 0.64f, h * 0.28f))

            // Locked question pin
            drawCircle(color = Color.White, radius = 22f, center = Offset(w * 0.74f, h * 0.70f))
            drawCircle(color = Color(0xFF5A656B), radius = 16f, center = Offset(w * 0.74f, h * 0.70f))
        }
        Box(modifier = Modifier.fillMaxSize()) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
                shape = RoundedCornerShape(999.dp),
                color = LightSurfaceLowest
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Park, null, tint = SuccessGreen, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Cedar Ridge unlocked", style = MaterialTheme.typography.labelSmall, color = ForestPrimary)
                }
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(14.dp),
                shape = RoundedCornerShape(999.dp),
                color = ForestPrimary
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Lock, null, tint = ForestOnPrimaryContainer, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Hidden park · ???", style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun StateLegendCrownGraphic(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(132.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height / 2f
            drawCircle(color = AmberSoftBg, radius = size.minDimension * 0.49f, center = Offset(cx, cy))
            drawCircle(
                color = AmberAccent,
                radius = size.minDimension * 0.44f,
                center = Offset(cx, cy),
                style = Stroke(width = 6f)
            )
            drawCircle(color = ForestPrimary, radius = size.minDimension * 0.36f, center = Offset(cx, cy))
        }
        Icon(
            imageVector = Icons.Filled.WorkspacePremium,
            contentDescription = "State Legend Emblem",
            tint = AmberSoftBg,
            modifier = Modifier.size(56.dp)
        )
    }
}
