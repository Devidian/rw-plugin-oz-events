# OZ Events implementation

## Objective and ownership

Provide an optional world-local event journal with retention, administration and forwarding. OZ Tools owns integration contracts, Discord Connect owns Discord delivery and Manager owns authenticated live subscriptions.

## Constraints and dependencies

Use the Maven template baseline, Java 25 and the shared Tools settings, UI, SQLite, privacy and bridge infrastructure. Producer operations must not wait on event database or network I/O. Preserve Discord bridge compatibility. Keep external forwarding disabled by default and preserve server-local pseudonymous identity only.

## Checklist

- [x] Adapt template, settings and event bridge provider.
- [x] Implement queued SQLite journal, retention and erasure callback.
- [x] Add administrator overlay and optional chat capture.
- [x] Forward newly stored events through optional Discord and Manager paths.
- [x] Exercise journal filtering, erasure and retention with SQLite tests.
- [ ] Validate player event capture, admin UI and lifecycle on Development.
- [ ] Validate Discord consent and thread routing with compatible Discord Connect.
- [ ] Validate Manager authorization, disablement and multiple live subscribers end to end.
- [ ] Verify erasure races and persistence across reload and restart in the integrated ecosystem.

## Risks and rollback

Chat listener ordering and administrative UI require runtime verification. Forwarding relies on compatible optional providers. Disabling forwarding settings prevents new external delivery. Removing OZ Events discards new bridge events while producers continue, while the world-local database remains available for backup or recovery. Preserve and back up that database before any deletion.

## Validation

Run `mvn test` and `mvn -DskipTests package`, followed by Development tests across reload, restart, privacy erasure, consent and authorization boundaries. Record integration results in the workspace plan.

The initial repository omits the template's historical roadmaps and plugin-authoring guides because those documents describe the template repository itself. The canonical copies remain in `rw-plugin-maven-template`. Runtime template components and their responsibilities are retained.
