package com.m3u.extension.runtime

import com.m3u.core.common.M3uLogger
import com.m3u.core.common.NoOpLogger
import com.m3u.extension.api.ExtensionErrorCode
import com.m3u.extension.api.ExtensionResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout

data class SandboxConfig(
    val defaultTimeoutMillis: Long = 10_000L,
    val circuitBreakerConfig: CircuitBreakerConfig = CircuitBreakerConfig(),
) {
    init {
        require(defaultTimeoutMillis > 0L) { "defaultTimeoutMillis must be > 0" }
    }
}

/**
 * Executes in-process extension calls with timeout enforcement, Throwable/LinkageError isolation,
 * coroutine cancellation preservation, and per-extension circuit breaking.
 */
class ExtensionSandbox(
    private val config: SandboxConfig = SandboxConfig(),
    private val clockMillis: () -> Long = { 0L },
    private val logger: M3uLogger = NoOpLogger,
) {
    private val breakers = mutableMapOf<String, ExtensionCircuitBreaker>()

    fun circuitState(extensionId: String): CircuitState =
        breakerFor(extensionId).currentState()

    fun resetCircuit(extensionId: String) {
        breakers[extensionId]?.reset()
    }

    suspend fun <T> execute(
        extensionId: String,
        timeoutMillis: Long = config.defaultTimeoutMillis,
        block: suspend () -> T,
    ): ExtensionResult<T> {
        val breaker = breakerFor(extensionId)
        if (!breaker.allowExecution()) {
            return ExtensionResult.Error(
                code = ExtensionErrorCode.CIRCUIT_OPEN,
                message = "Extension '$extensionId' is temporarily circuit-broken",
            )
        }

        return try {
            val result = withTimeout(timeoutMillis) { block() }
            breaker.recordSuccess()
            ExtensionResult.Success(result)
        } catch (timeout: TimeoutCancellationException) {
            breaker.recordFailure()
            logger.w("ExtensionSandbox", "Extension '$extensionId' timed out after ${timeoutMillis}ms", timeout)
            ExtensionResult.Error(
                code = ExtensionErrorCode.TIMEOUT,
                message = "Extension '$extensionId' timed out after ${timeoutMillis}ms",
                cause = timeout,
            )
        } catch (cancellation: CancellationException) {
            // Never swallow caller cancellation; propagate cooperatively.
            throw cancellation
        } catch (t: Throwable) {
            // Catches both Exception and Error (e.g. LinkageError / NoClassDefFoundError from DEX).
            breaker.recordFailure()
            logger.e("ExtensionSandbox", "Extension '$extensionId' failed: ${t.message}", t)
            ExtensionResult.Error(
                code = ExtensionErrorCode.EXECUTION_ERROR,
                message = t.message ?: t::class.simpleName.orEmpty(),
                cause = t,
            )
        }
    }

    private fun breakerFor(extensionId: String): ExtensionCircuitBreaker =
        breakers.getOrPut(extensionId) {
            ExtensionCircuitBreaker(
                config = config.circuitBreakerConfig,
                clockMillis = clockMillis,
            )
        }
}
