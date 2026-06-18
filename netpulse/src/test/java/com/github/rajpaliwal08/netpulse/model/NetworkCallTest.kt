package com.github.rajpaliwal08.netpulse.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkCallTest {

    private fun buildCall(
        id: Long = 1L,
        method: String = "GET",
        url: String = "https://api.example.com/users"
    ) = NetworkCall(id = id, method = method, url = url)

    @Test
    fun `default nullable fields are null`() {
        val call = buildCall()
        assertNull(call.requestBody)
        assertNull(call.responseCode)
        assertNull(call.responseBody)
        assertNull(call.durationMs)
        assertNull(call.error)
    }

    @Test
    fun `default collection fields are empty`() {
        val call = buildCall()
        assertTrue(call.requestHeaders.isEmpty())
        assertTrue(call.responseHeaders.isEmpty())
    }

    @Test
    fun `copy updates response fields and preserves identity fields`() {
        val call = buildCall(id = 10L, method = "POST")

        val updated = call.copy(
            responseCode = 201,
            responseBody = "{\"created\":true}",
            durationMs   = 120L
        )

        assertEquals(10L, updated.id)
        assertEquals("POST", updated.method)
        assertEquals(201, updated.responseCode)
        assertEquals("{\"created\":true}", updated.responseBody)
        assertEquals(120L, updated.durationMs)
    }

    @Test
    fun `copy with no arguments produces equal object`() {
        val call = buildCall()
        assertEquals(call, call.copy())
    }

    @Test
    fun `calls with different ids are not equal`() {
        assertNotEquals(buildCall(id = 1L), buildCall(id = 2L))
    }

    @Test
    fun `error field is stored correctly`() {
        val call = buildCall().copy(error = "Connection refused")
        assertEquals("Connection refused", call.error)
        assertNull(call.responseCode)
    }

    @Test
    fun `request headers are stored and accessible by key`() {
        val headers = mapOf(
            "Authorization" to "Bearer abc",
            "Content-Type"  to "application/json"
        )
        val call = buildCall().copy(requestHeaders = headers)
        assertEquals("Bearer abc", call.requestHeaders["Authorization"])
        assertEquals("application/json", call.requestHeaders["Content-Type"])
    }

    @Test
    fun `method field is stored exactly as provided`() {
        assertEquals("DELETE", buildCall(method = "DELETE").method)
        assertEquals("PATCH", buildCall(method = "PATCH").method)
    }
}