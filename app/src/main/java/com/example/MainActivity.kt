package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ServerInstance
import com.example.ui.components.ArrBottomNav
import com.example.ui.components.ArrScreen
import com.example.ui.components.ArrTopBar
import com.example.ui.screens.activity.ActivityScreen
import com.example.ui.screens.instances.InstanceEditDialog
import com.example.ui.screens.instances.InstanceListScreen
import com.example.ui.screens.library.LibraryScreen
import com.example.ui.screens.search.SearchScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.theme.ArrMateTheme
import com.example.ui.viewmodel.ArrViewModel
import com.example.ui.viewmodel.ArrViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: ArrViewModel by viewModels {
        ArrViewModelFactory(
            instanceRepository = (application as ArrMateApp).instanceRepository,
            arrRepository = (application as ArrMateApp).arrRepository
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()

            ArrMateTheme(themeMode = themeMode) {
                ArrMateMainContent(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun ArrMateMainContent(viewModel: ArrViewModel) {
    val instances by viewModel.instances.collectAsStateWithLifecycle()
    val activeInstance by viewModel.activeInstance.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val actionFeedback by viewModel.actionFeedback.collectAsStateWithLifecycle()

    // Navigation Screen State
    var currentScreen by remember { mutableStateOf(ArrScreen.LIBRARY) }

    // Dialog & overlay states
    var showInstanceEditor by remember { mutableStateOf(false) }
    var instanceToEdit by remember { mutableStateOf<ServerInstance?>(null) }
    var showServerManagerScreen by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    // Show feedback snackbar whenever an action occurs
    LaunchedEffect(actionFeedback) {
        actionFeedback?.let { msg ->
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearActionFeedback()
        }
    }

    // Auto-prompt to add server if zero servers exist on first launch
    LaunchedEffect(instances) {
        if (instances.isEmpty()) {
            showServerManagerScreen = true
        }
    }

    // Back button handling
    BackHandler(enabled = showServerManagerScreen && instances.isNotEmpty()) {
        showServerManagerScreen = false
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            if (!showServerManagerScreen) {
                ArrTopBar(
                    activeInstance = activeInstance,
                    allInstances = instances,
                    onSelectInstance = { inst -> viewModel.switchActiveInstance(inst) },
                    onAddNewInstance = {
                        instanceToEdit = null
                        showInstanceEditor = true
                    },
                    onRefresh = {
                        when (currentScreen) {
                            ArrScreen.LIBRARY -> viewModel.refreshLibrary()
                            ArrScreen.SEARCH -> activeInstance?.let { viewModel.loadServerMetadata(it) }
                            ArrScreen.ACTIVITY -> {
                                viewModel.refreshQueue()
                                viewModel.refreshCalendar()
                            }
                            ArrScreen.SETTINGS -> activeInstance?.let { viewModel.loadServerMetadata(it) }
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (!showServerManagerScreen) {
                ArrBottomNav(
                    currentScreen = currentScreen,
                    onScreenSelected = { screen -> currentScreen = screen }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (showServerManagerScreen) {
                InstanceListScreen(
                    instances = instances,
                    activeInstance = activeInstance,
                    onSelectInstance = { inst ->
                        viewModel.switchActiveInstance(inst)
                        showServerManagerScreen = false
                    },
                    onSetDefaultInstance = { id -> viewModel.setAsDefaultInstance(id) },
                    onDeleteInstance = { id -> viewModel.deleteInstance(id) },
                    onTestInstance = { inst -> viewModel.testInstanceConnection(inst) },
                    onAddOrEditInstance = { inst ->
                        instanceToEdit = inst
                        showInstanceEditor = true
                    }
                )
            } else {
                when (currentScreen) {
                    ArrScreen.LIBRARY -> {
                        val movies by viewModel.movies.collectAsStateWithLifecycle()
                        val series by viewModel.series.collectAsStateWithLifecycle()
                        val libraryLoading by viewModel.libraryLoading.collectAsStateWithLifecycle()
                        val libraryError by viewModel.libraryError.collectAsStateWithLifecycle()
                        val searchFilter by viewModel.librarySearchFilter.collectAsStateWithLifecycle()
                        val monitoredFilter by viewModel.libraryMonitoredFilter.collectAsStateWithLifecycle()

                        LibraryScreen(
                            activeInstance = activeInstance,
                            movies = movies,
                            series = series,
                            isLoading = libraryLoading,
                            errorMessage = libraryError,
                            searchFilter = searchFilter,
                            onSearchFilterChange = { viewModel.setLibrarySearchFilter(it) },
                            monitoredFilter = monitoredFilter,
                            onMonitoredFilterChange = { viewModel.setLibraryMonitoredFilter(it) },
                            onRefresh = { viewModel.refreshLibrary() },
                            onNavigateToSearch = { currentScreen = ArrScreen.SEARCH },
                            onToggleMovieMonitoring = { viewModel.toggleMovieMonitored(it) },
                            onToggleSeriesMonitoring = { viewModel.toggleSeriesMonitored(it) },
                            onTriggerSearch = { id, isMovie -> viewModel.triggerSearch(id, isMovie) },
                            onDeleteMovie = { id, deleteFiles -> viewModel.deleteMovie(id, deleteFiles) },
                            onDeleteSeries = { id, deleteFiles -> viewModel.deleteSeries(id, deleteFiles) },
                            onConfigureServer = { showServerManagerScreen = true }
                        )
                    }

                    ArrScreen.SEARCH -> {
                        val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                        val moviesResults by viewModel.searchResultsMovies.collectAsStateWithLifecycle()
                        val seriesResults by viewModel.searchResultsSeries.collectAsStateWithLifecycle()
                        val searchLoading by viewModel.searchLoading.collectAsStateWithLifecycle()
                        val searchError by viewModel.searchError.collectAsStateWithLifecycle()
                        val rootFolders by viewModel.rootFolders.collectAsStateWithLifecycle()
                        val qualityProfiles by viewModel.qualityProfiles.collectAsStateWithLifecycle()
                        val isAdding by viewModel.isAdding.collectAsStateWithLifecycle()

                        SearchScreen(
                            activeInstance = activeInstance,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.setSearchQuery(it) },
                            moviesResults = moviesResults,
                            seriesResults = seriesResults,
                            isLoading = searchLoading,
                            errorMessage = searchError,
                            rootFolders = rootFolders,
                            qualityProfiles = qualityProfiles,
                            isAdding = isAdding,
                            isMovieInLibrary = { viewModel.isMovieInLibrary(it) },
                            isSeriesInLibrary = { viewModel.isSeriesInLibrary(it) },
                            onAddMovie = { movie, root, prof, mon, avail, search ->
                                viewModel.addMovie(movie, root, prof, mon, avail, search) { _, _ -> }
                            },
                            onAddSeries = { series, root, prof, mon, type, smon, search ->
                                viewModel.addSeries(series, root, prof, mon, type, smon, search) { _, _ -> }
                            },
                            onConfigureServer = { showServerManagerScreen = true }
                        )
                    }

                    ArrScreen.ACTIVITY -> {
                        val queueItems by viewModel.queueItems.collectAsStateWithLifecycle()
                        val isQueueLoading by viewModel.queueLoading.collectAsStateWithLifecycle()
                        val queueError by viewModel.queueError.collectAsStateWithLifecycle()
                        val calendarItems by viewModel.calendarItems.collectAsStateWithLifecycle()
                        val isCalendarLoading by viewModel.calendarLoading.collectAsStateWithLifecycle()
                        val calendarError by viewModel.calendarError.collectAsStateWithLifecycle()

                        ActivityScreen(
                            activeInstance = activeInstance,
                            queueItems = queueItems,
                            isQueueLoading = isQueueLoading,
                            queueError = queueError,
                            calendarItems = calendarItems,
                            isCalendarLoading = isCalendarLoading,
                            calendarError = calendarError,
                            onRefreshQueue = { viewModel.refreshQueue() },
                            onRefreshCalendar = { viewModel.refreshCalendar() },
                            onConfigureServer = { showServerManagerScreen = true }
                        )
                    }

                    ArrScreen.SETTINGS -> {
                        val rootFolders by viewModel.rootFolders.collectAsStateWithLifecycle()
                        val qualityProfiles by viewModel.qualityProfiles.collectAsStateWithLifecycle()

                        SettingsScreen(
                            activeInstance = activeInstance,
                            allInstances = instances,
                            themeMode = themeMode,
                            onThemeModeChange = { viewModel.setThemeMode(it) },
                            rootFolders = rootFolders,
                            qualityProfiles = qualityProfiles,
                            onSaveDefaults = { id, root, prof ->
                                viewModel.updateInstanceDefaults(id, root, prof)
                            },
                            onManageServers = { showServerManagerScreen = true }
                        )
                    }
                }
            }
        }
    }

    // Instance Add / Edit Modal Dialog
    if (showInstanceEditor) {
        InstanceEditDialog(
            instanceToEdit = instanceToEdit,
            onDismiss = {
                showInstanceEditor = false
                instanceToEdit = null
            },
            onTestConnection = { inst -> viewModel.testInstanceConnection(inst) },
            onSave = { id, name, type, url, key, user, pass, allowSelfSigned, isDef ->
                viewModel.saveInstance(
                    id = id,
                    name = name,
                    type = type,
                    baseUrl = url,
                    apiKey = key,
                    basicAuthUser = user,
                    basicAuthPass = pass,
                    allowSelfSigned = allowSelfSigned,
                    isDefault = isDef
                )
                showServerManagerScreen = false
            }
        )
    }
}
