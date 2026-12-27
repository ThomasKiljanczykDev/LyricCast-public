# 0005. Persistence on multiplatform libraries

## Status

Accepted

## Context

Shared Kotlin Multiplatform code needs a database, a settings store, an ID type and file formats that do
not depend on JVM-only libraries. Installed versions hold data, and users hold exported archives.

## Decision

- Room 3 with the bundled SQLite driver replaces Room 2. The database name, version and tables do not
  change. The schema is exported to `core/database/schemas`.
- The settings DataStore serializes `AppSettings` with `kotlinx-serialization-protobuf` over okio.
  Field numbers and the file path do not change. The Kotlin class is the schema: a new field takes the
  next free number, and a number is never reused.
- `kotlin.uuid.Uuid` replaces `java.util.UUID`. The stored text form does not change.
- ZIP archives use a streaming reader and writer in `core:common` over kotlinx-io, replacing zip4j.
  Names without the UTF-8 flag are Cp437.
- Accent stripping uses `java.text.Normalizer` with a letter table, replacing Commons Lang.
- zstd stays on `zstd-jni`.

## Consequences

- No data migration. An instrumented test opens a database written by Room 2.
- The ZIP container code is maintained here. It rejects ZIP64, encryption, and stored entries with a
  data descriptor.
- An archive entry that resolves outside the target directory fails the import.
- The bundled SQLite adds native libraries, and one SQLite version on every Android version.
- DAO tests run on a device. `core:database` declares its own phone Gradle Managed Devices.
