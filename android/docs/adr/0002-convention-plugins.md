# 0002. Module configuration lives in convention plugins

## Status

Accepted

## Context

SDK levels were repeated in every module. `app` configured itself and bypassed the application plugin,
so it and the libraries compiled with different Java levels.

## Decision

- `build-logic` owns compile, minimum and target SDK, Java level, desugaring, lint and Compose setup.
- `app` applies `lyriccast.android.application.compose`; libraries apply `lyriccast.android.library`.
- A module build file declares its plugins, namespace, dependencies and module-specific settings.
- Java level is 17 everywhere. `minSdk` is 27 everywhere except `baselineprofile` (29).

## Consequences

- An SDK or Java change is made in one place.
- A module that needs a different value overrides it explicitly.
