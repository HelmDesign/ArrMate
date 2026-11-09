package com.example.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Formatters {
    fun formatBytes(bytes: Long?): String {
        if (bytes == null || bytes <= 0L) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB", "PB")
        var size = bytes.toDouble()
        var unitIndex = 0
        while (size >= 1024 && unitIndex < units.size - 1) {
            size /= 1024
            unitIndex++
        }
        return String.format(Locale.US, "%.1f %s", size, units[unitIndex])
    }

    fun formatDoubleBytes(bytes: Double?): String {
        return formatBytes(bytes?.toLong() ?: 0L)
    }

    fun formatDate(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "TBA"
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            // Strip any fractional seconds and Z
            val cleaned = isoDate.split(".")[0].replace("Z", "")
            val parsed = inputFormat.parse(cleaned) ?: return isoDate.take(10)
            val outputFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
            outputFormat.format(parsed)
        } catch (_: Exception) {
            try {
                // If it's simply YYYY-MM-DD
                val simpleInput = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val parsed = simpleInput.parse(isoDate.take(10)) ?: return isoDate.take(10)
                SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(parsed)
            } catch (_: Exception) {
                isoDate.take(10)
            }
        }
    }

    fun formatTimeLeft(timeleft: String?): String {
        if (timeleft.isNullOrBlank()) return ""
        // Common format in Sonarr/Radarr: "00:15:30" or "1.04:12:00"
        return timeleft.trim()
    }
}
