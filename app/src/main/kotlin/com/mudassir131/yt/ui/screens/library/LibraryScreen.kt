/*
 * Nocturne - by Mudassir
 * Licensed Under GPL-3.0
 */

package com.mudassir131.yt.ui.screens.library

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.mudassir131.yt.LocalDatabase
import com.mudassir131.yt.R
import com.mudassir131.yt.constants.ChipSortTypeKey
import com.mudassir131.yt.constants.DisableBlurKey
import com.mudassir131.yt.constants.LibraryFilter
import com.mudassir131.yt.constants.PlaylistTagsFilterKey
import com.mudassir131.yt.constants.ShowTagsInLibraryKey
import com.mudassir131.yt.ui.component.CreatePlaylistDialog
import com.mudassir131.yt.ui.component.NocturneDynamicScreen
import com.mudassir131.yt.ui.component.NocturneWordmark
import com.mudassir131.yt.ui.component.PlaylistActionChoiceDialog
import com.mudassir131.yt.ui.component.PlaylistImportDialog
import com.mudassir131.yt.ui.component.SpotifyPlaylistImportDialog
import com.mudassir131.yt.ui.component.TagsFilterChips
import com.mudassir131.yt.ui.component.nocturneBrandAccent
import com.mudassir131.yt.utils.PlaylistImporter
import com.mudassir131.yt.utils.rememberEnumPreference
import com.mudassir131.yt.utils.rememberPreference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LibraryScreen(navController: NavController) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val database = LocalDatabase.current

    var filterType by rememberEnumPreference(ChipSortTypeKey, LibraryFilter.PLAYLISTS)
    LaunchedEffect(filterType) {
        if (filterType == LibraryFilter.LIBRARY) filterType = LibraryFilter.PLAYLISTS
    }

    val (disableBlur) = rememberPreference(DisableBlurKey, true)
    val (showTagsInLibrary) = rememberPreference(ShowTagsInLibraryKey, true)
    val (selectedTagsFilter, onSelectedTagsFilterChange) = rememberPreference(PlaylistTagsFilterKey, "")
    val selectedTagIds = remember(selectedTagsFilter) {
        selectedTagsFilter.split(",").filter { it.isNotBlank() }.toSet()
    }

    var showChoiceDialog by rememberSaveable { mutableStateOf(false) }
    var showCreatePlaylistDialog by rememberSaveable { mutableStateOf(false) }
    var showImportPlaylistDialog by rememberSaveable { mutableStateOf(false) }
    var showImportSpotifyPlaylistDialog by rememberSaveable { mutableStateOf(false) }

    val importCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val appContext = context.applicationContext
        Toast.makeText(appContext, "Importing playlist from CSV in background...", Toast.LENGTH_SHORT).show()
        coroutineScope.launch(Dispatchers.IO) {
            try {
                val displayName = runCatching {
                    var name: String? = null
                    if (uri.scheme == "content") {
                        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                            if (cursor.moveToFirst()) {
                                val idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
                                if (idx >= 0) name = cursor.getString(idx)
                            }
                        }
                    }
                    name?.substringBeforeLast('.')
                }.getOrNull()?.takeIf { it.isNotBlank() } ?: "Imported CSV Playlist"

                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bytes = stream.readBytes()
                    val text = com.mudassir131.yt.utils.SpotifyCsvSerializer.decodeCsvBytes(bytes)
                    val reader = text.reader()
                    val summary = PlaylistImporter.importFromCsv(
                        database = database,
                        csvReader = reader,
                        playlistName = displayName,
                    )
                    withContext(Dispatchers.Main) {
                        val msg = appContext.getString(
                            R.string.import_summary,
                            summary.playlistName,
                            summary.matched,
                            summary.unmatched,
                        )
                        Toast.makeText(appContext, msg, Toast.LENGTH_LONG).show()
                        summary.quotaNotice?.let { notice ->
                            Toast.makeText(appContext, notice, Toast.LENGTH_LONG).show()
                        }
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    val errorMsg = e.localizedMessage?.takeIf { it.isNotBlank() } ?: "Failed to import CSV"
                    Toast.makeText(appContext, "CSV Import Failed: $errorMsg", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    if (showChoiceDialog) {
        PlaylistActionChoiceDialog(
            onDismiss = { showChoiceDialog = false },
            onCreateClick = { showCreatePlaylistDialog = true },
            onImportYouTubeClick = { showImportPlaylistDialog = true },
            onImportSpotifyClick = { showImportSpotifyPlaylistDialog = true },
            onImportCsvClick = {
                importCsvLauncher.launch(
                    arrayOf(
                        "text/csv",
                        "text/x-csv",
                        "text/comma-separated-values",
                        "text/x-comma-separated-values",
                        "application/csv",
                        "application/x-csv",
                        "application/vnd.ms-excel",
                        "text/plain",
                        "text/*",
                        "application/octet-stream",
                        "*/*",
                    )
                )
            },
        )
    }

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreatePlaylistDialog = false },
            allowSyncing = true,
        )
    }

    if (showImportPlaylistDialog) {
        PlaylistImportDialog(
            onDismiss = { showImportPlaylistDialog = false },
        )
    }

    if (showImportSpotifyPlaylistDialog) {
        SpotifyPlaylistImportDialog(
            onDismiss = { showImportSpotifyPlaylistDialog = false },
        )
    }

    val selectedPrimaryFilter =
        if (filterType == LibraryFilter.LIBRARY) LibraryFilter.PLAYLISTS else filterType
    val filterContent = @Composable {
        if (showTagsInLibrary) {
            TagsFilterChips(
                database = database,
                selectedTags = selectedTagIds,
                onTagToggle = { tag ->
                    val newTags = if (tag.id in selectedTagIds) {
                        selectedTagIds - tag.id
                    } else {
                        selectedTagIds + tag.id
                    }
                    onSelectedTagsFilterChange(newTags.joinToString(","))
                },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            )
        }
    }

    NocturneDynamicScreen(disableBlur = disableBlur) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            NocturneLibraryHeader(
                onCreateOrImportClick = { showChoiceDialog = true },
                onBroadcastClick = { navController.navigate("broadcast") },
                onSettingsClick = { navController.navigate("settings") },
            )

            LibraryFilterPillBar(
                selectedFilter = selectedPrimaryFilter,
                onSelectFilter = { filterType = it },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
            )

            Spacer(modifier = Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                when (filterType) {
                    LibraryFilter.LIBRARY -> LibraryMixScreen(navController, filterContent)
                    LibraryFilter.PLAYLISTS -> LibraryPlaylistsScreen(navController, filterContent)
                    LibraryFilter.SONGS -> LibrarySongsScreen(
                        navController,
                        { filterType = LibraryFilter.PLAYLISTS },
                    )

                    LibraryFilter.ALBUMS -> LibraryAlbumsScreen(
                        navController,
                        { filterType = LibraryFilter.PLAYLISTS },
                    )

                    LibraryFilter.ARTISTS -> LibraryArtistsScreen(
                        navController,
                        { filterType = LibraryFilter.PLAYLISTS },
                    )
                }
            }
        }
    }
}

