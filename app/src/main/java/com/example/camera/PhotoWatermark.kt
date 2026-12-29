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
    FILM("Bingkai Film", "Film Frame"),
    POLAROID("Polaroid", "Polaroid"),
    RED_FILM("Film Merah", "Red Film"),
    MINIMAL("Minimal", "Minimal"),
    CLOCK("Jam & Tanggal", "Time & Date"),
    GLASS("Liquid Glass", "Liquid Glass")
}

object PhotoWatermark {
    /** Mengembalikan bitmap baru ber-watermark. Sumber tidak diubah. Null bila mati atau memori kurang. */
    fun render(source: Bitmap, style: WatermarkStyle): Bitmap? {
        if (style == WatermarkStyle.OFF) return null
        return try {
            val w = source.width
            val h = source.height
            val unit = minOf(w, h) / 100f
            val border = when (style) {
                WatermarkStyle.FILM -> (unit * 3f).toInt()
                WatermarkStyle.POLAROID, WatermarkStyle.RED_FILM -> (unit * 5f).toInt()
                else -> 0
            }
            val footer = when (style) {
                WatermarkStyle.WHITE_BAR, WatermarkStyle.FILM, WatermarkStyle.RED_FILM,
                WatermarkStyle.MINIMAL -> (unit * 11f).toInt()
                WatermarkStyle.POLAROID -> (unit * 18f).toInt()
                else -> 0
            }
            val out = Bitmap.createBitmap(w + border * 2, h + border + footer, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(out)
            canvas.drawColor(
                when (style) {
                    WatermarkStyle.FILM -> Color.BLACK
                    WatermarkStyle.RED_FILM -> Color.rgb(176, 24, 32)
                    else -> Color.WHITE
                }
            )
            canvas.drawBitmap(source, border.toFloat(), border.toFloat(), null)

            val device = Build.MODEL.orEmpty()
            val date = SimpleDateFormat("yyyy.MM.dd HH:mm", Locale.US).format(Date())
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.DEFAULT_BOLD
                textSize = unit * 3.6f
                color = when (style) {
                    WatermarkStyle.WHITE_BAR, WatermarkStyle.POLAROID, WatermarkStyle.MINIMAL -> Color.BLACK
                    WatermarkStyle.FILM -> Color.rgb(255, 200, 60)
                    else -> Color.WHITE
                }
                if (footer == 0) setShadowLayer(unit * 0.6f, 0f, 0f, Color.argb(160, 0, 0, 0))
            }
            val margin = unit * 4f
            val baseline = if (footer > 0) h + border + footer * 0.62f else h - margin
            if (style == WatermarkStyle.MINIMAL) {
                paint.textAlign = Paint.Align.CENTER
                val top = (h + border).toFloat()
                canvas.drawText(device.uppercase(Locale.US), out.width / 2f, top + footer * 0.45f, paint)
                val line = Paint().apply { color = Color.rgb(215, 30, 40) }
                canvas.drawRect(out.width / 2f - unit * 6f, top + footer * 0.55f, out.width / 2f + unit * 6f, top + footer * 0.6f, line)
                paint.textSize = unit * 2.6f
                canvas.drawText(date, out.width / 2f, top + footer * 0.86f, paint)
            } else if (style == WatermarkStyle.CLOCK) {
                val now = Date()
                paint.textSize = unit * 10f
                canvas.drawText(SimpleDateFormat("HH:mm", Locale.US).format(now), margin, h - margin - unit * 5f, paint)
                paint.textSize = unit * 3.2f
                canvas.drawText(SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID")).format(now), margin, h - margin, paint)
            } else if (style == WatermarkStyle.GLASS) {
                val box = android.graphics.RectF(margin, h - margin - unit * 11f, margin + unit * 52f, h - margin)
                val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(90, 0, 0, 0) }
                canvas.drawRoundRect(box, unit * 5.5f, unit * 5.5f, fill)
                fill.style = Paint.Style.STROKE
                fill.strokeWidth = unit * 0.35f
                fill.color = Color.argb(150, 255, 255, 255)
                canvas.drawRoundRect(box, unit * 5.5f, unit * 5.5f, fill)
                canvas.drawText(device, box.left + unit * 5f, box.top + unit * 5f, paint)
                paint.textSize = unit * 2.6f
                canvas.drawText(date, box.left + unit * 5f, box.top + unit * 8.8f, paint)
            } else if (style == WatermarkStyle.CENTER) {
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
