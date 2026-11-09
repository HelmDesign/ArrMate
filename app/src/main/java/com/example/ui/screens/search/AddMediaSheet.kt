package com.example.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import com.example.data.model.QualityProfile
import com.example.data.model.RadarrMovie
import com.example.data.model.RootFolder
import com.example.data.model.ServerInstance
import com.example.data.model.SonarrSeries
import com.example.network.ArrImageHelper
import com.example.ui.components.AsyncPosterImage
import com.example.ui.components.ServerBadge
import com.example.utils.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMediaSheet(
    activeInstance: ServerInstance,
    movie: RadarrMovie? = null,
    series: SonarrSeries? = null,
    rootFolders: List<RootFolder>,
    qualityProfiles: List<QualityProfile>,
    isAdding: Boolean,
    onDismiss: () -> Unit,
    onAddMovie: (
        movie: RadarrMovie,
        rootFolder: String,
        profileId: Int,
        monitored: Boolean,
        minAvailability: String,
        searchOnAdd: Boolean
    ) -> Unit,
    onAddSeries: (
        series: SonarrSeries,
        rootFolder: String,
        profileId: Int,
        monitored: Boolean,
        seriesType: String,
        seasonMonitoring: String,
        searchOnAdd: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val isMovie = movie != null
    val title = if (isMovie) movie?.title ?: "Movie" else series?.title ?: "Series"
    val year = if (isMovie) movie?.year else series?.year
    val posterUrl = if (isMovie) {
        ArrImageHelper.getPosterUrl(movie?.images, activeInstance)
    } else {
        ArrImageHelper.getPosterUrl(series?.images, activeInstance)
    }

    // Default or chosen root folder
    var selectedRootFolder by remember {
        mutableStateOf(
            activeInstance.defaultRootFolderPath
                ?: rootFolders.firstOrNull()?.path
                ?: if (isMovie) "/movies" else "/tv"
        )
    }
    var rootFolderExpanded by remember { mutableStateOf(false) }

    // Default or chosen quality profile
    var selectedProfileId by remember {
        mutableStateOf(
            activeInstance.defaultQualityProfileId
                ?: qualityProfiles.firstOrNull()?.id
                ?: 1
        )
    }
    var profileExpanded by remember { mutableStateOf(false) }

    // Options
    var monitored by remember { mutableStateOf(true) }
    var searchOnAdd by remember { mutableStateOf(true) }

    // Radarr specific: minimum availability
    val availabilityOptions = listOf(
        "announced" to "Announced",
        "inCinemas" to "In Cinemas",
        "released" to "Released",
        "deleted" to "Deleted"
    )
    var selectedAvailability by remember { mutableStateOf("announced") }
    var availabilityExpanded by remember { mutableStateOf(false) }

    // Sonarr specific: series type & season monitoring
    val seriesTypes = listOf("standard" to "Standard", "daily" to "Daily", "anime" to "Anime")
    var selectedSeriesType by remember { mutableStateOf("standard") }
    var seriesTypeExpanded by remember { mutableStateOf(false) }

    val seasonMonitorOptions = listOf(
        "all" to "All Seasons",
        "future" to "Future Seasons",
        "missing" to "Missing Episodes",
        "existing" to "Existing Episodes",
        "firstSeason" to "First Season Only",
        "latestSeason" to "Latest Season Only",
        "none" to "None"
    )
    var selectedSeasonMonitor by remember { mutableStateOf("all") }
    var seasonMonitorExpanded by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Sheet Header with Media Preview
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                AsyncPosterImage(
                    url = posterUrl,
                    contentDescription = title,
                    isMovie = isMovie,
                    modifier = Modifier.size(width = 65.dp, height = 95.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ServerBadge(type = activeInstance.type)
                        Spacer(modifier = Modifier.width(8.dp))
                        if (year != null && year > 0) {
                            Text(
                                text = "$year",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Adding to ${activeInstance.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // 1. Root Folder Selector
            Text(
                text = "Root Folder",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box {
                Surface(
                    onClick = { rootFolderExpanded = true },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("root_folder_selector")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedRootFolder,
                                fontWeight = FontWeight.Medium,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            val folderObj = rootFolders.firstOrNull { it.path == selectedRootFolder }
                            if (folderObj?.freeSpace != null) {
                                Text(
                                    text = "${Formatters.formatBytes(folderObj.freeSpace)} free",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                }

                DropdownMenu(
                    expanded = rootFolderExpanded,
                    onDismissRequest = { rootFolderExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    if (rootFolders.isEmpty()) {
                        DropdownMenuItem(
                            text = { Text(selectedRootFolder) },
                            onClick = { rootFolderExpanded = false }
                        )
                    } else {
                        rootFolders.forEach { folder ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(folder.path, fontWeight = FontWeight.Medium)
                                        if (folder.freeSpace != null) {
                                            Text(
                                                "${Formatters.formatBytes(folder.freeSpace)} free",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                },
                                onClick = {
                                    selectedRootFolder = folder.path
                                    rootFolderExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Quality Profile Selector
            Text(
                text = "Quality Profile",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box {
                val profileName = qualityProfiles.firstOrNull { it.id == selectedProfileId }?.name ?: "Profile #$selectedProfileId"
                Surface(
                    onClick = { profileExpanded = true },
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quality_profile_selector")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = profileName,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                    }
                }

                DropdownMenu(
                    expanded = profileExpanded,
                    onDismissRequest = { profileExpanded = false },
                    modifier = Modifier.fillMaxWidth(0.9f)
                ) {
                    qualityProfiles.forEach { profile ->
                        DropdownMenuItem(
                            text = { Text(profile.name) },
                            onClick = {
                                selectedProfileId = profile.id
                                profileExpanded = false
                            }
                        )
                    }
                }
            }

            // Radarr Specific: Minimum Availability
            if (isMovie) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Minimum Availability",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box {
                    val availName = availabilityOptions.firstOrNull { it.first == selectedAvailability }?.second ?: selectedAvailability
                    Surface(
                        onClick = { availabilityExpanded = true },
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = availName,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                    }

                    DropdownMenu(
                        expanded = availabilityExpanded,
                        onDismissRequest = { availabilityExpanded = false }
                    ) {
                        availabilityOptions.forEach { (key, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    selectedAvailability = key
                                    availabilityExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Sonarr Specific: Series Type & Season Monitoring
            if (!isMovie) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Series Type
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Series Type",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box {
                            val typeLabel = seriesTypes.firstOrNull { it.first == selectedSeriesType }?.second ?: selectedSeriesType
                            Surface(
                                onClick = { seriesTypeExpanded = true },
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = typeLabel,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            }
                            DropdownMenu(
                                expanded = seriesTypeExpanded,
                                onDismissRequest = { seriesTypeExpanded = false }
                            ) {
                                seriesTypes.forEach { (key, label) ->
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            selectedSeriesType = key
                                            seriesTypeExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Season Monitoring
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Monitor",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box {
                            val monitorLabel = seasonMonitorOptions.firstOrNull { it.first == selectedSeasonMonitor }?.second ?: selectedSeasonMonitor
                            Surface(
                                onClick = { seasonMonitorExpanded = true },
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = monitorLabel,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            }
                            DropdownMenu(
                                expanded = seasonMonitorExpanded,
                                onDismissRequest = { seasonMonitorExpanded = false }
                            ) {
                                seasonMonitorOptions.forEach { (key, label) ->
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            selectedSeasonMonitor = key
                                            seasonMonitorExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Toggles: Monitored & Search on add
            OutlinedCard(
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Monitored", fontWeight = FontWeight.Medium)
                            Text(
                                "Automatically track new releases",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = monitored,
                            onCheckedChange = { monitored = it },
                            modifier = Modifier.testTag("monitored_switch")
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Start search for missing", fontWeight = FontWeight.Medium)
                            Text(
                                if (isMovie) "Search indexers immediately after adding" else "Search missing episodes immediately",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = searchOnAdd,
                            onCheckedChange = { searchOnAdd = it },
                            modifier = Modifier.testTag("search_on_add_switch")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Add Button
            Button(
                onClick = {
                    if (isMovie && movie != null) {
                        onAddMovie(
                            movie,
                            selectedRootFolder,
                            selectedProfileId,
                            monitored,
                            selectedAvailability,
                            searchOnAdd
                        )
                    } else if (series != null) {
                        onAddSeries(
                            series,
                            selectedRootFolder,
                            selectedProfileId,
                            monitored,
                            selectedSeriesType,
                            selectedSeasonMonitor,
                            searchOnAdd
                        )
                    }
                },
                enabled = !isAdding && selectedRootFolder.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("confirm_add_button")
            ) {
                if (isAdding) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Adding to ${activeInstance.type.displayName}...")
                } else {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add to Library")
                }
            }
        }
    }
}
