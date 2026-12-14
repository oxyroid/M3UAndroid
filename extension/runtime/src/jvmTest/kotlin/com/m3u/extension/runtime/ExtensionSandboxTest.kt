package com.m3u.extension.runtime

import com.m3u.extension.api.ExtensionErrorCode
import com.m3u.extension.api.ExtensionResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtensionSandboxTest {

    @Test
    fun `sandbox opens circuit after consecutive failures and recovers after open window`() = runTest {
        var now = 1_000L
        val sandbox = ExtensionSandbox(
            config = SandboxConfig(
                defaultTimeoutMillis = 500L,
                circuitBreakerConfig = CircuitBreakerConfig(
                    failureThreshold = 2,
                    openWindowMillis = 5_000L,
                ),
            ),
            clockMillis = { now },
        )

        val err1 = sandbox.execute<String>("ext.a") { throw IllegalStateException("boom 1") }
        assertTrue(err1 is ExtensionResult.Error && err1.code == ExtensionErrorCode.EXECUTION_ERROR)
        assertEquals(CircuitState.CLOSED, sandbox.circuitState("ext.a"))

        val err2 = sandbox.execute<String>("ext.a") { throw NoClassDefFoundError("missing dex class") }
        assertTrue(err2 is ExtensionResult.Error && err2.code == ExtensionErrorCode.EXECUTION_ERROR)
        assertEquals(CircuitState.OPEN, sandbox.circuitState("ext.a"))

        val shortCircuited = sandbox.execute("ext.a") { "should not run" }
        assertTrue(shortCircuited is ExtensionResult.Error && shortCircuited.code == ExtensionErrorCode.CIRCUIT_OPEN)

        // Advance past open window -> HALF_OPEN -> success closes circuit
        now += 5_000L
        assertEquals(CircuitState.HALF_OPEN, sandbox.circuitState("ext.a"))
        val recovered = sandbox.execute("ext.a") { "ok" }
        assertEquals(ExtensionResult.Success("ok"), recovered)
        assertEquals(CircuitState.CLOSED, sandbox.circuitState("ext.a"))
    }

    @Test
    fun `sandbox converts timeout into TIMEOUT error`() = runTest {
        val sandbox = ExtensionSandbox(
            config = SandboxConfig(defaultTimeoutMillis = 100L),
        )
        val result = sandbox.execute("ext.slow") {
            delay(1_000L)
            "never"
        }
        assertTrue(result is ExtensionResult.Error && result.code == ExtensionErrorCode.TIMEOUT)
    }

    @Test(expected = CancellationException::class)
    fun `sandbox propagates CancellationException without swallowing`() = runTest {
        val sandbox = ExtensionSandbox()
        sandbox.execute("ext.cancel") {
            throw CancellationException("caller cancelled")
        }
    }
}
