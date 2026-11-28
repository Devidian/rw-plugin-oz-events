package de.omegazirkel.risingworld.events.store;

import static org.junit.Assert.*;
import java.sql.DriverManager;
import java.time.Instant;
import org.junit.Test;

public class EventJournalTest {
    @Test public void filtersByStablePlayerIdAndErasesAcrossNameChanges() throws Exception {
        try (EventJournal journal = new EventJournal(DriverManager.getConnection("jdbc:sqlite::memory:"))) {
            Instant now = Instant.now();
            journal.insert(new EventJournal.Entry(7, "Old", "one", now.minusSeconds(1), "test", "origin", "default"));
            journal.insert(new EventJournal.Entry(7, "New", "two", now, "test", "origin", "town"));
            journal.insert(new EventJournal.Entry(8, "Other", "three", now, "test", "origin", "default"));
            assertEquals(2, journal.query("origin", 7, null, null, null, 0, 10).size());
            assertEquals("New", journal.query("origin", 7, null, null, null, 0, 10).get(0).playerName());
            assertEquals(1, journal.query("origin", 7, null, null, "town", 0, 10).size());
            assertTrue(journal.erase(7));
            assertTrue(journal.query("origin", 7, null, null, null, 0, 10).isEmpty());
            assertEquals(1, journal.query("origin", 8, null, null, null, 0, 10).size());
        }
    }
    @Test public void pagesOverlapOnlyAtLookahead() throws Exception {
        try (EventJournal journal = new EventJournal(DriverManager.getConnection("jdbc:sqlite::memory:"))) {
            Instant now = Instant.now();
            for (int i = 0; i < 18; i++) journal.insert(new EventJournal.Entry(7, "Name", "event-" + i,
                    now.plusSeconds(i), "test", "origin", "default"));
            var first = journal.query("origin", 7, null, null, null, 0, 9);
            var second = journal.query("origin", 7, null, null, null, 8, 9);
            assertEquals(9, first.size());
            assertEquals(9, second.size());
            assertEquals(first.get(8).text(), second.get(0).text());
            assertEquals("event-9", second.get(0).text());
            assertEquals("event-1", second.get(8).text());
        }
    }
    @Test public void retentionCoversChatAndSystemEvents() throws Exception {
        try (EventJournal journal = new EventJournal(DriverManager.getConnection("jdbc:sqlite::memory:"))) {
            Instant old = Instant.now().minusSeconds(15L * 86400);
            journal.insert(new EventJournal.Entry(9, "Player", "chat", old, "chat.message", "events", "chat"));
            journal.insert(new EventJournal.Entry(null, null, "system", old, "test", "origin", "default"));
            journal.insert(new EventJournal.Entry(null, null, "new", Instant.now(), "test", "origin", "default"));
            journal.prune(14);
            assertTrue(journal.query("events", null, null, null, null, 0, 10).isEmpty());
            assertEquals(1, journal.query("origin", null, "system", null, null, 0, 10).size());
        }
    }
}
