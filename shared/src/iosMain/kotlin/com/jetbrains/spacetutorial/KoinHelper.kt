package com.jetbrains.spacetutorial

import com.jetbrains.spacetutorial.data.CommonConfigurationRepositoryImpl
import com.example.simpletmdbapp2.data.SharedPreferenceRepository
import com.jetbrains.spacetutorial.cache.IOSDatabaseDriverFactory
import com.jetbrains.spacetutorial.cache.IOSKeychangeManager
import com.jetbrains.spacetutorial.data.MovieRepositoryImp
import com.jetbrains.spacetutorial.data.database.MovieLocalService
import com.jetbrains.spacetutorial.data.service.ConfigurationService
import com.jetbrains.spacetutorial.data.service.ConfigurationServiceImpl
import com.jetbrains.spacetutorial.data.service.MovieService
import com.jetbrains.spacetutorial.data.service.MovieServiceImpl
import com.jetbrains.spacetutorial.domain.CommonConfigurationRepository
import com.jetbrains.spacetutorial.domain.MovieMapperImp
import com.jetbrains.spacetutorial.domain.MovieRepository
import com.jetbrains.spacetutorial.model.Movie
import com.jetbrains.spacetutorial.network.NetworkConfiguration
import com.jetbrains.spacetutorial.network.TMDBClient
import com.jetbrains.spacetutorial.sdk.TMDBSimpleSDK
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin
import org.koin.dsl.module

class KoinHelper : KoinComponent {
    private val tmdbSdk: TMDBSimpleSDK by inject<TMDBSimpleSDK>()

    suspend fun initSdkConfiguration() {
        tmdbSdk.initSdk()
    }

    suspend fun getMovies(force: Boolean): List<Movie> {
        return tmdbSdk.getAllMovies(force)
    }

    suspend fun getMovieById(id: Long) {
        tmdbSdk.getMovieById(id, false)
    }
}

fun initKoin() {
    startKoin {
        modules(module {

            single<TMDBClient> { TMDBClient(NetworkConfiguration()) }

            single<MovieService> {
                MovieServiceImpl(tmdbClient = get())
            }

            single<ConfigurationService> {
                ConfigurationServiceImpl(tmdbClient = get())
            }

            single<MovieLocalService> {
                MovieLocalService(IOSDatabaseDriverFactory())
            }

            single<MovieRepository> {
                MovieRepositoryImp(
                    service = get(),
                    localService = get(),
                    movieMapper = MovieMapperImp(get())
                )
            }

            single<SharedPreferenceRepository> {
                SharedPreferenceRepository(IOSKeychangeManager())
            }

            single<CommonConfigurationRepository> {
                CommonConfigurationRepositoryImpl(service = get(), sharedPreferenceRepository = get())
            }

            single<TMDBSimpleSDK> {
                TMDBSimpleSDK(get(), get())
            }

        })
    }
}

