/*
 * Nocturne - by Mudassir
 * Licensed Under GPL-3.0
 */

package com.mudassir131.yt.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.mudassir131.yt.LocalDatabase
import com.mudassir131.yt.LocalPlayerConnection
import com.mudassir131.yt.R
import com.mudassir131.yt.db.entities.PlaylistEntity
import com.mudassir131.yt.db.entities.Song
import com.mudassir131.yt.extensions.togglePlayPause
import com.mudassir131.yt.innertube.YouTube
import com.mudassir131.yt.innertube.models.AlbumItem
import com.mudassir131.yt.innertube.models.ArtistItem
import com.mudassir131.yt.innertube.models.PlaylistItem
import com.mudassir131.yt.innertube.models.SongItem
import com.mudassir131.yt.innertube.models.WatchEndpoint
import com.mudassir131.yt.innertube.models.YTItem
import com.mudassir131.yt.innertube.utils.completed
import com.mudassir131.yt.models.MediaMetadata
import com.mudassir131.yt.models.toMediaMetadata
import com.mudassir131.yt.playback.PlayerConnection
import com.mudassir131.yt.playback.queues.YouTubeAlbumRadio
import com.mudassir131.yt.playback.queues.YouTubeQueue
import com.mudassir131.yt.ui.component.MenuState
import com.mudassir131.yt.ui.component.NocturneIndigoSoft
import com.mudassir131.yt.ui.component.NocturneWordmark
import com.mudassir131.yt.ui.component.nocturneBrandAccent
import com.mudassir131.yt.ui.component.rememberNocturneThumbRequest
import com.mudassir131.yt.ui.menu.AddToPlaylistDialog
import com.mudassir131.yt.ui.menu.SongMenu
import com.mudassir131.yt.ui.menu.YouTubeAlbumMenu
import com.mudassir131.yt.ui.menu.YouTubePlaylistMenu
import com.mudassir131.yt.ui.menu.YouTubeSongMenu
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

data class CuratedFeature(
    val category: String,
    val playlist: PlaylistItem,
)

private val CuratedCardScrim = Brush.verticalGradient(
    listOf(Color(0x66000000), Color(0x22000000), Color(0xB3000000)),
)

private val DailyCardScrim = Brush.verticalGradient(
    colors = listOf(Color.Transparent, Color(0x99000000)),
)

