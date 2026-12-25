# TV Heaven

[![CI](https://github.com/halilozel1903/MovieDB/actions/workflows/ci.yml/badge.svg)](https://github.com/halilozel1903/MovieDB/actions/workflows/ci.yml)

A modern Android app for browsing movies, TV shows and actors — powered by **TMDb** and **OMDb** APIs. Built entirely with **Kotlin** and **Jetpack Compose**.

| Welcome | Onboarding | Favorites |
| :---: | :---: | :---: |
| <img src="docs/screenshots/welcome.png" width="220" alt="Welcome"> | <img src="docs/screenshots/search.png" width="220" alt="Onboarding"> | <img src="docs/screenshots/favorites.png" width="220" alt="Favorites"> |

The screenshots come from CI, which has no TMDb key, so they show the screens that need no data.

## Features

- **Home** — Auto-scrolling hero banner, horizontal movie rails (Now Playing, Popular, Top Rated, Upcoming)
- **TV** — Popular, Top Rated, Airing Today and On The Air rails with full-bleed poster cards
- **Search** — Netflix-style Top 10 weekly trending movies & TV shows with large outlined rank numbers, trending people pills, real-time search with category filters (Movies / TV / Actors)
- **Movie Detail** — Backdrop, poster, genre chips (FlowRow), trailer playback (YouTube), multi-source ratings (TMDb + IMDb + Rotten Tomatoes + Metacritic via OMDb), watch providers, cast carousel, paged recommendations with "See All" grid
- **TV Detail** — Same richness as movies plus expandable seasons & episodes with thumbnails, episode ratings and runtime
- **Person Detail** — Biography, filmography grid with movie/TV type badges, tap to navigate
- **Favorites** — Separate tabs for movies and TV shows, persisted via DataStore
- **Onboarding** — Multi-page pager with animations, shown only on first launch
- **Splash Screen** — Android 12+ SplashScreen API with app icon, stays until DataStore loads
- **Localization** — Full Turkish and English support via `stringResource()`, auto-detects device language

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM (ViewModel + StateFlow) |
| DI | Hilt |
| Networking | Retrofit + Moshi + OkHttp |
| Image Loading | Coil |
| Navigation | Jetpack Navigation Compose |
| Local Storage | DataStore Preferences |
| Splash | AndroidX SplashScreen |
| Logging | Timber |

## API Integrations

| API | Purpose |
|-----|---------|
| [TMDb](https://www.themoviedb.org/) | Movie/TV details, cast, recommendations, trending, search, genres, watch providers, external IDs, season & episode data |
| [OMDb](https://www.omdbapi.com/) | IMDb rating & vote count, Rotten Tomatoes score, Metacritic score |

## Architecture

```
com.halil.ozel.moviedb
├── data
│   ├── local          → DataStore (favorites, onboarding)
│   ├── remote
│   │   ├── api        → TMDbApiService, OmdbApiService, ApiConstants
│   │   └── dto        → Data Transfer Objects with toDomain() mappers
│   └── repository     → Repository implementations
├── di                 → Hilt modules (Network, Repository, DataStore)
├── domain
│   ├── model          → Domain models (Movie, TvSeries, Episode, ExternalRatings, etc.)
│   ├── repository     → Repository interfaces
│   └── usecase        → Use cases
├── navigation         → Screen routes, MediaCategory, NavGraph
└── ui
    ├── components     → MovieCard, TvCard, RatingBadges, SectionHeader, etc.
    ├── detail         → Movie / TV / Person detail screens + ViewModels
    ├── favorites      → Favorites screen + ViewModel
    ├── home           → Home screen + ViewModel
    ├── list           → MediaList, GenreList, SimilarList screens + ViewModels
    ├── onboarding     → Onboarding pager
    ├── search         → Search screen + ViewModel (trending + search)
    └── theme          → Colors, Typography, Theme
```

## Screens

| Screen | Description |
|--------|-------------|
| Home (Movies) | Hero banner with auto-scroll, Now Playing / Popular / Top Rated / Upcoming rails |
| Home (TV) | Popular / Top Rated / Airing Today / On The Air TV rails |
| Search | Top 10 Movies & TV (Netflix-style ranked cards), trending people pills, multi-category search results |
| Movie Detail | Backdrop + poster, rating badges (TMDb/IMDb/RT/Metacritic), genre chips, trailer, watch providers, cast, recommendations |
| TV Detail | Same as movie + seasons & episodes (expandable, with thumbnails and per-episode ratings) |
| Person Detail | Photo, biography, filmography grid with movie/TV badges |
| Favorites | Tabbed grid (Movies / TV), heart toggle, persistent storage |
| Genre List | Paged grid filtered by genre |
| Similar List | Paged grid of recommended content |
| Onboarding | 4-page intro with animations |

## Build & Run

You need Android Studio with JDK 17 or newer. The app runs on Android 8.0 (API 26) and newer.

1. Get a free key from [TMDb](https://www.themoviedb.org/settings/api), and one from [OMDb](https://www.omdbapi.com/apikey.aspx) if you also want the IMDb, Rotten Tomatoes and Metacritic ratings.
2. Put them in `local.properties`, a file that Git ignores:

   ```
   TMDB_API_KEY=your-key
   OMDB_API_KEY=your-key
   ```

3. Run the app from Android Studio, or build it with `./gradlew assembleDebug`.

Without a TMDb key the app starts, but it only tells you that the key is missing. Without an OMDb key only the extra ratings are left out.

`./gradlew testDebugUnitTest` runs the unit tests. They use a local web server, so they need no key.

This product uses the TMDB API but is not endorsed or certified by TMDB.

## License

[MIT](LICENSE)
