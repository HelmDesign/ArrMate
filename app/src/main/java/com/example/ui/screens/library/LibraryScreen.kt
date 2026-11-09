package com.example.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.InstanceType
import com.example.data.model.RadarrMovie
import com.example.data.model.ServerInstance
import com.example.data.model.SonarrSeries
import com.example.network.ArrImageHelper
import com.example.ui.components.AsyncPosterImage
import com.example.ui.components.ServerBadge
import com.example.ui.components.StatusBadge
import com.example.utils.Formatters

@Composable
fun LibraryScreen(
    activeInstance: ServerInstance?,
    movies: List<RadarrMovie>,
    series: List<SonarrSeries>,
    isLoading: Boolean,
    errorMessage: String?,
    searchFilter: String,
    onSearchFilterChange: (String) -> Unit,
    monitoredFilter: Boolean?,
    onMonitoredFilterChange: (Boolean?) -> Unit,
    onRefresh: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onToggleMovieMonitoring: (RadarrMovie) -> Unit,
    onToggleSeriesMonitoring: (SonarrSeries) -> Unit,
    onTriggerSearch: (id: Int, isMovie: Boolean) -> Unit,
    onDeleteMovie: (id: Int, deleteFiles: Boolean) -> Unit,
    onDeleteSeries: (id: Int, deleteFiles: Boolean) -> Unit,
    onConfigureServer: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMovie by remember { mutableStateOf<RadarrMovie?>(null) }
    var selectedSeries by remember { mutableStateOf<SonarrSeries?>(null) }

    if (activeInstance == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Dns,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "No Server Selected",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Please add or select a Sonarr or Radarr server to view its library.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onConfigureServer) {
                    Text("Add Server")
                }
            }
        }
        return
    }

    // Filter items based on searchFilter and monitoredFilter
    val isMovieInstance = activeInstance.type == InstanceType.RADARR

    val filteredMovies = remember(movies, searchFilter, monitoredFilter) {
        movies.filter { movie ->
            val matchesText = searchFilter.isBlank() ||
                    (movie.title?.contains(searchFilter, ignoreCase = true) == true)
            val matchesMonitored = monitoredFilter == null || movie.monitored == monitoredFilter
            matchesText && matchesMonitored
        }
    }

    val filteredSeries = remember(series, searchFilter, monitoredFilter) {
        series.filter { show ->
            val matchesText = searchFilter.isBlank() ||
                    (show.title?.contains(searchFilter, ignoreCase = true) == true)
            val matchesMonitored = monitoredFilter == null || show.monitored == monitoredFilter
            matchesText && matchesMonitored
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Filter bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            OutlinedTextField(
                value = searchFilter,
                onValueChange = onSearchFilterChange,
                placeholder = {
                    Text("Filter in library (${if (isMovieInstance) movies.size else series.size} items)...")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search in library",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchFilter.isNotEmpty()) {
                        IconButton(onClick = { onSearchFilterChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear filter")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("library_filter_input")
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Filter chips
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = monitoredFilter == null,
                    onClick = { onMonitoredFilterChange(null) },
                    label = { Text("All", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )

                FilterChip(
                    selected = monitoredFilter == true,
                    onClick = { onMonitoredFilterChange(if (monitoredFilter == true) null else true) },
                    label = { Text("Monitored", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )

                FilterChip(
                    selected = monitoredFilter == false,
                    onClick = { onMonitoredFilterChange(if (monitoredFilter == false) null else false) },
                    label = { Text("Unmonitored", fontSize = 12.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.BookmarkBorder,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                )
            }
        }

        // Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                isLoading && (movies.isEmpty() && series.isEmpty()) -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Loading ${activeInstance.type.displayName} library...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                errorMessage != null && (movies.isEmpty() && series.isEmpty()) -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Failed to load library",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = onRefresh) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Retry")
                            }
                        }
                    }
                }

                isMovieInstance && filteredMovies.isEmpty() -> {
                    EmptyLibraryView(
                        isFiltered = searchFilter.isNotBlank() || monitoredFilter != null,
                        itemTypeName = "movies",
                        onNavigateToSearch = onNavigateToSearch
                    )
                }

                !isMovieInstance && filteredSeries.isEmpty() -> {
                    EmptyLibraryView(
                        isFiltered = searchFilter.isNotBlank() || monitoredFilter != null,
                        itemTypeName = "series",
                        onNavigateToSearch = onNavigateToSearch
                    )
                }

                isMovieInstance -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 150.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredMovies, key = { it.id }) { movie ->
                            val posterUrl = ArrImageHelper.getPosterUrl(movie.images, activeInstance)
                            MediaGridCard(
                                title = movie.title ?: "Untitled",
                                year = movie.year,
                                posterUrl = posterUrl,
                                isMovie = true,
                                monitored = movie.monitored,
                                hasFile = movie.hasFile,
                                statusText = if (movie.hasFile) "Downloaded" else movie.status ?: "Missing",
                                subtitle = Formatters.formatBytes(movie.sizeOnDisk),
                                onClick = { selectedMovie = movie }
                            )
                        }
                    }
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 150.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filteredSeries, key = { it.id }) { show ->
                            val posterUrl = ArrImageHelper.getPosterUrl(show.images, activeInstance)
                            val hasFiles = (show.episodeFileCount ?: 0) > 0
                            MediaGridCard(
                                title = show.title ?: "Untitled",
                                year = show.year,
                                posterUrl = posterUrl,
                                isMovie = false,
                                monitored = show.monitored,
                                hasFile = hasFiles,
                                statusText = show.status ?: "Continuing",
                                subtitle = "${show.seasonCount ?: 0} Seasons • ${show.episodeFileCount ?: 0} eps",
                                onClick = { selectedSeries = show }
                            )
                        }
                    }
                }
            }
        }
    }

    // Media Detail Sheet
    if (selectedMovie != null || selectedSeries != null) {
        MediaDetailSheet(
            activeInstance = activeInstance,
            movie = selectedMovie,
            series = selectedSeries,
            onDismiss = {
                selectedMovie = null
                selectedSeries = null
            },
            onToggleMonitoring = {
                selectedMovie?.let { onToggleMovieMonitoring(it) }
                selectedSeries?.let { onToggleSeriesMonitoring(it) }
            },
            onTriggerSearch = {
                selectedMovie?.let { onTriggerSearch(it.id, true) }
                selectedSeries?.let { onTriggerSearch(it.id, false) }
            },
            onDelete = { deleteFiles ->
                selectedMovie?.let { onDeleteMovie(it.id, deleteFiles) }
                selectedSeries?.let { onDeleteSeries(it.id, deleteFiles) }
            }
        )
    }
}

