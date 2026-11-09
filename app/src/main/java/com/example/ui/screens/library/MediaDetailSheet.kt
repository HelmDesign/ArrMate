package com.example.ui.screens.library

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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RadarrMovie
import com.example.data.model.ServerInstance
import com.example.data.model.SonarrSeries
import com.example.network.ArrImageHelper
import com.example.ui.components.AsyncPosterImage
import com.example.ui.components.ConfirmationDialog
import com.example.ui.components.ServerBadge
import com.example.ui.components.StatusBadge
import com.example.ui.theme.StatusDanger
import com.example.utils.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaDetailSheet(
    activeInstance: ServerInstance,
    movie: RadarrMovie? = null,
    series: SonarrSeries? = null,
    onDismiss: () -> Unit,
    onToggleMonitoring: () -> Unit,
    onTriggerSearch: () -> Unit,
    onDelete: (deleteFiles: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val isMovie = movie != null
    val id = if (isMovie) movie?.id ?: 0 else series?.id ?: 0
    val title = if (isMovie) movie?.title ?: "Movie" else series?.title ?: "Series"
    val year = if (isMovie) movie?.year else series?.year
    val overview = if (isMovie) movie?.overview else series?.overview
    val monitored = if (isMovie) movie?.monitored == true else series?.monitored == true
    val status = if (isMovie) movie?.status ?: "Unknown" else series?.status ?: "Unknown"
    val hasFile = if (isMovie) movie?.hasFile else (series?.episodeFileCount ?: 0) > 0
    val path = if (isMovie) movie?.path else series?.path
    val sizeOnDisk = if (isMovie) movie?.sizeOnDisk else series?.sizeOnDisk
    val genres = if (isMovie) movie?.genres ?: emptyList() else series?.genres ?: emptyList()

    val posterUrl = if (isMovie) {
        ArrImageHelper.getPosterUrl(movie?.images, activeInstance)
    } else {
        ArrImageHelper.getPosterUrl(series?.images, activeInstance)
    }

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
            // Header
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                AsyncPosterImage(
                    url = posterUrl,
                    contentDescription = title,
                    isMovie = isMovie,
                    modifier = Modifier.size(width = 80.dp, height = 120.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ServerBadge(type = activeInstance.type)
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge(
                            statusText = if (hasFile == true) "Downloaded" else status,
                            hasFile = hasFile,
                            monitored = monitored
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (year != null && year > 0) {
                        Text(
                            text = "$year" + if (genres.isNotEmpty()) " • ${genres.take(2).joinToString(", ")}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Primary Quick Actions (Toggle Monitor & Search)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onToggleMonitoring,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("detail_toggle_monitor_button")
                ) {
                    Icon(
                        imageVector = if (monitored) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (monitored) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (monitored) "Monitored" else "Unmonitored", fontSize = 12.sp)
                }

                Button(
                    onClick = onTriggerSearch,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("detail_trigger_search_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Search", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            // Information Cards
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    // Path
                    if (!path.isNullOrBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = path,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Size on disk
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Size on disk: ${Formatters.formatBytes(sizeOnDisk)}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    // Series specific: seasons & episode counts
                    if (!isMovie && series != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Tv,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${series.seasonCount ?: 0} Seasons • ${series.episodeFileCount ?: 0} / ${series.totalEpisodeCount ?: 0} Episodes",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            // Overview Text
            if (!overview.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Overview",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = overview,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Delete Action
            OutlinedButton(
                onClick = { showDeleteConfirm = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = StatusDanger),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("detail_delete_media_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Delete from ${activeInstance.type.displayName}")
            }
        }
    }

    if (showDeleteConfirm) {
        ConfirmationDialog(
            title = "Delete \"$title\"?",
            message = "This will remove \"$title\" from your ${activeInstance.type.displayName} library.",
            confirmButtonText = "Delete",
            isDestructive = true,
            showDeleteFilesOption = true,
            onConfirm = { deleteFiles ->
                onDelete(deleteFiles)
                showDeleteConfirm = false
                onDismiss()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }
}
