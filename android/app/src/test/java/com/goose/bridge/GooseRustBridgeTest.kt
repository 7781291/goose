package com.goose.bridge

import org.json.JSONObject
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.assertThrows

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

    // --- buildRequestJson tests ---

    @Test
    fun `buildRequestJson produces correct schema field`() {
        val json = GooseRustBridge.buildRequestJson("testMethod", JSONObject(), "req-1")
        val parsed = JSONObject(json)
        assertEquals("goose.bridge.request.v1", parsed.getString("schema"))
    }

    @Test
    fun `buildRequestJson includes request_id`() {
        val json = GooseRustBridge.buildRequestJson("testMethod", JSONObject(), "req-42")
        val parsed = JSONObject(json)
        assertEquals("req-42", parsed.getString("request_id"))
    }

    @Test
    fun `buildRequestJson includes method name`() {
        val json = GooseRustBridge.buildRequestJson("getVersion", JSONObject(), "req-1")
        val parsed = JSONObject(json)
        assertEquals("getVersion", parsed.getString("method"))
    }

    @Test
    fun `buildRequestJson includes args object`() {
        val args = JSONObject().apply {
            put("key", "value")
            put("count", 42)
        }
        val json = GooseRustBridge.buildRequestJson("doSomething", args, "req-1")
        val parsed = JSONObject(json)
        val parsedArgs = parsed.getJSONObject("args")
        assertEquals("value", parsedArgs.getString("key"))
        assertEquals(42, parsedArgs.getInt("count"))
    }

    @Test
    fun `buildRequestJson with empty args produces empty args object`() {
        val json = GooseRustBridge.buildRequestJson("ping", JSONObject(), "req-1")
        val parsed = JSONObject(json)
        val parsedArgs = parsed.getJSONObject("args")
        assertEquals(0, parsedArgs.length())
    }

    @Test
    fun `buildRequestJson contains exactly four top-level keys`() {
        val json = GooseRustBridge.buildRequestJson("m", JSONObject(), "r")
        val parsed = JSONObject(json)
        assertEquals(4, parsed.length())
        assertTrue(parsed.has("schema"))
        assertTrue(parsed.has("request_id"))
        assertTrue(parsed.has("method"))
        assertTrue(parsed.has("args"))
    }

    // --- parseResponse tests ---

    @Test
    fun `parseResponse with ok true returns result`() {
        val responseJson = JSONObject().apply {
            put("ok", true)
            put("result", JSONObject().apply {
                put("version", "1.2.3")
            })
        }.toString()

        val parsed = GooseRustBridge.parseResponse(responseJson)
        assertTrue(parsed.ok)
        assertNotNull(parsed.result)
        assertEquals("1.2.3", parsed.result!!.getString("version"))
        assertNull(parsed.errorMessage)
    }

    @Test
    fun `parseResponse with ok false throws MethodFailed with correct message`() {
        val responseJson = JSONObject().apply {
            put("ok", false)
            put("error", JSONObject().apply {
                put("message", "method not found")
            })
        }.toString()

        val ex = assertThrows<GooseRustBridgeException.MethodFailed> {
            GooseRustBridge.parseResponse(responseJson)
        }
        assertEquals("method not found", ex.message)
    }

    @Test
    fun `parseResponse with ok false and no error object uses default message`() {
        val responseJson = JSONObject().apply {
            put("ok", false)
        }.toString()

        val ex = assertThrows<GooseRustBridgeException.MethodFailed> {
            GooseRustBridge.parseResponse(responseJson)
        }
        assertEquals("Rust bridge method failed", ex.message)
    }

    @Test
    fun `parseResponse with malformed JSON throws MalformedResponse`() {
        assertThrows<GooseRustBridgeException.MalformedResponse> {
            GooseRustBridge.parseResponse("not valid json {{{")
        }
    }

    @Test
    fun `parseResponse with empty string throws MalformedResponse`() {
        assertThrows<GooseRustBridgeException.MalformedResponse> {
            GooseRustBridge.parseResponse("")
        }
    }

    @Test
    fun `parseResponse extracts timing correctly`() {
        val responseJson = JSONObject().apply {
            put("ok", true)
            put("result", JSONObject())
            put("timing", JSONObject().apply {
                put("method", "getVersion")
                put("method_elapsed_us", 1234L)
            })
        }.toString()

        val parsed = GooseRustBridge.parseResponse(
            responseJson,
            requestEncodeMicros = 10,
            ffiRoundTripMicros = 500,
            responseDecodeMicros = 5
        )

        assertNotNull(parsed.timing)
        assertEquals("getVersion", parsed.timing!!.method)
        assertEquals(1234L, parsed.timing!!.methodElapsedMicroseconds)
        assertEquals(10L, parsed.timing!!.requestEncodeMicroseconds)
        assertEquals(500L, parsed.timing!!.ffiRoundTripMicroseconds)
        assertEquals(5L, parsed.timing!!.responseDecodeMicroseconds)
    }

    @Test
    fun `parseResponse returns null timing when no timing object present`() {
        val responseJson = JSONObject().apply {
            put("ok", true)
            put("result", JSONObject())
        }.toString()

        val parsed = GooseRustBridge.parseResponse(responseJson)
        assertNull(parsed.timing)
    }

    @Test
    fun `parseResponse returns null timing when timing method is empty`() {
        val responseJson = JSONObject().apply {
            put("ok", true)
            put("result", JSONObject())
            put("timing", JSONObject().apply {
                put("method", "")
                put("method_elapsed_us", 100L)
            })
        }.toString()

        val parsed = GooseRustBridge.parseResponse(responseJson)
        assertNull(parsed.timing)
    }

    @Test
    fun `parseResponse returns null timing when method_elapsed_us is negative`() {
        val responseJson = JSONObject().apply {
            put("ok", true)
            put("result", JSONObject())
            put("timing", JSONObject().apply {
                put("method", "someMethod")
                put("method_elapsed_us", -1L)
            })
        }.toString()

        val parsed = GooseRustBridge.parseResponse(responseJson)
        assertNull(parsed.timing)
    }

    @Test
    fun `parseResponse with ok true and no result returns empty JSONObject`() {
        val responseJson = JSONObject().apply {
            put("ok", true)
        }.toString()

        val parsed = GooseRustBridge.parseResponse(responseJson)
        assertTrue(parsed.ok)
        assertNotNull(parsed.result)
        assertEquals(0, parsed.result!!.length())
    }
}
