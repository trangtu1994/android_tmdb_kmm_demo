package com.jetbrains.spacetutorial.data.database

import com.jetbrains.spacetutorial.cache.Database
import com.jetbrains.spacetutorial.cache.DatabaseDriverFactory
import com.jetbrains.spacetutorial.entities.MovieDetailEntity
import com.jetbrains.spacetutorial.entities.MovieEntity

class MovieLocalService(databaseDriverFactory: DatabaseDriverFactory) {

    private val database: Database = Database(databaseDriverFactory)

    fun cacheMovieEntities(entities: List<MovieEntity>) {
        database.clearAndCreateMovie(entities)
    }

    fun getCachedMovies(): List<MovieEntity> {
        return database.getAllMovies()
    }

    fun getMovieDetailById(id: Long): MovieDetailEntity? {
        return database.getMovieById(id)
    }

    fun cacheMovieDetail(movieDetail: MovieDetailEntity) {
        database.insertMovieDetail(movieDetail)
    }
}