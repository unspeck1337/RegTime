package ru.svetliyworld.regtime;

import ch.njol.skript.variables.Variables;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class RegTimeExpansion extends PlaceholderExpansion {
    private final RegTimePlugin plugin;
    private final File databaseFile;
    private volatile Map<UUID, Long> joinedTimes = Collections.emptyMap();
    private BukkitTask refreshTask;

    public RegTimeExpansion(RegTimePlugin plugin, File databaseFile) {
        this.plugin = plugin;
        this.databaseFile = databaseFile;
    }

    @Override
    public String getIdentifier() {
        return "regtime";
    }

    @Override
    public String getAuthor() {
        return "SvetliyWorld";
    }

    @Override
    public String getVersion() {
        return "1.1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public boolean register() {
        if (!super.register()) {
            return false;
        }
        // SQLite is read asynchronously; the cache is then refreshed once per minute.
        Bukkit.getScheduler().runTaskAsynchronously(plugin, this::reloadCache);
        refreshTask = Bukkit.getScheduler().runTaskTimerAsynchronously(
                plugin, this::reloadCache, 1200L, 1200L);
        return true;
    }

    @Override
    public String onRequest(OfflinePlayer player, String params) {
        if (player == null) {
            return null;
        }

        if ("time".equalsIgnoreCase(params)) {
            Long joined = joinedTimes.get(player.getUniqueId());
            if (joined == null) {
                return "—";
            }

            long elapsedMillis = Math.max(0L, System.currentTimeMillis() - joined);
            long totalMinutes = elapsedMillis / 60_000L;
            long hours = totalMinutes / 60L;
            long minutes = totalMinutes % 60L;
            return hours + " ч. " + minutes + " мин.";
        }

        if ("tokens".equalsIgnoreCase(params)) {
            if (Bukkit.getPluginManager().getPlugin("Skript") == null) {
                return "0";
            }

            Object balance = Variables.getVariable(
                    "tokens.balance::" + player.getUniqueId(),
                    null,
                    false
            );

            if (balance instanceof Number) {
                return String.valueOf(((Number) balance).longValue());
            }

            return "0";
        }

        return null;
    }

    private void reloadCache() {
        if (!databaseFile.isFile()) {
            plugin.getLogger().warning("Файл базы LibreLogin не найден: " + databaseFile.getAbsolutePath());
            return;
        }

        Map<UUID, Long> fresh = new HashMap<>();
        String url = "jdbc:sqlite:file:" + databaseFile.toURI().getRawPath() + "?mode=ro";
        try (Connection connection = DriverManager.getConnection(url)) {
            try (PreparedStatement statement = connection.prepareStatement(
                    "SELECT uuid, joined FROM librepremium_data WHERE joined IS NOT NULL");
                 ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    String uuidText = result.getString("uuid");
                    long joined = result.getLong("joined");
                    if (result.wasNull() || joined <= 0L || uuidText == null) {
                        continue;
                    }
                    try {
                        fresh.put(UUID.fromString(uuidText), joined);
                    } catch (IllegalArgumentException ignored) {
                        // Skip malformed UUID rows.
                    }
                }
            }
            joinedTimes = Collections.unmodifiableMap(fresh);
        } catch (Exception exception) {
            plugin.getLogger().warning("Не удалось прочитать даты регистрации из LibreLogin: "
                    + exception.getMessage());
        }
    }

    public void shutdown() {
        if (refreshTask != null) {
            refreshTask.cancel();
        }
        unregister();
    }
}
