# DSA Revision Notes

An Android app built with Kotlin and Jetpack Compose for reviewing random DSA notes from the public Jupyter Notes API.
It consumes data from below API Repository:
> `https://github.com/ProgramExecuter/JupyterNotesPipeline`

## Features

- Random revision notes from `https://api.amitsinghrana.com/jupyter-notes`
- Swipeable one-note-at-a-time card experience
- Tag filtering with `All Tags`
- Markdown rendering with clean code block support
- Pull-to-refresh, retry, loading skeletons, and cache fallback
- Room cache for the latest fetched notes
- Settings for dark/light theme, default random count, and startup refresh behavior
- MVVM-oriented package structure with repository, local, remote, domain, and presentation layers

## Tech Stack

- Kotlin
- Jetpack Compose + Material 3
- Navigation Compose
- Retrofit + OkHttp
- Coroutines + StateFlow
- Room
- DataStore Preferences
- Markwon for Markdown rendering

## Project Structure

```text
app/src/main/java/com/amitsinghrana/dsarevisionnotes
├── data
│   ├── local
│   ├── mapper
│   ├── remote
│   │   ├── api
│   │   ├── dto
│   │   └── network
│   └── repository
├── di
├── domain
│   ├── model
│   ├── repository
│   └── util
├── presentation
│   ├── components
│   ├── home
│   ├── settings
│   └── util
└── ui/theme
```

## API Configuration

The base URL is stored in `BuildConfig`:

```kotlin
BuildConfig.JUPYTER_NOTES_BASE_URL
```

Configured in [app/build.gradle.kts](app/build.gradle.kts):

```kotlin
buildConfigField(
    "String",
    "JUPYTER_NOTES_BASE_URL",
    "\"https://api.amitsinghrana.com/jupyter-notes/\""
)
```

No secrets are required or stored in the app.

## Build

Open the project in Android Studio, let Gradle sync, then run the `app` configuration.

Command line:

```bash
gradle :app:assembleDebug
```

If you prefer a wrapper, generate it with:

```bash
gradle wrapper
```

## Notes

- The app caches successful random-note responses in Room and shows cached notes if the API request fails.
- Release builds enable shrinking and resource shrinking.
- The UI defaults to dark mode while allowing the user to switch to light mode in Settings.
