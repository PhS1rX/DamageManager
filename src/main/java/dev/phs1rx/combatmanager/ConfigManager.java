package dev.phs1rx.combatmanager;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

public class ConfigManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;
    private final Map<String, DamageModifier> modifiers = new HashMap<>();

    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();

        modifiers.clear();

        for (String key : config.getConfigurationSection("sources").getKeys(false)) {
            boolean enabled = config.getBoolean("sources." + key + ".enabled", false);
            double multiplier = config.getDouble("sources." + key + ".multiplier", 1.0);
            boolean cancel = config.getBoolean("sources." + key + ".cancel", false);

            modifiers.put(key, new DamageModifier(enabled, multiplier, cancel));
        }
    }

    public DamageModifier getModifier(String source) {
        return modifiers.getOrDefault(source, new DamageModifier(false, 1.0, false));
    }

    public boolean isSourceEnabled(String source) {
        return getModifier(source).isEnabled();
    }

    public double getMultiplier(String source) {
        return getModifier(source).getMultiplier();
    }

    public boolean shouldCancel(String source) {
        return getModifier(source).isCancel();
    }

    public static class DamageModifier {
        private final boolean enabled;
        private final double multiplier;
        private final boolean cancel;

        public DamageModifier(boolean enabled, double multiplier, boolean cancel) {
            this.enabled = enabled;
            this.multiplier = multiplier;
            this.cancel = cancel;
        }

        public boolean isEnabled() { return enabled; }
        public double getMultiplier() { return multiplier; }
        public boolean isCancel() { return cancel; }
    }
}