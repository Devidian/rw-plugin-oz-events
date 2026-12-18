package de.omegazirkel.risingworld.events.runtime;

import java.nio.file.Path;
import de.omegazirkel.risingworld.events.store.EventService;
import java.util.ArrayList;
import java.util.List;

import de.omegazirkel.risingworld.OZEvents;
import de.omegazirkel.risingworld.events.PluginGUI;
import de.omegazirkel.risingworld.events.PluginSettings;
import de.omegazirkel.risingworld.events.ui.EventsPlayerPluginData;
import de.omegazirkel.risingworld.events.ui.EventsPlayerPluginSettings;
import de.omegazirkel.risingworld.events.ui.EventsPluginInfoStatusProvider;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.settings.PlayerPluginAdminSettings;
import de.omegazirkel.risingworld.tools.ui.InventoryOverlayButtons;
import de.omegazirkel.risingworld.tools.ui.MenuItem;
import de.omegazirkel.risingworld.tools.ui.PlayerPluginSettingsOverlay;
import de.omegazirkel.risingworld.tools.ui.PluginInfoStatusProviders;
import de.omegazirkel.risingworld.tools.ui.PluginMenuManager;
import de.omegazirkel.risingworld.tools.ui.PluginShortcutVisibility;
import de.omegazirkel.risingworld.tools.ui.SharedIndicatorProvider;
import de.omegazirkel.risingworld.tools.ui.SharedIndicators;
import net.risingworld.api.objects.Player;

public final class EventsPluginRuntime {
    public static final String COMMAND = "oze";

    private final OZEvents plugin;
    private final String pluginName;
    private final PluginSettings settings;
    private final I18n i18n;
    private final PluginGUI gui;
    private final EventsPlayerEventHandler events;
    private EventService service;
    private final List<Runnable> uiRegistrations = new ArrayList<>();

    public EventsPluginRuntime(OZEvents plugin) {
        this.plugin = plugin;
        pluginName = plugin.getDescription("name");
        settings = PluginSettings.getInstance(plugin);
        i18n = I18n.getInstance(plugin);
        gui = PluginGUI.getInstance(plugin);
        events = new EventsPlayerEventHandler(plugin, pluginName, settings, i18n, gui);
    }

    public void enable() {
        settings.initSettings();
        try {
            service = new EventService(plugin, settings);
            gui.setService(service);
        } catch (Exception ex) {
            OZEvents.logger().error("Event journal initialization failed: " + ex.getMessage());
        }
        uiRegistrations.add(PluginMenuManager.registerScopedPluginMenu(
                new MenuItem(pluginName, "oz-events", "OZ Events", gui::openMainMenu)));
        PluginShortcutVisibility.register(pluginName, player -> EventsPlayerPluginSettings.shortcutVisible(pluginName, player));
        InventoryOverlayButtons.registerButton(pluginName, "Open", "oz-events",
                event -> gui.openMainMenu(event.getPlayer()));
        SharedIndicators.registerProvider(pluginName, new SharedIndicatorProvider() {
            @Override
            public boolean showIndicator(Player player) {
                return false;
            }

            @Override
            public String getIcon(Player player) {
                return "oz-events";
            }
        });
        String version = plugin.getDescription("version");
        PluginInfoStatusProviders.registerProvider(new EventsPluginInfoStatusProvider(pluginName, version, COMMAND));
        uiRegistrations.add(PlayerPluginSettingsOverlay.registerScopedPlayerPluginSettings(
                new EventsPlayerPluginSettings(pluginName, version)));
        uiRegistrations.add(PlayerPluginSettingsOverlay.registerScopedPlayerPluginData(
                new EventsPlayerPluginData(pluginName, version)));
        uiRegistrations.add(PlayerPluginSettingsOverlay.registerScopedPlayerPluginAdminSettings(
                new PlayerPluginAdminSettings(pluginName, version, settings::adminSettingsEntries, this::refreshSettings)));
        OZEvents.logger().info("✅ " + plugin.getName() + " Plugin is enabled version:" + version);
    }

    public void disable() {
        if (service != null) service.close();
        uiRegistrations.forEach(Runnable::run);
        uiRegistrations.clear();
        InventoryOverlayButtons.unregisterButtons(pluginName);
        PluginShortcutVisibility.unregister(pluginName);
        SharedIndicators.unregisterProvider(pluginName);
        PluginInfoStatusProviders.unregisterProvider(pluginName);
    }

    private void refreshSettings() {
        settings.initSettings();
        if (service != null) service.refreshManager();
    }

    public void reloadSettings(Path settingsPath) {
        settings.initSettings(settingsPath.toString());
        if (service != null) service.refreshManager();
    }

    public void onChat(net.risingworld.api.events.player.PlayerChatEvent event) {
        if (service != null && settings.chatLogging && !event.isCancelled() && !event.getChatMessage().isBlank()) {
            de.omegazirkel.risingworld.tools.bridge.EventBridge.publish(() ->
                    de.omegazirkel.risingworld.tools.bridge.AuditEvent.create(event.getPlayer(),
                            de.omegazirkel.risingworld.tools.bridge.EventMessage.literal(event.getChatMessage()),
                            "chat.message", "OZ Events", "chat"));
        }
    }

    public void playerSpawned(int playerId) { if (service != null) service.playerSpawned(playerId); }

    public EventsPlayerEventHandler events() {
        return events;
    }
}
