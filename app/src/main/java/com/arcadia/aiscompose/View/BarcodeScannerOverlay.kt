package com.arcadia.aiscompose.View

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun BarcodeScannerOverlay(
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
    ) {
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            val centerY = size.height / 2

            // Garis merah di tengah
            drawLine(
                color = Color.Red,
                start = Offset(0f, centerY),
                end = Offset(size.width, centerY),
                strokeWidth = 3.dp.toPx()
            )

            // Garis panduan tambahan
            val cornerLength = 25.dp.toPx()
            val stroke = 4.dp.toPx()

            val left = size.width * 0.1f
            val right = size.width * 0.9f
            val top = size.height * 0.25f
            val bottom = size.height * 0.75f

            // Corner kiri atas
            drawLine(Color.Green, Offset(left, top),
                Offset(left + cornerLength, top), stroke)
            drawLine(Color.Green, Offset(left, top),
                Offset(left, top + cornerLength), stroke)

            // Corner kanan atas
            drawLine(Color.Green, Offset(right, top),
                Offset(right - cornerLength, top), stroke)
            drawLine(Color.Green, Offset(right, top),
                Offset(right, top + cornerLength), stroke)

            // Corner kiri bawah
            drawLine(Color.Green, Offset(left, bottom),
                Offset(left + cornerLength, bottom), stroke)
            drawLine(Color.Green, Offset(left, bottom),
                Offset(left, bottom - cornerLength), stroke)

            // Corner kanan bawah
            drawLine(Color.Green, Offset(right, bottom),
                Offset(right - cornerLength, bottom), stroke)
            drawLine(Color.Green, Offset(right, bottom),
                Offset(right, bottom - cornerLength), stroke)
        }
    }
}
