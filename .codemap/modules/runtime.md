# Event journal runtime
<!-- codemap-id: rw-plugin-oz-events/runtime -->

## Responsibility

The descriptor entry is the sole listener. A single journal worker serializes persistence, retention and erasure. Administrative queries are paginated and require an administrator.

## Source and tests

- [Entry point](../../src/de/omegazirkel/risingworld/OZEvents.java)
- [Runtime](../../src/de/omegazirkel/risingworld/events/runtime/EventsPluginRuntime.java)
- [Settings](../../src/de/omegazirkel/risingworld/events/PluginSettings.java)
- [Event service](../../src/de/omegazirkel/risingworld/events/store/EventService.java)
- [SQLite journal](../../src/de/omegazirkel/risingworld/events/store/EventJournal.java)
- [Administrator overlay](../../src/de/omegazirkel/risingworld/events/ui/EventsOverlay.java) uses the shared paged tab bar and a table with single clickable cell surfaces. [Message formatting](../../src/de/omegazirkel/risingworld/events/ui/EventMessageText.java) restricts native RichText to message cells and details. [Tests](../../src-test/de/omegazirkel/risingworld/events/ui/EventMessageTextTest.java)
- [Journal tests](../../src-test/de/omegazirkel/risingworld/events/store/EventJournalTest.java)

## Dependencies

- `rw-plugin-oz-tools/ui-settings` — paged tabs and overlay primitives. [Call site](../../src/de/omegazirkel/risingworld/events/ui/EventsOverlay.java)
