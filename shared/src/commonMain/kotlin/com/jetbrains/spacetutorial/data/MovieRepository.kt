package com.jetbrains.spacetutorial.data

import com.example.simpletmdbapp2.kotinext.safe
import com.jetbrains.spacetutorial.data.service.MovieService

import com.jetbrains.spacetutorial.model.Movie
import com.example.simpletmdbapp2.model.MovieDetail
import com.example.simpletmdbapp2.model.PagingModel
import com.jetbrains.spacetutorial.data.database.MovieLocalService
import com.jetbrains.spacetutorial.domain.MovieEntityMapper
import com.jetbrains.spacetutorial.domain.MovieRepository
import com.jetbrains.spacetutorial.entities.DetailCollectionEntity
import com.jetbrains.spacetutorial.entities.MovieDetailEntity
import com.jetbrains.spacetutorial.entities.MovieEntity
import com.jetbrains.spacetutorial.entities.PagingResponse

class MovieRepositoryImp (
    val service: MovieService,
    val localService: MovieLocalService,
    val movieMapper: MovieEntityMapper,
): MovieRepository {

    override suspend fun getFavoriteMovies(
        searchTerm: String,
        isNoFromCache: Boolean
    ): PagingModel<Movie> {
        val entities = if (searchTerm.isNotBlank()) searchMovies(searchTerm) else getFavoriteMovies(isNoFromCache)
        return PagingModel(
            entities.page.safe(),
            entities.total_results.safe(),
            movieMapper.fromEntitiesToMovies(entities.results.orEmpty()),
        )
    }

    override suspend fun getAllMovies(isNoFromCache: Boolean): List<Movie> {
       return getFavoriteMovies(isNoFromCache).results.orEmpty().let {
           movieMapper.fromEntitiesToMovies(it)
       }
    }

    override suspend fun getMovie(id: Long, isNoFromCache: Boolean): MovieDetail? {
        val latestCached = localService.takeIf { !isNoFromCache }?.getMovieDetailById(id) ?: loadCachedMovieDetailEntity(id)
        return latestCached?.let {
            MovieDetail(
                id = id,
                title = it.title,
                originTitle = it.originTitle,
                overview = it.overview,
                backdropPath = it.backdropPath,
                posterPath = it.posterPath,
                budget = it.budget,
                status = it.status,
                revenue = it.revenue,
                voteCount = it.voteCount,
                voteAverage = it.voteAverage,
                releaseDate = it.releaseDate,
                originCountry = it.originCountry,
                originLanguage = it.originLanguage,
                popularity = it.popularity,
                runtime = it.runtime,
                tagline = it.tagline
            )
        }
    }

    private suspend fun loadCachedMovieDetailEntity(id: Long): MovieDetailEntity? {
        return service.getMovieDetail(id)?.let {
            it.belongCollection = it.belongCollection ?: DetailCollectionEntity(-1, "Not", "/", "/")
            localService.cacheMovieDetail(it)
            localService.getMovieDetailById(id)
        }
    }

    private suspend fun getFavoriteMovies(forceLoad: Boolean) : PagingResponse<MovieEntity> {
        val cacheMovies = if (forceLoad) emptyList() else localService.getCachedMovies()
        return if (cacheMovies.isNotEmpty()) {
            PagingResponse(0, cacheMovies.size, -1, cacheMovies)
        } else {
            fetchAndCacheMovies()
            getFavoriteMovies(false)
        }
    }

    private suspend fun fetchAndCacheMovies(): PagingResponse<MovieEntity> {
        val pagingModel = service.getFavoriteMovies(0)
        if (pagingModel.results.orEmpty().isNotEmpty()) {
            cacheMovies(pagingModel.results!!)
        }
        return pagingModel
    }


    override suspend fun searchMovies(searchTerm: String): PagingResponse<MovieEntity> {
        return service.searchMovies(searchTerm)
    }

    override suspend fun cacheMovies(movieEntities: List<MovieEntity>) {
        localService.cacheMovieEntities(movieEntities)
    }

}