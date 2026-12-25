package com.halil.ozel.moviedb.navigation

import androidx.annotation.StringRes
import com.halil.ozel.moviedb.R

enum class MediaCategory(@param:StringRes val title: Int, val isMovie: Boolean) {
    MOVIE_NOW_PLAYING(R.string.now_playing, true),
    MOVIE_POPULAR(R.string.popular, true),
    MOVIE_TOP_RATED(R.string.top_rated, true),
    MOVIE_UPCOMING(R.string.upcoming, true),
    TV_POPULAR(R.string.popular_tv, false),
    TV_TOP_RATED(R.string.top_rated_tv, false),
    TV_AIRING_TODAY(R.string.airing_today, false),
    TV_ON_THE_AIR(R.string.on_the_air, false)
}
