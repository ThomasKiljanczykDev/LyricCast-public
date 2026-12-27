# 0004. Navigation 3

## Status

Accepted

## Context

Shared Kotlin Multiplatform code needs a navigation library that runs on every target. Navigation
Compose owns the back stack internally. Navigation 3 leaves it to the app as a saveable list.

## Decision

- Navigation 3 replaces Navigation Compose. The `ui` and `lifecycle-viewmodel` artifacts are the
  JetBrains ones, which publish multiplatform targets.
- Routes are `@Serializable` `NavKey`s. Each feature exposes its keys as a `SerializersModule`, its
  deep-link matchers, and an `EntryProviderScope<NavKey>` function. Features take navigation callbacks
  and do not depend on each other.
- `app` owns one back stack. The saved-state configuration lists every key, so restoring uses no
  reflection.
- `core:navigation` holds `Navigator` and `DeepLinkParser`.
- A deep link produces the root key with the target above it, both at launch and on a running activity.
- `NavDisplay` runs the saveable-state and ViewModel-store entry decorators, which scope ViewModels to
  entries.
- Tabs, the list-detail layout and dialogs stay inside screens. No scene strategy is used.

## Consequences

- A key already on top of the stack is not pushed again. Equal keys share one entry state.
- The root entry is never popped.
- Leaving the onboarding carousel leaves a single `Main` entry.
- Deep-link values are unvalidated input. A malformed ID in a link crashes the screen that parses it.
- A new destination is registered in `AppDeepLinks.kt` and `LyricCastNavHost.kt`.
