package de.omegazirkel.risingworld.events.ui;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class EventMessageTextTest {
    @Test public void preservesNestedMessageFormatting() {
        String text = "<color=#F0F000><b>Land</b></color> <size=120%><u>OZ</u></size>";
        assertEquals(text, EventMessageText.format(text));
        assertEquals("<color=red>Test</color>\nDetails", EventMessageText.format("<color=red>Test</color><br/>Details"));
    }

    @Test public void neutralizesLinksAndLayoutCommands() {
        assertEquals("‹link=test>name‹/link> ‹pos=50%> ‹size=999%>",
                EventMessageText.format("<link=test>name</link> <pos=50%> <size=999%>"));
        assertEquals("‹color=red", EventMessageText.format("<color=red"));
    }

    @Test public void keepsPlainTextAndLineBreaks() {
        assertEquals("Spieler $1\nDetails", EventMessageText.format("Spieler $1\nDetails"));
    }
}
