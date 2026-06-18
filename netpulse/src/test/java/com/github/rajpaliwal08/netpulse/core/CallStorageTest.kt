package com.github.rajpaliwal08.netpulse.core

import com.github.rajpaliwal08.netpulse.model.NetworkCall
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CallStorageTest {

    @Before
    fun clearStorage() {
        CallStorage.clear()
    }

    private fun buildCall(id: Long, method: String = "GET") = NetworkCall(
        id     = id,
        method = method,
        url    = "https://api.example.com/resource/$id"
    )

    // ─── add ─────────────────────────────────────────────────────────────────

    @Test
    fun `add stores call in storage`() {
        CallStorage.add(buildCall(id = 1L))
        assertEquals(1, CallStorage.getAll().size)
    }

    @Test
    fun `add places most recent call at index zero`() {
        CallStorage.add(buildCall(id = 1L))
        CallStorage.add(buildCall(id = 2L))

        val all = CallStorage.getAll()
        assertEquals(2L, all[0].id)
        assertEquals(1L, all[1].id)
    }

    @Test
    fun `add preserves all entries across multiple calls`() {
        repeat(5) { i -> CallStorage.add(buildCall(id = i.toLong())) }
        assertEquals(5, CallStorage.getAll().size)
    }

    // ─── update ──────────────────────────────────────────────────────────────

    @Test
    fun `update replaces stored call with matching id`() {
        CallStorage.add(buildCall(id = 1L))

        val updated = buildCall(id = 1L).copy(responseCode = 200, durationMs = 300L)
        CallStorage.update(updated)

        val result = CallStorage.getById(1L)
        assertEquals(200, result?.responseCode)
        assertEquals(300L, result?.durationMs)
    }

    @Test
    fun `update does nothing when no call matches the id`() {
        CallStorage.add(buildCall(id = 1L))
        CallStorage.update(buildCall(id = 99L).copy(responseCode = 500))

        assertNull(CallStorage.getById(99L))
        assertNull(CallStorage.getById(1L)?.responseCode)
    }

    @Test
    fun `update does not affect other stored calls`() {
        CallStorage.add(buildCall(id = 1L))
        CallStorage.add(buildCall(id = 2L))

        CallStorage.update(buildCall(id = 1L).copy(responseCode = 404))

        assertEquals(2, CallStorage.getAll().size)
        assertNull(CallStorage.getById(2L)?.responseCode)
    }

    // ─── getAll ──────────────────────────────────────────────────────────────

    @Test
    fun `getAll returns empty list when no calls have been added`() {
        assertTrue(CallStorage.getAll().isEmpty())
    }

    @Test
    fun `getAll returns snapshot — subsequent adds do not affect it`() {
        CallStorage.add(buildCall(id = 1L))
        val snapshot = CallStorage.getAll()

        CallStorage.add(buildCall(id = 2L))

        assertEquals(1, snapshot.size)
        assertEquals(2, CallStorage.getAll().size)
    }

    // ─── getById ─────────────────────────────────────────────────────────────

    @Test
    fun `getById returns the correct call`() {
        CallStorage.add(buildCall(id = 42L, method = "POST"))

        val result = CallStorage.getById(42L)
        assertNotNull(result)
        assertEquals(42L, result?.id)
        assertEquals("POST", result?.method)
    }

    @Test
    fun `getById returns null when id does not exist`() {
        assertNull(CallStorage.getById(999L))
    }

    // ─── clear ───────────────────────────────────────────────────────────────

    @Test
    fun `clear removes all stored calls`() {
        repeat(3) { i -> CallStorage.add(buildCall(id = i.toLong())) }
        CallStorage.clear()
        assertTrue(CallStorage.getAll().isEmpty())
    }

    @Test
    fun `storage works correctly after clear`() {
        CallStorage.add(buildCall(id = 1L))
        CallStorage.clear()
        CallStorage.add(buildCall(id = 2L))

        assertEquals(1, CallStorage.getAll().size)
        assertEquals(2L, CallStorage.getAll().first().id)
    }

    // ─── Thread Safety ────────────────────────────────────────────────────────

    @Test
    fun `concurrent adds from multiple threads do not cause data loss`() {
        val threads = (1..20).map { i ->
            Thread { CallStorage.add(buildCall(id = i.toLong())) }
        }
        threads.forEach { it.start() }
        threads.forEach { it.join() }

        assertEquals(20, CallStorage.getAll().size)
    }

    @Test
    fun `concurrent reads and writes do not throw exceptions`() {
        val writers = (1..10).map { i ->
            Thread { CallStorage.add(buildCall(id = i.toLong())) }
        }
        val readers = (1..10).map {
            Thread { CallStorage.getAll() }
        }
        (writers + readers).onEach { it.start() }.forEach { it.join() }
    }
}