/*
 * Nocturne - by Mudassir
 * Licensed Under GPL-3.0
 */

package com.mudassir131.yt.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import coil3.compose.AsyncImage
import com.mudassir131.yt.LocalPlayerAwareWindowInsets
import com.mudassir131.yt.LocalPlayerConnection
import com.mudassir131.yt.R
import com.mudassir131.yt.constants.DisableBlurKey
import com.mudassir131.yt.extensions.togglePlayPause
import com.mudassir131.yt.innertube.models.AlbumItem
import com.mudassir131.yt.innertube.models.SongItem
import com.mudassir131.yt.innertube.models.WatchEndpoint
import com.mudassir131.yt.models.toMediaMetadata
import com.mudassir131.yt.playback.queues.YouTubeAlbumRadio
import com.mudassir131.yt.playback.queues.YouTubeQueue
import com.mudassir131.yt.ui.component.DashedPlaybackRing
import com.mudassir131.yt.ui.component.LocalMenuState
import com.mudassir131.yt.ui.component.NavigationTitle
import com.mudassir131.yt.ui.component.NocturneDynamicScreen
import com.mudassir131.yt.ui.component.NocturneWordmark
import com.mudassir131.yt.ui.component.SpotifyPlaylistImportDialog
import com.mudassir131.yt.ui.component.SpotifyWaveGlyph
import com.mudassir131.yt.ui.component.nocturneBrandAccent
import com.mudassir131.yt.ui.component.rememberNocturneThumbRequest
import com.mudassir131.yt.ui.component.shimmer.GridItemPlaceHolder
import com.mudassir131.yt.ui.component.shimmer.ShimmerHost
import com.mudassir131.yt.ui.component.shimmer.TextPlaceholder
import com.mudassir131.yt.ui.menu.YouTubeAlbumMenu
import com.mudassir131.yt.ui.menu.YouTubeSongMenu
import com.mudassir131.yt.utils.rememberPreference
import com.mudassir131.yt.viewmodels.ChartsViewModel
import com.mudassir131.yt.viewmodels.ExploreViewModel
import kotlinx.coroutines.launch
import kotlin.math.abs