@Composable
private fun NocturneLibraryHeader(
    onCreateOrImportClick: () -> Unit,
    onBroadcastClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val brandAccent = nocturneBrandAccent()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(onClick = onCreateOrImportClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.add),
                contentDescription = stringResource(R.string.create_playlist),
                tint = brandAccent,
                modifier = Modifier.size(21.dp),
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            NocturneWordmark(
                fontSize = 27.sp,
                color = brandAccent,
            )
            Text(
                text = stringResource(R.string.filter_library).uppercase(),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable(onClick = onBroadcastClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.broadcast),
                    contentDescription = "Announcements",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp),
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-8).dp, y = 8.dp)
                        .background(brandAccent, CircleShape),
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable(onClick = onSettingsClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.settings),
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(19.dp),
                )
            }
        }
    }
}

@Composable
private fun LibraryFilterPillBar(
    selectedFilter: LibraryFilter,
    onSelectFilter: (LibraryFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val brandAccent = nocturneBrandAccent()
    val tabs = remember {
        listOf(
            LibraryFilter.PLAYLISTS to R.string.filter_playlists,
            LibraryFilter.SONGS to R.string.filter_songs,
            LibraryFilter.ALBUMS to R.string.filter_albums,
            LibraryFilter.ARTISTS to R.string.filter_artists,
        )
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { (filter, labelRes) ->
                val selected = selectedFilter == filter
                val pillColor = when {
                    !selected -> Color.Transparent
                    isDark -> MaterialTheme.colorScheme.primaryContainer
                    else -> Color.White
                }
                val textColor = when {
                    !selected -> MaterialTheme.colorScheme.onSurfaceVariant
                    isDark -> MaterialTheme.colorScheme.onPrimaryContainer
                    else -> brandAccent
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(pillColor)
                        .clickable { onSelectFilter(filter) }
                        .padding(vertical = 9.dp, horizontal = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(labelRes),
                        color = textColor,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
