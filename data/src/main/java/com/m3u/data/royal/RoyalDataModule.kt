@file:Suppress("unused")

package com.m3u.data.royal

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class RoyalDataModule {
    @Binds
    @Singleton
    abstract fun bindRoyalAuthRepository(
        impl: RoyalAuthRepositoryImpl,
    ): RoyalAuthRepository

    @Binds
    @Singleton
    abstract fun bindRoyalAuthHeaderProvider(
        impl: DefaultRoyalAuthHeaderProvider,
    ): RoyalAuthHeaderProvider

    @Binds
    @Singleton
    abstract fun bindStalkerPortalGateway(
        impl: StalkerPortalGatewayImpl,
    ): StalkerPortalGateway
}
