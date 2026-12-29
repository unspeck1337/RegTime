package ru.svetliyworld.regtime;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.Map;
import java.util.UUID;

public final class RegTimePlugin extends JavaPlugin {
    private RegTimeExpansion expansion;

    @Override
    public void onEnable() {
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") == null) {
            getLogger().severe("PlaceholderAPI не найден. RegTime отключается.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        File databaseFile = new File(getDataFolder().getParentFile(), "LibreLogin/user-data.db");
        if (!databaseFile.isFile()) {
            getLogger().severe("Не найдена база LibreLogin: " + databaseFile.getAbsolutePath());
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        expansion = new RegTimeExpansion(this, databaseFile);
        if (!expansion.register()) {
            getLogger().severe("Не удалось зарегистрировать плейсхолдеры PlaceholderAPI.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        getLogger().info("Загружен. Плейсхолдер: %regtime_time%");
    }

    @Override
    public void onDisable() {
        if (expansion != null) {
            expansion.shutdown();
        }
    }
}
