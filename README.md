# PostsApp — Android Developer Technical Test (Java)

**Auteur :** Noureddine Laghribe  
**Repository GitHub :** [https://github.com/noureddinelaghribe/PostsApp-Android-Test](https://github.com/noureddinelaghribe/PostsApp-Android-Test)

Native Android app in Java covering the original spec (fake login, session
persistence, posts list/detail, logout, Back handling) — **extended with a
"production-ready" foundation** for architecture, performance, security, and
networking.

## Environment

- **Android Studio**: Hedgehog / Iguana (2023.1+) or newer
- **Language**: Java 8 (kept intentionally — see "Deferred choices")
- **Gradle Plugin**: 8.7.3 / Gradle 8.9
- **compileSdk / targetSdk**: 34 — **minSdk**: 24

## Build & Run

1. Open the project folder in **Android Studio**.
2. Let Gradle sync (downloads Room, Retrofit, Security-Crypto, SplashScreen —
   internet required on first sync).
3. Launch an emulator (API 24+) and click **Run 'app'**.

## Architecture

```
ui/            → Activities & Fragments (Login, Main, PostsList, PostDetail)
viewmodel/     → PostViewModel (via PostViewModelFactory, exposes Result<List<Post>>)
domain/        → GetPostsUseCase + Result (Loading/Success/Error, Java "sealed-like")
repository/    → PostRepository (single source of truth: cache + network)
data/local/    → Room: PostEntity, PostDao, AppDatabase
network/       → ApiService (Retrofit), interceptors (retry, connectivity)
di/            → ServiceLocator (manual singletons) + PostViewModelFactory
model/         → Post (Gson POJO)
adapter/       → PostAdapter (ListAdapter + DiffUtil), LoadingFooterAdapter
utils/         → SessionManager (EncryptedSharedPreferences), ShimmerHelper
```

**DI — manual Service Locator, not Hilt/Dagger**: `ServiceLocator` builds and
holds each singleton. See Javadoc in `ServiceLocator.java`.

**Offline-first flow**: `PostRepository.loadPage()` returns the Room cache
(page 1) first for instant display, then calls the API and updates the cache
in the background.

**Real pagination**: JSONPlaceholder supports `_page`/`_limit` — infinite
scroll via `OnScrollListener` near the bottom of the list.

## Security

- Session stored with **EncryptedSharedPreferences** (AES-256 key, Android Keystore)
- **Fake login**: Login + password — any non-empty fields are accepted (no auth API)
- **SessionManager**: stores login state and username (`setLoggedIn` / `getUsername`)
- **FLAG_SECURE** on the Login screen (anti screenshot)
- **network_security_config.xml**: HTTPS only
- **R8/ProGuard** enabled in release

## Networking

- `RetryInterceptor`: 2 retries with backoff
- `ConnectivityInterceptor`: fails fast when offline
- Explicit timeouts (connect 10s / read-write 15s)
- OkHttp HTTP cache (10 MB)
- HTTP errors mapped by status code in `PostRepository`
- **Network error messages in French in Java code** (not fully i18n'd for these
  technical messages — see `PostRepository`, `ConnectivityInterceptor`)

## Performance

- **Room** as local cache (offline-first)
- **DiffUtil** (`ListAdapter`): rebinds only changed rows
- **Server-side pagination**

## UI/UX

- **Material Design 3** (`Theme.Material3.DayNight.NoActionBar`, M3 palette)
- **Responsive**: `dimens.xml` + `sw600dp` / `sw720dp` variants (spacing,
  typography, max content width, 3-column grid on large screens)
- **Splash screen** (androidx SplashScreen API)
- **Automatic dark mode** (`values-night/colors.xml`)
- **Shimmer** on the very first load
- **Fade-in animation** on the pagination footer (indicator + text)
- **Dedicated empty state** (empty list / no search results)
- **Search** (SearchView in toolbar, filters titles locally)
- **Slide transitions** between list and detail
- **Snackbar** when data is already displayed
- **Login screen**: Login + password fields, auto-redirect when session is valid
- **Logout button**: visible on the posts list screen
- **UI i18n**: FR (default), EN, AR via `strings.xml`

## Existing bonuses

- Loading indicator, pull-to-refresh, error handling

## Tests

- **`PostViewModelTest`** — pagination and error handling
- **`PostModelTest`** — Gson model

No Espresso (UI) or instrumented tests.

## Documentation

Javadoc on every public class and method.

## Deferred / adapted choices

- **No Kotlin migration** — Java required by spec
- **No Hilt/Dagger** — manual Service Locator
- **Certificate pinning** left as comments in `network_security_config.xml`
- **No CI/CD or accessibility** — excluded from this iteration
- **No Profile screen** — intentionally removed
- **No separate "full name" field** — Login + password per spec
- **No WorkManager** — periodic background cache refresh removed

## Project structure

```
PostsApp/
├── app/src/main/java/com/example/postsapp/
│   ├── ui/  viewmodel/  domain/  repository/  data/local/
│   ├── network/  di/  model/  adapter/  utils/
├── app/src/main/res/  (layouts, values + values-en/ar/night/sw600dp/sw720dp, menu, anim, xml)
├── app/src/test/
├── build.gradle, settings.gradle
└── README.md
```
