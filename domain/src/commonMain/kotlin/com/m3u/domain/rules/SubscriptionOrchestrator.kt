package com.m3u.domain.rules

import com.m3u.core.model.ChannelModel
import com.m3u.core.model.PlaylistStrategyOption
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

sealed interface SubscriptionPhase {
    data object Fetching : SubscriptionPhase
    data class Diffing(val incomingCount: Int) : SubscriptionPhase
    data class Persisting(val inserted: Int, val updated: Int, val deleted: Int) : SubscriptionPhase
    data class Completed(val diff: PlaylistDiffResult) : SubscriptionPhase
    data class Failed(val message: String, val cause: Throwable? = null) : SubscriptionPhase
}

/**
 * Pure-Kotlin subscription refresh orchestrator decoupled from Android WorkManager and notifications.
 */
class SubscriptionOrchestrator {

    fun execute(
        loadExisting: suspend () -> List<ChannelModel>,
        fetchIncoming: suspend () -> List<ChannelModel>,
        applyDiff: suspend (PlaylistDiffResult) -> Unit,
        strategy: PlaylistStrategyOption = PlaylistStrategyOption.ALL,
    ): Flow<SubscriptionPhase> = flow {
        emit(SubscriptionPhase.Fetching)
        try {
            val existing = loadExisting()
            val incoming = fetchIncoming()
            emit(SubscriptionPhase.Diffing(incomingCount = incoming.size))

            val diff = PlaylistDiffEngine.diff(
                existing = existing,
                incoming = incoming,
                strategy = strategy,
            )
            emit(
                SubscriptionPhase.Persisting(
                    inserted = diff.toInsert.size,
                    updated = diff.toUpdate.size,
                    deleted = diff.toDeleteIds.size,
                ),
            )
            applyDiff(diff)
            emit(SubscriptionPhase.Completed(diff))
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (t: Throwable) {
            emit(
                SubscriptionPhase.Failed(
                    message = t.message ?: t::class.simpleName.orEmpty(),
                    cause = t,
                ),
            )
        }
    }
}
