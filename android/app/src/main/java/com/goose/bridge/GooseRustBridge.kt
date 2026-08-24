package com.goose.bridge

import org.json.JSONObject
import java.util.concurrent.atomic.AtomicInteger

sealed class GooseRustBridgeException(message: String) : Exception(message) {
    class EncodingFailed : GooseRustBridgeException("Failed to encode request JSON")
    class NullResponse : GooseRustBridgeException("Rust bridge returned null")
    class MalformedResponse : GooseRustBridgeException("Malformed JSON response from Rust bridge")
    class MethodFailed(message: String) : GooseRustBridgeException(message)
}

data class GooseRustBridgeTiming(
    val method: String,
    val methodElapsedMicroseconds: Long,
    val requestEncodeMicroseconds: Long,
    val ffiRoundTripMicroseconds: Long,
    val responseDecodeMicroseconds: Long
) {
    val boundaryMicroseconds: Long
        get() = requestEncodeMicroseconds + ffiRoundTripMicroseconds + responseDecodeMicroseconds
}

object GooseRustBridge {
    private val counter = AtomicInteger(0)
    var lastTiming: GooseRustBridgeTiming? = null
        private set

    init {
        System.loadLibrary("goose_core")
        System.loadLibrary("goose_jni_bridge")
    }

    // JNI native methods
    private external fun nativeBridgeHandleJson(requestJson: String): String?
    private external fun nativeCoreVersionJson(): String?

    /**
     * Call a Rust bridge method with the standard JSON envelope protocol.
     * Mirrors the iOS GooseRustBridge.request() method exactly.
     */
    @Throws(GooseRustBridgeException::class)
    fun request(method: String, args: JSONObject = JSONObject()): JSONObject {
        lastTiming = null
        val requestId = "goose-android-${System.currentTimeMillis()}-${counter.incrementAndGet()}"

        // Build request envelope
        val encodeStart = System.nanoTime()
        val payload = JSONObject().apply {
            put("schema", "goose.bridge.request.v1")
            put("request_id", requestId)
            put("method", method)
            put("args", args)
        }
        val requestJson = payload.toString()
        val requestEncodeMicros = (System.nanoTime() - encodeStart) / 1000

        // FFI call
        val ffiStart = System.nanoTime()
        val responseJson = nativeBridgeHandleJson(requestJson)
            ?: throw GooseRustBridgeException.NullResponse()
        val ffiRoundTripMicros = (System.nanoTime() - ffiStart) / 1000

        // Decode response
        val decodeStart = System.nanoTime()
        val response = try {
            JSONObject(responseJson)
        } catch (e: Exception) {
            throw GooseRustBridgeException.MalformedResponse()
        }

        val ok = response.optBoolean("ok", false)
        val responseDecodeMicros = (System.nanoTime() - decodeStart) / 1000

        // Extract timing
        lastTiming = extractTiming(response, requestEncodeMicros, ffiRoundTripMicros, responseDecodeMicros)

        if (!ok) {
            val error = response.optJSONObject("error")
            val message = error?.optString("message") ?: "Rust bridge method failed"
            throw GooseRustBridgeException.MethodFailed(message)
        }

        return response.optJSONObject("result") ?: JSONObject()
    }

    /**
     * Get the Rust core version info.
     */
    @Throws(GooseRustBridgeException::class)
    fun version(): JSONObject {
        val responseJson = nativeCoreVersionJson()
            ?: throw GooseRustBridgeException.NullResponse()
        return try {
            JSONObject(responseJson)
        } catch (e: Exception) {
            throw GooseRustBridgeException.MalformedResponse()
        }
    }

    private fun extractTiming(
        response: JSONObject,
        requestEncodeMicros: Long,
        ffiRoundTripMicros: Long,
        responseDecodeMicros: Long
    ): GooseRustBridgeTiming? {
        val timing = response.optJSONObject("timing") ?: return null
        val method = timing.optString("method", "")
        if (method.isEmpty()) return null
        val elapsed = timing.optLong("method_elapsed_us", -1)
        if (elapsed < 0) return null
        return GooseRustBridgeTiming(
            method = method,
            methodElapsedMicroseconds = elapsed,
            requestEncodeMicroseconds = requestEncodeMicros,
            ffiRoundTripMicroseconds = ffiRoundTripMicros,
            responseDecodeMicroseconds = responseDecodeMicros
        )
    }
}