@Composable
fun HomePersonalizedHeader(
    name: String,
    navController: NavController,
    modifier: Modifier = Modifier,
    avatarUrl: String? = null,
) {
    val brandAccent = nocturneBrandAccent()
    val initial = remember(name) { name.firstOrNull()?.uppercaseChar()?.toString() ?: "N" }
    val avatarRequest = rememberNocturneThumbRequest(avatarUrl, 40.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        // User avatar with subtle unread/activity dot
        Box(
            modifier = Modifier
                .size(42.dp)
                .clickable { navController.navigate("settings/account") },
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                if (avatarRequest != null) {
                    AsyncImage(
                        model = avatarRequest,
                        contentDescription = name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Text(
                        text = initial,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = brandAccent,
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .align(Alignment.TopEnd)
                    .background(brandAccent, CircleShape)
                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape),
            )
        }

        // Centered Nocturne cursive script logo
        NocturneWordmark(
            fontSize = 27.sp,
            color = brandAccent,
        )

        // Announcements & Settings actions
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable { navController.navigate("broadcast") },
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
                    .clickable { navController.navigate("settings") },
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
fun CuratedTrendingCarousel(
    features: List<CuratedFeature>,
    navController: NavController,
    modifier: Modifier = Modifier,
) {
    if (features.isEmpty()) return
    val playerConnection = LocalPlayerConnection.current
    val database = LocalDatabase.current
    val brandAccent = nocturneBrandAccent()

    // Single shared Room flow for liked curated browseIds instead of per-card collectors
    val likedBrowseIds by remember(database) {
        database.playlistsByCreateDateAsc().map { playlists ->
            playlists.mapNotNull { entry ->
                val p = entry.playlist
                if (p.bookmarkedAt != null) p.browseId else null
            }.toSet()
        }
    }.collectAsState(initial = emptySet())

    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
    ) {
        items(
            items = features,
            key = { it.playlist.id },
        ) { feature ->
            Column(modifier = Modifier.width(278.dp)) {
                Text(
                    text = feature.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 0.8.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = feature.playlist.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Nocturne Music",
                    fontFamily = FontFamily.Cursive,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = brandAccent,
                )
                Spacer(modifier = Modifier.height(10.dp))

                CuratedCard(
                    feature = feature,
                    isFavorite = feature.playlist.id in likedBrowseIds,
                    onOpen = {
                        navController.navigate(
                            "curated/${feature.playlist.id}?category=${Uri.encode(feature.category)}" +
                                "&title=${Uri.encode(feature.playlist.title)}" +
                                "&thumbnail=${Uri.encode(feature.playlist.thumbnail.orEmpty())}",
                        )
                    },
                    onPlay = {
                        feature.playlist.playEndpoint?.let { endpoint ->
                            playerConnection?.playQueue(YouTubeQueue(endpoint))
                        } ?: navController.navigate("online_playlist/${feature.playlist.id}")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp),
                )
            }
        }
    }
}

@Composable
private fun CuratedCard(
    feature: CuratedFeature,
    isFavorite: Boolean,
    onOpen: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val database = LocalDatabase.current
    val scope = rememberCoroutineScope()
    var showAddDialog by rememberSaveable(feature.playlist.id) { mutableStateOf(false) }

    if (showAddDialog) {
        AddToPlaylistDialog(
            isVisible = true,
            onGetSong = { _ ->
                val media = YouTube.playlist(feature.playlist.id).completed().getOrNull()
                    ?.songs.orEmpty().map { it.toMediaMetadata() }
                database.transaction { media.forEach(::insert) }
                media.map { it.id }
            },
            onDismiss = { showAddDialog = false },
            onAddComplete = { count, _ ->
                Toast.makeText(
                    context,
                    "$count song${if (count == 1) "" else "s"} added",
                    Toast.LENGTH_SHORT,
                ).show()
            },
        )
    }

    val palette = remember(feature.category, feature.playlist.title) {
        curatedPalette("${feature.category} ${feature.playlist.title}")
    }
    val gradientBrush = remember(palette) { Brush.linearGradient(palette) }
    val thumbRequest = rememberNocturneThumbRequest(feature.playlist.thumbnail, 278.dp, 152.dp)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(24.dp),
        color = palette.first(),
        tonalElevation = 1.dp,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBrush),
        ) {
            AsyncImage(
                model = thumbRequest,
                contentDescription = feature.playlist.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            Box(
                Modifier
                    .fillMaxSize()
                    .background(CuratedCardScrim),
            )

            Text(
                text = feature.playlist.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth(0.68f)
                    .padding(16.dp),
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
            ) {
                CuratedSecondaryAction(
                    icon = if (isFavorite) R.drawable.favorite else R.drawable.favorite_border,
                    contentDescription = if (isFavorite) "Remove favorite" else "Favorite collection",
                    onClick = {
                        scope.launch(Dispatchers.IO) {
                            val existing = database.getPlaylistById(feature.playlist.id)
                            database.transaction {
                                val current = existing?.playlist
                                if (current == null) {
                                    insert(
                                        PlaylistEntity(
                                            name = feature.playlist.title,
                                            browseId = feature.playlist.id,
                                            thumbnailUrl = feature.playlist.thumbnail,
                                            isEditable = false,
                                            remoteSongCount = feature.playlist.songCountText
                                                ?.let { Regex("""\d+""").find(it)?.value?.toIntOrNull() },
                                            playEndpointParams = feature.playlist.playEndpoint?.params,
                                            shuffleEndpointParams = feature.playlist.shuffleEndpoint?.params,
                                            radioEndpointParams = feature.playlist.radioEndpoint?.params,
                                        ).toggleLike(),
                                    )
                                } else {
                                    update(current, feature.playlist)
                                    update(current.toggleLike())
                                }
                            }
                        }
                    },
                )
                CuratedSecondaryAction(
                    icon = R.drawable.playlist_add,
                    contentDescription = "Add collection to playlist",
                    onClick = { showAddDialog = true },
                )
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = feature.playlist.songCountText
                        ?: "${feature.category} • Nocturne Edition",
                    color = Color.White.copy(alpha = 0.86f),
                    fontSize = 12.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(NocturneIndigoSoft.copy(alpha = 0.55f))
                        .border(1.dp, Color.White.copy(alpha = 0.48f), CircleShape)
                        .clickable(onClick = onPlay),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.play),
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CuratedSecondaryAction(
    icon: Int,
    contentDescription: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.Black.copy(alpha = 0.34f),
        contentColor = Color.White,
        modifier = Modifier.size(32.dp),
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = contentDescription,
            modifier = Modifier.padding(7.dp),
        )
    }
}

/**
 * BLAST TODAY section matching Nocturne's ringed circular playlist cards with listener badges.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun BlastTodaySection(
    items: List<YTItem>,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    haptic: HapticFeedback,
    scope: CoroutineScope,
    modifier: Modifier = Modifier,
) {
    val displayItems = remember(items) { items.distinctBy { it.id }.take(12) }
    if (displayItems.isEmpty()) return
    val brandAccent = nocturneBrandAccent()
    val ringColors = remember {
        listOf(Color(0xFFC88719), Color(0xFF17171F), Color(0xFF423C8C), Color(0xFF1F6E5D))
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "BLAST TODAY",
            color = brandAccent,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(
                items = displayItems,
                key = { _, item -> "blast_${item.id}" },
            ) { index, item ->
                val ringColor = ringColors[index % ringColors.size]
                val isItemActive = when (item) {
                    is SongItem -> item.id == mediaMetadata?.id
                    is AlbumItem -> item.id == mediaMetadata?.album?.id
                    else -> false
                }
                val categoryLabel = when (item) {
                    is PlaylistItem -> "PUBLIC PLAYLIST"
                    is AlbumItem -> "NEW ALBUM"
                    is SongItem -> "TRENDING TRACK"
                    is ArtistItem -> "FEATURED ARTIST"
                }
                val subtitleText = remember(item) {
                    when (item) {
                        is PlaylistItem -> item.author?.name ?: item.songCountText ?: "Curated on Nocturne"
                        is AlbumItem -> item.artists?.joinToString { it.name } ?: "Album"
                        is SongItem -> item.artists.joinToString { it.name }
                        is ArtistItem -> "Artist Radio"
                    }
                }
                val thumbRequest = rememberNocturneThumbRequest(item.thumbnail, 90.dp)

                val openOrPlay = remember(item, isItemActive) {
                    {
                        when (item) {
                            is PlaylistItem -> navController.navigate("online_playlist/${item.id}")
                            is AlbumItem -> navController.navigate("album/${item.id}")
                            is ArtistItem -> navController.navigate("artist/${item.id}")
                            is SongItem -> {
                                if (isItemActive) {
                                    playerConnection.player.togglePlayPause()
                                } else {
                                    playerConnection.playQueue(
                                        YouTubeQueue(
                                            endpoint = WatchEndpoint(videoId = item.id),
                                            preloadItem = item.toMediaMetadata(),
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                val playAction = remember(item, isItemActive) {
                    {
                        when (item) {
                            is PlaylistItem -> item.playEndpoint?.let {
                                playerConnection.playQueue(YouTubeQueue(it))
                            } ?: navController.navigate("online_playlist/${item.id}")
                            is AlbumItem -> playerConnection.playQueue(YouTubeAlbumRadio(item.playlistId))
                            is ArtistItem -> item.radioEndpoint?.let {
                                playerConnection.playQueue(YouTubeQueue(it))
                            } ?: navController.navigate("artist/${item.id}")
                            is SongItem -> {
                                if (isItemActive) {
                                    playerConnection.player.togglePlayPause()
                                } else {
                                    playerConnection.playQueue(
                                        YouTubeQueue(
                                            endpoint = WatchEndpoint(videoId = item.id),
                                            preloadItem = item.toMediaMetadata(),
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .width(168.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .combinedClickable(
                            onClick = openOrPlay,
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                menuState.show {
                                    when (item) {
                                        is SongItem -> YouTubeSongMenu(item, navController, menuState::dismiss)
                                        is AlbumItem -> YouTubeAlbumMenu(item, navController, menuState::dismiss)
                                        is PlaylistItem -> YouTubePlaylistMenu(
                                            playlist = item,
                                            coroutineScope = scope,
                                            onDismiss = menuState::dismiss,
                                        )
                                        is ArtistItem -> Unit
                                    }
                                }
                            },
                        )
                        .padding(horizontal = 12.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier.size(114.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .clip(CircleShape)
                                .background(ringColor)
                                .padding(7.dp)
                                .clip(CircleShape),
                        ) {
                            AsyncImage(
                                model = thumbRequest,
                                contentDescription = item.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }

                        // Clustered listener initials badges
                        BlastMiniBadge(
                            text = "N",
                            background = Color(0xFF4C5682),
                            modifier = Modifier
                                .size(22.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = (-14).dp, y = 2.dp),
                        )
                        BlastMiniBadge(
                            text = "M",
                            background = Color(0xFF285C4D),
                            modifier = Modifier
                                .size(20.dp)
                                .align(Alignment.CenterStart)
                                .offset(x = 2.dp, y = 10.dp),
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-2).dp, y = 18.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF1A1A22))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        ) {
                            Text(
                                text = "99+",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = 4.dp, y = (-4).dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF3A3A46).copy(alpha = 0.9f))
                                .clickable(onClick = playAction)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (isItemActive && isPlaying) R.drawable.pause else R.drawable.play,
                                ),
                                contentDescription = "Play ${item.title}",
                                tint = Color.White,
                                modifier = Modifier.size(10.dp),
                            )
                            Text(
                                text = if (isItemActive && isPlaying) "Live" else "Play",
                                color = Color.White,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = categoryLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 9.5.sp,
                        letterSpacing = 0.7.sp,
                        maxLines = 1,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun BlastMiniBadge(
    text: String,
    background: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .border(1.5.dp, MaterialTheme.colorScheme.surfaceContainerLow, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

/**
 * PLAYLIST OF THE DAY section featuring large rounded-square cards with frosted top-left tags.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlaylistOfTheDaySection(
    songs: List<Song>,
    mediaMetadata: MediaMetadata?,
    isPlaying: Boolean,
    navController: NavController,
    playerConnection: PlayerConnection,
    menuState: MenuState,
    haptic: HapticFeedback,
    modifier: Modifier = Modifier,
) {
    val displaySongs = remember(songs) { songs.distinctBy { it.id }.take(12) }
    if (displaySongs.isEmpty()) return
    val brandAccent = nocturneBrandAccent()

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "PLAYLIST OF THE DAY",
            color = brandAccent,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Spacer(modifier = Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(
                items = displaySongs,
                key = { _, song -> "daily_${song.id}" },
            ) { index, song ->
                val isActive = song.id == mediaMetadata?.id
                val badgeLabel = when {
                    song.song.albumName != null && index % 2 == 0 -> "Album"
                    index % 3 == 2 -> "Mix"
                    else -> "Song"
                }
                val thumbRequest = rememberNocturneThumbRequest(song.song.thumbnailUrl, 168.dp)
                val artistsText = remember(song) { song.artists.joinToString { it.name } }

                Box(
                    modifier = Modifier
                        .size(168.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .combinedClickable(
                            onClick = {
                                if (isActive) {
                                    playerConnection.player.togglePlayPause()
                                } else {
                                    playerConnection.playQueue(YouTubeQueue.radio(song.toMediaMetadata()))
                                }
                            },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                menuState.show {
                                    SongMenu(
                                        originalSong = song,
                                        navController = navController,
                                        onDismiss = menuState::dismiss,
                                    )
                                }
                            },
                        ),
                ) {
                    AsyncImage(
                        model = thumbRequest,
                        contentDescription = song.song.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DailyCardScrim),
                    )

                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.24f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = badgeLabel,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }

                    if (isActive && isPlaying) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(NocturneIndigoSoft.copy(alpha = 0.85f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.volume_up),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp),
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(14.dp),
                    ) {
                        Text(
                            text = song.song.title,
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = artistsText,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

private fun curatedPalette(text: String): List<Color> {
    val lower = text.lowercase()
    val pair = when {
        "punjabi" in lower -> Color(0xFF9A3412) to Color(0xFFF59E0B)
        "bollywood" in lower || "hindi" in lower -> Color(0xFF4C1D95) to Color(0xFFDB2777)
        "romance" in lower || "love" in lower -> Color(0xFF9F1239) to Color(0xFFFB7185)
        "chill" in lower || "relax" in lower -> Color(0xFF075985) to Color(0xFF22D3EE)
        "workout" in lower || "party" in lower -> Color(0xFF7C2D12) to Color(0xFFEF4444)
        "devotional" in lower -> Color(0xFF92400E) to Color(0xFFFBBF24)
        "hip" in lower || "rap" in lower -> Color(0xFF111827) to Color(0xFF7C3AED)
        "international" in lower || "global" in lower || "pop" in lower -> Color(0xFF1E3A8A) to Color(0xFF8B5CF6)
        else -> Color(0xFF231F5D) to Color(0xFF5D57A5)
    }
    return listOf(pair.first, pair.second.copy(alpha = 0.88f))
}