@Composable
fun MediaGridCard(
    title: String,
    year: Int?,
    posterUrl: String?,
    isMovie: Boolean,
    monitored: Boolean,
    hasFile: Boolean,
    statusText: String,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("media_card_${title.lowercase().take(12).replace(" ", "_")}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            Box {
                AsyncPosterImage(
                    url = posterUrl,
                    contentDescription = title,
                    isMovie = isMovie,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.68f)
                )

                // Top right monitored badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (monitored) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = if (monitored) "Monitored" else "Unmonitored",
                        tint = if (monitored) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                }

                // Bottom badge overlay on poster
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                ) {
                    StatusBadge(
                        statusText = statusText,
                        hasFile = hasFile,
                        monitored = monitored
                    )
                }
            }

            Column(modifier = Modifier.padding(10.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (year != null && year > 0) {
                        Text(
                            text = "$year",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyLibraryView(
    isFiltered: Boolean,
    itemTypeName: String,
    onNavigateToSearch: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.VideoLibrary,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isFiltered) "No matching $itemTypeName" else "No $itemTypeName in library yet",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isFiltered) "Try adjusting your search or filters." else "Search indexers and add media to your server.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (!isFiltered) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onNavigateToSearch) {
                    Icon(Icons.Default.Search, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Search & Add $itemTypeName")
                }
            }
        }
    }
}
