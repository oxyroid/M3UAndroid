package com.m3u.data.service

import com.m3u.core.wrapper.Message
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.StateFlow

interface Messager {
    fun emit(message: Message)
    fun emit(message: String)
    val message: StateFlow<Message>
}

@EntryPoint
@InstallIn(SingletonComponent::class)
interface MessagerEntryPoint {
    val messager: Messager
}
