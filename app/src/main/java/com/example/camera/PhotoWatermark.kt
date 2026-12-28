package com.example.camera

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class WatermarkStyle(val labelId: String, val labelEn: String) {
    OFF("Mati", "Off"),
    CORNER("Pojok", "Corner"),
    CENTER("Tengah", "Center"),
    WHITE_BAR("Bingkai Putih", "White Bar"),
    FILM("Bingkai Film", "Film Frame")
}

object PhotoWatermark {
    /** Mengembalikan bitmap baru ber-watermark. Sumber tidak diubah. Null bila mati atau memori kurang. */
    fun render(source: Bitmap, style: WatermarkStyle): Bitmap? {
        if (style == WatermarkStyle.OFF) return null
        return try {
            val w = source.width
            val h = source.height
            val unit = minOf(w, h) / 100f
            val border = if (style == WatermarkStyle.FILM) (unit * 3f).toInt() else 0
            val footer = when (style) {
                WatermarkStyle.WHITE_BAR, WatermarkStyle.FILM -> (unit * 11f).toInt()
                else -> 0
            }
            val out = Bitmap.createBitmap(w + border * 2, h + border + footer, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            canvas.drawColor(if (style == WatermarkStyle.FILM) Color.BLACK else Color.WHITE)
            canvas.drawBitmap(source, border.toFloat(), border.toFloat(), null)

            val device = Build.MODEL.orEmpty()
            val date = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.US).format(Date())
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.DEFAULT_BOLD
                textSize = unit * 3.6f
                color = when (style) {
                    WatermarkStyle.WHITE_BAR -> Color.BLACK
                    WatermarkStyle.FILM -> Color.rgb(255, 200, 60)
                    else -> Color.WHITE
                }
                if (footer == 0) setShadowLayer(unit * 0.6f, 0f, 0f, Color.argb(160, 0, 0, 0))
            }
            val margin = unit * 4f
            val baseline = if (footer > 0) h + border + footer * 0.62f else h - margin
            if (style == WatermarkStyle.CENTER) {
                paint.textAlign = Paint.Align.CENTER
                canvas.drawText("$device  |  $date", out.width / 2f, baseline, paint)
            } else {
                canvas.drawText(device, margin, baseline, paint)
                paint.textAlign = Paint.Align.RIGHT
                paint.textSize = unit * 3f
                canvas.drawText(date, out.width - margin, baseline, paint)
            }
            out
        } catch (e: OutOfMemoryError) {
            null
        }
    }
}
