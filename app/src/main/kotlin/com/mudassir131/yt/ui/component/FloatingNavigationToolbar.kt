/*
 * Nocturne - by Mudassir
 * Licensed Under GPL-3.0
 */

package com.mudassir131.yt.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.MenuItemColors
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mudassir131.yt.R
import com.mudassir131.yt.ui.screens.Screens

@Composable
fun FloatingNavigationToolbar(
    items: List<Screens>,
    slim: Boolean = false,
    pureBlack: Boolean,
    modifier: Modifier = Modifier,
    accentColor: Color = nocturneBrandAccent(),
    isSelected: (Screens) -> Boolean,
    onItemClick: (Screens, Boolean) -> Unit,
    onIdentifyClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onStatsClick: () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val toolbarContainerColor = floatingToolbarContainerColor(pureBlack = pureBlack, isDark = isDark)
    val glassBorderColor = if (isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.78f)
    var fabMenuExpanded by rememberSaveable { mutableStateOf(false) }
    var showCreatePlaylistDialog by rememberSaveable { mutableStateOf(false) }
    var showSpotifyImportDialog by rememberSaveable { mutableStateOf(false) }

    if (showCreatePlaylistDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreatePlaylistDialog = false },
        )
    }
    if (showSpotifyImportDialog) {
        SpotifyPlaylistImportDialog(
            onDismiss = { showSpotifyImportDialog = false },
        )
    }

    val searchItem = items.firstOrNull { it.route == Screens.Search.route }
    val pillItems = items.filterNot { it.route == Screens.Search.route }
    val splitIndex = (pillItems.size + 1) / 2
    val leadingItems = pillItems.take(splitIndex)
    val trailingItems = pillItems.drop(splitIndex)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Frosted glassmorphic pill
        Surface(
            modifier = Modifier
                .weight(1f)
                .height(58.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = CircleShape,
                    ambientColor = Color(0x28000000),
                    spotColor = Color(0x30000000),
                )
                .border(1.dp, glassBorderColor, CircleShape),
            shape = CircleShape,
            color = toolbarContainerColor,
            tonalElevation = 0.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                leadingItems.forEach { screen ->
                    val selected = isSelected(screen)
                    FloatingNavigationToolbarItem(
                        screen = screen,
                        selected = selected,
                        pureBlack = pureBlack,
                        slim = slim,
                        accentColor = accentColor,
                        onClick = { onItemClick(screen, selected) },
                    )
                }

                // Elevated center '+' quick action hub
                Box(contentAlignment = Alignment.Center) {
                    val fabContainerColor = floatingToolbarFabContainerColor(pureBlack = pureBlack, isDark = isDark)
                    val fabContentColor = floatingToolbarFabContentColor(pureBlack = pureBlack, isDark = isDark, accentColor = accentColor)
                    val rotation by animateFloatAsState(
                        targetValue = if (fabMenuExpanded) 45f else 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                        label = "fab_rotation",
                    )

                    Surface(
                        onClick = { fabMenuExpanded = !fabMenuExpanded },
                        shape = CircleShape,
                        color = fabContainerColor,
                        contentColor = fabContentColor,
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize(),
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.add),
                                contentDescription = "Quick Actions",
                                modifier = Modifier
                                    .size(21.dp)
                                    .rotate(rotation),
                                tint = fabContentColor,
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = fabMenuExpanded,
                        onDismissRequest = { fabMenuExpanded = false },
                        shape = RoundedCornerShape(18.dp),
                        containerColor = if (pureBlack) Color.Black else MaterialTheme.colorScheme.surfaceContainer,
                        tonalElevation = 8.dp,
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.create_playlist)) },
                            onClick = {
                                fabMenuExpanded = false
                                showCreatePlaylistDialog = true
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.playlist_add),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            colors = getMenuColors(pureBlack),
                        )

                        DropdownMenuItem(
                            text = { Text("Import Spotify Playlist") },
                            onClick = {
                                fabMenuExpanded = false
                                showSpotifyImportDialog = true
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.playlist_import),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            colors = getMenuColors(pureBlack),
                        )

                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.music_recognition)) },
                            onClick = {
                                fabMenuExpanded = false
                                onIdentifyClick()
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.mic),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            colors = getMenuColors(pureBlack),
                        )

                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.history)) },
                            onClick = {
                                fabMenuExpanded = false
                                onHistoryClick()
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.history),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            colors = getMenuColors(pureBlack),
                        )

                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.stats)) },
                            onClick = {
                                fabMenuExpanded = false
                                onStatsClick()
                            },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(R.drawable.stats_outlined),
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                )
                            },
                            colors = getMenuColors(pureBlack),
                        )
                    }
                }

                trailingItems.forEach { screen ->
                    val selected = isSelected(screen)
                    FloatingNavigationToolbarItem(
                        screen = screen,
                        selected = selected,
                        pureBlack = pureBlack,
                        slim = slim,
                        accentColor = accentColor,
                        onClick = { onItemClick(screen, selected) },
                    )
                }
            }
        }

        // Detached circular Search button on the right
        searchItem?.let { screen ->
            val selected = isSelected(screen)
            Spacer(modifier = Modifier.width(10.dp))
            Surface(
                onClick = { onItemClick(screen, selected) },
                shape = CircleShape,
                color = if (selected) {
                    floatingToolbarSelectedItemContainerColor(pureBlack = pureBlack, isDark = isDark, accentColor = accentColor)
                } else {
                    toolbarContainerColor
                },
                modifier = Modifier
                    .size(58.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = CircleShape,
                        ambientColor = Color(0x28000000),
                        spotColor = Color(0x30000000),
                    )
                    .border(1.dp, glassBorderColor, CircleShape),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(if (selected) screen.iconIdActive else screen.iconIdInactive),
                        contentDescription = stringResource(screen.titleId),
                        tint = if (selected) {
                            floatingToolbarSelectedItemContentColor(pureBlack = pureBlack, isDark = isDark, accentColor = accentColor)
                        } else {
                            floatingToolbarItemContentColor(pureBlack = pureBlack)
                        },
                        modifier = Modifier.size(23.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun getMenuColors(pureBlack: Boolean): MenuItemColors {
    return MenuDefaults.itemColors(
        textColor = if (pureBlack) Color.White else MaterialTheme.colorScheme.onSurface,
        leadingIconColor = if (pureBlack) Color.White.copy(alpha = 0.82f) else MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun FloatingNavigationToolbarItem(
    screen: Screens,
    selected: Boolean,
    pureBlack: Boolean,
    slim: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val shape = RoundedCornerShape(24.dp)
    val containerColor by animateColorAsState(
        targetValue = when {
            selected -> floatingToolbarSelectedItemContainerColor(pureBlack = pureBlack, isDark = isDark, accentColor = accentColor)
            else -> Color.Transparent
        },
        label = "item_container_color",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            selected -> floatingToolbarSelectedItemContentColor(pureBlack = pureBlack, isDark = isDark, accentColor = accentColor)
            else -> floatingToolbarItemContentColor(pureBlack = pureBlack)
        },
        label = "item_content_color",
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.91f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "item_scale",
    )

    val showLabel = selected && !slim

    Row(
        modifier = Modifier
            .scale(scale)
            .animateContentSize()
            .clip(shape)
            .background(color = containerColor, shape = shape)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                role = Role.Tab,
                onClick = onClick,
            )
            .widthIn(min = 44.dp)
            .padding(
                horizontal = if (showLabel) 13.dp else 10.dp,
                vertical = 9.dp,
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(if (selected) screen.iconIdActive else screen.iconIdInactive),
            contentDescription = stringResource(screen.titleId),
            tint = contentColor,
            modifier = Modifier.size(22.dp),
        )

        if (showLabel) {
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = stringResource(screen.titleId),
                color = contentColor,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun floatingToolbarContainerColor(pureBlack: Boolean, isDark: Boolean): Color =
    when {
        pureBlack -> Color.Black.copy(alpha = 0.92f)
        isDark -> MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f)
        else -> Color.White.copy(alpha = 0.86f)
    }

@Composable
private fun floatingToolbarFabContainerColor(pureBlack: Boolean, isDark: Boolean): Color =
    when {
        pureBlack -> Color.White.copy(alpha = 0.16f)
        isDark -> MaterialTheme.colorScheme.surfaceContainerHighest
        else -> Color.White
    }

@Composable
private fun floatingToolbarFabContentColor(pureBlack: Boolean, isDark: Boolean, accentColor: Color): Color =
    when {
        pureBlack -> Color.White
        isDark -> MaterialTheme.colorScheme.onSurface
        else -> accentColor
    }

@Composable
private fun floatingToolbarSelectedItemContainerColor(pureBlack: Boolean, isDark: Boolean, accentColor: Color): Color =
    when {
        pureBlack -> Color.White.copy(alpha = 0.14f)
        isDark -> MaterialTheme.colorScheme.secondaryContainer
        else -> accentColor.copy(alpha = 0.12f)
    }

@Composable
private fun floatingToolbarSelectedItemContentColor(pureBlack: Boolean, isDark: Boolean, accentColor: Color): Color =
    when {
        pureBlack -> Color.White
        isDark -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> accentColor
    }

@Composable
private fun floatingToolbarItemContentColor(pureBlack: Boolean): Color =
    if (pureBlack) Color.White.copy(alpha = 0.82f) else MaterialTheme.colorScheme.onSurfaceVariant
