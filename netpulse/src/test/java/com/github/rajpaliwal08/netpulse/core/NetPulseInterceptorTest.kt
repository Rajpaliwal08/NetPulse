package com.github.rajpaliwal08.netpulse.core

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.github.rajpaliwal08.netpulse.notification.PulseNotification
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.Runs
import io.mockk.unmockkObject
import io.mockk.verify
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NetPulseInterceptorTest {

    private lateinit var context: Context
    private lateinit var interceptor: NetPulseInterceptor
    private lateinit var chain: Interceptor.Chain

    @Before
    fun setUp() {
        context     = ApplicationProvider.getApplicationContext()
        interceptor = NetPulseInterceptor(context)
        chain       = mockk()

        CallStorage.clear()

        mockkObject(PulseNotification)
        every { PulseNotification.show(any(), any()) } just Runs
    }

    @After
    fun tearDown() {
        unmockkObject(PulseNotification)
        CallStorage.clear()
    }

    // ─── Successful Call ──────────────────────────────────────────────────────

    @Test
    fun `intercept stores request method and url before forwarding`() {
        val request  = buildGetRequest("https://api.example.com/users")
        val response = buildResponse(request, 200, "OK")

        every { chain.request() } returns request
        every { chain.proceed(request) } returns response

        interceptor.intercept(chain)

        val stored = CallStorage.getAll().firstOrNull()
        assertNotNull(stored)
        assertEquals("GET", stored?.method)
        assertEquals("https://api.example.com/users", stored?.url)
    }

    @Test
    fun `intercept updates stored call with response code`() {
        val request  = buildGetRequest("https://api.example.com/posts")
        val response = buildResponse(request, 200, "{\"posts\":[]}")

        every { chain.request() } returns request
        every { chain.proceed(request) } returns response

        interceptor.intercept(chain)

        val stored = CallStorage.getAll().firstOrNull()
        assertEquals(200, stored?.responseCode)
    }

    @Test
    fun `intercept updates stored call with response body`() {
        val request  = buildGetRequest("https://api.example.com/posts")
        val response = buildResponse(request, 200, "{\"posts\":[]}")

        every { chain.request() } returns request
        every { chain.proceed(request) } returns response

        interceptor.intercept(chain)

        val stored = CallStorage.getAll().firstOrNull()
        assertEquals("{\"posts\":[]}", stored?.responseBody)
    }

    @Test
    fun `intercept records non-negative duration on success`() {
        val request  = buildGetRequest("https://api.example.com/users")
        val response = buildResponse(request, 200, "OK")

        every { chain.request() } returns request
        every { chain.proceed(request) } returns response

        interceptor.intercept(chain)

        val stored = CallStorage.getAll().firstOrNull()
        assertNotNull(stored?.durationMs)
        assertTrue((stored?.durationMs ?: -1L) >= 0L)
    }

    @Test
    fun `intercept returns the original response to caller`() {
        val request  = buildGetRequest("https://api.example.com/users")
        val response = buildResponse(request, 201, "Created")

        every { chain.request() } returns request
        every { chain.proceed(request) } returns response

        val result = interceptor.intercept(chain)
        assertEquals(201, result.code)
    }

    @Test
    fun `intercept captures request headers`() {
        val request = Request.Builder()
            .url("https://api.example.com/users")
            .addHeader("Authorization", "Bearer token123")
            .build()
        val response = buildResponse(request, 200, "OK")

        every { chain.request() } returns request
        every { chain.proceed(request) } returns response

        interceptor.intercept(chain)

        val stored = CallStorage.getAll().firstOrNull()
        assertEquals("Bearer token123", stored?.requestHeaders?.get("Authorization"))
    }

    @Test
    fun `intercept shows notification on successful call`() {
        val request  = buildGetRequest("https://api.example.com/users")
        val response = buildResponse(request, 200, "OK")

        every { chain.request() } returns request
        every { chain.proceed(request) } returns response

        interceptor.intercept(chain)

        verify(exactly = 1) { PulseNotification.show(any(), any()) }
    }

    // ─── Failed Call ─────────────────────────────────────────────────────────

    @Test
    fun `intercept stores error message when IOException is thrown`() {
        val request = buildGetRequest("https://api.example.com/users")

        every { chain.request() } returns request
        every { chain.proceed(request) } throws IOException("Connection timeout")

        try {
            interceptor.intercept(chain)
        } catch (e: IOException) { /* expected */ }

        val stored = CallStorage.getAll().firstOrNull()
        assertEquals("Connection timeout", stored?.error)
    }

    @Test
    fun `intercept stores duration even when call fails`() {
        val request = buildGetRequest("https://api.example.com/users")

        every { chain.request() } returns request
        every { chain.proceed(request) } throws IOException("Timeout")

        try {
            interceptor.intercept(chain)
        } catch (e: IOException) { /* expected */ }

        val stored = CallStorage.getAll().firstOrNull()
        assertNotNull(stored?.durationMs)
    }

    @Test
    fun `intercept re-throws exception after storing error`() {
        val request = buildGetRequest("https://api.example.com/users")

        every { chain.request() } returns request
        every { chain.proceed(request) } throws IOException("Network error")

        try {
            interceptor.intercept(chain)
            fail("Expected IOException to be thrown")
        } catch (e: IOException) {
            assertEquals("Network error", e.message)
        }
    }

    @Test
    fun `intercept shows notification on failed call`() {
        val request = buildGetRequest("https://api.example.com/users")

        every { chain.request() } returns request
        every { chain.proceed(request) } throws IOException("Timeout")

        try {
            interceptor.intercept(chain)
        } catch (e: IOException) { /* expected */ }

        verify(exactly = 1) { PulseNotification.show(any(), any()) }
    }

    @Test
    fun `intercept error call has null response code`() {
        val request = buildGetRequest("https://api.example.com/users")

        every { chain.request() } returns request
        every { chain.proceed(request) } throws IOException("Failed")

        try {
            interceptor.intercept(chain)
        } catch (e: IOException) { /* expected */ }

        assertNull(CallStorage.getAll().firstOrNull()?.responseCode)
    }

    // ─── Multiple Calls ───────────────────────────────────────────────────────

    @Test
    fun `multiple intercepted calls are all stored independently`() {
        listOf(
            "https://api.example.com/users",
            "https://api.example.com/posts",
            "https://api.example.com/comments"
        ).forEach { url ->
            val request  = buildGetRequest(url)
            val response = buildResponse(request, 200, "OK")

            every { chain.request() } returns request
            every { chain.proceed(request) } returns response

            interceptor.intercept(chain)
        }

        assertEquals(3, CallStorage.getAll().size)
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private fun buildGetRequest(url: String): Request =
        Request.Builder().url(url).build()

    private fun buildResponse(
        request: Request,
        code: Int,
        body: String
    ): Response = Response.Builder()
        .request(request)
        .protocol(Protocol.HTTP_1_1)
        .code(code)
        .message("OK")
        .body(body.toResponseBody("application/json".toMediaType()))
        .build()
}