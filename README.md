# OZ Events

Requires Rising World 0.9.4.5 and OZ Tools 0.37.0. You can enable the Events shortcut in player settings. It starts hidden and respects your existing permissions.

OZ Events is an optional administrative event journal for Rising World. It requires OZ Tools 0.37.0 or newer with the event bridge. The provider is optional for producers and Discord Connect and Manager are optional consumers.

Events are stored in a world-specific SQLite database in the plugin directory. Each event contains its originating plugin, code, channel, creation time, resolved text and, where applicable, the server-local player database ID and character name captured at creation. Event language defaults to English. Changing it affects newly ingested events. German is also available. No Steam ID, IP address or other external player identifier is collected by the journal.

Administrators can open the Events view from the plugin radial menu or `/oze`. Rows are paginated and can be filtered by clicking the player, code or channel. Message previews and full messages support native RichText colors, emphasis, percentage sizes and line breaks. Click an event message to read it in full. Timestamps use UTC and the viewer’s date format. The player filter uses the local database ID. Local chat logging defaults to off. When enabled, the journal keeps player-authored chat text under the same retention policy.

Settings are world-specific and managed through the OZ Tools plugin settings interface. Retention defaults to 14 days and must be positive. Cleanup runs on startup and every 24 hours. The Discord event channel defaults to `0`, which disables Discord forwarding. When configured, newly ingested non-chat events are sent to plugin-specific threads by Discord Connect 0.25.2 or later when the existing Discord consent permits it. Local storage does not depend on Discord. Manager live events are off by default and provide newly ingested events to verified own-server administrators through the existing GameConnector connection. Neither forwarding destination receives historical events from this plugin.

The shared erasure coordinator removes journal entries associated with the server-local player ID. Database backup retention and external destinations are governed by their own configuration. Chat content is user-authored and may mention other people.

Build with Java 25 and Maven. Run `mvn test` and `mvn -DskipTests package`. Build against OZ Tools 0.37.0 or a compatible newer version.