private val RankedCardScrim = Brush.verticalGradient(
    colors = listOf(Color(0x55000000), Color.Transparent, Color(0xB3000000)),
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExploreScreen(
    navController: NavController,
    exploreViewModel: ExploreViewModel = hiltViewModel(),
    chartsViewModel: ChartsViewModel = hiltViewModel(),
) {
    val menuState = LocalMenuState.current
    val haptic = LocalHapticFeedback.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val isPlaying by playerConnection.isPlaying.collectAsState()
    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()
    val (disableBlur) = rememberPreference(DisableBlurKey, true)

    val explorePage by exploreViewModel.explorePage.collectAsState()
    val chartsPage by chartsViewModel.chartsPage.collectAsState()
    val isChartsLoading by chartsViewModel.isLoading.collectAsState()

    val coroutineScope = rememberCoroutineScope()
    val lazyListState = rememberLazyListState()
    var showSpotifyDialog by rememberSaveable { mutableStateOf(false) }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val scrollToTop by backStackEntry?.savedStateHandle
        ?.getStateFlow("scrollToTop", false)?.collectAsState() ?: return

    LaunchedEffect(Unit) {
        if (chartsPage == null) {
            chartsViewModel.loadCharts()
        }
    }

    LaunchedEffect(scrollToTop) {
        if (scrollToTop) {
            lazyListState.animateScrollToItem(0)
            backStackEntry?.savedStateHandle?.set("scrollToTop", false)
        }
    }

    if (showSpotifyDialog) {
        SpotifyPlaylistImportDialog(
            onDismiss = { showSpotifyDialog = false },
        )
    }

    val deckAlbums = remember(explorePage) {
        explorePage?.newReleaseAlbums.orEmpty().distinctBy { it.id }
    }
    val rankedSongs = remember(chartsPage) {
        chartsPage?.sections.orEmpty()
            .filter { it.title != "Top music videos" }
            .flatMap { it.items.filterIsInstance<SongItem>() }
            .distinctBy { it.id }
            .take(15)
    }
    val brandAccent = nocturneBrandAccent()

    NocturneDynamicScreen(disableBlur = disableBlur) {
        LazyColumn(
            state = lazyListState,
            contentPadding = LocalPlayerAwareWindowInsets.current.asPaddingValues(),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxSize(),
        ) {
            item(key = "discover_header") {
                DiscoverTopHeader(
                    onBackClick = {
                        if (!navController.popBackStack()) {
                            navController.navigate(Screens.Home.route) {
                                launchSingleTop = true
                            }
                        }
                    },
                    onMagicMixClick = {
                        val randomSong = rankedSongs.randomOrNull()
                        if (randomSong != null) {
                            playerConnection.playQueue(
                                YouTubeQueue(
                                    endpoint = WatchEndpoint(videoId = randomSong.id),
                                    preloadItem = randomSong.toMediaMetadata(),
                                ),
                            )
                        } else {
                            deckAlbums.randomOrNull()?.let { album ->
                                playerConnection.playQueue(YouTubeAlbumRadio(album.playlistId))
                            }
                        }
                    },
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Connect Spotify pill button -> launches real Spotify playlist importer
            item(key = "connect_spotify") {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable { showSpotifyDialog = true }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SpotifyWaveGlyph(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Connect Spotify",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
            }

            // Fanned 3D album deck + focused album playback controls
            item(key = "album_deck") {
                if (deckAlbums.isNotEmpty()) {
                    val initialIndex = remember(deckAlbums.size) {
                        if (deckAlbums.size >= 3) 2.coerceAtMost(deckAlbums.lastIndex) else 0
                    }
                    val pagerState = rememberPagerState(
                        initialPage = initialIndex,
                        pageCount = { deckAlbums.size },
                    )
                    val focusedAlbum = deckAlbums[pagerState.currentPage]
                    val isFocusedAlbumPlaying = isPlaying && mediaMetadata?.album?.id == focusedAlbum.id

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(212.dp),
                        ) {
                            val cardWidth = 186.dp
                            val horizontalPadding = ((maxWidth - cardWidth) / 2).coerceAtLeast(16.dp)

                            HorizontalPager(
                                state = pagerState,
                                pageSize = PageSize.Fixed(cardWidth),
                                contentPadding = PaddingValues(horizontal = horizontalPadding),
                                beyondViewportPageCount = 2,
                                key = { deckAlbums[it].id },
                                modifier = Modifier.fillMaxSize(),
                            ) { page ->
                                val album = deckAlbums[page]
                                val pageOffset =
                                    (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                                val absOffset = abs(pageOffset)
                                val scale = (1f - 0.14f * absOffset).coerceAtLeast(0.68f)
                                val isFocused = page == pagerState.currentPage

                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .zIndex(10f - absOffset)
                                        .graphicsLayer {
                                            scaleX = scale
                                            scaleY = scale
                                            translationX = pageOffset * 96.dp.toPx()
                                            rotationZ = -pageOffset * 8.5f
                                            alpha = (1f - 0.08f * absOffset).coerceAtLeast(0.75f)
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    FannedAlbumDeckCard(
                                        album = album,
                                        isFocused = isFocused,
                                        onClick = {
                                            if (isFocused) {
                                                navController.navigate("album/${album.id}")
                                            } else {
                                                coroutineScope.launch {
                                                    pagerState.animateScrollToPage(page)
                                                }
                                            }
                                        },
                                        onLongClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            menuState.show {
                                                YouTubeAlbumMenu(
                                                    albumItem = album,
                                                    navController = navController,
                                                    onDismiss = menuState::dismiss,
                                                )
                                            }
                                        },
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = focusedAlbum.artists?.joinToString { it.name }.orEmpty()
                                .ifBlank { "Nocturne Release" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 24.dp),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = focusedAlbum.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 24.dp),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = focusedAlbum.year?.let { "$it  •  Album" } ?: "New Release",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(horizontal = 18.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.skip_previous),
                                contentDescription = "Previous",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clickable {
                                        val prev = (pagerState.currentPage - 1).coerceAtLeast(0)
                                        coroutineScope.launch { pagerState.animateScrollToPage(prev) }
                                    },
                            )

                            DashedPlaybackRing(
                                isPlaying = isFocusedAlbumPlaying,
                                ringColor = brandAccent,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        if (mediaMetadata?.album?.id == focusedAlbum.id) {
                                            playerConnection.player.togglePlayPause()
                                        } else {
                                            playerConnection.playQueue(YouTubeAlbumRadio(focusedAlbum.playlistId))
                                        }
                                    },
                            ) {
                                Icon(
                                    painter = painterResource(
                                        if (isFocusedAlbumPlaying) R.drawable.pause else R.drawable.play,
                                    ),
                                    contentDescription = if (isFocusedAlbumPlaying) "Pause" else "Play",
                                    tint = brandAccent,
                                    modifier = Modifier.size(19.dp),
                                )
                            }

                            Icon(
                                painter = painterResource(R.drawable.skip_next),
                                contentDescription = "Next",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clickable {
                                        val next = (pagerState.currentPage + 1).coerceAtMost(deckAlbums.lastIndex)
                                        coroutineScope.launch { pagerState.animateScrollToPage(next) }
                                    },
                            )
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ShimmerHost {
                            Box(
                                modifier = Modifier
                                    .size(186.dp)
                                    .clip(RoundedCornerShape(28.dp))
                                    .background(MaterialTheme.colorScheme.onSurface),
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            TextPlaceholder(
                                height = 24.dp,
                                modifier = Modifier.width(180.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }
            }

            // Ranked 1, 2, 3... chart cards row
            item(key = "ranked_charts") {
                if (isChartsLoading && rankedSongs.isEmpty()) {
                    ShimmerHost {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(horizontal = 20.dp),
                        ) {
                            repeat(3) {
                                GridItemPlaceHolder()
                            }
                        }
                    }
                } else if (rankedSongs.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        itemsIndexed(
                            items = rankedSongs,
                            key = { _, song -> "chart_rank_${song.id}" },
                        ) { index, song ->
                            val isActive = song.id == mediaMetadata?.id
                            RankedDiscoverCard(
                                rank = index + 1,
                                song = song,
                                isActive = isActive && isPlaying,
                                onClick = {
                                    if (song.id == mediaMetadata?.id) {
                                        playerConnection.player.togglePlayPause()
                                    } else {
                                        playerConnection.playQueue(
                                            YouTubeQueue(
                                                endpoint = WatchEndpoint(videoId = song.id),
                                                preloadItem = song.toMediaMetadata(),
                                            ),
                                        )
                                    }
                                },
                                onLongClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    menuState.show {
                                        YouTubeSongMenu(
                                            song = song,
                                            navController = navController,
                                            onDismiss = menuState::dismiss,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }

            // Mood and genres below for complete exploration
            explorePage?.moodAndGenres?.let { moodAndGenres ->
                item(key = "mood_and_genres") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(20.dp))
                        NavigationTitle(
                            title = stringResource(R.string.mood_and_genres),
                            onClick = { navController.navigate("mood_and_genres") },
                        )
                        LazyHorizontalGrid(
                            rows = GridCells.Fixed(4),
                            contentPadding = PaddingValues(6.dp),
                            modifier = Modifier.height((MoodAndGenresButtonHeight + 12.dp) * 4 + 12.dp),
                        ) {
                            items(moodAndGenres) { genre ->
                                MoodAndGenresButton(
                                    title = genre.title,
                                    onClick = {
                                        navController.navigate("youtube_browse/${genre.endpoint.browseId}?params=${genre.endpoint.params}")
                                    },
                                    modifier = Modifier
                                        .padding(6.dp)
                                        .width(180.dp),
                                )
                            }
                        }
                    }
                }
            }

            item(key = "discover_bottom_spacer") {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun DiscoverTopHeader(
    onBackClick: () -> Unit,
    onMagicMixClick: () -> Unit,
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
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.arrow_back),
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(22.dp),
            )
        }

        NocturneWordmark(
            fontSize = 27.sp,
            color = brandAccent,
        )

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(onClick = onMagicMixClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.auto_awesome),
                contentDescription = "Nocturne Shuffle Mix",
                tint = brandAccent,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FannedAlbumDeckCard(
    album: AlbumItem,
    isFocused: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val thumbRequest = rememberNocturneThumbRequest(album.thumbnail, 186.dp)
    Box(
        modifier = Modifier
            .size(186.dp)
            .clip(RoundedCornerShape(28.dp))
            .border(
                width = if (isFocused) 1.5.dp else 0.75.dp,
                color = if (isFocused) Color.White.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.25f),
                shape = RoundedCornerShape(28.dp),
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        AsyncImage(
            model = thumbRequest,
            contentDescription = album.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RankedDiscoverCard(
    rank: Int,
    song: SongItem,
    isActive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val thumbRequest = rememberNocturneThumbRequest(song.thumbnail, 134.dp, 172.dp)
    val artistsText = remember(song) { song.artists.joinToString { it.name } }

    Box(
        modifier = Modifier
            .width(134.dp)
            .height(172.dp)
            .clip(RoundedCornerShape(24.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            ),
    ) {
        AsyncImage(
            model = thumbRequest,
            contentDescription = song.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(RankedCardScrim),
        )

        Text(
            text = rank.toString(),
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 14.dp, top = 10.dp),
        )

        if (isActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.volume_up),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp),
        ) {
            Text(
                text = song.title,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = artistsText,
                color = Color.White.copy(alpha = 0.78f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
