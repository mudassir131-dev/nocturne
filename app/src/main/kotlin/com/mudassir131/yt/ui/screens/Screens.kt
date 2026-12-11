/*
 * Nocturne - by Mudassir

 * Licensed Under GPL-3.0
 */



package com.mudassir131.yt.ui.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.mudassir131.yt.R

@Immutable
sealed class Screens(
    @StringRes val titleId: Int,
    @DrawableRes val iconIdInactive: Int,
    @DrawableRes val iconIdActive: Int,
    val route: String,
) {
    object Home : Screens(
        titleId = R.string.home,
        iconIdInactive = R.drawable.home_outlined,
        iconIdActive = R.drawable.home_filled,
        route = "home"
    )

    object Discover : Screens(
        titleId = R.string.explore,
        iconIdInactive = R.drawable.explore_outlined,
        iconIdActive = R.drawable.explore_filled,
        route = "explore"
    )

    object Search : Screens(
        titleId = R.string.search,
        iconIdInactive = R.drawable.search,
        iconIdActive = R.drawable.search,
        route = "search"
    )

    object Library : Screens(
        titleId = R.string.filter_library,
        iconIdInactive = R.drawable.library_outlined,
        iconIdActive = R.drawable.library_filled,
        route = "library"
    )

    object Stats : Screens(
        titleId = R.string.stats,
        iconIdInactive = R.drawable.stats_outlined,
        iconIdActive = R.drawable.stats,
        route = "stats"
    )

    object History : Screens(
        titleId = R.string.history,
        iconIdInactive = R.drawable.history,
        iconIdActive = R.drawable.history,
        route = "history"
    )




    companion object {
        val MainScreens = listOf(Home, Discover, Stats, History, Library, Search)

        /** Tabs for the floating bottom bar: Home -> Discover -> Library -> Search. */
        val ExpressiveScreens = listOf(Home, Discover, Library, Search)
    }
}
