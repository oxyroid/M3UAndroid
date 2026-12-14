package com.m3u.core.common

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

sealed class Resource<out T> {
    data object Loading : Resource<Nothing>()
    data class Success<out T>(val data: T) : Resource<T>()
    data class Failure<out T>(val message: String?, val cause: Throwable? = null) : Resource<T>()
}

fun <T, R> Flow<Resource<T>>.mapResource(transform: (T) -> R): Flow<Resource<R>> = map {
    when (it) {
        Resource.Loading -> Resource.Loading
        is Resource.Success -> Resource.Success(transform(it.data))
        is Resource.Failure -> Resource.Failure(it.message, it.cause)
    }
}

fun <T> Flow<T>.asResource(): Flow<Resource<T>> = map<T, Resource<T>> { Resource.Success(it) }
    .onStart { emit(Resource.Loading) }
    .catch { emit(Resource.Failure(it.message, it)) }

fun <T> resource(block: suspend () -> T): Flow<Resource<T>> = channelFlow<Resource<T>> {
    send(Resource.Success(block()))
}
    .onStart { emit(Resource.Loading) }
    .catch { emit(Resource.Failure(it.message, it)) }
