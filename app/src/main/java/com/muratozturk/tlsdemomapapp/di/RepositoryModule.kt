package com.muratozturk.tlsdemomapapp.di

import com.muratozturk.tlsdemomapapp.data.repository.MapRepositoryImpl
import com.muratozturk.tlsdemomapapp.domain.repository.MapRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun provideRepository(repositoryImpl: MapRepositoryImpl): MapRepository
}