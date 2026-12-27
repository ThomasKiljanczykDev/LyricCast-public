# 0001. Quality gates fail on every finding

## Status

Accepted

## Context

Lint warnings did not fail the build. Formatting settings were split between detekt and IDE defaults.

## Decision

- Android Lint runs with `warningsAsErrors` in every module. The policy is applied by the convention
  plugins (`Lint.kt`); rules are switched off only in `android/lint.xml`, each with its reason.
- Test sources are excluded from lint and covered by detekt.
- detekt, with its ktlint rule set, has no baseline file.
- The root `.editorconfig` is the source of Kotlin formatting settings.
- Dependency update checks are disabled in lint, so a new release does not fail an unchanged commit.

## Consequences

- A lint or detekt upgrade can fail the build until its new findings are fixed.
