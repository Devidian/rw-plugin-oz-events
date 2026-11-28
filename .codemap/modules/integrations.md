# Event integrations
<!-- codemap-id: rw-plugin-oz-events/integrations -->

## Responsibility

The event service registers the optional Tools event bridge and erasure step. It forwards newly stored events to Discord and Manager only when configured. Both external transports are optional.

## Source and tests

- [Event service](../../src/de/omegazirkel/risingworld/events/store/EventService.java)
- [Settings](../../src/de/omegazirkel/risingworld/events/PluginSettings.java)
- [Journal tests](../../src-test/de/omegazirkel/risingworld/events/store/EventJournalTest.java)
