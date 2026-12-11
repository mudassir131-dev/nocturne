/*
 * Nocturne - by Mudassir
 * Licensed Under GPL-3.0
 */

package com.mudassir131.yt.ui.screens.library

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.mudassir131.yt.LocalDatabase
import com.mudassir131.yt.LocalPlayerAwareWindowInsets
import com.mudassir131.yt.R
import com.mudassir131.yt.constants.CONTENT_TYPE_HEADER
import com.mudassir131.yt.constants.CONTENT_TYPE_PLAYLIST
import com.mudassir131.yt.constants.GridItemSize
import com.mudassir131.yt.constants.GridItemsSizeKey
import com.mudassir131.yt.constants.GridThumbnailHeight
import com.mudassir131.yt.constants.LibraryViewType
import com.mudassir131.yt.constants.NewNavbarKey
import com.mudassir131.yt.constants.PlaylistSortDescendingKey
import com.mudassir131.yt.constants.PlaylistSortType
import com.mudassir131.yt.constants.PlaylistSortTypeKey
import com.mudassir131.yt.constants.PlaylistTagsFilterKey
import com.mudassir131.yt.constants.PlaylistViewTypeKey
import com.mudassir131.yt.constants.ShowCachedPlaylistKey
import com.mudassir131.yt.constants.ShowDownloadedPlaylistKey
import com.mudassir131.yt.constants.ShowLikedPlaylistKey
import com.mudassir131.yt.constants.ShowTopPlaylistKey
import com.mudassir131.yt.constants.UseNewLibraryDesignKey
import com.mudassir131.yt.constants.YtmSyncKey
import com.mudassir131.yt.db.entities.Playlist
import com.mudassir131.yt.db.entities.PlaylistEntity
import com.mudassir131.yt.extensions.move
import com.mudassir131.yt.ui.component.CreatePlaylistDialog
import com.mudassir131.yt.ui.component.HideOnScrollFAB
import com.mudassir131.yt.ui.component.LibraryPlaylistGridItem
import com.mudassir131.yt.ui.component.LibraryPlaylistListItem
import com.mudassir131.yt.ui.component.LocalMenuState
import com.mudassir131.yt.ui.component.PlaylistActionChoiceDialog
import com.mudassir131.yt.ui.component.PlaylistImportDialog
import com.mudassir131.yt.ui.component.SortHeader
import com.mudassir131.yt.ui.component.SpotifyPlaylistImportDialog
import com.mudassir131.yt.ui.component.SpotifyWaveGlyph
import com.mudassir131.yt.ui.component.nocturneBrandAccent
import com.mudassir131.yt.ui.utils.LocalListItemShape
import com.mudassir131.yt.ui.utils.getGroupShape
import com.mudassir131.yt.utils.PlaylistImporter
import com.mudassir131.yt.utils.rememberEnumPreference
import com.mudassir131.yt.utils.rememberPreference
import com.mudassir131.yt.viewmodels.LibraryPlaylistsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

