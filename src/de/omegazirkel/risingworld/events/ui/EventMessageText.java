package de.omegazirkel.risingworld.events.ui;

import java.util.regex.Pattern;

/** Only presentation tags may reach the native rich text parser, including in logged chat. */
final class EventMessageText {
    private static final Pattern TAG = Pattern.compile(
            "<(?:/?[biu]|/color|color=(?:[a-z]{1,20}|#(?:[a-f0-9]{6}|[a-f0-9]{8}))"
            + "|/size|size=(?:[1-9][0-9]?|[12][0-9]{2}|300)%"
            + "|/align|align=(?:left|center|right|justified)|br */?)>|<", Pattern.CASE_INSENSITIVE);

    private EventMessageText() {}

    static String format(String message) {
        return TAG.matcher(message).replaceAll(match -> {
            String tag = match.group();
            if (tag.equals("<")) return "‹";
            return tag.regionMatches(true, 0, "<br", 0, 3) ? "\n" : tag;
        });
    }
}
