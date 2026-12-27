# 0007. Compose Multiplatform and composeResources

## Status

Accepted

## Context

Shared UI and UI-facing text cannot live in `commonMain` while they depend on androidx Compose and Android resource ids.

## Decision

- Compose modules apply `lyriccast.kmp.compose` and use JetBrains Compose coordinates. Feature modules apply `lyriccast.kmp.feature`.
- Strings shown by shared modules are in `src/commonMain/composeResources`, one `Res` class per module. `lyriccast.compose.resources` adds them to a module without Compose UI.
- `UiText` carries a Compose `StringResource`.
- Feature screens, ViewModels and navigation keys are in `commonMain`. Those that use activities, intents, permissions or content URIs are in `androidMain`, with their navigation entries.
- `:app` stays an Android application with Android resources. So do manifest, theme and platform-widget resources.
- Platform behaviour is `expect`/`actual`: dynamic colour, window size class, the Cast button and the system "OK" and "Cancel" labels.

## Consequences

- Compose resources take only positional format arguments (`%1$s`) and no Android escaping (`\'`, surrounding quotes).
- Indonesian strings exist in both `values-in` and `values-id`, because the reported language code depends on the runtime.
- Text outside composition is read with the suspending `getString`.
- Android resource shrinking does not remove unused Compose strings.
