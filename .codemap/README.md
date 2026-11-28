# rw-plugin-oz-events
<!-- codemap-id: rw-plugin-oz-events -->

## Purpose

Optional administrative event journal and forwarding provider for OZ Tools events.

## Modules

- [runtime](modules/runtime.md) — ingestion, persistence, retention, settings and administrative UI.
- [integrations](modules/integrations.md) — event bridge, erasure, Discord and Manager integrations.

## Build and tests

[Maven](../pom.xml) builds the Java 25 plugin. [Journal tests](../src-test/de/omegazirkel/risingworld/events/store/EventJournalTest.java) exercise retention, filtering and erasure.

## Dependencies

- `rw-plugin-oz-tools/shared-api` — event bridge, SQLite, privacy and UI infrastructure. [Runtime](../src/de/omegazirkel/risingworld/events/runtime/EventsPluginRuntime.java)
