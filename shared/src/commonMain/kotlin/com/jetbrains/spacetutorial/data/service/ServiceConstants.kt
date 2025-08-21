package com.jetbrains.spacetutorial.data.service

object ServiceConstants {

    const val HOST = "https://api.themoviedb.org/3/"
    const val COMMON_CONFIG = "configuration"
    const val MOVIES_TRENDING = "trending/movie/day?language=en-US"
    const val MOVIES_SEARCH = "search/movie?query={@param}&include_adult=false&language=en-US&page=1"
    const val MOVIE_DETAIL = "movie/{@param}?language=en-US"

}