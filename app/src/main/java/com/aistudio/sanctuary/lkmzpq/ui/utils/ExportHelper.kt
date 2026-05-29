package com.aistudio.sanctuary.lkmzpq.ui.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.aistudio.sanctuary.lkmzpq.database.AffirmationEntity
import com.aistudio.sanctuary.lkmzpq.database.MoodLogEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

object ExportHelper {
    fun exportData(context: Context, favorites: List<AffirmationEntity>, journalEntries: List<MoodLogEntity>) {
        try {
            val cachePath = File(context.cacheDir, "exports")
            cachePath.mkdirs()
            
            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val fileName = "sanctuary_export_$timestamp.txt"
            val file = File(cachePath, fileName)
            
            val stream = FileOutputStream(file)
            stream.writer().use { writer ->
                writer.write("=== Sanctuary Data Export ===\n\n")
                writer.write("Generated on: ${SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date())}\n\n")
                
                writer.write("--- FAVORITE AFFIRMATIONS ---\n")
                if (favorites.isEmpty()) {
                    writer.write("No favorites saved yet.\n")
                } else {
                    favorites.forEach {
                        writer.write("[${it.category.uppercase()}] ${it.text}\n")
                    }
                }
                writer.write("\n")
                
                writer.write("--- GRATITUDE JOURNAL ---\n")
                if (journalEntries.isEmpty()) {
                    writer.write("No journal entries yet.\n")
                } else {
                    val df = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    journalEntries.forEach {
                        val dateStr = df.format(Date(it.timestamp))
                        writer.write("$dateStr: ${it.journalEntry}\n")
                    }
                }
            }
            
            val contentUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            
            if (contentUri != null) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                    putExtra(Intent.EXTRA_SUBJECT, "Sanctuary Data Export")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Export Sanctuary Data..."))
            }
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
