package com.example.data.repository

import com.example.data.model.CalendarReleaseItem
import com.example.data.model.CommandRequest
import com.example.data.model.CommandResponse
import com.example.data.model.InstanceType
import com.example.data.model.MovieAddRequest
import com.example.data.model.QualityProfile
import com.example.data.model.QueueItem
import com.example.data.model.RadarrMovie
import com.example.data.model.RootFolder
import com.example.data.model.SeriesAddRequest
import com.example.data.model.ServerInstance
import com.example.data.model.SonarrSeries
import com.example.data.model.SystemStatus
import com.example.network.ArrHttpClientFactory
import com.example.network.ArrImageHelper
import com.example.network.RadarrApi
import com.example.network.SonarrApi
import com.example.utils.Formatters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

class ArrRepository {

    private val radarrApiCache = ConcurrentHashMap<String, RadarrApi>()
    private val sonarrApiCache = ConcurrentHashMap<String, SonarrApi>()

    private fun getRadarrApi(instance: ServerInstance): RadarrApi {
        return radarrApiCache.getOrPut(instance.id) {
            val client = ArrHttpClientFactory.createOkHttpClient(
                encryptedApiKey = instance.encryptedApiKey,
                basicAuthUsername = instance.basicAuthUsername,
                encryptedBasicAuthPassword = instance.encryptedBasicAuthPassword,
                allowSelfSignedCerts = instance.allowSelfSignedCerts
            )
            val retrofit = ArrHttpClientFactory.createRetrofit(instance.baseUrl, client)
            retrofit.create(RadarrApi::class.java)
        }
    }

    private fun getSonarrApi(instance: ServerInstance): SonarrApi {
        return sonarrApiCache.getOrPut(instance.id) {
            val client = ArrHttpClientFactory.createOkHttpClient(
                encryptedApiKey = instance.encryptedApiKey,
                basicAuthUsername = instance.basicAuthUsername,
                encryptedBasicAuthPassword = instance.encryptedBasicAuthPassword,
                allowSelfSignedCerts = instance.allowSelfSignedCerts
            )
            val retrofit = ArrHttpClientFactory.createRetrofit(instance.baseUrl, client)
            retrofit.create(SonarrApi::class.java)
        }
    }

    fun invalidateCache(instanceId: String) {
        radarrApiCache.remove(instanceId)
        sonarrApiCache.remove(instanceId)
    }

    suspend fun getSystemStatus(instance: ServerInstance): SystemStatus = withContext(Dispatchers.IO) {
        when (instance.type) {
            InstanceType.RADARR -> getRadarrApi(instance).getSystemStatus()
            InstanceType.SONARR -> getSonarrApi(instance).getSystemStatus()
        }
    }

    suspend fun getRootFolders(instance: ServerInstance): List<RootFolder> = withContext(Dispatchers.IO) {
        when (instance.type) {
            InstanceType.RADARR -> getRadarrApi(instance).getRootFolders()
            InstanceType.SONARR -> getSonarrApi(instance).getRootFolders()
        }
    }

    suspend fun getQualityProfiles(instance: ServerInstance): List<QualityProfile> = withContext(Dispatchers.IO) {
        when (instance.type) {
            InstanceType.RADARR -> getRadarrApi(instance).getQualityProfiles()
            InstanceType.SONARR -> getSonarrApi(instance).getQualityProfiles()
        }
    }

    suspend fun getMovies(instance: ServerInstance): List<RadarrMovie> = withContext(Dispatchers.IO) {
        getRadarrApi(instance).getMovies()
    }

    suspend fun getSeries(instance: ServerInstance): List<SonarrSeries> = withContext(Dispatchers.IO) {
        getSonarrApi(instance).getSeries()
    }

    suspend fun lookupMovies(instance: ServerInstance, query: String): List<RadarrMovie> = withContext(Dispatchers.IO) {
        getRadarrApi(instance).lookupMovie(query)
    }

    suspend fun lookupSeries(instance: ServerInstance, query: String): List<SonarrSeries> = withContext(Dispatchers.IO) {
        getSonarrApi(instance).lookupSeries(query)
    }

    suspend fun addMovie(instance: ServerInstance, request: MovieAddRequest): RadarrMovie = withContext(Dispatchers.IO) {
        getRadarrApi(instance).addMovie(request)
    }

