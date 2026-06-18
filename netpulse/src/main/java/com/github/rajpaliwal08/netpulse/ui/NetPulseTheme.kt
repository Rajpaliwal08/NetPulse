package com.github.rajpaliwal08.netpulse.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * Design tokens for the NetPulse dark color scheme.
 */
private val NetPulseDarkColors = darkColorScheme(
    background   = Color(0xFF0F0F0F),
    surface      = Color(0xFF1A1A1A),
    primary      = Color(0xFF7C9EFC),
    onBackground = Color.White,
    onSurface    = Color.White,
)

/**
 * Applies the NetPulse dark [MaterialTheme] to all screens within [content].
 *
 * Wrap the root composable in [NetPulseActivity] with this theme so that
 * every child composable inherits the correct colors and typography.
 */
@Composable
internal fun NetPulseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NetPulseDarkColors,
        content     = content
    )
}