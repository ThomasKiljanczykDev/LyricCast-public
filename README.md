![LyricCast](docs/images/LyricCast-splash.png "LyricCast")

[<img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" height="70" title="Coming soon!" alt="Get it on Google Play. Coming soon!">](https://play.google.com/store/apps/details?id=dev.thomas_kiljanczyk.lyriccast)

[![CI android](https://github.com/ThomasKiljanczykDev/LyricCast-public/actions/workflows/ci-android.yml/badge.svg)](https://github.com/ThomasKiljanczykDev/LyricCast-public/actions/workflows/ci-android.yml)
[![Buy Me a Coffee](https://img.shields.io/badge/Buy%20Me%20a%20Coffee-support-FFDD00?logo=buymeacoffee&logoColor=black)](https://buymeacoffee.com/thomas.kiljanczyk.dev)

# LyricCast

*LyricCast* is an Android application that shows song lyrics on a TV screen through Google Cast.
It is intended for churches and other organizations that project lyrics using off-the-shelf devices.
It is localized in 14 languages, with in-app language switching independent of the system locale.

* [`GLOSSARY.md`](GLOSSARY.md) - domain terms
* [`docs/adr/`](docs/adr/README.md) - architecture decision records

# Features

## Song lyrics database

Songs, categories and setlists are stored on the device in a Room database and can be imported from
and exported to files.

### Categories

Categories group songs. The category manager is in the action menu of the main screen. A category has
a unique name and a color.

<p float="left">
  <img src="docs/images/LyricCast-categories-1.png" alt="Category Editor - category list" height="640">
  <img src="docs/images/LyricCast-categories-2.png" alt="Category Editor - add/edit category dialog" height="640">
</p>

### Songs

The song editor sets the title, category and lyrics. Lyrics are split into sections, shown on the
screen one at a time. Song titles are unique.

<p float="left">
  <img src="docs/images/LyricCast-songs-1.png" alt="Songs - song list" height="640">
  <img src="docs/images/LyricCast-songs-2.png" alt="Songs - song editor" height="640">
</p>

### Setlists

A setlist is created from the floating action button on the main screen, or from a selection of
songs. In the setlist editor, songs are reordered by their drag handle and duplicated from the menu
opened by a long press. Setlist names are unique.

<p float="left">
  <img src="docs/images/LyricCast-setlists-1.png" alt="Setlists - setlist list" height="640">
  <img src="docs/images/LyricCast-setlists-2.png" alt="Setlists - setlist editor" height="640">
</p>

### Import/Export

The whole database or a part of it is imported from or exported to a file, in the LyricCast JSON
format or in [OpenSong](https://opensong.org/development/file-formats/) format. Import can replace the
database or overwrite conflicting songs and setlists; by default it adds only new ones.

A file is opened from the in-app file picker, from a file manager or share sheet (`.zip`/`.xml`), or
through a `lyriccast://` deep link. The import dialog confirms the format before anything is written.

<img src="docs/images/LyricCast-import-1.png" alt="Import Dialog" height="640">

## Cast lyrics using Google Cast.

The Cast button in the app bar connects to a device. Selecting a song or setlist casts its lyrics,
and the controls can blank the screen. Text is resized to fit, up to the maximum font size from the
settings.

<p float="left">
  <img src="docs/images/LyricCast-cast-1.png" alt="Controls - song" height="640">
  <img src="docs/images/LyricCast-cast-2.png" alt="Controls - setlist" height="640">
</p>

## Start a session and let others join in.

A host starts a session; devices that join it show the lyrics the host is casting. Sessions use the
[Nearby Connections API](https://developers.google.com/nearby/connections/overview). A host cannot
join another session.

<p float="left">
  <img src="docs/images/LyricCast-session-1.png" alt="Session - choose session dialog" height="640">
  <img src="docs/images/LyricCast-session-2.png" alt="Session - client view" height="640">
</p>

## First-run onboarding

New installs are greeted with a short intro carousel, then a guided tour that spotlights the main
screen, the song and setlist editors, and Settings. Settings → "Show tutorial again" replays both.

The carousel and the tour come from [Onboard](https://github.com/ThomasKiljanczykDev/Onboard)
(`dev.thomas-kiljanczyk:onboard-intro`, `dev.thomas-kiljanczyk:onboard-tour`). The app keeps only
its slides, steps and text (`app/.../tutorial/`), the anchor keys (`core/ui/.../tutorial/TourAnchor.kt`)
and the "show onboarding?" decision (`core/model/.../onboarding/OnboardingDecision.kt`).

## Settings

<img src="docs/images/LyricCast-settings-1.png" alt="Settings" height="640">

### Application

In this section you can change the following settings:

* Language - override the app's display language independently of the system setting. LyricCast
  ships English and Polish alongside 12 community-style locales: Amharic, French, German,
  Indonesian, Italian, Korean, Portuguese, Simplified Chinese, Swahili, Filipino, Spanish, and
  Vietnamese.
* Theme - choose between light, dark or system default theme.
* Controls button height - set the height of the controls buttons. This option is useful if you need
  to be able to
  quickly tap the buttons and don't miss.

### Chromecast

In this section you can change the following settings:

* Blanked on start - when casting lyrics, the screen will be initially blanked.
  The blank is applied after successfully connecting to the cast device.
* Background color - the background color of the cast lyrics screen.
* Font color - the font color of the cast lyrics screen.
* Maximum font size - the maximum font size of the cast lyrics screen.

# Development Environment

**LyricCast** uses the Gradle build system and can be imported directly into Android Studio
(make sure you are using the latest stable version
available [here](https://developer.android.com/studio)).

Change the run configuration to `app`.

![image](https://user-images.githubusercontent.com/873212/210559920-ef4a40c5-c8e0-478b-bb00-4879a8cf184a.png)

The `debug` and `release` build variants can be built and run.

![image](https://user-images.githubusercontent.com/873212/210560507-44045dc5-b6d5-41ca-9746-f0f7acf22f8e.png)

# Architecture

Data is stored on the device. Third-party SDKs (Firebase, Google Cast) can send data over the
internet.

## Project structure

Modules are configured by the convention plugins in `build-logic`, and depend in one direction:
`app → feature/*/impl → core/*`. Libraries are Kotlin Multiplatform modules with Android and JVM
targets; platform code is in `androidMain`.

* `app` - DI graph, the `NavDisplay` that joins feature routes, `MainActivity`
* `core/*` - `common`, `model`, `database` (Room 3), `data`, `domain`, `data-transfer` (LyricCast and
  OpenSong formats), `designsystem`, `ui`, `navigation`, `session`, `nearby`, `cast`, `playback`,
  `sync`, and the test modules `testing`, `data-test`, `nearby-test`, `cast-test`
* `feature/*/impl` - `category`, `main`, `session`, `setlist`, `settings`, `song`; screens, ViewModels
  and routes
* `baselineprofile` - generates the baseline profile of `app`
* `tools/readme-screenshots` - renders the screenshots on this page
* `config/detekt-rules` - project detekt rules

## Architecture components

```mermaid
%%{init: {"flowchart": {"defaultRenderer": "elk"}} }%%
flowchart LR
    subgraph androidDevice1[Android Device]
        application1[LyricCast Application]
        roomDatabase[Room Database]
        application1 -->|Store| roomDatabase -->|Retrieve| application1
    end

    subgraph androidDevice2[Android Device]
        application2[LyricCast Application]
    end

    application2 -->|Join session| application1
    application1 -->|Cast| application2
    application1 -->|Cast| googleCastDevice[Google Cast Device]
```

# Build

The app contains the `debug` and `release` build variants. The baseline profile module adds its own
benchmarking variants.

For development use the `debug` variant. For UI performance testing use the `release` variant.

# Testing

Dependency injection uses [Metro](https://github.com/ZacSweers/metro). Tests use no mocking library:
fakes from the test modules replace production bindings in the test graph (`TestAppGraph`, one new
graph per test through `TestGraphRule`), or are passed to a `ViewModel` constructor.

## Compose Testing

Instrumented tests use [Compose Testing](https://developer.android.com/develop/ui/compose/testing)
against `MainActivity`, with in-memory fake repositories.

## Screenshot Testing

[`tools/readme-screenshots`](tools/readme-screenshots/README.md) renders the screenshots on this page
from the app's composables with [Compose Screenshot
Testing](https://developer.android.com/studio/preview/compose-screenshot-testing). It needs no
emulator and ships no code in the app.

## Test Structure

| Tests | Location |
| --- | --- |
| Shared unit tests | `core/*/src/commonTest`, `src/jvmSharedTest` |
| Host tests | `src/androidHostTest`, `src/jvmTest` |
| Database device tests | `core/database/src/androidDeviceTest` |
| App UI tests | `app/src/androidTest` |

`./gradlew test` runs the JVM and host tests. CI (`ci-android.yml`) runs lint, detekt and unit tests
on pull requests and pushes to `main`, and instrumented tests on Gradle Managed Devices for pull
requests.

# UI

The UI uses [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/) and
[Material 3](https://m3.material.io/).

* **Navigation 3** - navigation and deep links
* **State** - ViewModels expose read-only state holders backed by `mutableStateOf`
* **Strings** - `composeResources` in `core` and `feature` modules

## Themes

Light and dark color schemes, with dynamic color on Android 12 and higher.

# Support

If *LyricCast* helps you, you can [buy me a coffee](https://buymeacoffee.com/thomas.kiljanczyk.dev).
