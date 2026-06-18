package com.github.rajpaliwal08.netpulse.core

import android.content.Context
import com.github.rajpaliwal08.netpulse.model.NetworkCall
import com.github.rajpaliwal08.netpulse.notification.PulseNotification
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okio.Buffer

/**
 * OkHttp [Interceptor] that captures every network call passing through the client.
 *
 * On each request:
 * 1. Stores the outgoing request immediately.
 * 2. Forwards the request to the server.
 * 3. Updates the stored entry with the response or error.
 * 4. Posts a notification summarising the result.
 *
 * @param context Application context used for notifications.
 */
internal class NetPulseInterceptor(private val context: Context) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        val call = NetworkCall(
            method         = request.method,
            url            = request.url.toString(),
            requestHeaders = request.headers.toMap(),
            requestBody    = readBodyAsString(request)
        )

        CallStorage.add(call)

        val startTime = System.currentTimeMillis()

        return try {
            val response = chain.proceed(request)
            val duration = System.currentTimeMillis() - startTime

            // peekBody reads the body without consuming it, preserving it for the caller.
            val body = response.peekBody(Long.MAX_VALUE).string()

            val updated = call.copy(
                responseCode    = response.code,
                responseBody    = body,
                responseHeaders = response.headers.toMap(),
                durationMs      = duration
            )

            CallStorage.update(updated)
            PulseNotification.show(context, updated)

            response

        } catch (e: Exception) {
            val duration = System.currentTimeMillis() - startTime

            val failed = call.copy(
                error      = e.message ?: "Unknown error",
                durationMs = duration
            )

            CallStorage.update(failed)
            PulseNotification.show(context, failed)

            // Re-throw so the calling app can handle the failure normally.
            throw e
        }
    }

    /**
     * Reads the request body into a UTF-8 string without modifying the original request.
     * Returns null when the body is absent or empty.
     */
    private fun readBodyAsString(request: Request): String? {
        return try {
            val buffer = Buffer()
            request.body?.writeTo(buffer)
            buffer.readUtf8().ifEmpty { null }
        } catch (e: Exception) {
            null
        }
    }
}