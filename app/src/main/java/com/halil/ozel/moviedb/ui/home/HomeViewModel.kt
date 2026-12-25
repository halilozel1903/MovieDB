package com.halil.ozel.moviedb.ui.home

import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.async
import com.halil.ozel.moviedb.BuildConfig
import androidx.annotation.StringRes
import com.halil.ozel.moviedb.R
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.halil.ozel.moviedb.domain.model.Movie
import com.halil.ozel.moviedb.domain.model.TvSeries
import com.halil.ozel.moviedb.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val popularMovies: List<Movie> = emptyList(),
    val nowPlayingMovies: List<Movie> = emptyList(),
    val topRatedMovies: List<Movie> = emptyList(),
    val upcomingMovies: List<Movie> = emptyList(),
    val popularTv: List<TvSeries> = emptyList(),
    val topRatedTv: List<TvSeries> = emptyList(),
    val airingTodayTv: List<TvSeries> = emptyList(),
    val onTheAirTv: List<TvSeries> = emptyList(),
    val isLoading: Boolean = false,
    @param:StringRes val error: Int? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getPopularMoviesUseCase: GetPopularMoviesUseCase,
    private val getNowPlayingMoviesUseCase: GetNowPlayingMoviesUseCase,
    private val getTopRatedMoviesUseCase: GetTopRatedMoviesUseCase,
    private val getUpcomingMoviesUseCase: GetUpcomingMoviesUseCase,
    private val getPopularTvUseCase: GetPopularTvUseCase,
    private val getTopRatedTvUseCase: GetTopRatedTvUseCase,
    private val getAiringTodayTvUseCase: GetAiringTodayTvUseCase,
    private val getOnTheAirTvUseCase: GetOnTheAirTvUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val toggleTvFavoriteUseCase: ToggleTvFavoriteUseCase,
    private val getTvFavoritesUseCase: GetTvFavoritesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val favoriteIds: StateFlow<Set<Int>> = _favoriteIds.asStateFlow()

    private val _tvFavoriteIds = MutableStateFlow<Set<Int>>(emptySet())
    val tvFavoriteIds: StateFlow<Set<Int>> = _tvFavoriteIds.asStateFlow()

    private val _toastMessage = MutableStateFlow<Int?>(null)
    val toastMessage: StateFlow<Int?> = _toastMessage.asStateFlow()

    init {
        loadAll()
        observeFavorites()
        observeTvFavorites()
    }

    private fun observeFavorites() {
        viewModelScope.launch {
            getFavoritesUseCase().collect { _favoriteIds.value = it.map { m -> m.id }.toSet() }
        }
    }

    private fun observeTvFavorites() {
        viewModelScope.launch {
            getTvFavoritesUseCase().collect { _tvFavoriteIds.value = it.map { t -> t.id }.toSet() }
        }
    }

    fun loadAll() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val popularMovies = async { getPopularMoviesUseCase() }
            val nowPlayingMovies = async { getNowPlayingMoviesUseCase() }
            val topRatedMovies = async { getTopRatedMoviesUseCase() }
            val upcomingMovies = async { getUpcomingMoviesUseCase() }
            val popularTv = async { getPopularTvUseCase() }
            val topRatedTv = async { getTopRatedTvUseCase() }
            val airingTodayTv = async { getAiringTodayTvUseCase() }
            val onTheAirTv = async { getOnTheAirTvUseCase() }
            val results = awaitAll(
                popularMovies, nowPlayingMovies, topRatedMovies, upcomingMovies,
                popularTv, topRatedTv, airingTodayTv, onTheAirTv
            )
            _uiState.value = _uiState.value.copy(
                popularMovies = popularMovies.await().getOrDefault(emptyList()),
                nowPlayingMovies = nowPlayingMovies.await().getOrDefault(emptyList()),
                topRatedMovies = topRatedMovies.await().getOrDefault(emptyList()),
                upcomingMovies = upcomingMovies.await().getOrDefault(emptyList()),
                popularTv = popularTv.await().getOrDefault(emptyList()),
                topRatedTv = topRatedTv.await().getOrDefault(emptyList()),
                airingTodayTv = airingTodayTv.await().getOrDefault(emptyList()),
                onTheAirTv = onTheAirTv.await().getOrDefault(emptyList()),
                error = when {
                    results.any { it.isSuccess } -> null
                    BuildConfig.TMDB_API_KEY.isBlank() -> R.string.missing_key
                    else -> R.string.error_loading_data
                },
                isLoading = false
            )
        }
    }

    fun toggleFavorite(movie: Movie) {
        viewModelScope.launch {
            val wasFavorite = favoriteIds.value.contains(movie.id)
            toggleFavoriteUseCase(movie)
            _toastMessage.value = if (wasFavorite) R.string.favorite_removed else R.string.favorite_added
        }
    }

    fun toggleTvFavorite(tvSeries: TvSeries) {
        viewModelScope.launch {
            val wasFavorite = tvFavoriteIds.value.contains(tvSeries.id)
            toggleTvFavoriteUseCase(tvSeries)
            _toastMessage.value = if (wasFavorite) R.string.favorite_removed else R.string.favorite_added
        }
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }
}
