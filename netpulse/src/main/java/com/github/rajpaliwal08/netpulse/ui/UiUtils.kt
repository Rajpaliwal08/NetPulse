package com.github.rajpaliwal08.netpulse.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Extracts the path segment from a full URL.
 *
 * Example: `"https://api.example.com/users?page=1"` → `"/users"`
 *
 * Returns the raw URL string if parsing fails.
 */
internal fun extractPath(url: String): String = try {
    java.net.URI(url).path.ifEmpty { "/" }
} catch (e: Exception) {
    url
}

/**
 * Formats a Unix timestamp (milliseconds) as a human-readable time string.
 *
 * Output format: `HH:mm:ss` — e.g. `"14:30:45"`.
 */
internal fun formatTime(timestamp: Long): String {
    val format = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return format.format(Date(timestamp))
}