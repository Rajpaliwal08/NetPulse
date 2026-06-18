package com.github.rajpaliwal08.netpulse.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Shared top bar used by all NetPulse screens.
 *
 * Renders a [title] in bold and an optional [subtitle] in muted text.
 * Applies [statusBarsPadding] so the bar sits below the system status bar.
 *
 * @param title    Primary heading shown in white.
 * @param subtitle Optional secondary line shown in a muted colour.
 */
@Composable
internal fun TopBar(
    title: String,
    subtitle: String? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1A1A1A))
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text       = title,
            color      = Color.White,
            fontSize   = 18.sp,
            fontWeight = FontWeight.Bold,
            maxLines   = 1,
            overflow   = TextOverflow.Ellipsis
        )

        if (subtitle != null) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text     = subtitle,
                color    = Color(0xFF888888),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    HorizontalDivider(color = Color(0xFF2A2A2A))
}