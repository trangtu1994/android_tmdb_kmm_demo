package com.jetbrains.spacetutorial.data.service

import com.jetbrains.spacetutorial.data.service.ServiceConstants.MOVIES_SEARCH
import com.jetbrains.spacetutorial.data.service.ServiceConstants.MOVIES_TRENDING
import com.jetbrains.spacetutorial.entities.MovieDetailEntity
import com.jetbrains.spacetutorial.entities.MovieEntity
import com.jetbrains.spacetutorial.entities.PagingResponse
import com.jetbrains.spacetutorial.kotinext.replaceParam
import com.jetbrains.spacetutorial.network.TMDBClient
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

interface MovieService {
    suspend fun getFavoriteMovies(page: Int) : PagingResponse<MovieEntity>
    suspend fun searchMovies(searchTerm: String) : PagingResponse<MovieEntity>
    suspend fun getMovieDetail(movieId: Long) : MovieDetailEntity?

//    suspend fun getMovies() : PagingResponse<MovieEntity>

}

class MovieServiceImpl(
    val tmdbClient: TMDBClient,
): MovieService {

    val client : HttpClient = tmdbClient.httpClient

    suspend fun getAllMovies(): PagingResponse<MovieEntity> {
        return client.get(MOVIES_TRENDING).body()
    }

    override suspend fun getFavoriteMovies(page: Int): PagingResponse<MovieEntity> {
        return getAllMovies()
    }

//    override suspend fun getMovies(): PagingResponse<MovieEntity> {
//        return client.get(MOVIES_TRENDING){}.body()
//    }

    override suspend fun searchMovies(searchTerm: String): PagingResponse<MovieEntity> {
        return client.get (MOVIES_SEARCH.replaceParam(searchTerm) ).body()
    }

    override suspend fun getMovieDetail(movieId: Long): MovieDetailEntity? {
        return client.get(ServiceConstants.MOVIE_DETAIL.replaceParam(movieId.toString())).body()
    }
}