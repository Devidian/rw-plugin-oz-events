package de.omegazirkel.risingworld.events.ui;

import java.sql.SQLException;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import de.omegazirkel.risingworld.OZTools;
import de.omegazirkel.risingworld.OZEvents;
import de.omegazirkel.risingworld.events.store.EventJournal;
import de.omegazirkel.risingworld.events.store.EventService;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.ui.AdvancedButton;
import de.omegazirkel.risingworld.tools.ui.AdvancedButtonFactory;
import de.omegazirkel.risingworld.tools.ui.BasePluginOverlayWithPagedTabs;
import de.omegazirkel.risingworld.tools.ui.OZUIElement;
import net.risingworld.api.objects.Player;
import net.risingworld.api.ui.UIElement;
import net.risingworld.api.ui.UILabel;
import net.risingworld.api.ui.UITarget;
import net.risingworld.api.ui.style.Overflow;
import net.risingworld.api.ui.style.Pivot;
import net.risingworld.api.ui.style.TextAnchor;

/** Server-side, paginated administrator view. */
public final class EventsOverlay extends BasePluginOverlayWithPagedTabs {
    private static final String ATTRIBUTE = "oz.events.overlay";
    private static final int PAGE_SIZE = 8;
    private static final DateTimeFormatter EN_TIMESTAMP = DateTimeFormatter
            .ofPattern("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH).withZone(ZoneOffset.UTC);
    private static final DateTimeFormatter DE_TIMESTAMP = DateTimeFormatter
            .ofPattern("dd.MM.yyyy HH:mm:ss", Locale.GERMAN).withZone(ZoneOffset.UTC);
    private final OZEvents plugin;
    private final EventService service;
    private List<String> plugins = List.of();
    private List<EventJournal.Entry> entries = List.of();
    private int pluginIndex;
    private int page;
    private Integer playerFilter;
    private boolean systemFilter;
    private String codeFilter;
    private String channelFilter;
    private long generation;

    public static void show(Player player, OZEvents plugin, EventService service) {
        if (player == null || !player.isAdmin()) return;
        if (player.getAttribute(ATTRIBUTE) instanceof UIElement previous) player.removeUIElement(previous);
        EventsOverlay overlay = new EventsOverlay(player, plugin, service);
        player.setAttribute(ATTRIBUTE, overlay);
        player.addUIElement(overlay, UITarget.Modal);
        overlay.load();
    }
    private EventsOverlay(Player player, OZEvents plugin, EventService service) {
        super(player, p -> p.deleteAttribute(ATTRIBUTE));
        this.plugin = plugin;
        this.service = service;
        rebuild();
    }
    @Override protected I18n t() { return I18n.getInstance(plugin.getDescription("name")); }
    private String text(String key) { return t().get("events." + key, uiPlayer); }
    @Override protected String titleText() { return text("title"); }
    @Override protected String descriptionText() { return text("description"); }
    @Override protected String legendText() { return text("legend"); }
    private void load() {
        if (!uiPlayer.isAdmin()) { close(); return; }
        long request = ++generation;
        int selected = pluginIndex;
        int requestedPage = page;
        Integer player = playerFilter;
        boolean system = systemFilter;
        String code = codeFilter;
        String channel = channelFilter;
        service.read(journal -> {
            try {
                List<String> names = journal.plugins();
                int index = Math.max(0, Math.min(selected, Math.max(0, names.size() - 1)));
                List<EventJournal.Entry> rows = names.isEmpty() ? List.of() : journal.query(names.get(index), player,
                        system ? "system" : null, code, channel, requestedPage * PAGE_SIZE, PAGE_SIZE + 1);
                plugin.executeDelayed(0, () -> {
                    if (request != generation || !uiPlayer.isConnected() || !uiPlayer.isAdmin() || uiPlayer.getAttribute(ATTRIBUTE) != this) return;
                    plugins = names;
                    pluginIndex = index;
                    entries = rows;
                    render();
                });
            } catch (SQLException ex) { OZEvents.logger().warn("Event query failed: " + ex.getMessage()); }
        });
    }
    private void render() {
        body.removeAllChilds();
        showTabs(plugins, pluginIndex, index -> {
            if (!uiPlayer.isAdmin()) { close(); return; }
            pluginIndex = index;
            page = 0;
            load();
        });
        button(text("reset"), 80, 0, 20, 8, () -> {
            playerFilter = null;
            systemFilter = false;
            codeFilter = null;
            channelFilter = null;
            page = 0;
            load();
        });
        String active = text("filters") + " " + (playerFilter == null ? (systemFilter ? text("system") : "") : "#" + playerFilter)
                + " " + (codeFilter == null ? "" : codeFilter) + " " + (channelFilter == null ? "" : channelFilter);
        cell(active, 0, 0, 79, 8, TextAnchor.MiddleCenter, null);
        cell(text("player"), 0, 10, 15, 7, TextAnchor.MiddleCenter, null);
        cell(text("message"), 15, 10, 34, 7, TextAnchor.MiddleCenter, null);
        cell(text("code"), 49, 10, 17, 7, TextAnchor.MiddleCenter, null);
        cell(text("timestamp"), 66, 10, 22, 7, TextAnchor.MiddleCenter, null);
        cell(text("channel"), 88, 10, 12, 7, TextAnchor.MiddleCenter, null);
        int count = Math.min(entries.size(), PAGE_SIZE);
        DateTimeFormatter timestamp = "de".equalsIgnoreCase(OZTools.getPlayerLanguage(uiPlayer))
                ? DE_TIMESTAMP : EN_TIMESTAMP;
        if (count == 0) cell(text("empty"), 0, 18, 100, 8, TextAnchor.MiddleCenter, null);
        for (int i = 0; i < count; i++) {
            EventJournal.Entry entry = entries.get(i);
            int y = 18 + i * 8;
            cell(entry.playerName() == null ? text("system") : entry.playerName(), 0, y, 15, 7, TextAnchor.MiddleCenter, () -> { playerFilter = entry.playerId(); systemFilter = entry.playerId() == null; page = 0; load(); });
            String message = EventMessageText.format(entry.text());
            cell(message.lines().findFirst().orElse(""), 15, y, 34, 7, TextAnchor.MiddleLeft,
                    () -> uiPlayer.showInfoMessageBox(text("message"), message), true);
            cell(entry.code(), 49, y, 17, 7, TextAnchor.MiddleCenter, () -> { codeFilter = entry.code(); page = 0; load(); });
            cell(timestamp.format(entry.timestamp()), 66, y, 22, 7, TextAnchor.MiddleCenter, null);
            cell(entry.channel(), 88, y, 12, 7, TextAnchor.MiddleCenter, () -> { channelFilter = entry.channel(); page = 0; load(); });
        }
        button(text("previous"), 0, 88, 25, 9, () -> { page = Math.max(0, page - 1); load(); });
        cell(Integer.toString(page + 1), 40, 88, 20, 9, TextAnchor.MiddleCenter, null);
        button(text("next"), 75, 88, 25, 9, () -> { if (entries.size() > PAGE_SIZE) { page++; load(); } });
    }
    private void cell(String caption, int x, int y, int width, int height, TextAnchor align, Runnable action) {
        cell(caption, x, y, width, height, align, action, false);
    }

    private void cell(String caption, int x, int y, int width, int height, TextAnchor align, Runnable action,
            boolean richText) {
        OZUIElement cell = new OZUIElement();
        cell.setPivot(Pivot.UpperLeft);
        cell.setPosition(x, y, true);
        cell.setSize(width - 0.15f, height, true);
        cell.style.overflow.set(Overflow.Hidden);
        cell.setBorder(1);
        cell.setBorderColor(0x987A4166);
        cell.setBackgroundColor(action == null ? 0x211B13BA : 0x302619DA);
        cell.setPickable(action != null);
        cell.setClickable(action != null);
        if (action != null) {
            cell.setClickAction(event -> { if (uiPlayer.isAdmin()) action.run(); else close(); });
        }

        UILabel label = new UILabel(caption);
        label.setPivot(Pivot.UpperLeft);
        label.setPosition(2, 0, true);
        label.setSize(96, 100, true);
        label.setRichTextEnabled(richText);
        label.setTextWrap(false);
        label.setTextAlign(align);
        label.setPickable(false);
        cell.addChild(label);
        body.addChild(cell);
    }

    private void button(String caption, int x, int y, int width, int height, Runnable action) {
        AdvancedButton button = AdvancedButtonFactory.defaultButton(caption, event -> { if (uiPlayer.isAdmin()) action.run(); else close(); });
        button.setPivot(Pivot.UpperLeft);
        button.setPosition(x, y, true);
        button.setSize(width, height, true);
        button.style.overflow.set(Overflow.Hidden);
        body.addChild(button);
    }
    @Override protected void close() { generation++; uiPlayer.deleteAttribute(ATTRIBUTE); super.close(); }
}
