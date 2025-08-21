package com.jetbrains.spacetutorial.sdk

import com.jetbrains.spacetutorial.model.Movie
import com.example.simpletmdbapp2.model.MovieDetail
import com.example.simpletmdbapp2.model.PagingModel
import com.jetbrains.spacetutorial.domain.CommonConfigurationRepository
import com.jetbrains.spacetutorial.domain.MovieRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

class TMDBSimpleSDK (
    private val movieRepository: MovieRepository,
    private val configurationRepository: CommonConfigurationRepository
) {

    @Throws(Exception::class)
    fun initSdkConfiguration(reload: Boolean = false,
                             scope: CoroutineScope,
                             completion: OnCompletionListener
    ) {
        scope.launch {
            try {
                configurationRepository.loadAndSaveConfiguration(reload)
                completion.invoke(SuccessResult(true))
            } catch (e: Exception) {
                completion.invoke(ErrorResult(e))
            }
        }
    }

    suspend fun initSdk() {
        configurationRepository.loadAndSaveConfiguration(true)
    }

    suspend fun getFavoriteMovies(searchTerm: String, isForceLoad: Boolean): PagingModel<Movie> {
        return movieRepository.getFavoriteMovies(searchTerm, isForceLoad)
    }

    suspend fun getAllMovies(foreReload: Boolean): List<Movie> {
        return movieRepository.getAllMovies(foreReload)
    }

    suspend fun getMovieById(id: Long, isForceLoad: Boolean): MovieDetail? {
        return movieRepository.getMovie(id, isForceLoad)
    }

}