# 0003. Metro for dependency injection

## Status

Accepted

## Context

Hilt is Android-only and runs as an annotation processor. Shared Kotlin Multiplatform code needs a
container that runs on every target, and Hilt's metadata reader holds back Kotlin upgrades.

## Decision

- [Metro](https://github.com/ZacSweers/metro) replaces Hilt and Dagger. `lyriccast.metro` applies it.
- `app` has one `@DependencyGraph(AppScope::class)`. `LyricCastApplication` owns it and implements
  `AppGraphOwner`.
- Implementations declare `@ContributesBinding`. `@Provides` functions live in `@BindingContainer`
  objects. `metro.generateContributionProviders` keeps implementations `internal`.
- The graph takes the `Application`; `Context` is bound to it.
- `MainActivity` uses member injection through a contributed accessor interface. `metrox-android`,
  which offers constructor injection for Android components, requires `minSdk` 28; the app supports 27.
- ViewModels use `@ViewModelKey` with `metroViewModel()`.
- Instrumented tests run against `TestAppGraph`. Fakes use `priority = 1`; containers use `replaces`.
- `DataTransferRepository` is bound by a container, because its implementations inherit the interface
  from a base class.

## Consequences

- A missing binding fails the compilation of `app`.
- `app` depends directly on every module that contributes to its graph.
- A Kotlin upgrade needs a Metro release that supports it.
- A ViewModel resolved with `viewModel()` instead of `metroViewModel()` fails at run time.
  `ScreensOpenComposeTest` opens every screen and dialog that has a ViewModel.
