package com.jetbrains.spacetutorial.domain

import com.jetbrains.spacetutorial.model.Movie
import com.example.simpletmdbapp2.model.MovieDetail
import com.example.simpletmdbapp2.model.PagingModel
import com.jetbrains.spacetutorial.entities.MovieEntity
import com.jetbrains.spacetutorial.entities.PagingResponse

interface MovieRepository  {

    suspend fun getFavoriteMovies(searchTerm: String, isNoFromCache: Boolean): PagingModel<Movie>
    suspend fun getAllMovies(isNoFromCache: Boolean): List<Movie>
    suspend fun getMovie(id: Long, isNoFromCache: Boolean): MovieDetail?
    suspend fun searchMovies(searchTerm: String): PagingResponse<MovieEntity>
    suspend fun cacheMovies(movieEntities: List<MovieEntity>)
}