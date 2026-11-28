package de.omegazirkel.risingworld.events.runtime;

import de.omegazirkel.risingworld.OZEvents;
import de.omegazirkel.risingworld.events.PluginGUI;
import de.omegazirkel.risingworld.events.PluginSettings;
import de.omegazirkel.risingworld.tools.Colors;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.ui.PluginInfoStatusProviders;
import net.risingworld.api.events.player.PlayerCommandEvent;
import net.risingworld.api.events.player.PlayerSpawnEvent;
import net.risingworld.api.objects.Player;

/** Event workflow delegate. It is deliberately not a Rising World Listener. */
public final class EventsPlayerEventHandler {
    private final OZEvents plugin;
    private final String pluginName;
    private final PluginSettings settings;
    private final I18n i18n;
    private final PluginGUI gui;
    private final Colors colors = Colors.getInstance();

    EventsPlayerEventHandler(OZEvents plugin, String pluginName, PluginSettings settings, I18n i18n,
            PluginGUI gui) {
        this.plugin = plugin;
        this.pluginName = pluginName;
        this.settings = settings;
        this.i18n = i18n;
        this.gui = gui;
    }

    public void onPlayerCommand(PlayerCommandEvent event) {
        Player player = event.getPlayer();
        String[] commandParts = event.getCommand().split(" ", 2);
        if (!commandParts[0].equals("/" + EventsPluginRuntime.COMMAND)) {
            return;
        }
        if (commandParts.length < 2) {
            gui.openMainMenu(player);
            return;
        }
        switch (commandParts[1]) {
            case "info", "status" -> PluginInfoStatusProviders.show(player, pluginName);
            case "help" -> player.sendTextMessage(colors.okay + plugin.getName() + ":> " + colors.endTag
                    + i18n.get("tc.cmd.help", player).replace("PH_PLUGIN_CMD", EventsPluginRuntime.COMMAND));
            case "open" -> gui.openMainMenu(player);
            default -> player.sendTextMessage(i18n.get("tc.err.cmd.unknown")
                    .replace("PH_PLUGIN_CMD", EventsPluginRuntime.COMMAND));
        }
    }

    public void onPlayerSpawn(PlayerSpawnEvent event) {

    }
}
