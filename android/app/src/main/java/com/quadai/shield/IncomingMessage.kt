package com.quadai.shield

/**
 * A message handed to the app by Android's share sheet or text-selection menu.
 *
 * [requestId] lets the UI react once per share, even if the same text is
 * shared again. It changes on every incoming intent.
 */
data class IncomingMessage(
    val text: String,
    val requestId: Long,
)
