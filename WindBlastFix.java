package com.example.windblastfix;

import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.AbstractWindCharge;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class WindBlastFix extends JavaPlugin implements Listener {

    private final Set<UUID> activeRestores = new HashSet<>();

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onWindChargeHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof AbstractWindCharge charge)) return;
        charge.getNearbyEntities(6, 6, 6).forEach(entity -> {
            if (entity instanceof Player player) {
                temporarilyClearBlastKnockback(player);
            }
        });
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onMaceWindBurst(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        ItemStack weapon = attacker.getInventory().getItemInMainHand();
        if (weapon.containsEnchantment(Enchantment.WIND_BURST)) {
            temporarilyClearBlastKnockback(attacker);
        }
    }

    private void temporarilyClearBlastKnockback(Player player) {
        if (activeRestores.contains(player.getUniqueId())) return;

        AttributeInstance attr = player.getAttribute(Attribute.EXPLOSION_KNOCKBACK_RESISTANCE);
        if (attr == null || (attr.getBaseValue() == 0 && attr.getModifiers().isEmpty())) return;

        double savedBase = attr.getBaseValue();
        var savedModifiers = new ArrayList<>(attr.getModifiers());

        attr.setBaseValue(0.0);
        savedModifiers.forEach(attr::removeModifier);
        activeRestores.add(player.getUniqueId());

        Bukkit.getScheduler().runTask(this, () -> {
            activeRestores.remove(player.getUniqueId());
            if (!player.isOnline()) return;
            attr.setBaseValue(savedBase);
            savedModifiers.forEach(attr::addModifier);
        });
    }
}
