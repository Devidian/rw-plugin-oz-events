package de.omegazirkel.risingworld.events.store;

import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import com.google.gson.JsonObject;
import de.omegazirkel.risingworld.OZEvents;
import de.omegazirkel.risingworld.OZTools;
import de.omegazirkel.risingworld.events.PluginSettings;
import de.omegazirkel.risingworld.tools.ExternalDataConsent;
import de.omegazirkel.risingworld.tools.bridge.AuditEvent;
import de.omegazirkel.risingworld.tools.bridge.DiscordBridge;
import de.omegazirkel.risingworld.tools.bridge.EventBridge;
import de.omegazirkel.risingworld.tools.db.SQLiteConnectionFactory;
import de.omegazirkel.risingworld.tools.privacy.PlayerErasureService;

public final class EventService implements AutoCloseable {
    private final OZEvents plugin;
    private final PluginSettings settings;
    private final EventJournal journal;
    private final DiscordBridge discord;
    private final ThreadPoolExecutor worker = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(4096), task -> { Thread thread = new Thread(task, "OZEvents-Journal"); thread.setDaemon(true); return thread; });
    private final ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "OZEvents-Retention"); thread.setDaemon(true); return thread;
    });
    private final java.util.concurrent.ConcurrentMap<String, java.util.concurrent.Future<Boolean>> erasureJobs = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.concurrent.ConcurrentMap<Integer, java.time.Instant> erasedPlayers = new java.util.concurrent.ConcurrentHashMap<>();
    private final java.util.Set<Integer> disconnectedPlayers = java.util.concurrent.ConcurrentHashMap.newKeySet();
    private AutoCloseable bridge;
    private PlayerErasureService.Registration erasure;
    private AutoCloseable manager;

    public EventService(OZEvents plugin, PluginSettings settings) throws SQLException {
        this.plugin = plugin;
        this.settings = settings;
        this.journal = new EventJournal(SQLiteConnectionFactory.open(plugin));
        this.discord = new DiscordBridge(plugin);
        worker.execute(this::prune);
        timer.scheduleAtFixedRate(() -> submit(this::prune), 24, 24, TimeUnit.HOURS);
        erasure = PlayerErasureService.register("events", request -> {
            int playerId = request.playerDbId();
            disconnectedPlayers.add(playerId);
            try {
                java.util.concurrent.Future<Boolean> task = erasureJobs.get(request.id());
                if (task == null) {
                    erasedPlayers.put(playerId, java.time.Instant.now());
                    task = worker.submit(() -> journal.erase(playerId));
                    erasureJobs.put(request.id(), task);
                    return false;
                }
                if (!task.isDone()) return false;
                boolean success = task.get();
                erasureJobs.remove(request.id(), task);
                return success;
            } catch (Exception ex) {
                erasureJobs.remove(request.id());
                OZEvents.logger().warn("Event erasure failed: " + ex.getClass().getSimpleName());
                return false;
            }
        });
        bridge = EventBridge.register(this::accept);
        refreshManager();
    }
    public synchronized void refreshManager() {
        try {
            if (settings.managerLiveEvents && manager == null) manager = OZTools.registerGameConnectorFeature("ozEvent");
            else if (!settings.managerLiveEvents && manager != null) { manager.close(); manager = null; }
        } catch (Exception ex) { OZEvents.logger().warn("Manager event feature registration failed: " + ex.getMessage()); }
    }
    public void playerSpawned(int playerId) { disconnectedPlayers.remove(playerId); }
    public void accept(AuditEvent event) {
        if (event.playerId() != null && disconnectedPlayers.contains(event.playerId())) return;
        String text = event.message().resolve(settings.language);
        EventJournal.Entry entry = new EventJournal.Entry(event.playerId(), event.playerName(), text,
                event.timestamp(), event.code(), event.plugin(), event.channel());
        submit(() -> ingest(entry));
    }
    private void submit(Runnable action) {
        try { worker.execute(action); }
        catch (java.util.concurrent.RejectedExecutionException ex) { OZEvents.logger().warn("Event journal queue full or stopped"); }
    }
    private void ingest(EventJournal.Entry entry) {
        try {
            if (entry.playerId() != null && (PlayerErasureService.isPending(entry.playerId()) ||
                    (erasedPlayers.containsKey(entry.playerId()) && !entry.timestamp().isAfter(erasedPlayers.get(entry.playerId()))))) return;
            journal.insert(entry);
            if (settings.managerLiveEvents) {
                JsonObject data = new JsonObject();
                if (entry.playerId() != null) data.addProperty("playerId", entry.playerId()); else data.add("playerId", com.google.gson.JsonNull.INSTANCE);
                if (entry.playerName() != null) data.addProperty("playerName", entry.playerName()); else data.add("playerName", com.google.gson.JsonNull.INSTANCE);
                data.addProperty("message", entry.text());
                data.addProperty("timestamp", entry.timestamp().toString());
                data.addProperty("code", entry.code());
                data.addProperty("plugin", entry.plugin());
                data.addProperty("channel", entry.channel());
                try { OZTools.publishGameConnectorEvent("ozEvent", data); }
                catch (RuntimeException | LinkageError ex) { OZEvents.logger().warn("Manager event forwarding failed: " + ex.getClass().getSimpleName()); }
            }
            if (settings.discordChannel > 0 && !entry.code().equals("chat.message") &&
                    (entry.playerId() == null || ExternalDataConsent.isGranted(entry.playerId(), ExternalDataConsent.Purpose.DISCORD))) {
                String text = (entry.playerName() == null ? "" : entry.playerName() + ": ") + entry.text();
                if (!entry.channel().equals("default")) text = "[" + entry.channel() + "] " + text;
                try { discord.sendTextMessage(text, settings.discordChannel, null, entry.plugin()); }
                catch (RuntimeException | LinkageError ex) { OZEvents.logger().warn("Discord event forwarding failed: " + ex.getClass().getSimpleName()); }
            }
        } catch (SQLException | RuntimeException ex) { OZEvents.logger().warn("Event ingestion failed: " + ex.getClass().getSimpleName()); }
    }
    private void prune() {
        try { journal.prune(settings.retentionDays); }
        catch (SQLException ex) { OZEvents.logger().warn("Event retention failed: " + ex.getMessage()); }
    }
    public void read(Consumer<EventJournal> reader) { submit(() -> reader.accept(journal)); }
    @Override public void close() {
        try { if (bridge != null) bridge.close(); if (erasure != null) erasure.close(); if (manager != null) manager.close(); }
        catch (Exception ex) { OZEvents.logger().warn("Event shutdown failed: " + ex.getMessage()); }
        timer.shutdownNow();
        worker.shutdown();
        try {
            if (!worker.awaitTermination(10, TimeUnit.SECONDS)) worker.shutdownNow();
            journal.close();
        } catch (Exception ex) { OZEvents.logger().warn("Event journal shutdown failed: " + ex.getMessage()); }
    }
}
