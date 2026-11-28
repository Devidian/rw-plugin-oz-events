# OZ Events repository rules

OZ Events owns local event storage, retention, administrator presentation and optional forwarding. OZ Tools owns shared contracts, privacy and infrastructure. Discord Connect owns Discord transport. Preserve the Java 25 Maven baseline and the existing PluginSettings world-scoped configuration model.

The plugin descriptor entry class is the only Rising World listener. Delegate event handling and feature logic to focused classes. Keep event ingestion and forwarding off the gameplay thread. Store only server-local player database IDs and character-name snapshots as structured identity. Respect the existing erasure and Discord consent contracts.

Use the CodeMap index to navigate the repository and validate source changes with `mvn test` and `mvn -DskipTests package`. Validate runtime and optional integrations on Development before considering the feature accepted.
