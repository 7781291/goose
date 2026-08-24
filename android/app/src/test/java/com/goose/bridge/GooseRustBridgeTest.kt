package com.goose.bridge

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class GooseRustBridgeTest {

    // --- GooseRustBridgeTiming tests ---

    @Test
    fun `timing boundaryMicroseconds sums encode ffi and decode`() {
        val timing = GooseRustBridgeTiming(
            method = "test",
            methodElapsedMicroseconds = 100,
            requestEncodeMicroseconds = 10,
            ffiRoundTripMicroseconds = 80,
            responseDecodeMicroseconds = 5
        )
        assertEquals(95, timing.boundaryMicroseconds)
    }

    @Test
    fun `timing boundaryMicroseconds is zero when all components are zero`() {
        val timing = GooseRustBridgeTiming(
            method = "zero_test",
            methodElapsedMicroseconds = 0,
            requestEncodeMicroseconds = 0,
            ffiRoundTripMicroseconds = 0,
            responseDecodeMicroseconds = 0
        )
        assertEquals(0, timing.boundaryMicroseconds)
    }

    @Test
    fun `timing data class stores all fields correctly`() {
        val timing = GooseRustBridgeTiming(
            method = "getVersion",
            methodElapsedMicroseconds = 500,
            requestEncodeMicroseconds = 20,
            ffiRoundTripMicroseconds = 400,
            responseDecodeMicroseconds = 30
        )
        assertEquals("getVersion", timing.method)
        assertEquals(500, timing.methodElapsedMicroseconds)
        assertEquals(20, timing.requestEncodeMicroseconds)
        assertEquals(400, timing.ffiRoundTripMicroseconds)
        assertEquals(30, timing.responseDecodeMicroseconds)
    }

    @Test
    fun `timing data class equality works`() {
        val a = GooseRustBridgeTiming("m", 1, 2, 3, 4)
        val b = GooseRustBridgeTiming("m", 1, 2, 3, 4)
        assertEquals(a, b)
    }

    @Test
    fun `timing data class copy works`() {
        val original = GooseRustBridgeTiming("m", 100, 10, 80, 5)
        val modified = original.copy(method = "modified")
        assertEquals("modified", modified.method)
        assertEquals(original.methodElapsedMicroseconds, modified.methodElapsedMicroseconds)
    }

    // --- GooseRustBridgeException tests ---

    @Test
    fun `EncodingFailed has correct message`() {
        val ex = GooseRustBridgeException.EncodingFailed()
        assertEquals("Failed to encode request JSON", ex.message)
    }

    @Test
    fun `NullResponse has correct message`() {
        val ex = GooseRustBridgeException.NullResponse()
        assertEquals("Rust bridge returned null", ex.message)
    }

    @Test
    fun `MalformedResponse has correct message`() {
        val ex = GooseRustBridgeException.MalformedResponse()
        assertEquals("Malformed JSON response from Rust bridge", ex.message)
    }

    @Test
    fun `MethodFailed carries custom message`() {
        val ex = GooseRustBridgeException.MethodFailed("Something went wrong")
        assertEquals("Something went wrong", ex.message)
    }

    @Test
    fun `MethodFailed with empty message`() {
        val ex = GooseRustBridgeException.MethodFailed("")
        assertEquals("", ex.message)
    }

    @Test
    fun `all exception types are subclasses of GooseRustBridgeException`() {
        val exceptions: List<GooseRustBridgeException> = listOf(
            GooseRustBridgeException.EncodingFailed(),
            GooseRustBridgeException.NullResponse(),
            GooseRustBridgeException.MalformedResponse(),
            GooseRustBridgeException.MethodFailed("test")
        )
        assertEquals(4, exceptions.size)
        exceptions.forEach { ex ->
            assertTrue(ex is GooseRustBridgeException)
            assertTrue(ex is Exception)
        }
    }

    @Test
    fun `sealed class hierarchy covers all four error cases`() {
        // Verify that when pattern matching we cover all cases
        val exceptions = listOf<GooseRustBridgeException>(
            GooseRustBridgeException.EncodingFailed(),
            GooseRustBridgeException.NullResponse(),
            GooseRustBridgeException.MalformedResponse(),
            GooseRustBridgeException.MethodFailed("err")
        )

        val typeNames = exceptions.map { ex ->
            when (ex) {
                is GooseRustBridgeException.EncodingFailed -> "EncodingFailed"
                is GooseRustBridgeException.NullResponse -> "NullResponse"
                is GooseRustBridgeException.MalformedResponse -> "MalformedResponse"
                is GooseRustBridgeException.MethodFailed -> "MethodFailed"
            }
        }

        assertEquals(
            listOf("EncodingFailed", "NullResponse", "MalformedResponse", "MethodFailed"),
            typeNames
        )
    }
}
