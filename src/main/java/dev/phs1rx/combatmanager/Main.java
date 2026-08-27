package dev.phs1rx.combatmanager;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {

    private ConfigManager configManager;
    private DamageListener damageListener;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.damageListener = new DamageListener(this, configManager);
        getServer().getPluginManager().registerEvents(damageListener, this);

        getLogger().info("DamageManager enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("DamageManager disabled!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("dmg")) {
            if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
                if (!sender.hasPermission("damagemanager.admin")) {
                    sender.sendMessage("You don't have permission to reload!");
                    return true;
                }
                configManager.loadConfig();
                sender.sendMessage("Configuration reloaded!");
                return true;
            }
            sender.sendMessage("Usage: /dmg reload");
            return true;
        }
        return false;
    }
}