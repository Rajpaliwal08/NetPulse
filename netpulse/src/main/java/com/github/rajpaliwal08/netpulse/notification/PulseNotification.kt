package com.github.rajpaliwal08.netpulse.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.github.rajpaliwal08.netpulse.core.CallStorage
import com.github.rajpaliwal08.netpulse.model.NetworkCall
import com.github.rajpaliwal08.netpulse.ui.NetPulseActivity

/**
 * Manages the single persistent notification that summarises captured network calls.
 *
 * A fixed notification ID is used so that each new call updates the existing
 * notification rather than posting a new one, avoiding notification spam.
 */
internal object PulseNotification {

    private const val CHANNEL_ID      = "netpulse_channel"
    private const val CHANNEL_NAME    = "NetPulse Network Inspector"
    private const val NOTIFICATION_ID = 1001

    /**
     * Posts or updates the NetPulse notification to reflect the latest [call].
     *
     * The notification displays the total number of captured requests and
     * a summary of the most recent call. Tapping it opens [NetPulseActivity].
     *
     * @param context Application context.
     * @param call    The most recently completed [NetworkCall].
     */
    fun show(context: Context, call: NetworkCall) {
        val manager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createChannelIfNeeded(manager)
        }

        val intent = Intent(context, NetPulseActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        // FLAG_IMMUTABLE is required on API 23+ and mandatory from API 31.
        val pendingFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, pendingFlags
        )

        val totalCalls = CallStorage.getAll().size
        val callsLabel = if (totalCalls == 1) "1 request" else "$totalCalls requests"
        val status     = call.responseCode?.toString() ?: "Failed"

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("NetPulse")
            .setContentText("$callsLabel captured")
            .setSubText("${call.method} ${extractPath(call.url)}  $status")
            .setContentIntent(pendingIntent)
            .setAutoCancel(false)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        manager.notify(NOTIFICATION_ID, notification)
    }

    /**
     * Creates the notification channel on Android 8.0+ if it does not already exist.
     * Subsequent calls are no-ops.
     */
    private fun createChannelIfNeeded(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        )
        manager.createNotificationChannel(channel)
    }

    /** Extracts the path segment from a full URL, falling back to the raw URL on failure. */
    private fun extractPath(url: String): String = try {
        java.net.URI(url).path.ifEmpty { "/" }
    } catch (e: Exception) {
        url
    }
}