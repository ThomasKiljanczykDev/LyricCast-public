# 0006. Kotlin Multiplatform with Android and JVM targets

## Status

Accepted

## Context

The data, domain and UI layers do not depend on Android by nature. An Android-only build does not show where they do.

## Decision

- Shared modules apply `lyriccast.kmp.library`: Android and `jvm` targets.
- `commonMain` holds platform-independent code. Code that uses the JDK is in `jvmSharedMain`, compiled into both targets. Android SDK code is in `androidMain`.
- Platform differences are `expect` declarations or interfaces bound in the platform source set.
- detekt forbids `java.*`, `javax.*` and `android.*` imports in `commonMain`.
- Tests are in `commonTest`; tests that use the JDK are in `jvmSharedTest`.

## Consequences

- The `jvm` target fails the build on Android SDK usage in shared source sets.
- With no non-JVM target, the compiler accepts JDK APIs in `commonMain`. The detekt rule covers imports, not fully qualified names.
- CI runs `jvmTest` and `testAndroidHostTest` beside `testDebugUnitTest`.
- A non-JVM target requires `actual` declarations for each `jvmSharedMain` file.
