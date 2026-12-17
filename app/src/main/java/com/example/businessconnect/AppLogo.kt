package com.example.businessconnect

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun AppLogo(modifier: Modifier = Modifier, size: Dp = 80.dp) {
    val mintGreen = Color(0xFF34D399)
    val skyBlue = Color(0xFF38BDF8)
    val darkBg = Color(0xFF020617)

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(darkBg)
            .border(
                width = 2.dp,
                brush = Brush.horizontalGradient(listOf(mintGreen, skyBlue)),
                shape = RoundedCornerShape(size * 0.28f)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size * 0.75f)) {
            val w = size.toPx() * 0.75f
            val h = size.toPx() * 0.75f
            val cx = w / 2f
            val cy = h / 2f

            // Left signal arcs (Mint Green)
            drawArc(
                color = mintGreen,
                startAngle = 130f,
                sweepAngle = 100f,
                useCenter = false,
                style = Stroke(width = 3.5f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
            drawArc(
                color = mintGreen.copy(alpha = 0.7f),
                startAngle = 145f,
                sweepAngle = 70f,
                useCenter = false,
                style = Stroke(width = 2.5f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )

            // Right signal arcs (Sky Blue)
            drawArc(
                color = skyBlue,
                startAngle = -50f,
                sweepAngle = 100f,
                useCenter = false,
                style = Stroke(width = 3.5f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
            drawArc(
                color = skyBlue.copy(alpha = 0.7f),
                startAngle = -35f,
                sweepAngle = 70f,
                useCenter = false,
                style = Stroke(width = 2.5f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )

            // Center eye outline
            drawCircle(
                color = skyBlue,
                radius = w * 0.22f,
                center = Offset(cx, cy),
                style = Stroke(width = 3f)
            )
            // Pupil
            drawCircle(
                color = mintGreen,
                radius = w * 0.08f,
                center = Offset(cx, cy)
            )
        }
    }
}
