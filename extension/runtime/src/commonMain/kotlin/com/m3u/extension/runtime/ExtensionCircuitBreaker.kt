package com.m3u.extension.runtime

enum class CircuitState {
    CLOSED,
    OPEN,
    HALF_OPEN,
}

data class CircuitBreakerConfig(
    val failureThreshold: Int = 3,
    val openWindowMillis: Long = 30_000L,
) {
    init {
        require(failureThreshold >= 1) { "failureThreshold must be >= 1" }
        require(openWindowMillis >= 0L) { "openWindowMillis must be >= 0" }
    }
}

/**
 * Per-extension circuit breaker to isolate flaky or crashing extensions loaded in-process.
 */
class ExtensionCircuitBreaker(
    private val config: CircuitBreakerConfig = CircuitBreakerConfig(),
    private val clockMillis: () -> Long,
) {
    private var state: CircuitState = CircuitState.CLOSED
    private var consecutiveFailures: Int = 0
    private var openedAtMillis: Long = 0L

    fun currentState(): CircuitState {
        if (state == CircuitState.OPEN && (clockMillis() - openedAtMillis) >= config.openWindowMillis) {
            state = CircuitState.HALF_OPEN
        }
        return state
    }

    fun allowExecution(): Boolean = currentState() != CircuitState.OPEN

    fun recordSuccess() {
        consecutiveFailures = 0
        state = CircuitState.CLOSED
    }

    fun recordFailure() {
        consecutiveFailures++
        if (state == CircuitState.HALF_OPEN || consecutiveFailures >= config.failureThreshold) {
            state = CircuitState.OPEN
            openedAtMillis = clockMillis()
        }
    }

    fun reset() {
        consecutiveFailures = 0
        openedAtMillis = 0L
        state = CircuitState.CLOSED
    }
}
