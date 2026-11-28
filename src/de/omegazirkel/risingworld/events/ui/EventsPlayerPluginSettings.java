package de.omegazirkel.risingworld.events.ui;

import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.ui.BasePlayerPluginSettingsPanel;
import de.omegazirkel.risingworld.tools.ui.PlayerPluginSettings;
import net.risingworld.api.objects.Player;
import net.risingworld.api.ui.UILabel;

/* This is an example, rename <Template> if you use this feature */

public class EventsPlayerPluginSettings extends PlayerPluginSettings {

    public EventsPlayerPluginSettings(String pluginLabel, String pluginVersion) {
        this.pluginLabel = pluginLabel;
        this.pluginVersion = pluginVersion;
    }

    @Override
    public BasePlayerPluginSettingsPanel createPlayerPluginSettingsUIElement(Player uiPlayer) {
        return new BasePlayerPluginSettingsPanel(uiPlayer, pluginLabel) {

            @Override
            protected void redrawContent() {
                flexWrapper.removeAllChilds();
                flexWrapper.addChild(new UILabel(I18n.getInstance(pluginLabel).get("tc.settings.empty", uiPlayer)
                        .replace("PH_PLUGIN_NAME", pluginLabel)));
            }

        };
    }

}
