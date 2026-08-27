package dev.phs1rx.combatmanager;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class DamageListener implements Listener {

    private final JavaPlugin plugin;
    private final ConfigManager configManager;

    public DamageListener(JavaPlugin plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;

        Player player = (Player) event.getEntity();
        EntityDamageEvent.DamageCause cause = event.getCause();

        String sourceKey = getSourceKey(event);

        if (sourceKey == null) return;

        if (!configManager.isSourceEnabled(sourceKey)) return;

        if (configManager.shouldCancel(sourceKey)) {
            event.setCancelled(true);
            return;
        }

        double multiplier = configManager.getMultiplier(sourceKey);
        double originalDamage = event.getDamage();
        double newDamage = originalDamage * multiplier;

        if (newDamage <= 0) {
            event.setCancelled(true);
            return;
        }

        event.setDamage(newDamage);
    }

    private String getSourceKey(EntityDamageEvent event) {
        EntityDamageEvent.DamageCause cause = event.getCause();

        switch (cause) {
            case ENTITY_ATTACK:
                if (event instanceof EntityDamageByEntityEvent) {
                    EntityDamageByEntityEvent byEntity = (EntityDamageByEntityEvent) event;
                    return getEntityAttackKey(byEntity);
                }
                return null;

            case ENTITY_EXPLOSION:
                if (event instanceof EntityDamageByEntityEvent) {
                    EntityDamageByEntityEvent byEntity = (EntityDamageByEntityEvent) event;
                    return getEntityExplosionKey(byEntity);
                }
                return null;

            case BLOCK_EXPLOSION:
                if (event instanceof EntityDamageByBlockEvent) {
                    EntityDamageByBlockEvent byBlock = (EntityDamageByBlockEvent) event;
                    return getBlockExplosionKey(byBlock);
                }
                return null;

            case FALL:
                return "fall";

            default:
                return null;
        }
    }

    private String getEntityAttackKey(EntityDamageByEntityEvent event) {
        if (event.getDamager() == null) return null;

        String entityType = event.getDamager().getType().name();

        if (entityType.equals("WARDEN")) {
            return "warden";
        }

        if (event.getDamager() instanceof Player) {
            Player damager = (Player) event.getDamager();
            if (damager.getInventory().getItemInMainHand() != null) {
                String itemType = damager.getInventory().getItemInMainHand().getType().name();
                if (itemType.contains("MACE")) {
                    return "mace";
                }
            }
        }

        return null;
    }

    private String getEntityExplosionKey(EntityDamageByEntityEvent event) {
        if (event.getDamager() == null) return null;

        String entityType = event.getDamager().getType().name();

        switch (entityType) {
            case "END_CRYSTAL":
                return "end_crystal";
            case "TNT_MINECART":
                return "tnt_minecart";
            case "CREEPER":
                return "creeper";
            default:
                return null;
        }
    }

    private String getBlockExplosionKey(EntityDamageByBlockEvent event) {
        if (event.getDamager() == null) return null;

        return "tnt";
    }
}