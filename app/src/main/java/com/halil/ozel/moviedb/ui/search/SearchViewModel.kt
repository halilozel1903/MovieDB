package com.halil.ozel.moviedb.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.halil.ozel.moviedb.domain.model.Movie
import com.halil.ozel.moviedb.domain.model.PersonSearchResult
import com.halil.ozel.moviedb.domain.model.TvSeries
import com.halil.ozel.moviedb.domain.usecase.GetTrendingMoviesUseCase
import com.halil.ozel.moviedb.domain.usecase.GetTrendingPeopleUseCase
import com.halil.ozel.moviedb.domain.usecase.GetTrendingTvUseCase
import com.halil.ozel.moviedb.domain.usecase.SearchMoviesUseCase
import com.halil.ozel.moviedb.domain.usecase.SearchPersonsUseCase
import com.halil.ozel.moviedb.domain.usecase.SearchTvUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SearchFilter { ALL, MOVIES, TV, PEOPLE }

data class SearchUiState(
    val query: String = "",
    val movies: List<Movie> = emptyList(),
    val tvSeries: List<TvSeries> = emptyList(),
    val persons: List<PersonSearchResult> = emptyList(),
    val selectedFilter: SearchFilter = SearchFilter.ALL,
    val isLoading: Boolean = false,
    val error: String? = null,
    // Trending (shown when query is blank)
    val trendingMovies: List<Movie> = emptyList(),
    val trendingTv: List<TvSeries> = emptyList(),
    val trendingPeople: List<PersonSearchResult> = emptyList(),
    val isTrendingLoading: Boolean = false
)

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchMoviesUseCase: SearchMoviesUseCase,
    private val searchTvUseCase: SearchTvUseCase,
    private val searchPersonsUseCase: SearchPersonsUseCase,
    private val getTrendingMoviesUseCase: GetTrendingMoviesUseCase,
    private val getTrendingTvUseCase: GetTrendingTvUseCase,
    private val getTrendingPeopleUseCase: GetTrendingPeopleUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _queryFlow = MutableStateFlow("")

    init {
        loadTrending()
        viewModelScope.launch {
            _queryFlow
                .debounce(400)
                .distinctUntilChanged()
                .collectLatest { query -> if (query.trim().length >= 2) performSearch(query.trim()) }
        }
    }

    private fun loadTrending() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isTrendingLoading = true)
            val movies = getTrendingMoviesUseCase().getOrDefault(emptyList())
            val tv     = getTrendingTvUseCase().getOrDefault(emptyList())
            val people = getTrendingPeopleUseCase().getOrDefault(emptyList())
            _uiState.value = _uiState.value.copy(
                trendingMovies   = movies,
                trendingTv       = tv,
                trendingPeople   = people,
                isTrendingLoading = false
            )
        }
    }

    fun onQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(
            query = query,
            selectedFilter = SearchFilter.ALL
        )
        _queryFlow.value = query
        if (query.isBlank()) {
            _uiState.value = _uiState.value.copy(
                movies  = emptyList(),
                tvSeries = emptyList(),
                persons = emptyList(),
                isLoading = false
            )
        }
    }

    fun onFilterSelected(filter: SearchFilter) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)
    }

    // Called from collectLatest, so a newer query cancels this one.
    private suspend fun performSearch(query: String) = coroutineScope {
        _uiState.update { it.copy(isLoading = true, error = null) }
        val movies = async { searchMoviesUseCase(query) }
        val tv = async { searchTvUseCase(query) }
        val persons = async { searchPersonsUseCase(query) }
        val moviesResult = movies.await()
        val tvResult = tv.await()
        val personsResult = persons.await()
        ensureActive()
        _uiState.update {
            it.copy(
                movies = moviesResult.getOrDefault(emptyList()),
                tvSeries = tvResult.getOrDefault(emptyList()),
                persons = personsResult.getOrDefault(emptyList()),
                isLoading = false
            )
        }
    }
}