    suspend fun addSeries(instance: ServerInstance, request: SeriesAddRequest): SonarrSeries = withContext(Dispatchers.IO) {
        getSonarrApi(instance).addSeries(request)
    }

    suspend fun toggleMovieMonitored(instance: ServerInstance, movie: RadarrMovie, monitored: Boolean): RadarrMovie = withContext(Dispatchers.IO) {
        val updated = movie.copy(monitored = monitored)
        getRadarrApi(instance).updateMovie(movie.id, updated)
    }

    suspend fun toggleSeriesMonitored(instance: ServerInstance, series: SonarrSeries, monitored: Boolean): SonarrSeries = withContext(Dispatchers.IO) {
        val updated = series.copy(monitored = monitored)
        getSonarrApi(instance).updateSeries(series.id, updated)
    }

    suspend fun triggerMovieSearch(instance: ServerInstance, movieId: Int): CommandResponse = withContext(Dispatchers.IO) {
        getRadarrApi(instance).executeCommand(
            CommandRequest(name = "MoviesSearch", movieIds = listOf(movieId))
        )
    }

    suspend fun triggerSeriesSearch(instance: ServerInstance, seriesId: Int): CommandResponse = withContext(Dispatchers.IO) {
        getSonarrApi(instance).executeCommand(
            CommandRequest(name = "SeriesSearch", seriesId = seriesId)
        )
    }

    suspend fun deleteMovie(instance: ServerInstance, movieId: Int, deleteFiles: Boolean) = withContext(Dispatchers.IO) {
        getRadarrApi(instance).deleteMovie(movieId, deleteFiles)
    }

    suspend fun deleteSeries(instance: ServerInstance, seriesId: Int, deleteFiles: Boolean) = withContext(Dispatchers.IO) {
        getSonarrApi(instance).deleteSeries(seriesId, deleteFiles)
    }

    suspend fun getQueue(instance: ServerInstance): List<QueueItem> = withContext(Dispatchers.IO) {
        when (instance.type) {
            InstanceType.RADARR -> getRadarrApi(instance).getQueue(page = 1, pageSize = 100).records
            InstanceType.SONARR -> getSonarrApi(instance).getQueue(page = 1, pageSize = 100).records
        }
    }

    suspend fun getCalendar(instance: ServerInstance, startIso: String, endIso: String): List<CalendarReleaseItem> = withContext(Dispatchers.IO) {
        when (instance.type) {
            InstanceType.RADARR -> {
                val movies = getRadarrApi(instance).getCalendar(startIso, endIso)
                movies.map { movie ->
                    val releaseDate = movie.digitalRelease ?: movie.physicalRelease ?: movie.inCinemas ?: ""
                    CalendarReleaseItem(
                        id = movie.id.toString(),
                        title = movie.title ?: "Untitled Movie",
                        subtitle = "${movie.year ?: ""} • ${movie.status ?: "Announced"}",
                        dateUtc = releaseDate,
                        formattedDate = Formatters.formatDate(releaseDate),
                        isMovie = true,
                        monitored = movie.monitored,
                        hasFile = movie.hasFile,
                        posterUrl = ArrImageHelper.getPosterUrl(movie.images, instance),
                        overview = movie.overview
                    )
                }
            }
            InstanceType.SONARR -> {
                val episodes = getSonarrApi(instance).getCalendar(startIso, endIso)
                episodes.map { ep ->
                    val seriesTitle = ep.series?.title ?: "TV Series"
                    val epNumberFormatted = "S%02dE%02d".format(Locale.US, ep.seasonNumber ?: 0, ep.episodeNumber ?: 0)
                    val epTitle = ep.title ?: "Episode"
                    CalendarReleaseItem(
                        id = ep.id.toString(),
                        title = seriesTitle,
                        subtitle = "$epNumberFormatted - $epTitle",
                        dateUtc = ep.airDateUtc ?: "",
                        formattedDate = Formatters.formatDate(ep.airDateUtc),
                        isMovie = false,
                        monitored = ep.monitored,
                        hasFile = ep.hasFile,
                        posterUrl = ArrImageHelper.getPosterUrl(ep.series?.images, instance),
                        overview = ep.overview
                    )
                }
            }
        }
    }
}
