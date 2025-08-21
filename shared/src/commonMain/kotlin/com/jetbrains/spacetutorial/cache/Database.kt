package com.jetbrains.spacetutorial.cache

import com.example.simpletmdbapp2.kotinext.safe
import com.jetbrains.spacetutorial.kotinext.safe
import com.jetbrains.spacetutorial.entities.DetailCollectionEntity
import com.jetbrains.spacetutorial.entities.MovieDetailEntity
import com.jetbrains.spacetutorial.entities.MovieEntity
import com.jetbrains.spacetutorial.entity.Links
import com.jetbrains.spacetutorial.entity.Patch
import com.jetbrains.spacetutorial.entity.RocketLaunch

internal class Database(databaseDriverFactory: DatabaseDriverFactory) {
    private val database = AppDatabase(databaseDriverFactory.createDriver())
    private val dbQuery = database.appDatabaseQueries

    internal fun getAllLaunches(): List<RocketLaunch> {
        return dbQuery.selectAllLaunchesInfo(::mapLaunchSelecting).executeAsList()
    }

    private fun mapLaunchSelecting(
        flightNumber: Long,
        missionName: String,
        details: String?,
        launchSuccess: Boolean?,
        launchDateUTC: String,
        patchUrlSmall: String?,
        patchUrlLarge: String?,
        articleUrl: String?
    ): RocketLaunch {
        return RocketLaunch(
            flightNumber = flightNumber.toInt(),
            missionName = missionName,
            details = details,
            launchDateUTC = launchDateUTC,
            launchSuccess = launchSuccess,
            links = Links(
                patch = Patch(
                    small = patchUrlSmall,
                    large = patchUrlLarge
                ),
                article = articleUrl
            )
        )
    }

    internal fun clearAndCreateLaunches(launches: List<RocketLaunch>) {
        dbQuery.transaction {
            dbQuery.removeAllLaunches()
            launches.forEach { launch ->
                dbQuery.insertLaunch(
                    flightNumber = launch.flightNumber.toLong(),
                    missionName = launch.missionName,
                    details = launch.details,
                    launchSuccess = launch.launchSuccess ?: false,
                    launchDateUTC = launch.launchDateUTC,
                    patchUrlSmall = launch.links.patch?.small,
                    patchUrlLarge = launch.links.patch?.large,
                    articleUrl = launch.links.article
                )
            }
        }
    }

    internal fun getAllMovies(): List<MovieEntity> {
        return dbQuery.selectAllMovies(::mapToMovie).executeAsList()
    }

    private fun mapToMovie(
        id: Long,
        backdropPath: String?,
        posterPath: String?,
        popularity: Double?,
        title: String,
        orgTitle: String,
        overview: String?,
        releaseDate: String?,
        voteAverage: Double?
    ): MovieEntity {
        return MovieEntity(
            id = id,
            title = title,
            backdropPath = backdropPath,
            posterPath = posterPath,
            popularity = popularity.safe().toFloat(),
            orgTitle = orgTitle,
            overview = overview.safe(), adult = false, video = false,
            genreIds = emptyList(),
            releaseDate = releaseDate.safe(),
            voteAverage = voteAverage.safe()
        )
    }

    internal fun clearAndCreateMovie(movies: List<MovieEntity>) {
        dbQuery.transaction {
            dbQuery.removeAllMovies()
            movies.forEach { movie ->
                dbQuery.insertMovie(
                    movie.id ?: 0, movie.backdropPath, movie.posterPath,
                    movie.popularity.safe().toDouble(), movie.title.safe(), movie.orgTitle.safe(),
                    movie.overview,
                    movie.releaseDate,
                    movie.voteAverage
                )
            }
        }
    }

    internal fun insertMovieDetail(movieDetail: MovieDetailEntity) {
        dbQuery.insertCollection(
            movieDetail.belongCollection?.id ?: 0,
            movieDetail.belongCollection?.name ?: "",
            movieDetail.belongCollection?.posterPath ?: "",
            movieDetail.belongCollection?.backdropPath ?: "",
        )

        dbQuery.insertMovieDetai(
            movieDetail.id,
            movieDetail.backdropPath,
            movieDetail.budget,
            movieDetail.belongCollection?.id ?: 0,
            movieDetail.homepage,
            movieDetail.originCountry?.joinToString(","),
            movieDetail.originLanguage,
            movieDetail.originTitle,
            movieDetail.overview,
            movieDetail.posterPath,
            movieDetail.popularity?.toDouble(),
            movieDetail.releaseDate,
            movieDetail.revenue,
            movieDetail.runtime?.toLong(),
            movieDetail.status,
            movieDetail.title,
            movieDetail.tagline,
            movieDetail.voteAverage?.toDouble(),
            movieDetail.voteCount?.toDouble(),
        )
    }

    internal fun getMovieById(id: Long): MovieDetailEntity? {
        val movie = dbQuery.selectMoviesDetailById(id).executeAsOneOrNull()
        movie ?: return null
        val collection = dbQuery.selectCollectionById(movie.collectionId_).executeAsOneOrNull()
        return mapToMovieDetail(id, movie, mapToCollection(collection))
    }

    private fun mapToCollection(collectionEntity: CollectionEntity?): DetailCollectionEntity? {
        return collectionEntity?.let {
            DetailCollectionEntity(
                it.id, it.name, it.backdropPath, it.backdropPath
            )
        }
    }

    private fun mapToMovieDetail(id: Long,
                                 dbEntity: SelectMoviesDetailById,
                                 collectionEntity: DetailCollectionEntity?
    ): MovieDetailEntity {
        return MovieDetailEntity(
            id= id,
            title = dbEntity.title,
            backdropPath = dbEntity.backdropPath,
            posterPath = dbEntity.posterPath,
            popularity = dbEntity.popularity.safe().toFloat(),
            originTitle = dbEntity.originTitle,
            overview = dbEntity.overview.safe(),
            belongCollection = collectionEntity,
            budget = dbEntity.budget,
            homepage = dbEntity.homepage,
            originCountry = dbEntity.originCountry?.split(","),
            originLanguage = dbEntity.originLanguage,
            releaseDate = dbEntity.releaseDate,
            revenue = dbEntity.revenue,
            runtime = dbEntity.runtime?.toInt(),
            status = dbEntity.status,
            tagline = dbEntity.tagline,
            voteAverage = dbEntity.voteAverage.safe().toFloat(),
            voteCount = dbEntity.voteCount.safe().toFloat(),
            genres = emptyList(),
            spokenLanguages = emptyList(),
            productionCompanies = emptyList(),
            productionCountries = emptyList()
        )
    }
}