package com.github.rajpaliwal08.netpulse.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import com.github.rajpaliwal08.netpulse.NetPulse
import com.github.rajpaliwal08.netpulse.core.CallStorage
import com.github.rajpaliwal08.netpulse.model.NetworkCall
import kotlinx.coroutines.delay

/**
 * Single-activity host for the NetPulse inspector UI.
 *
 * Launched when the user taps the persistent notification.
 * Renders either [CallListScreen] or [CallDetailScreen] depending
 * on whether a specific call ID was supplied via [EXTRA_CALL_ID].
 *
 * Navigation is state-driven: [selectedCall] being non-null switches
 * the view to the detail screen; nulling it returns to the list.
 */
internal class NetPulseActivity : ComponentActivity() {

    companion object {
        /** Intent extra key used to pre-select a call and open its detail screen directly. */
        const val EXTRA_CALL_ID = "netpulse_call_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialCallId = intent.getLongExtra(EXTRA_CALL_ID, -1L)

        setContent {
            NetPulseTheme {
                var calls by remember { mutableStateOf(CallStorage.getAll()) }
                var selectedCall by remember { mutableStateOf<NetworkCall?>(null) }

                LaunchedEffect(Unit) {
                    // Pre-select call if launched from a notification with a specific ID.
                    if (initialCallId != -1L) {
                        selectedCall = CallStorage.getById(initialCallId)
                    }

                    // Poll storage every second to reflect new calls while the screen is open.
                    while (true) {
                        calls = CallStorage.getAll()
                        delay(1_000)
                    }
                }

                if (selectedCall != null) {
                    BackHandler { selectedCall = null }
                    CallDetailScreen(call = selectedCall!!)
                } else {
                    CallListScreen(
                        calls       = calls,
                        onCallClick = { call -> selectedCall = call },
                        onClearClick = {
                            NetPulse.clearCalls()
                            calls = emptyList()
                        }
                    )
                }
            }
        }
    }
}