package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Driver
import com.example.model.Order
import com.example.ui.theme.*

@Composable
fun TactileRadarMap(
    drivers: List<Driver>,
    orders: List<Order>,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "RadarSweep")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RadarRotation"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "TargetPulse"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .background(CyberBlack, RoundedCornerShape(16.dp))
            .border(1.dp, NeonGreenPrimary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = minOf(size.width, size.height) * 0.45f

            // Concentric radar circles
            for (i in 1..4) {
                val radius = maxRadius * (i / 4f)
                drawCircle(
                    color = NeonGreenPrimary.copy(alpha = 0.15f * i),
                    radius = radius,
                    center = center,
                    style = Stroke(
                        width = 1.5f,
                        pathEffect = if (i % 2 == 1) PathEffect.dashPathEffect(floatArrayOf(10f, 10f)) else null
                    )
                )
            }

            // Crosshair lines
            drawLine(
                color = NeonGreenPrimary.copy(alpha = 0.25f),
                start = Offset(center.x - maxRadius, center.y),
                end = Offset(center.x + maxRadius, center.y),
                strokeWidth = 1f
            )
            drawLine(
                color = NeonGreenPrimary.copy(alpha = 0.25f),
                start = Offset(center.x, center.y - maxRadius),
                end = Offset(center.x, center.y + maxRadius),
                strokeWidth = 1f
            )

            // Radar sweep line
            rotate(sweepAngle, pivot = center) {
                drawLine(
                    color = NeonGreenPrimary.copy(alpha = 0.8f),
                    start = center,
                    end = Offset(center.x, center.y - maxRadius),
                    strokeWidth = 2.5f
                )
            }

            // Base Hub Center
            drawCircle(
                color = NeonGreenPrimary,
                radius = 8f,
                center = center
            )
            drawCircle(
                color = NeonGreenPrimary.copy(alpha = 0.3f),
                radius = 16f * pulseScale,
                center = center,
                style = Stroke(width = 2f)
            )

            // Simulated driver positions relative to center
            drivers.forEachIndexed { index, driver ->
                val angleRad = (index * 120 + 30) * (Math.PI / 180.0)
                val dist = maxRadius * 0.65f
                val driverPos = Offset(
                    (center.x + Math.cos(angleRad) * dist).toFloat(),
                    (center.y + Math.sin(angleRad) * dist).toFloat()
                )

                // Driver point (Cyan)
                drawCircle(
                    color = CyberCyan,
                    radius = 7f,
                    center = driverPos
                )
                drawCircle(
                    color = CyberCyan.copy(alpha = 0.35f),
                    radius = 14f,
                    center = driverPos,
                    style = Stroke(width = 1.5f)
                )
            }

            // Simulated destination delivery point (Amber)
            val destPos = Offset(
                center.x + maxRadius * 0.5f,
                center.y - maxRadius * 0.45f
            )
            drawCircle(
                color = CyberAmber,
                radius = 7f,
                center = destPos
            )
            drawCircle(
                color = CyberAmber.copy(alpha = 0.4f),
                radius = 15f * pulseScale,
                center = destPos,
                style = Stroke(width = 1.5f)
            )
        }

        // Overlay status badges
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = CyberSurface.copy(alpha = 0.9f),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, NeonGreenPrimary.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = "Radar",
                        tint = NeonGreenPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "RADAR GPS EN VIVO",
                        color = NeonGreenPrimary,
                        fontSize = 11.sp,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                }
            }

            Surface(
                color = CyberSurface.copy(alpha = 0.9f),
                shape = RoundedCornerShape(8.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, CyberCyan.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "${drivers.size} Repartidores Activos",
                    color = CyberCyan,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Legend at bottom
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(color = NeonGreenPrimary, label = "Hub Matriz")
            LegendItem(color = CyberCyan, label = "Motorizados")
            LegendItem(color = CyberAmber, label = "Destinos Orden")
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, RoundedCornerShape(4.dp))
        )
        Text(text = label, color = TextSecondary, fontSize = 10.sp)
    }
}
