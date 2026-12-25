package com.halil.ozel.moviedb.data

import com.halil.ozel.moviedb.data.remote.api.TMDbApiService
import com.halil.ozel.moviedb.data.repository.MovieRepositoryImpl
import com.squareup.moshi.Moshi
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class MovieRepositoryTest {
    private val server = MockWebServer()
    private lateinit var repository: MovieRepositoryImpl

    @Before
    fun setUp() {
        server.start()
        val api = Retrofit.Builder()
            .baseUrl(server.url("/"))
            .addConverterFactory(MoshiConverterFactory.create(Moshi.Builder().build()))
            .build()
            .create(TMDbApiService::class.java)
        repository = MovieRepositoryImpl(api)
    }

    @After
    fun tearDown() = server.close()

    private fun respond(json: String) = server.enqueue(MockResponse(body = json))

    @Test
    fun `a movie without a date does not hide the others`() = runTest {
        respond("""{"page":1,"results":[{"id":1,"title":"First","release_date":null},{"id":2,"title":"Second","release_date":"2026-05-01"}]}""")

        val movies = repository.getUpcomingMovies(1).getOrThrow()

        assertEquals(listOf("", "2026-05-01"), movies.map { it.releaseDate })
        assertEquals("/movie/upcoming", server.takeRequest().url.encodedPath)
    }

    @Test
    fun `details with an unknown runtime still open`() = runTest {
        respond("""{"id":7,"title":"Seven","runtime":null,"genres":[{"id":18,"name":"Drama"}]}""")

        val movie = repository.getMovieDetail(7).getOrThrow()

        assertEquals(0, movie.runtime)
        assertEquals("Drama", movie.genres.single().name)
    }

    @Test
    fun `providers of Turkey come before those of other countries`() = runTest {
        respond(
            """{"results":{"US":{"flatrate":[{"provider_id":1,"provider_name":"One"}]},
               "TR":{"flatrate":[{"provider_id":2,"provider_name":"Two"}]}}}"""
        )

        assertEquals(listOf("Two"), repository.getMovieWatchProviders(7).getOrThrow().map { it.name })
    }

    @Test
    fun `a rejected key is a failure`() = runTest {
        server.enqueue(MockResponse(code = 401, body = "{}"))

        assertTrue(repository.getPopularMovies(1).isFailure)
    }
}
