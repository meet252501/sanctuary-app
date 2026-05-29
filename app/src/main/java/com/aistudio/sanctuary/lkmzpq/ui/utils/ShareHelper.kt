package com.aistudio.sanctuary.lkmzpq.ui.utils

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import kotlin.math.ceil

enum class ShareTheme {
    HOME,
    FAVORITE,
    VISION_BOARD
}

object ShareHelper {
    
    // Legacy single affirmation wrapper
    fun shareAffirmationAsImage(context: Context, quote: String, author: String = "Sanctuary App") {
        shareAffirmations(context, listOf(quote), ShareTheme.HOME, author)
    }

    fun shareAffirmations(context: Context, quotes: List<String>, theme: ShareTheme, title: String = "Sanctuary App") {
        if (quotes.isEmpty()) return

        // 1080x1080 for single, but if it's a vision board we might want a taller canvas if many quotes
        val isCollage = theme == ShareTheme.VISION_BOARD && quotes.size > 1
        
        val width = 1080
        val numRows = if (isCollage) ceil(quotes.size / 2.0).toInt() else 1
        val height = if (isCollage) 400 + (numRows * 540) else 1080 // Taller if collage
        
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        drawBackground(canvas, width, height, theme)
        
        if (isCollage) {
            drawCollage(canvas, width, height, quotes, theme, title)
        } else {
            drawSingleQuote(canvas, width, height, quotes.first(), theme, title)
        }

        // Save bitmap to cache
        try {
            val cachePath = File(context.cacheDir, "images")
            cachePath.mkdirs()
            val fileName = "share_${theme.name.lowercase()}.png"
            val stream = FileOutputStream("$cachePath/$fileName")
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.close()

            // Get URI and share
            val newFile = File(cachePath, fileName)
            val contentUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", newFile)

            if (contentUri != null) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Sanctuary..."))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun drawBackground(canvas: Canvas, width: Int, height: Int, theme: ShareTheme) {
        val bgPaint = Paint()
        val gradient = when (theme) {
            ShareTheme.HOME -> LinearGradient(0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#1A1A2E"), Color.parseColor("#16213E")), null, Shader.TileMode.CLAMP)
            ShareTheme.FAVORITE -> LinearGradient(0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#FFECEF"), Color.parseColor("#FFD1D8")), null, Shader.TileMode.CLAMP)
            ShareTheme.VISION_BOARD -> LinearGradient(0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#0F172A"), Color.parseColor("#1E293B")), null, Shader.TileMode.CLAMP)
        }
        bgPaint.shader = gradient
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        if (theme == ShareTheme.HOME || theme == ShareTheme.FAVORITE) {
            val borderPaint = Paint().apply {
                color = if (theme == ShareTheme.HOME) Color.parseColor("#D4AF37") else Color.parseColor("#FFFFFF")
                style = Paint.Style.STROKE
                strokeWidth = 20f
            }
            val borderPadding = 40f
            canvas.drawRoundRect(
                borderPadding, borderPadding,
                width - borderPadding, height - borderPadding,
                60f, 60f, borderPaint
            )
        }
    }

    private fun drawSingleQuote(canvas: Canvas, width: Int, height: Int, quote: String, theme: ShareTheme, author: String) {
        val textColor = if (theme == ShareTheme.FAVORITE) Color.parseColor("#881337") else Color.parseColor("#FBF9F4")
        val authorColor = if (theme == ShareTheme.HOME) Color.parseColor("#D4AF37") else textColor

        val textPaint = TextPaint().apply {
            isAntiAlias = true
            color = textColor
            textSize = 80f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }

        val authorPaint = TextPaint().apply {
            isAntiAlias = true
            color = authorColor
            textSize = 45f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val textWidth = width - 200
        val staticLayout = StaticLayout.Builder.obtain("\"$quote\"", 0, quote.length + 2, textPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(1.2f, 1.2f)
            .setIncludePad(false)
            .build()

        val textHeight = staticLayout.height
        val startY = (height - textHeight) / 2f - 40f

        canvas.save()
        canvas.translate(width / 2f, startY)
        staticLayout.draw(canvas)
        canvas.restore()

        canvas.drawText("— $author —", width / 2f, startY + textHeight + 120f, authorPaint)
    }

    private fun drawCollage(canvas: Canvas, width: Int, height: Int, quotes: List<String>, theme: ShareTheme, title: String) {
        // Title at the top
        val titlePaint = TextPaint().apply {
            isAntiAlias = true
            color = Color.parseColor("#D4AF37")
            textSize = 60f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("— $title —", width / 2f, 150f, titlePaint)

        // Draw grid
        val cols = 2
        val padding = 40f
        val cardWidth = (width - (padding * 3)) / cols
        val cardHeight = 460f

        val cardColors = listOf(
            Color.parseColor("#1A1033"), Color.parseColor("#0D2137"),
            Color.parseColor("#0D2E1F"), Color.parseColor("#2B1410")
        )

        val textPaint = TextPaint().apply {
            isAntiAlias = true
            color = Color.parseColor("#E2E8F0")
            textSize = 45f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }

        quotes.forEachIndexed { index, quote ->
            val col = index % cols
            val row = index / cols
            val left = padding + col * (cardWidth + padding)
            val top = 250f + row * (cardHeight + padding)

            // Draw Card
            val cardPaint = Paint().apply {
                color = cardColors[index % cardColors.size]
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(left, top, left + cardWidth, top + cardHeight, 40f, 40f, cardPaint)

            // Draw Card Border
            val cardBorderPaint = Paint().apply {
                color = Color.parseColor("#334155")
                style = Paint.Style.STROKE
                strokeWidth = 4f
            }
            canvas.drawRoundRect(left, top, left + cardWidth, top + cardHeight, 40f, 40f, cardBorderPaint)

            // Draw Text
            val staticLayout = StaticLayout.Builder.obtain(quote, 0, quote.length, textPaint, (cardWidth - 60).toInt())
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(1.1f, 1.1f)
                .setMaxLines(6)
                .build()

            val textY = top + (cardHeight - staticLayout.height) / 2f
            canvas.save()
            canvas.translate(left + cardWidth / 2f, textY)
            staticLayout.draw(canvas)
            canvas.restore()
        }
    }
}
