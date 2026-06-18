package com.github.rajpaliwal08.netpulse.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.rajpaliwal08.netpulse.model.NetworkCall

/**
 * Displays a live, scrollable list of all captured network calls.
 *
 * @param calls        Ordered list of [NetworkCall] items — most recent first.
 * @param onCallClick  Invoked when the user selects a call to view its details.
 * @param onClearClick Invoked when the user taps the clear button.
 */
@Composable
internal fun CallListScreen(
    calls: List<NetworkCall>,
    onCallClick: (NetworkCall) -> Unit,
    onClearClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F0F))
    ) {
        ListHeader(callCount = calls.size, onClearClick = onClearClick)

        HorizontalDivider(color = Color(0xFF2A2A2A))

        if (calls.isEmpty()) {
            EmptyState()
        } else {
            LazyColumn(
                modifier        = Modifier.fillMaxSize(),
                contentPadding  = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(calls, key = { it.id }) { call ->
                    CallItem(call = call, onClick = { onCallClick(call) })
                }
            }
        }
    }
}

/**
 * Top bar for the list screen, showing the call count and an optional clear action.
 */
@Composable
private fun ListHeader(
    callCount: Int,
    onClearClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1A1A1A))
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text       = "NetPulse",
                color      = Color.White,
                fontSize   = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text     = "$callCount ${if (callCount == 1) "request" else "requests"} captured",
                color    = Color(0xFF888888),
                fontSize = 12.sp
            )
        }

        if (callCount > 0) {
            TextButton(onClick = onClearClick) {
                Text(text = "Clear", color = Color(0xFFF44336))
            }
        }
    }
}

/**
 * Card representing a single network call in the list.
 * Displays method badge, URL path, duration, timestamp, and status code.
 */
@Composable
private fun CallItem(
    call: NetworkCall,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape  = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Row(
            modifier  = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                MethodBadge(method = call.method)

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text       = extractPath(call.url),
                    color      = Color.White,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines   = 1,
                    overflow   = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    call.durationMs?.let {
                        Text(
                            text     = "${it}ms",
                            color    = Color(0xFF888888),
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text     = formatTime(call.timestamp),
                        color    = Color(0xFF555555),
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            StatusBadge(call = call)
        }
    }
}

/**
 * Coloured pill badge showing the HTTP method.
 * Each method maps to a distinct background and text colour for quick scanning.
 */
@Composable
private fun MethodBadge(method: String) {
    val color = when (method.uppercase()) {
        "GET"    -> Color(0xFF4CAF50)
        "POST"   -> Color(0xFF2196F3)
        "PUT"    -> Color(0xFFFF9800)
        "DELETE" -> Color(0xFFF44336)
        "PATCH"  -> Color(0xFF9C27B0)
        else     -> Color(0xFF607D8B)
    }

    Surface(
        shape = RoundedCornerShape(6.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text     = method.uppercase(),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            color    = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Coloured badge showing the HTTP response status code.
 *
 * Colour conventions:
 * - 2xx Green (success), 3xx Blue (redirect),
 * - 4xx Orange (client error), 5xx / ERR Red (failure).
 */
@Composable
private fun StatusBadge(call: NetworkCall) {
    val (label, color) = when {
        call.error != null            -> "ERR" to Color(0xFFF44336)
        call.responseCode == null     -> "..." to Color(0xFF888888)
        call.responseCode in 200..299 -> "${call.responseCode}" to Color(0xFF4CAF50)
        call.responseCode in 300..399 -> "${call.responseCode}" to Color(0xFF2196F3)
        call.responseCode in 400..499 -> "${call.responseCode}" to Color(0xFFFF9800)
        else                          -> "${call.responseCode}" to Color(0xFFF44336)
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text     = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            color    = color,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Placeholder shown when no calls have been captured yet.
 */
@Composable
private fun EmptyState() {
    Box(
        modifier        = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text     = "No requests captured",
                color    = Color(0xFF888888),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text     = "Make a network request to see it here",
                color    = Color(0xFF555555),
                fontSize = 13.sp
            )
        }
    }
}