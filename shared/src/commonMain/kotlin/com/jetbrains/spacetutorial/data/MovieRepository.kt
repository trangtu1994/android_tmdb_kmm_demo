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
import com.jetbrains.spacetutorial.helper.Log
import com.jetbrains.spacetutorial.kotinext.safe
import kotlin.collections.orEmpty

class MovieRepositoryImp (
    val service: MovieService,
    val localService: MovieLocalService,
    val movieMapper: MovieEntityMapper,
): MovieRepository {

    companion object {
        const val LOG_I = "TheMovieDatabase_Info"

        private fun i(message: String) {
            Log.iLog(LOG_I, message)
        }

    }
    override suspend fun getFavoriteMovies(
        searchTerm: String,
        isNoFromCache: Boolean
    ): PagingModel<Movie> {
        i("getFavoriteMovies search [$searchTerm] | forceReload [$isNoFromCache]")
        val entities = if (searchTerm.isNotBlank()) searchMovies(searchTerm) else getCachedOrFetchTrendingMovies(isNoFromCache)
        i("getFavoriteMovies: result [${entities.results.orEmpty().size}] movies")
        i("getFavoriteMovies DONE ==================================")
        return PagingModel(
            entities.page.safe(),
            entities.total_results.safe(),
            movieMapper.fromEntitiesToMovies(entities.results.orEmpty()),
        )
    }

    override suspend fun getAllMovies(isNoFromCache: Boolean): List<Movie> {
       return getFavoriteMovies("", isNoFromCache).result
    }

    override suspend fun getMovie(id: Long, isNoFromCache: Boolean): MovieDetail? {
        val availableCached = localService.takeIf { !isNoFromCache }?.getMovieDetailById(id)
        i("getMovieBy byId [$id] cacheService should take = ${!isNoFromCache} | cached [${availableCached?.id}-${availableCached?.title}]")
        val latestCached = availableCached ?: loadCachedMovieDetailEntity(id)
        return latestCached?.let {
            i("getMovieBy [$id] RESULT [${it.id}-${it.title}]")
            i("getMovieBy DONE ==================================")
            movieMapper.fromEntityToDetailMovie(id, it)
        }
    }

    private suspend fun loadCachedMovieDetailEntity(id: Long): MovieDetailEntity? {
        i("getMovieBy fetch movie [$id] - API")
        return service.getMovieDetail(id)?.let {
            i("getMovieBy RESULT ${it.id}-${it.title.safe(it.originTitle.safe())}")
            it.belongCollection = it.belongCollection ?: DetailCollectionEntity(-1, "Not", "/", "/")
            localService.cacheMovieDetail(it)
            i("getMovieBy CACHE STORE movie [$id]}")
            localService.getMovieDetailById(id)
        }
    }

    private suspend fun getCachedOrFetchTrendingMovies(forceLoad: Boolean) : PagingResponse<MovieEntity> {
        val cacheMovies = if (forceLoad) emptyList() else localService.getCachedMovies()
        i("getCachedOrFetchTrendingMovies cachedSize [${cacheMovies.size}] | reload [$forceLoad]")
        return if (cacheMovies.isNotEmpty()) {
            PagingResponse(0, cacheMovies.size, -1, cacheMovies)
        } else {
            fetchAndCacheMovies()
            getCachedOrFetchTrendingMovies(false)
        }
    }

    private suspend fun fetchAndCacheMovies(): PagingResponse<MovieEntity> {
        i("fetchAndCacheMovies getTrendingMovies - API")
        val pagingModel = service.getTrendingMovies(0)
        i("fetchAndCacheMovies SIZE [${pagingModel.results.orEmpty().size}] movies")
        if (pagingModel.results.orEmpty().isNotEmpty()) {
            cacheMovies(pagingModel.results!!)
        }
        return pagingModel
    }

    override suspend fun searchMovies(searchTerm: String): PagingResponse<MovieEntity> {
        i("searchMovies term [$searchTerm] - API")
        return service.searchMovies(searchTerm)
    }

    override suspend fun cacheMovies(movieEntities: List<MovieEntity>) {
        i("cacheMovies dbStore [${movieEntities.size}] movies")
        localService.cacheMovieEntities(movieEntities)
    }

}