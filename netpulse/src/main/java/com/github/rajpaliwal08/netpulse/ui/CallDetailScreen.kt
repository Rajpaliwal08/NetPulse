package com.github.rajpaliwal08.netpulse.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.rajpaliwal08.netpulse.model.NetworkCall

/**
 * Scrollable detail screen for a single [NetworkCall].
 *
 * Sections:
 * - Overview: status code, duration, timestamp.
 * - Request: headers and body.
 * - Response: headers, body, or error.
 *
 * @param call The [NetworkCall] whose details are displayed.
 */
@Composable
internal fun CallDetailScreen(call: NetworkCall) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
            .verticalScroll(rememberScrollState())
    ) {
        TopBar(
            title    = "${call.method}  ${extractPath(call.url)}",
            subtitle = call.url
        )

        Column(
            modifier            = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OverviewCard(call = call)

            SectionCard(title = "Request") {
                if (call.requestHeaders.isNotEmpty()) {
                    HeadersSection(headers = call.requestHeaders)
                }
                call.requestBody?.let { body ->
                    Spacer(modifier = Modifier.height(8.dp))
                    BodySection(body = body)
                }
            }

            SectionCard(title = "Response") {
                if (call.responseHeaders.isNotEmpty()) {
                    HeadersSection(headers = call.responseHeaders)
                }
                call.responseBody?.let { body ->
                    Spacer(modifier = Modifier.height(8.dp))
                    BodySection(body = body)
                }
                call.error?.let { error ->
                    ErrorSection(error = error)
                }
            }
        }
    }
}

/**
 * Summary card showing the response status code, round-trip duration, and timestamp.
 */
@Composable
private fun OverviewCard(call: NetworkCall) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                val statusColor = when {
                    call.error != null            -> Color(0xFFF44336)
                    call.responseCode in 200..299 -> Color(0xFF4CAF50)
                    call.responseCode in 400..499 -> Color(0xFFFF9800)
                    call.responseCode != null     -> Color(0xFFF44336)
                    else                          -> Color(0xFF888888)
                }

                Text(
                    text       = call.responseCode?.toString() ?: "Failed",
                    color      = statusColor,
                    fontSize   = 32.sp,
                    fontWeight = FontWeight.Bold
                )

                call.durationMs?.let {
                    Text(
                        text     = "${it}ms",
                        color    = Color(0xFF888888),
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFF2A2A2A))
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text     = "Time: ${formatTime(call.timestamp)}",
                color    = Color(0xFF888888),
                fontSize = 12.sp
            )
        }
    }
}

/**
 * Generic card container with a [title] heading and a flexible [content] slot.
 *
 * Used for both the Request and Response sections to maintain visual consistency.
 */
@Composable
private fun SectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(12.dp),
        colors   = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text       = title,
                color      = Color.White,
                fontSize   = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFF2A2A2A))
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

/**
 * Renders HTTP headers as a vertical list of key-value rows.
 * Keys are highlighted in blue; values use a muted white.
 */
@Composable
private fun HeadersSection(headers: Map<String, String>) {
    Text(
        text       = "Headers",
        color      = Color(0xFF888888),
        fontSize   = 12.sp,
        fontWeight = FontWeight.Medium
    )
    Spacer(modifier = Modifier.height(6.dp))

    headers.forEach { (key, value) ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 3.dp)
        ) {
            Text(
                text       = "$key: ",
                color      = Color(0xFF7C9EFC),
                fontSize   = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text     = value,
                color    = Color(0xFFCCCCCC),
                fontSize = 12.sp
            )
        }
    }
}

/**
 * Renders a request or response body in a monospaced, dark code block.
 */
@Composable
private fun BodySection(body: String) {
    Text(
        text       = "Body",
        color      = Color(0xFF888888),
        fontSize   = 12.sp,
        fontWeight = FontWeight.Medium
    )
    Spacer(modifier = Modifier.height(6.dp))

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(8.dp),
        color    = Color(0xFF0D0D0D)
    ) {
        Text(
            text       = body,
            modifier   = Modifier.padding(12.dp),
            color      = Color(0xFF4CAF50),
            fontSize   = 12.sp,
            fontFamily = FontFamily.Monospace
        )
    }
}

/**
 * Renders the error message in a red-tinted surface when a call fails.
 */
@Composable
private fun ErrorSection(error: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(8.dp),
        color    = Color(0xFFF44336).copy(alpha = 0.1f)
    ) {
        Text(
            text     = "Error: $error",
            modifier = Modifier.padding(12.dp),
            color    = Color(0xFFF44336),
            fontSize = 12.sp
        )
    }
}