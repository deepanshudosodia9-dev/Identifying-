package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

data class SampleItem(
    val id: String,
    val name: String,
    val category: String,
    val iconName: String,
    val hint: String,
    val colorPrimary: Color,
    val colorSecondary: Color
)

object SamplePresets {
    val items = listOf(
        SampleItem(
            id = "camera",
            name = "Vintage Camera",
            category = "Photography",
            iconName = "Camera",
            hint = "camera",
            colorPrimary = Color(0xFF6366F1),
            colorSecondary = Color(0xFF818CF8)
        ),
        SampleItem(
            id = "mug",
            name = "Ceramic Mug",
            category = "Kitchenware",
            iconName = "Coffee",
            hint = "mug",
            colorPrimary = Color(0xFFF59E0B),
            colorSecondary = Color(0xFFFBBF24)
        ),
        SampleItem(
            id = "plant",
            name = "Succulent Echeveria",
            category = "Plants",
            iconName = "LocalFlorist",
            hint = "plant",
            colorPrimary = Color(0xFF10B981),
            colorSecondary = Color(0xFF34D399)
        ),
        SampleItem(
            id = "keyboard",
            name = "Mechanical Keyboard",
            category = "Tech Gear",
            iconName = "Keyboard",
            hint = "keyboard",
            colorPrimary = Color(0xFFEC4899),
            colorSecondary = Color(0xFFF472B6)
        ),
        SampleItem(
            id = "watch",
            name = "Diver's Watch",
            category = "Accessories",
            iconName = "Watch",
            hint = "watch",
            colorPrimary = Color(0xFF0EA5E9),
            colorSecondary = Color(0xFF38BDF8)
        ),
        SampleItem(
            id = "tool",
            name = "Pocket Multi-Tool",
            category = "Tools",
            iconName = "Build",
            hint = "tool",
            colorPrimary = Color(0xFF8B5CF6),
            colorSecondary = Color(0xFFA78BFA)
        )
    )

    /**
     * Generates a styled high-resolution test bitmap for the preset.
     */
    fun createPresetBitmap(sample: SampleItem): Bitmap {
        val width = 600
        val height = 600
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background gradient simulation
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = sample.colorPrimary.toArgb()
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)

        // Inner card box
        paint.color = sample.colorSecondary.toArgb()
        val innerRect = RectF(60f, 60f, 540f, 540f)
        canvas.drawRoundRect(innerRect, 48f, 48f, paint)

        // Center visual shape / object representation
        paint.color = android.graphics.Color.WHITE
        when (sample.hint) {
            "camera" -> {
                // Camera body
                canvas.drawRoundRect(RectF(150f, 220f, 450f, 440f), 32f, 32f, paint)
                // Viewfinder top
                canvas.drawRoundRect(RectF(240f, 170f, 360f, 220f), 16f, 16f, paint)
                // Lens circle
                paint.color = sample.colorPrimary.toArgb()
                canvas.drawCircle(300f, 330f, 75f, paint)
                paint.color = android.graphics.Color.WHITE
                canvas.drawCircle(300f, 330f, 50f, paint)
            }
            "mug" -> {
                // Mug body
                canvas.drawRoundRect(RectF(190f, 200f, 390f, 460f), 24f, 24f, paint)
                // Mug handle
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 36f
                canvas.drawArc(RectF(340f, 240f, 470f, 420f), -90f, 180f, false, paint)
                paint.style = Paint.Style.FILL
                // Steam ripples
                paint.color = sample.colorPrimary.toArgb()
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 10f
                canvas.drawLine(240f, 170f, 240f, 130f, paint)
                canvas.drawLine(290f, 180f, 290f, 120f, paint)
                canvas.drawLine(340f, 170f, 340f, 130f, paint)
            }
            "plant" -> {
                // Pot
                canvas.drawRoundRect(RectF(210f, 340f, 390f, 480f), 20f, 20f, paint)
                // Succulent leaves
                paint.color = android.graphics.Color.WHITE
                canvas.drawCircle(300f, 270f, 65f, paint)
                canvas.drawCircle(240f, 280f, 45f, paint)
                canvas.drawCircle(360f, 280f, 45f, paint)
                canvas.drawCircle(300f, 210f, 45f, paint)
            }
            "keyboard" -> {
                // Keyboard outline
                canvas.drawRoundRect(RectF(120f, 220f, 480f, 420f), 24f, 24f, paint)
                // Keys grid representation
                paint.color = sample.colorPrimary.toArgb()
                for (row in 0..2) {
                    for (col in 0..4) {
                        val left = 150f + col * 64f
                        val top = 250f + row * 50f
                        canvas.drawRoundRect(RectF(left, top, left + 52f, top + 40f), 8f, 8f, paint)
                    }
                }
            }
            "watch" -> {
                // Watch straps
                canvas.drawRoundRect(RectF(250f, 100f, 350f, 500f), 16f, 16f, paint)
                // Watch case
                paint.color = sample.colorPrimary.toArgb()
                canvas.drawCircle(300f, 300f, 110f, paint)
                paint.color = android.graphics.Color.WHITE
                canvas.drawCircle(300f, 300f, 90f, paint)
                // Watch hands
                paint.color = sample.colorPrimary.toArgb()
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 12f
                canvas.drawLine(300f, 300f, 300f, 240f, paint)
                canvas.drawLine(300f, 300f, 350f, 300f, paint)
            }
            else -> {
                // Multi-tool shape
                canvas.drawRoundRect(RectF(230f, 150f, 370f, 450f), 32f, 32f, paint)
                paint.color = sample.colorPrimary.toArgb()
                canvas.drawCircle(300f, 200f, 24f, paint)
                canvas.drawCircle(300f, 400f, 24f, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 14f
                canvas.drawLine(300f, 200f, 300f, 400f, paint)
            }
        }

        // Draw title text at bottom of card
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 34f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText(sample.name, 300f, 510f, textPaint)

        return bitmap
    }
}
