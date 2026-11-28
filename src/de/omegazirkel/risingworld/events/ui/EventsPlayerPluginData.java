package de.omegazirkel.risingworld.events.ui;

import de.omegazirkel.risingworld.tools.ui.BasePlayerPluginDataPanel;
import de.omegazirkel.risingworld.tools.ui.PlayerPluginData;
import net.risingworld.api.objects.Player;

/* This is an example, rename <Template> if you use this feature */

public class EventsPlayerPluginData extends PlayerPluginData {

    public EventsPlayerPluginData(String pluginLabel, String pluginVersion) {
        this.pluginLabel = pluginLabel;
        this.pluginVersion = pluginVersion;
    }

    @Override
    public BasePlayerPluginDataPanel createPlayerPluginDataUIElement(Player uiPlayer) {
        return new BasePlayerPluginDataPanel(uiPlayer, pluginLabel) {
            @Override
            protected void redrawContent() {
                flexWrapper.removeAllChilds();
                flexWrapper.addChild(new net.risingworld.api.ui.UILabel(de.omegazirkel.risingworld.tools.I18n.getInstance(pluginLabel).get("events.adminData", uiPlayer)));
            }
        };
    }
}
