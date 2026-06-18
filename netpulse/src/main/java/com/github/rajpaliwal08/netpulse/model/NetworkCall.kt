package com.github.rajpaliwal08.netpulse.model

/**
 * Represents a single captured network call with full request and response details.
 *
 * Lifecycle: Created on request dispatch with request fields populated,
 * then updated via [copy] when the response or error arrives.
 */
data class NetworkCall(

    /** Unique identifier — defaults to current timestamp in milliseconds. */
    val id: Long = System.currentTimeMillis(),

    /** HTTP method e.g. GET, POST, PUT, DELETE. */
    val method: String,

    /** Full request URL including query parameters. */
    val url: String,

    /** Request headers as key-value pairs. */
    val requestHeaders: Map<String, String> = emptyMap(),

    /** Request body content. Null for bodyless methods such as GET. */
    val requestBody: String? = null,

    /** HTTP response status code e.g. 200, 404. Null until response arrives. */
    val responseCode: Int? = null,

    /** Response body as a string. Null until response arrives. */
    val responseBody: String? = null,

    /** Response headers returned by the server. */
    val responseHeaders: Map<String, String> = emptyMap(),

    /** Round-trip duration in milliseconds. Null until the call completes. */
    val durationMs: Long? = null,

    /** Unix timestamp (ms) at the moment the request was dispatched. */
    val timestamp: Long = System.currentTimeMillis(),

    /** Human-readable error message. Non-null only when the call fails. */
    val error: String? = null
)