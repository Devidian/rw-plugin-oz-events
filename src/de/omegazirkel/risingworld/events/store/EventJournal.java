package de.omegazirkel.risingworld.events.store;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** All calls are serialized by the caller. */
public final class EventJournal implements AutoCloseable {
    public record Entry(Integer playerId, String playerName, String text, Instant timestamp,
                        String code, String plugin, String channel) { }
    private final Connection connection;

    public EventJournal(Connection connection) throws SQLException {
        this.connection = connection;
        try (var statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS events (id INTEGER PRIMARY KEY, player_id INTEGER, player_name TEXT, message TEXT NOT NULL, timestamp_ms INTEGER NOT NULL, code TEXT NOT NULL, plugin TEXT NOT NULL, channel TEXT NOT NULL)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS events_time ON events(timestamp_ms DESC, id DESC)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS events_player ON events(player_id)");
            statement.executeUpdate("CREATE INDEX IF NOT EXISTS events_plugin_time ON events(plugin, timestamp_ms DESC, id DESC)");
        }
    }
    public void insert(Entry entry) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("INSERT INTO events(player_id,player_name,message,timestamp_ms,code,plugin,channel) VALUES(?,?,?,?,?,?,?)")) {
            if (entry.playerId() == null) statement.setNull(1, java.sql.Types.INTEGER);
            else statement.setInt(1, entry.playerId());
            statement.setString(2, entry.playerName());
            statement.setString(3, entry.text());
            statement.setLong(4, entry.timestamp().toEpochMilli());
            statement.setString(5, entry.code());
            statement.setString(6, entry.plugin());
            statement.setString(7, entry.channel());
            statement.executeUpdate();
        }
    }
    public void prune(int days) throws SQLException {
        try (var statement = connection.prepareStatement("DELETE FROM events WHERE timestamp_ms < ?")) {
            statement.setLong(1, Instant.now().minus(days, ChronoUnit.DAYS).toEpochMilli());
            statement.executeUpdate();
        }
    }
    public boolean erase(int playerId) throws SQLException {
        try (var statement = connection.prepareStatement("DELETE FROM events WHERE player_id = ?")) {
            statement.setInt(1, playerId);
            statement.executeUpdate();
            return true;
        }
    }
    public List<String> plugins() throws SQLException {
        List<String> result = new ArrayList<>();
        try (var statement = connection.createStatement(); var rows = statement.executeQuery("SELECT DISTINCT plugin FROM events ORDER BY plugin")) {
            while (rows.next()) result.add(rows.getString(1));
        }
        return result;
    }
    public List<Entry> query(String plugin, Integer playerId, String playerName, String code, String channel, int offset, int limit) throws SQLException {
        String sql = "SELECT player_id,player_name,message,timestamp_ms,code,plugin,channel FROM events WHERE plugin=?" +
                (playerId != null ? " AND player_id=?" : playerName != null ? " AND player_id IS NULL AND player_name IS NULL" : "") +
                (code != null ? " AND code=?" : "") + (channel != null ? " AND channel=?" : "") +
                " ORDER BY timestamp_ms DESC,id DESC LIMIT ? OFFSET ?";
        List<Entry> result = new ArrayList<>();
        try (var statement = connection.prepareStatement(sql)) {
            int index = 1;
            statement.setString(index++, plugin);
            if (playerId != null) statement.setInt(index++, playerId);
            if (code != null) statement.setString(index++, code);
            if (channel != null) statement.setString(index++, channel);
            statement.setInt(index++, limit);
            statement.setInt(index, offset);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    int id = rows.getInt(1);
                    Integer nullableId = rows.wasNull() ? null : id;
                    result.add(new Entry(nullableId, rows.getString(2), rows.getString(3), Instant.ofEpochMilli(rows.getLong(4)), rows.getString(5), rows.getString(6), rows.getString(7)));
                }
            }
        }
        return result;
    }
    @Override public void close() throws SQLException { connection.close(); }
}
