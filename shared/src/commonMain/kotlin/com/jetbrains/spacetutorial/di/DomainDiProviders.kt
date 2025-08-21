package com.jetbrains.spacetutorial.di

import com.example.simpletmdbapp2.data.CommonConfigurationRepositoryImpl
import com.example.simpletmdbapp2.data.SharedPreferenceRepository
import com.jetbrains.spacetutorial.cache.DatabaseDriverFactory
import com.jetbrains.spacetutorial.data.MovieRepositoryImp
import com.jetbrains.spacetutorial.data.database.MovieLocalService
import com.jetbrains.spacetutorial.data.service.ConfigurationService
import com.jetbrains.spacetutorial.data.service.ConfigurationServiceImpl
import com.jetbrains.spacetutorial.data.service.MovieService
import com.jetbrains.spacetutorial.data.service.MovieServiceImpl
import com.jetbrains.spacetutorial.domain.CommonConfigurationRepository
import com.jetbrains.spacetutorial.domain.MovieRepository
import org.koin.dsl.module


fun initDataServiceModule(factory: DatabaseDriverFactory) =
    module {
        single<MovieService> {
            MovieServiceImpl(tmdbClient = get())
        }

        single<ConfigurationService> {
            ConfigurationServiceImpl(tmdbClient = get())
        }

        single<MovieLocalService> {
            MovieLocalService(factory)
        }
    }

val repositoryModule = module {

    single<MovieRepository> {
        MovieRepositoryImp(
            service = get(),
            localService = get(),
            movieMapper = get(),
        )
    }

    single<CommonConfigurationRepository> {
        CommonConfigurationRepositoryImpl(service = get())
    }

    single<SharedPreferenceRepository> {
        SharedPreferenceRepository(get())
    }
}

val dataServiceModule = module {

    single<MovieService> {
        MovieServiceImpl(tmdbClient = get())
    }

    single<ConfigurationService> {
        ConfigurationServiceImpl(tmdbClient = get())
    }

    single<MovieLocalService> {
        MovieLocalService(get())
    }
}

