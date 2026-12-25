package com.halil.ozel.moviedb.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.halil.ozel.moviedb.data.repository.FavoritesRepositoryImpl
import com.halil.ozel.moviedb.domain.model.Movie
import com.squareup.moshi.Moshi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FavoritesRepositoryTest {
    @get:Rule
    val folder = TemporaryFolder()

    private val movie = Movie(
        id = 5, title = "Five", overview = "", posterPath = null, backdropPath = null,
        releaseDate = "2026-01-01", popularity = 1.0, voteAverage = 7.5, voteCount = 10
    )

    private fun TestScope.repository() = FavoritesRepositoryImpl(
        PreferenceDataStoreFactory.create(scope = backgroundScope) { folder.root.resolve("test.preferences_pb") },
        Moshi.Builder().build()
    )

    @Test
    fun `a favorite is saved once and can be removed`() = runTest {
        val repository = repository()

        repository.addFavorite(movie)
        repository.addFavorite(movie)
        assertEquals(listOf("Five"), repository.getFavorites().first().map { it.title })
        assertTrue(repository.isFavorite(5))

        repository.removeFavorite(5)
        assertFalse(repository.isFavoriteFlow(5).first())
    }
}
