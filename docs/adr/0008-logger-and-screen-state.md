# 0008. Common Logger and screen state holders

## Status

Accepted

## Context

`android.util.Log` is unavailable in `commonMain`. ViewModels exposed screen state in two forms: state holders and `StateFlow`s collected with `collectAsState()`.

## Decision

- Log through `Logger` (`core:common`, `common.logging`): logcat on Android, `java.util.logging` on the JVM.
- A ViewModel exposes screen state as a read-only `XxxState` interface. Its implementation holds the values in `mutableStateOf`.
- A flow collected in a composable uses `collectAsStateWithLifecycle()`.
- The detekt rule `imports-house > RestrictedImport` rejects `android.util.Log` and `androidx.compose.runtime.collectAsState`.

## Consequences

- Flow collection in the UI stops while the lifecycle is below `STARTED`.
- A new platform target needs a `writeLog` implementation.
