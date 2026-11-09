package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.CalendarReleaseItem
import com.example.data.model.InstanceType
import com.example.data.model.MovieAddOptions
import com.example.data.model.MovieAddRequest
import com.example.data.model.QualityProfile
import com.example.data.model.QueueItem
import com.example.data.model.RadarrMovie
import com.example.data.model.RootFolder
import com.example.data.model.SeriesAddOptions
import com.example.data.model.SeriesAddRequest
import com.example.data.model.ServerInstance
import com.example.data.model.SonarrSeries
import com.example.data.model.SystemStatus
import com.example.data.repository.ArrRepository
import com.example.data.repository.InstanceRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

enum class ThemeMode {
    SYSTEM, DARK, LIGHT
}

class ArrViewModel(
    private val instanceRepository: InstanceRepository,
    private val arrRepository: ArrRepository
) : ViewModel() {

    val instances: StateFlow<List<ServerInstance>> = instanceRepository.allInstances
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeInstance: StateFlow<ServerInstance?> = instanceRepository.activeInstance

    private val _themeMode = MutableStateFlow(ThemeMode.DARK)
    val themeMode: StateFlow<ThemeMode> = _themeMode.asStateFlow()

    // --- Library State ---
    private val _movies = MutableStateFlow<List<RadarrMovie>>(emptyList())
    val movies: StateFlow<List<RadarrMovie>> = _movies.asStateFlow()

    private val _series = MutableStateFlow<List<SonarrSeries>>(emptyList())
    val series: StateFlow<List<SonarrSeries>> = _series.asStateFlow()

    private val _libraryLoading = MutableStateFlow(false)
    val libraryLoading: StateFlow<Boolean> = _libraryLoading.asStateFlow()

    private val _libraryError = MutableStateFlow<String?>(null)
    val libraryError: StateFlow<String?> = _libraryError.asStateFlow()

    private val _librarySearchFilter = MutableStateFlow("")
    val librarySearchFilter: StateFlow<String> = _librarySearchFilter.asStateFlow()

    private val _libraryMonitoredFilter = MutableStateFlow<Boolean?>(null)
    val libraryMonitoredFilter: StateFlow<Boolean?> = _libraryMonitoredFilter.asStateFlow()

    // --- Search & Add State ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResultsMovies = MutableStateFlow<List<RadarrMovie>>(emptyList())
    val searchResultsMovies: StateFlow<List<RadarrMovie>> = _searchResultsMovies.asStateFlow()

    private val _searchResultsSeries = MutableStateFlow<List<SonarrSeries>>(emptyList())
    val searchResultsSeries: StateFlow<List<SonarrSeries>> = _searchResultsSeries.asStateFlow()

    private val _searchLoading = MutableStateFlow(false)
    val searchLoading: StateFlow<Boolean> = _searchLoading.asStateFlow()

    private val _searchError = MutableStateFlow<String?>(null)
    val searchError: StateFlow<String?> = _searchError.asStateFlow()

    private val _rootFolders = MutableStateFlow<List<RootFolder>>(emptyList())
    val rootFolders: StateFlow<List<RootFolder>> = _rootFolders.asStateFlow()

    private val _qualityProfiles = MutableStateFlow<List<QualityProfile>>(emptyList())
    val qualityProfiles: StateFlow<List<QualityProfile>> = _qualityProfiles.asStateFlow()

    private val _isAdding = MutableStateFlow(false)
    val isAdding: StateFlow<Boolean> = _isAdding.asStateFlow()

    private val _actionFeedback = MutableStateFlow<String?>(null)
    val actionFeedback: StateFlow<String?> = _actionFeedback.asStateFlow()

    // --- Activity State (Queue & Calendar) ---
    private val _queueItems = MutableStateFlow<List<QueueItem>>(emptyList())
    val queueItems: StateFlow<List<QueueItem>> = _queueItems.asStateFlow()

    private val _queueLoading = MutableStateFlow(false)
    val queueLoading: StateFlow<Boolean> = _queueLoading.asStateFlow()

    private val _queueError = MutableStateFlow<String?>(null)
    val queueError: StateFlow<String?> = _queueError.asStateFlow()

    private val _calendarItems = MutableStateFlow<List<CalendarReleaseItem>>(emptyList())
    val calendarItems: StateFlow<List<CalendarReleaseItem>> = _calendarItems.asStateFlow()

    private val _calendarLoading = MutableStateFlow(false)
    val calendarLoading: StateFlow<Boolean> = _calendarLoading.asStateFlow()

    private val _calendarError = MutableStateFlow<String?>(null)
    val calendarError: StateFlow<String?> = _calendarError.asStateFlow()

    private var searchJob: Job? = null

    init {
        // Observe active instance changes and refresh data
        viewModelScope.launch {
            activeInstance.collectLatest { inst ->
                if (inst != null) {
                    loadServerMetadata(inst)
                    refreshLibrary()
                    refreshQueue()
                    refreshCalendar()
                } else {
                    _movies.value = emptyList()
                    _series.value = emptyList()
                    _queueItems.value = emptyList()
                    _calendarItems.value = emptyList()
                }
            }
        }

        // Setup debounced search listener
        setupDebouncedSearch()
    }

    @OptIn(FlowPreview::class)
    private fun setupDebouncedSearch() {
        viewModelScope.launch {
            _searchQuery
                .debounce(400)
                .collectLatest { query ->
                    val inst = activeInstance.value
                    if (query.trim().length >= 2 && inst != null) {
                        performSearch(query.trim(), inst)
                    } else if (query.trim().isEmpty()) {
                        _searchResultsMovies.value = emptyList()
                        _searchResultsSeries.value = emptyList()
                        _searchLoading.value = false
                        _searchError.value = null
                    }
                }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }

    fun setLibrarySearchFilter(filter: String) {
        _librarySearchFilter.value = filter
    }

    fun setLibraryMonitoredFilter(monitored: Boolean?) {
        _libraryMonitoredFilter.value = monitored
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearActionFeedback() {
        _actionFeedback.value = null
    }

    fun switchActiveInstance(instance: ServerInstance) {
        viewModelScope.launch {
            instanceRepository.setActiveInstance(instance)
        }
    }

    fun setAsDefaultInstance(id: String) {
        viewModelScope.launch {
            instanceRepository.setAsDefault(id)
        }
    }

    fun saveInstance(
        id: String?,
        name: String,
        type: InstanceType,
        baseUrl: String,
        apiKey: String,
        basicAuthUser: String?,
        basicAuthPass: String?,
        allowSelfSigned: Boolean,
        defaultRoot: String? = null,
        defaultProfile: Int? = null,
        isDefault: Boolean = false
    ) {
        viewModelScope.launch {
            val saved = instanceRepository.saveInstance(
                id = id,
                name = name,
                type = type,
                baseUrl = baseUrl,
                plainApiKey = apiKey,
                basicAuthUsername = basicAuthUser,
                plainBasicAuthPassword = basicAuthPass,
                allowSelfSignedCerts = allowSelfSigned,
                defaultRootFolder = defaultRoot,
                defaultQualityProfileId = defaultProfile,
                isDefault = isDefault
            )
            arrRepository.invalidateCache(saved.id)
            testInstanceConnection(saved)
        }
    }

    fun deleteInstance(id: String) {
        viewModelScope.launch {
            arrRepository.invalidateCache(id)
            instanceRepository.deleteInstance(id)
        }
    }

    suspend fun testInstanceConnection(instance: ServerInstance): Pair<Boolean, String> {
        val result = instanceRepository.testConnection(instance)
        return if (result.isSuccess) {
            val status = result.getOrNull()
            val ver = status?.version ?: "OK"
            val app = status?.appName ?: instance.type.displayName
            Pair(true, "Connected to $app (v$ver)")
        } else {
            val error = result.exceptionOrNull()?.localizedMessage ?: "Connection error"
            Pair(false, error)
        }
    }

    fun updateInstanceDefaults(instanceId: String, rootFolder: String?, qualityProfileId: Int?) {
        viewModelScope.launch {
            instanceRepository.updateDefaults(instanceId, rootFolder, qualityProfileId)
            _actionFeedback.value = "Default settings updated"
        }
    }

    fun loadServerMetadata(instance: ServerInstance) {
        viewModelScope.launch {
            try {
                val folders = arrRepository.getRootFolders(instance)
                _rootFolders.value = folders
            } catch (_: Exception) {}

            try {
                val profiles = arrRepository.getQualityProfiles(instance)
                _qualityProfiles.value = profiles
            } catch (_: Exception) {}
        }
    }

    fun refreshLibrary() {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            _libraryLoading.value = true
            _libraryError.value = null
            try {
                when (inst.type) {
                    InstanceType.RADARR -> {
                        val movieList = arrRepository.getMovies(inst)
                        _movies.value = movieList.sortedBy { it.title }
                    }
                    InstanceType.SONARR -> {
                        val seriesList = arrRepository.getSeries(inst)
                        _series.value = seriesList.sortedBy { it.title }
                    }
                }
            } catch (e: Exception) {
                _libraryError.value = e.localizedMessage ?: "Failed to fetch library"
            } finally {
                _libraryLoading.value = false
            }
        }
    }

    private fun performSearch(query: String, instance: ServerInstance) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _searchLoading.value = true
            _searchError.value = null
            try {
                when (instance.type) {
                    InstanceType.RADARR -> {
                        val results = arrRepository.lookupMovies(instance, query)
                        _searchResultsMovies.value = results
                    }
                    InstanceType.SONARR -> {
                        val results = arrRepository.lookupSeries(instance, query)
                        _searchResultsSeries.value = results
                    }
                }
            } catch (e: Exception) {
                _searchError.value = e.localizedMessage ?: "Failed to perform lookup"
            } finally {
                _searchLoading.value = false
            }
        }
    }

    fun addMovie(
        movie: RadarrMovie,
        rootFolderPath: String,
        qualityProfileId: Int,
        monitored: Boolean,
        minimumAvailability: String,
        searchOnAdd: Boolean,
        onComplete: (Boolean, String) -> Unit
    ) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            _isAdding.value = true
            try {
                val request = MovieAddRequest(
                    title = movie.title ?: "Untitled",
                    qualityProfileId = qualityProfileId,
                    titleSlug = movie.titleSlug ?: movie.title?.lowercase()?.replace(" ", "-") ?: "movie",
                    images = movie.images,
                    tmdbId = movie.tmdbId ?: 0,
                    year = movie.year ?: 0,
                    rootFolderPath = rootFolderPath,
                    monitored = monitored,
                    minimumAvailability = minimumAvailability,
                    addOptions = MovieAddOptions(searchForMovie = searchOnAdd)
                )
                arrRepository.addMovie(inst, request)
                _actionFeedback.value = "Added \"${movie.title}\" to Radarr"
                refreshLibrary()
                onComplete(true, "Successfully added to library")
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Failed to add movie"
                _actionFeedback.value = msg
                onComplete(false, msg)
            } finally {
                _isAdding.value = false
            }
        }
    }

    fun addSeries(
        series: SonarrSeries,
        rootFolderPath: String,
        qualityProfileId: Int,
        monitored: Boolean,
        seriesType: String,
        seasonMonitoring: String,
        searchOnAdd: Boolean,
        onComplete: (Boolean, String) -> Unit
    ) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            _isAdding.value = true
            try {
                val request = SeriesAddRequest(
                    title = series.title ?: "Untitled",
                    qualityProfileId = qualityProfileId,
                    titleSlug = series.titleSlug ?: series.title?.lowercase()?.replace(" ", "-") ?: "series",
                    images = series.images,
                    tvdbId = series.tvdbId ?: 0,
                    year = series.year ?: 0,
                    rootFolderPath = rootFolderPath,
                    monitored = monitored,
                    seriesType = seriesType,
                    seasonFolder = true,
                    seasons = series.seasons,
                    addOptions = SeriesAddOptions(
                        searchForMissingEpisodes = searchOnAdd,
                        monitor = seasonMonitoring
                    )
                )
                arrRepository.addSeries(inst, request)
                _actionFeedback.value = "Added \"${series.title}\" to Sonarr"
                refreshLibrary()
                onComplete(true, "Successfully added to library")
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Failed to add series"
                _actionFeedback.value = msg
                onComplete(false, msg)
            } finally {
                _isAdding.value = false
            }
        }
    }

    fun toggleMovieMonitored(movie: RadarrMovie) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            try {
                val updated = arrRepository.toggleMovieMonitored(inst, movie, !movie.monitored)
                _movies.value = _movies.value.map { if (it.id == updated.id) updated else it }
                _actionFeedback.value = "Monitoring ${if (updated.monitored) "enabled" else "disabled"}"
            } catch (e: Exception) {
                _actionFeedback.value = "Error updating monitoring: ${e.localizedMessage}"
            }
        }
    }

    fun toggleSeriesMonitored(series: SonarrSeries) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            try {
                val updated = arrRepository.toggleSeriesMonitored(inst, series, !series.monitored)
                _series.value = _series.value.map { if (it.id == updated.id) updated else it }
                _actionFeedback.value = "Monitoring ${if (updated.monitored) "enabled" else "disabled"}"
            } catch (e: Exception) {
                _actionFeedback.value = "Error updating monitoring: ${e.localizedMessage}"
            }
        }
    }

    fun triggerSearch(id: Int, isMovie: Boolean) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            try {
                if (isMovie) {
                    arrRepository.triggerMovieSearch(inst, id)
                } else {
                    arrRepository.triggerSeriesSearch(inst, id)
                }
                _actionFeedback.value = "Search command queued"
            } catch (e: Exception) {
                _actionFeedback.value = "Failed to trigger search: ${e.localizedMessage}"
            }
        }
    }

    fun deleteMovie(movieId: Int, deleteFiles: Boolean) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            try {
                arrRepository.deleteMovie(inst, movieId, deleteFiles)
                _movies.value = _movies.value.filter { it.id != movieId }
                _actionFeedback.value = "Movie removed from Radarr"
            } catch (e: Exception) {
                _actionFeedback.value = "Failed to delete: ${e.localizedMessage}"
            }
        }
    }

    fun deleteSeries(seriesId: Int, deleteFiles: Boolean) {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            try {
                arrRepository.deleteSeries(inst, seriesId, deleteFiles)
                _series.value = _series.value.filter { it.id != seriesId }
                _actionFeedback.value = "Series removed from Sonarr"
            } catch (e: Exception) {
                _actionFeedback.value = "Failed to delete: ${e.localizedMessage}"
            }
        }
    }

    fun refreshQueue() {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            _queueLoading.value = true
            _queueError.value = null
            try {
                val queue = arrRepository.getQueue(inst)
                _queueItems.value = queue
            } catch (e: Exception) {
                _queueError.value = e.localizedMessage ?: "Failed to fetch download queue"
            } finally {
                _queueLoading.value = false
            }
        }
    }

    fun refreshCalendar() {
        val inst = activeInstance.value ?: return
        viewModelScope.launch {
            _calendarLoading.value = true
            _calendarError.value = null
            try {
                val sdf = SimpleDateFormat("yyyy-MM-dd'T'00:00:00'Z'", Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }
                val cal = Calendar.getInstance()
                cal.add(Calendar.DAY_OF_YEAR, -2) // Past 2 days
                val startIso = sdf.format(cal.time)
                cal.add(Calendar.DAY_OF_YEAR, 32) // Next 30 days
                val endIso = sdf.format(cal.time)

                val items = arrRepository.getCalendar(inst, startIso, endIso)
                _calendarItems.value = items.sortedBy { it.dateUtc }
            } catch (e: Exception) {
                _calendarError.value = e.localizedMessage ?: "Failed to fetch calendar releases"
            } finally {
                _calendarLoading.value = false
            }
        }
    }

    fun isMovieInLibrary(tmdbId: Int?): Boolean {
        if (tmdbId == null || tmdbId == 0) return false
        return _movies.value.any { it.tmdbId == tmdbId }
    }

    fun isSeriesInLibrary(tvdbId: Int?): Boolean {
        if (tvdbId == null || tvdbId == 0) return false
        return _series.value.any { it.tvdbId == tvdbId }
    }
}

class ArrViewModelFactory(
    private val instanceRepository: InstanceRepository,
    private val arrRepository: ArrRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ArrViewModel::class.java)) {
            return ArrViewModel(instanceRepository, arrRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
