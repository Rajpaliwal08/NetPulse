package com.github.rajpaliwal08.netpulse.core

import com.github.rajpaliwal08.netpulse.model.NetworkCall

/**
 * Thread-safe, in-memory repository for captured network calls.
 *
 * All public operations are guarded by [lock] to allow safe concurrent
 * access from OkHttp's background threads and the UI's main thread.
 */
internal object CallStorage {

    private val calls = mutableListOf<NetworkCall>()
    private val lock = Any()

    /**
     * Inserts [call] at position 0 so the most recent call appears first.
     */
    fun add(call: NetworkCall) {
        synchronized(lock) {
            calls.add(0, call)
        }
    }

    /**
     * Replaces the stored call whose [NetworkCall.id] matches [call].
     * Used to attach response or error data to an already-stored request entry.
     */
    fun update(call: NetworkCall) {
        synchronized(lock) {
            val index = calls.indexOfFirst { it.id == call.id }
            if (index != -1) calls[index] = call
        }
    }

    /**
     * Returns an immutable snapshot of all stored calls.
     *
     * Callers receive a copy, so mutations to the returned list
     * do not affect the underlying storage.
     */
    fun getAll(): List<NetworkCall> {
        synchronized(lock) {
            return calls.toList()
        }
    }

    /**
     * Returns the call with the given [id], or null if not found.
     */
    fun getById(id: Long): NetworkCall? {
        synchronized(lock) {
            return calls.find { it.id == id }
        }
    }

    /**
     * Removes all stored calls from memory.
     */
    fun clear() {
        synchronized(lock) {
            calls.clear()
        }
    }
}