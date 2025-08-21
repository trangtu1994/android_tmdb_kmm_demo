package com.jetbrains.spacetutorial.domain

import com.example.simpletmdbapp2.model.MovieDetail
import com.jetbrains.spacetutorial.entities.MovieDetailEntity
import com.jetbrains.spacetutorial.model.Movie
import com.jetbrains.spacetutorial.entities.MovieEntity

interface MovieEntityMapper {
    fun fromEntitiesToMovies(entities: List<MovieEntity>): List<Movie>
    fun fromEntityToMovie(entity: MovieEntity): Movie

    fun fromEntityToDetailMovie(id: Long, entity: MovieDetailEntity): MovieDetail
}
