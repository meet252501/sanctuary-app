package com.aistudio.sanctuary.lkmzpq.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import androidx.core.content.FileProvider
import com.aistudio.sanctuary.lkmzpq.database.AffirmationEntity
import java.io.File
import java.io.FileOutputStream

object ImageShareHelper {

    fun shareAffirmationAsImage(context: Context, affirmation: AffirmationEntity) {
        val bitmap = createAffirmationBitmap(affirmation)
        
        try {
            val cachePath = File(context.cacheDir, "images")
            cachePath.mkdirs() // don't forget to make the directory
            val file = File(cachePath, "shared_affirmation.png")
            val stream = FileOutputStream(file)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.close()

            val uri: Uri = FileProvider.getUriForFile(
                context,
                context.packageName + ".fileprovider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "${affirmation.text}\n\n- Sent from Sanctuary App")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share Affirmation"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun createAffirmationBitmap(affirmation: AffirmationEntity): Bitmap {
        val width = 1080
        val height = 1080
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw background gradient
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                Color.parseColor("#1A1A24"), Color.parseColor("#2C2C3E"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Draw border
        val borderPaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = 20f
            color = Color.parseColor("#E6D5B8")
            alpha = 100
        }
        canvas.drawRect(40f, 40f, width - 40f, height - 40f, borderPaint)

        // Draw text
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FAFAF0")
            textSize = 80f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }

        val text = "\"${affirmation.text}\""
        
        // Break text into lines if it's too long
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var currentLine = ""
        
        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            val rect = Rect()
            textPaint.getTextBounds(testLine, 0, testLine.length, rect)
            if (rect.width() > width - 200) {
                lines.add(currentLine)
                currentLine = word
            } else {
                currentLine = testLine
            }
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine)
        }

        val lineHeight = textPaint.descent() - textPaint.ascent()
        val totalTextHeight = lines.size * lineHeight
        var startY = (height - totalTextHeight) / 2 - textPaint.ascent()

        for (line in lines) {
            canvas.drawText(line, width / 2f, startY, textPaint)
            startY += lineHeight
        }

        // Draw branding / category at bottom
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E6D5B8")
            textSize = 40f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.2f
        }
        canvas.drawText("SANCTUARY • ${affirmation.category.uppercase()}", width / 2f, height - 120f, brandPaint)

        return bitmap
    }
}
