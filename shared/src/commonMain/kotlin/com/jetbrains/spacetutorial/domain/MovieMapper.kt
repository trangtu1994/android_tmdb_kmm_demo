package com.jetbrains.spacetutorial.domain

import com.example.simpletmdbapp2.kotinext.safe
import com.example.simpletmdbapp2.model.MovieDetail
import com.jetbrains.spacetutorial.entities.MovieDetailEntity
import com.jetbrains.spacetutorial.model.Movie
import com.jetbrains.spacetutorial.entities.MovieEntity
import com.jetbrains.spacetutorial.kotinext.safe
import com.jetbrains.spacetutorial.model.PickingSize


class MovieMapperImp(
    val configurationRepo: CommonConfigurationRepository
): MovieEntityMapper {

    override fun fromEntitiesToMovies(entities: List<MovieEntity>): List<Movie> {
        return entities.map { fromEntityToMovie(it) }
    }

    override fun fromEntityToMovie(entity: MovieEntity): Movie {
        val it = entity
        return Movie(it.id.safe(),
            name = it.title ?: it.orgTitle.safe(),
            description = it.overview.safe(),
            backdrop = createImageUrl(it.backdropPath,  pickingSize = PickingSize.S_700).safe(),
            poster = createImageUrl(it.posterPath, pickingSize = PickingSize.S_700).safe(),
            year = it.releaseDate.safe(),
            vote = it.voteAverage.safe().toFloat()
        )
    }

    override fun fromEntityToDetailMovie(id: Long, entity: MovieDetailEntity): MovieDetail {
        return entity.let {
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

    private fun createImageUrl(url: String?,
                               isDefaultSize: Boolean = false,
                               pickingSize: PickingSize = PickingSize.S_SMALLEST): String? {
        url ?: return null
        val config = configurationRepo.getCachedConfiguration()
        val baseUrl = config.imageBase
        val size =(if (isDefaultSize) config.profileSizes else config.movieSizes)
            .firstOrNull { it.pickingSize == pickingSize }?.value ?: PickingSize.ORIGINAL.value
        return "$baseUrl${size}$url"
    }

}