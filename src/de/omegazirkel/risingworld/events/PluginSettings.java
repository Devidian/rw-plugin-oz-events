package de.omegazirkel.risingworld.events;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import de.omegazirkel.risingworld.OZEvents;
import de.omegazirkel.risingworld.tools.settings.AdminSettingsEntry;
import de.omegazirkel.risingworld.tools.settings.AdminSettingsType;
import de.omegazirkel.risingworld.tools.settings.JsonSettingsFile;
import de.omegazirkel.risingworld.tools.settings.SettingsFileEditor;
import net.risingworld.api.World;

public class PluginSettings {
    private static final PluginSettings INSTANCE = new PluginSettings();
    private static OZEvents plugin;
    private Path settingsFile;
    private Map<String, String> current = Map.of();
    private Map<String, String> defaults = Map.of();
    public volatile String language = "en";
    public volatile int retentionDays = 14;
    public volatile boolean chatLogging;
    public volatile long discordChannel;
    public volatile boolean managerLiveEvents;

    public static PluginSettings getInstance(OZEvents owner) { plugin = owner; return INSTANCE; }
    public static PluginSettings getInstance() { return INSTANCE; }
    public void initSettings() {
        String world = World.getName();
        world = (world == null || world.isBlank() ? "default" : world).replaceAll("[^A-Za-z0-9._-]", "_");
        initSettings(Path.of(plugin.getPath(), "settings." + world + ".json").toString());
    }
    public synchronized void initSettings(String path) {
        settingsFile = Path.of(path);
        try {
            JsonSettingsFile.prepareWorldSettings(settingsFile);
            Map<String, String> values = JsonSettingsFile.loadFlat(settingsFile);
            Map<String, String> fallback = JsonSettingsFile.loadFlat(settingsFile.resolveSibling("settings.default.json"));
            String lang = values.getOrDefault("eventLanguage", "en");
            String retention = values.getOrDefault("retentionDays", "14");
            String channel = values.getOrDefault("discordChannelId", "0");
            if (!valid("eventLanguage", lang) || !valid("retentionDays", retention) || !valid("discordChannelId", channel)) {
                OZEvents.logger().warn("Invalid Events settings; keeping previous values");
                return;
            }
            language = lang.toLowerCase();
            retentionDays = Integer.parseInt(retention);
            discordChannel = Long.parseLong(channel);
            chatLogging = Boolean.parseBoolean(values.getOrDefault("chatLogging", "false"));
            managerLiveEvents = Boolean.parseBoolean(values.getOrDefault("managerLiveEvents", "false"));
            current = values;
            defaults = fallback;
        } catch (IOException | RuntimeException ex) {
            OZEvents.logger().error("Could not load Events settings: " + ex.getMessage());
        }
    }
    private boolean valid(String key, String value) {
        if (value == null) return false;
        try {
            return switch (key) {
                case "eventLanguage" -> value.equalsIgnoreCase("en") || value.equalsIgnoreCase("de");
                case "retentionDays" -> Integer.parseInt(value) > 0;
                case "discordChannelId" -> value.matches("0|[1-9][0-9]*") && Long.parseLong(value) >= 0;
                default -> true;
            };
        } catch (NumberFormatException ex) { return false; }
    }
    public List<AdminSettingsEntry> adminSettingsEntries() {
        return List.of(entry("eventLanguage", "Event language", AdminSettingsType.SELECT, List.of("en", "de")),
                entry("retentionDays", "Retention in days", AdminSettingsType.STRING, List.of()),
                entry("chatLogging", "Chat logging", AdminSettingsType.BOOLEAN, List.of()),
                entry("discordChannelId", "Discord event channel ID", AdminSettingsType.STRING, List.of()),
                entry("managerLiveEvents", "Manager live events", AdminSettingsType.BOOLEAN, List.of()));
    }
    private AdminSettingsEntry entry(String key, String label, AdminSettingsType type, List<String> options) {
        return new AdminSettingsEntry(key, label, "", current.getOrDefault(key, defaults.getOrDefault(key, "")),
                defaults.getOrDefault(key, ""), type, false,
                value -> valid(key, value) && SettingsFileEditor.writeValue(settingsFile, key, value), options);
    }
}
