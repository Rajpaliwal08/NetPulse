package com.github.rajpaliwal08.netpulse

import android.content.Context
import com.github.rajpaliwal08.netpulse.core.CallStorage
import com.github.rajpaliwal08.netpulse.core.NetPulseInterceptor
import com.github.rajpaliwal08.netpulse.model.NetworkCall
import okhttp3.Interceptor

/**
 * NetPulse — Lightweight Android Network Inspector.
 *
 * Intercepts OkHttp calls, stores their details in memory, and surfaces
 * each call as a notification. Tapping the notification opens a UI that
 * lists all captured calls with full request and response details.
 *
 * ### Setup
 * ```kotlin
 * val client = OkHttpClient.Builder()
 *     .addInterceptor(NetPulse.interceptor(context))
 *     .build()
 * ```
 */
object NetPulse {

    /**
     * Returns an [Interceptor] that captures every OkHttp call.
     *
     * Add this interceptor to your [okhttp3.OkHttpClient] builder.
     * The application context is used internally for posting notifications.
     *
     * @param context Any [Context]; the application context is extracted automatically.
     */
    fun interceptor(context: Context): Interceptor =
        NetPulseInterceptor(context.applicationContext)

    /**
     * Returns an immutable snapshot of all calls captured so far.
     *
     * Useful when you want to display captured calls in a custom UI
     * rather than using the built-in NetPulse activity.
     */
    fun getCalls(): List<NetworkCall> = CallStorage.getAll()

    /**
     * Removes all captured calls from memory.
     *
     * Call this to reset the inspector — for example, at the start of
     * each test run or when the user explicitly requests a clear action.
     */
    fun clearCalls() = CallStorage.clear()
}