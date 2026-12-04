package com.dv.apna.core.catalog.di

import com.dv.apna.core.catalog.data.repository.ServiceCatalogRepositoryImpl
import com.dv.apna.core.catalog.domain.repository.ServiceCatalogRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ServiceCatalogModule {

    @Binds
    @Singleton
    abstract fun bindServiceCatalogRepository(
        impl: ServiceCatalogRepositoryImpl
    ): ServiceCatalogRepository
}
