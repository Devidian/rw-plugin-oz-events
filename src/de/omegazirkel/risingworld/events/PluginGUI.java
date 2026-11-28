package de.omegazirkel.risingworld.events;

import java.util.ArrayList;
import java.util.List;
import de.omegazirkel.risingworld.OZEvents;
import de.omegazirkel.risingworld.events.store.EventService;
import de.omegazirkel.risingworld.events.ui.EventsOverlay;
import de.omegazirkel.risingworld.tools.I18n;

import de.omegazirkel.risingworld.tools.ui.AssetManager;
import de.omegazirkel.risingworld.tools.ui.MenuItem;
import de.omegazirkel.risingworld.tools.ui.PluginInfoStatusProviders;
import de.omegazirkel.risingworld.tools.ui.PluginMenuManager;
import net.risingworld.api.Plugin;
import net.risingworld.api.objects.Player;

public class PluginGUI {
    private static PluginGUI instance = null;
    private String pluginName;
    private OZEvents plugin;
    private EventService service;

    private PluginGUI() {

    }

    public static PluginGUI getInstance(Plugin p) {

        // FIXME: rename this for a new plugin
        AssetManager.loadIconFromPlugin(p, "oz-events");
        PluginGUI gui = getInstance();
        gui.pluginName = p.getDescription("name");
        gui.plugin = (OZEvents) p;
        return gui;
    }

    public static PluginGUI getInstance() {
        if (instance == null) {
            instance = new PluginGUI();
        }
        return instance;
    }

    public void setService(EventService service) { this.service = service; }

    public void openMainMenu(Player uiPlayer) {
        List<MenuItem> menuItems = new ArrayList<>();
        if (uiPlayer.isAdmin() && service != null) {
            menuItems.add(new MenuItem(pluginName, "oz-events", I18n.getInstance(pluginName).get("events.title", uiPlayer), player -> {
                player.hideRadialMenu(true);
                EventsOverlay.show(player, plugin, service);
            }));
        }
        menuItems.add(new MenuItem(pluginName, "info-status", I18n.getInstance(pluginName).get("events.info", uiPlayer), player -> {
            player.hideRadialMenu(true);
            PluginInfoStatusProviders.show(player, pluginName);
        }));
        menuItems.add(MenuItem.closeMenu(uiPlayer));
        PluginMenuManager.showMenu(uiPlayer, menuItems);
    }

}