private data class NocturneCollectionCardModel(
    val playlist: Playlist,
    val route: String,
    val tag: String,
    val iconRes: Int,
    val accentColor: Color,
    val subtitle: String,
)

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LibraryPlaylistsScreen(
    navController: NavController,
    filterContent: @Composable () -> Unit,
    viewModel: LibraryPlaylistsViewModel = hiltViewModel(),
    initialTextFieldValue: String? = null,
    allowSyncing: Boolean = true,
) {
    val menuState = LocalMenuState.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var viewType by rememberEnumPreference(PlaylistViewTypeKey, LibraryViewType.GRID)
    val (sortType, onSortTypeChange) = rememberEnumPreference(
        PlaylistSortTypeKey,
        PlaylistSortType.CUSTOM,
    )
    val (sortDescending, onSortDescendingChange) = rememberPreference(
        PlaylistSortDescendingKey,
        true,
    )
    val gridItemSize by rememberEnumPreference(GridItemsSizeKey, GridItemSize.BIG)
    val useNewLibraryDesign by rememberPreference(UseNewLibraryDesignKey, false)
    val (newNavbar) = rememberPreference(NewNavbarKey, defaultValue = true)

    val (selectedTagsFilter) = rememberPreference(PlaylistTagsFilterKey, "")
    val selectedTagIds = remember(selectedTagsFilter) {
        selectedTagsFilter.split(",").filter { it.isNotBlank() }.toSet()
    }
    val database = LocalDatabase.current
    val filteredPlaylistIds by database.playlistIdsByTags(
        if (selectedTagIds.isEmpty()) emptyList() else selectedTagIds.toList(),
    ).collectAsState(initial = emptyList())

    val playlists by viewModel.allPlaylists.collectAsState()

    val visiblePlaylists = remember(playlists, filteredPlaylistIds, selectedTagIds) {
        playlists.filter { playlist ->
            val name = playlist.playlist.name ?: ""
            val matchesName = !name.contains("episode", ignoreCase = true)
            val matchesTags = selectedTagIds.isEmpty() || playlist.id in filteredPlaylistIds
            matchesName && matchesTags
        }
    }

    val topSize by viewModel.topValue.collectAsState(initial = 50)

    val likedPlaylistName = stringResource(R.string.liked)
    val offlinePlaylistName = stringResource(R.string.offline)
    val topPlaylistPrefix = stringResource(R.string.my_top)
    val cachedPlaylistName = stringResource(R.string.cached_playlist)

    val likedPlaylist = remember(likedPlaylistName) {
        Playlist(
            playlist = PlaylistEntity(id = "auto_playlist_liked", name = likedPlaylistName),
            songCount = 0,
            songThumbnails = emptyList(),
        )
    }
    val downloadPlaylist = remember(offlinePlaylistName) {
        Playlist(
            playlist = PlaylistEntity(id = "auto_playlist_offline", name = offlinePlaylistName),
            songCount = 0,
            songThumbnails = emptyList(),
        )
    }
    val topPlaylist = remember(topPlaylistPrefix, topSize) {
        Playlist(
            playlist = PlaylistEntity(id = "auto_playlist_top", name = "$topPlaylistPrefix $topSize"),
            songCount = 0,
            songThumbnails = emptyList(),
        )
    }
    val cachePlaylist = remember(cachedPlaylistName) {
        Playlist(
            playlist = PlaylistEntity(id = "auto_playlist_cached", name = cachedPlaylistName),
            songCount = 0,
            songThumbnails = emptyList(),
        )
    }

    val (showLiked) = rememberPreference(ShowLikedPlaylistKey, true)
    val (showDownloaded) = rememberPreference(ShowDownloadedPlaylistKey, true)
    val (showTop) = rememberPreference(ShowTopPlaylistKey, true)
    val (showCached) = rememberPreference(ShowCachedPlaylistKey, true)

    val collections = remember(
        showLiked, showDownloaded, showTop, showCached,
        likedPlaylist, downloadPlaylist, topPlaylist, cachePlaylist, topSize,
    ) {
        listOfNotNull(
            if (showLiked) {
                NocturneCollectionCardModel(
                    playlist = likedPlaylist,
                    route = "auto_playlist/liked",
                    tag = "Favorites",
                    iconRes = R.drawable.favorite,
                    accentColor = Color(0xFFC84B6E),
                    subtitle = "Your liked tracks",
                )
            } else null,
            if (showDownloaded) {
                NocturneCollectionCardModel(
                    playlist = downloadPlaylist,
                    route = "auto_playlist/downloaded",
                    tag = "Offline",
                    iconRes = R.drawable.offline,
                    accentColor = Color(0xFF287A5C),
                    subtitle = "Saved on device",
                )
            } else null,
            if (showTop) {
                NocturneCollectionCardModel(
                    playlist = topPlaylist,
                    route = "top_playlist/$topSize",
                    tag = "Charts",
                    iconRes = R.drawable.trending_up,
                    accentColor = Color(0xFFC88719),
                    subtitle = "Most played",
                )
            } else null,
            if (showCached) {
                NocturneCollectionCardModel(
                    playlist = cachePlaylist,
                    route = "cache_playlist/cached",
                    tag = "Cache",
                    iconRes = R.drawable.cached,
                    accentColor = Color(0xFF423C8C),
                    subtitle = "Instant playback",
                )
            } else null,
        )
    }

    val lazyListState = rememberLazyListState()
    val lazyGridState = rememberLazyGridState()
    val canEnterReorderMode = sortType == PlaylistSortType.CUSTOM && selectedTagIds.isEmpty()
    var reorderEnabled by rememberSaveable { mutableStateOf(false) }
    val canReorderPlaylists = canEnterReorderMode && reorderEnabled
    // Quick pills + Filter + Collections + Header = 3..4 top items before playlists
    val listHeaderItems = 3 + (if (collections.isNotEmpty()) 1 else 0)
    val mutableVisiblePlaylists = remember { mutableStateListOf<Playlist>() }
    var dragInfo by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val reorderableState = rememberReorderableLazyListState(
        lazyListState = lazyListState,
        scrollThresholdPadding = LocalPlayerAwareWindowInsets.current
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            .asPaddingValues(),
    ) { from, to ->
        if (!canReorderPlaylists) return@rememberReorderableLazyListState
        if (from.index < listHeaderItems || to.index < listHeaderItems) return@rememberReorderableLazyListState

        val fromIndex = from.index - listHeaderItems
        val toIndex = to.index - listHeaderItems

        if (fromIndex !in mutableVisiblePlaylists.indices || toIndex !in mutableVisiblePlaylists.indices) {
            return@rememberReorderableLazyListState
        }

        val currentDragInfo = dragInfo
        dragInfo = if (currentDragInfo == null) {
            fromIndex to toIndex
        } else {
            currentDragInfo.first to toIndex
        }

        mutableVisiblePlaylists.move(fromIndex, toIndex)
    }

    LaunchedEffect(visiblePlaylists, canReorderPlaylists, reorderableState.isAnyItemDragging, dragInfo) {
        if (!canReorderPlaylists) {
            mutableVisiblePlaylists.clear()
            mutableVisiblePlaylists.addAll(visiblePlaylists)
            return@LaunchedEffect
        }

        if (!reorderableState.isAnyItemDragging && dragInfo == null) {
            mutableVisiblePlaylists.clear()
            mutableVisiblePlaylists.addAll(visiblePlaylists)
        }
    }

    LaunchedEffect(reorderableState.isAnyItemDragging, canReorderPlaylists) {
        if (!canReorderPlaylists || reorderableState.isAnyItemDragging) return@LaunchedEffect

        dragInfo ?: return@LaunchedEffect
        database.transaction {
            mutableVisiblePlaylists.forEachIndexed { index, playlist ->
                setPlaylistCustomOrder(playlist.id, index)
            }
        }
        dragInfo = null
    }

    LaunchedEffect(canEnterReorderMode) {
        if (!canEnterReorderMode) reorderEnabled = false
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val scrollToTop =
        backStackEntry?.savedStateHandle?.getStateFlow("scrollToTop", false)?.collectAsState()

    val (ytmSync) = rememberPreference(YtmSyncKey, true)

    LaunchedEffect(Unit) {
        if (ytmSync) {
            withContext(Dispatchers.IO) {
                viewModel.sync()
            }
        }
    }

    LaunchedEffect(scrollToTop?.value) {
        if (scrollToTop?.value == true) {
            when (viewType) {
                LibraryViewType.LIST -> lazyListState.animateScrollToItem(0)
                LibraryViewType.GRID -> lazyGridState.animateScrollToItem(0)
            }
            backStackEntry?.savedStateHandle?.set("scrollToTop", false)
        }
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
            initialTextFieldValue = initialTextFieldValue,
            allowSyncing = allowSyncing,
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

    val brandAccent = nocturneBrandAccent()

    val quickActionsBar = @Composable {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "pill_new_playlist") {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable { showCreatePlaylistDialog = true }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.add),
                        contentDescription = null,
                        tint = brandAccent,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.create_playlist),
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            item(key = "pill_spotify") {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable { showImportSpotifyPlaylistDialog = true }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    SpotifyWaveGlyph(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Connect Spotify",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            item(key = "pill_import") {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable { showChoiceDialog = true }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = painterResource(R.drawable.playlist_import),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = "Import",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }

    val collectionsCarousel = @Composable {
        if (collections.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp, bottom = 8.dp),
            ) {
                Text(
                    text = "COLLECTIONS",
                    color = brandAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(
                        items = collections,
                        key = { _, item -> item.route },
                    ) { _, item ->
                        NocturneCollectionCard(
                            item = item,
                            onClick = { navController.navigate(item.route) },
                        )
                    }
                }
            }
        }
    }

    val headerContent = @Composable {
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Text(
                    text = "YOUR PLAYLISTS",
                    color = brandAccent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.6.sp,
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = pluralStringResource(
                        R.plurals.n_playlist,
                        playlists.size,
                        playlists.size,
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 16.dp, end = 6.dp),
            ) {
                SortHeader(
                    sortType = sortType,
                    sortDescending = sortDescending,
                    onSortTypeChange = onSortTypeChange,
                    onSortDescendingChange = onSortDescendingChange,
                    sortTypeText = { s ->
                        when (s) {
                            PlaylistSortType.CREATE_DATE -> R.string.sort_by_create_date
                            PlaylistSortType.NAME -> R.string.sort_by_name
                            PlaylistSortType.SONG_COUNT -> R.string.sort_by_song_count
                            PlaylistSortType.LAST_UPDATED -> R.string.sort_by_last_updated
                            PlaylistSortType.CUSTOM -> R.string.sort_by_custom
                        }
                    },
                )

                Spacer(Modifier.weight(1f))

                if (canEnterReorderMode) {
                    IconButton(
                        onClick = { reorderEnabled = !reorderEnabled },
                    ) {
                        Icon(
                            painter = painterResource(if (reorderEnabled) R.drawable.lock_open else R.drawable.lock),
                            contentDescription = null,
                        )
                    }
                }

                IconButton(
                    onClick = { viewType = viewType.toggle() },
                ) {
                    Icon(
                        painter = painterResource(
                            when (viewType) {
                                LibraryViewType.LIST -> R.drawable.list
                                LibraryViewType.GRID -> R.drawable.grid_view
                            },
                        ),
                        contentDescription = null,
                    )
                }
            }
        }
    }

    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val pullRefreshState = rememberPullToRefreshState()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .pullToRefresh(
                state = pullRefreshState,
                isRefreshing = isRefreshing,
                onRefresh = { if (ytmSync) viewModel.sync() },
            ),
    ) {
        val bottomContentPadding = LocalPlayerAwareWindowInsets.current
            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            .asPaddingValues()

        when (viewType) {
            LibraryViewType.LIST -> {
                LazyColumn(
                    state = lazyListState,
                    contentPadding = bottomContentPadding,
                ) {
                    item(key = "quick_actions", contentType = CONTENT_TYPE_HEADER) {
                        quickActionsBar()
                    }

                    item(key = "filter", contentType = CONTENT_TYPE_HEADER) {
                        filterContent()
                    }

                    if (collections.isNotEmpty()) {
                        item(key = "collections_carousel", contentType = CONTENT_TYPE_HEADER) {
                            collectionsCarousel()
                        }
                    }

                    item(key = "header", contentType = CONTENT_TYPE_HEADER) {
                        headerContent()
                    }

                    if (canReorderPlaylists) {
                        itemsIndexed(
                            items = mutableVisiblePlaylists,
                            key = { _, item -> item.id },
                            contentType = { _, _ -> CONTENT_TYPE_PLAYLIST },
                        ) { index, playlist ->
                            ReorderableItem(
                                state = reorderableState,
                                key = playlist.id,
                            ) {
                                CompositionLocalProvider(
                                    LocalListItemShape provides getGroupShape(index, mutableVisiblePlaylists.size),
                                ) {
                                    LibraryPlaylistListItem(
                                        navController = navController,
                                        menuState = menuState,
                                        coroutineScope = coroutineScope,
                                        playlist = playlist,
                                        useNewDesign = useNewLibraryDesign,
                                        showDragHandle = true,
                                        dragHandleModifier = Modifier.draggableHandle(),
                                    )
                                }
                            }
                        }
                    } else {
                        itemsIndexed(
                            items = visiblePlaylists,
                            key = { _, it -> it.id },
                            contentType = { _, _ -> CONTENT_TYPE_PLAYLIST },
                        ) { index, playlist ->
                            CompositionLocalProvider(
                                LocalListItemShape provides getGroupShape(index, visiblePlaylists.size),
                            ) {
                                LibraryPlaylistListItem(
                                    navController = navController,
                                    menuState = menuState,
                                    coroutineScope = coroutineScope,
                                    playlist = playlist,
                                    useNewDesign = useNewLibraryDesign,
                                )
                            }
                        }
                    }
                }

                HideOnScrollFAB(
                    visible = !newNavbar,
                    lazyListState = lazyListState,
                    icon = R.drawable.add,
                    hideOnScroll = false,
                    onClick = { showChoiceDialog = true },
                )
            }

            LibraryViewType.GRID -> {
                LazyVerticalGrid(
                    state = lazyGridState,
                    columns = GridCells.Adaptive(
                        minSize = GridThumbnailHeight + if (gridItemSize == GridItemSize.BIG) 24.dp else (-24).dp,
                    ),
                    contentPadding = bottomContentPadding,
                ) {
                    item(
                        key = "quick_actions",
                        span = { GridItemSpan(maxLineSpan) },
                        contentType = CONTENT_TYPE_HEADER,
                    ) {
                        quickActionsBar()
                    }

                    item(
                        key = "filter",
                        span = { GridItemSpan(maxLineSpan) },
                        contentType = CONTENT_TYPE_HEADER,
                    ) {
                        filterContent()
                    }

                    if (collections.isNotEmpty()) {
                        item(
                            key = "collections_carousel",
                            span = { GridItemSpan(maxLineSpan) },
                            contentType = CONTENT_TYPE_HEADER,
                        ) {
                            collectionsCarousel()
                        }
                    }

                    item(
                        key = "header",
                        span = { GridItemSpan(maxLineSpan) },
                        contentType = CONTENT_TYPE_HEADER,
                    ) {
                        headerContent()
                    }

                    items(
                        items = visiblePlaylists,
                        key = { it.id },
                        contentType = { CONTENT_TYPE_PLAYLIST },
                    ) { playlist ->
                        LibraryPlaylistGridItem(
                            navController = navController,
                            menuState = menuState,
                            coroutineScope = coroutineScope,
                            playlist = playlist,
                        )
                    }
                }

                HideOnScrollFAB(
                    visible = !newNavbar,
                    lazyListState = lazyGridState,
                    icon = R.drawable.add,
                    hideOnScroll = false,
                    onClick = { showChoiceDialog = true },
                )
            }
        }

        PullToRefreshDefaults.Indicator(
            isRefreshing = isRefreshing,
            state = pullRefreshState,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(bottomContentPadding),
        )
    }
}

@Composable
private fun NocturneCollectionCard(
    item: NocturneCollectionCardModel,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(152.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .clickable(onClick = onClick)
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Start)
                .clip(RoundedCornerShape(50))
                .background(item.accentColor.copy(alpha = 0.14f))
                .border(0.75.dp, item.accentColor.copy(alpha = 0.28f), RoundedCornerShape(50))
                .padding(horizontal = 9.dp, vertical = 3.dp),
        ) {
            Text(
                text = item.tag,
                color = item.accentColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .size(62.dp)
                .clip(CircleShape)
                .background(item.accentColor.copy(alpha = 0.16f))
                .padding(6.dp)
                .clip(CircleShape)
                .background(item.accentColor),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(item.iconRes),
                contentDescription = item.playlist.playlist.name,
                tint = Color.White,
                modifier = Modifier.size(26.dp),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = item.playlist.playlist.name,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = item.subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
