package com.example.spawnershop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.EntityType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

public class ItemManager {

    private final SpawnerShopPlugin plugin;
    private final NamespacedKey mobKey;
    private final NamespacedKey typeKey;
    private final NamespacedKey spawnedBySpawnerKey;

    public ItemManager(SpawnerShopPlugin plugin) {
        this.plugin = plugin;
        this.mobKey = new NamespacedKey(plugin, "mob_type");
        this.typeKey = new NamespacedKey(plugin, "item_type");
        this.spawnedBySpawnerKey = new NamespacedKey(plugin, "spawned_by_spawner");
    }

    public NamespacedKey getMobKey() { return mobKey; }
    public NamespacedKey getTypeKey() { return typeKey; }
    public NamespacedKey getSpawnedBySpawnerKey() { return spawnedBySpawnerKey; }

    private Component mobName(EntityType type) {
        return Component.translatable(type.translationKey());
    }

    public ItemStack createSpawner(EntityType type, int price) {
        ItemStack item = new ItemStack(Material.SPAWNER);

        // Записываем моба прямо в NBT предмета как BlockEntityTag,
        // чтобы при установке спавнер УЖЕ был с мобом внутри (ванильное поведение).
        try {
            String entityId = type.getKey().getKey(); // zombie, skeleton и т.д.
            String nbt = "{BlockEntityTag:{SpawnData:{entity:{id:\"minecraft:" + entityId + "\"}}}}";
            item = Bukkit.getUnsafe().modifyItemStack(item, nbt);
        } catch (Exception e) {
            plugin.getLogger().warning("Не удалось записать BlockEntityTag для " + type.name() + ": " + e.getMessage());
        }

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        meta.displayName(Component.text("Спавнер: ", NamedTextColor.GOLD)
                .append(mobName(type).color(NamedTextColor.YELLOW))
                .decoration(TextDecoration.ITALIC, false));

        meta.lore(List.of(
                Component.text("Моб: ", NamedTextColor.GRAY)
                        .append(mobName(type).color(NamedTextColor.WHITE))
                        .decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("Цена: " + price + " монет", NamedTextColor.YELLOW)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("▶ Кликните чтобы купить", NamedTextColor.GREEN)
                        .decoration(TextDecoration.ITALIC, false)
        ));

        meta.getPersistentDataContainer().set(mobKey, PersistentDataType.STRING, type.name());
        meta.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, "SPAWNER");
        item.setItemMeta(meta);
        return item;
    }

    public ItemStack createPickaxe(int price) {
        ItemStack item = new ItemStack(Material.GOLDEN_PICKAXE);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(Component.text("Кирка спавнеров", NamedTextColor.LIGHT_PURPLE)
                .decoration(TextDecoration.ITALIC, false)
                .decoration(TextDecoration.BOLD, true));

        meta.lore(List.of(
                Component.text("Позволяет добыть 1 спавнер", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("с сохранением моба внутри", NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false),
                Component.empty(),
                Component.text("Цена: " + price + " монет", NamedTextColor.YELLOW)
                        .decoration(TextDecoration.ITALIC, false),
                Component.text("▶ Кликните чтобы купить", NamedTextColor.GREEN)
                        .decoration(TextDecoration.ITALIC, false)
        ));

        short maxDurability = Material.GOLDEN_PICKAXE.getMaxDurability();
        if (meta instanceof Damageable damageable) {
            damageable.setDamage(maxDurability - 1);
        }

        meta.getPersistentDataContainer().set(typeKey, PersistentDataType.STRING, "PICKAXE");

        item.setItemMeta(meta);
        return item;
    }

    public boolean isPickaxe(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return false;
        String t = item.getItemMeta().getPersistentDataContainer().get(typeKey, PersistentDataType.STRING);
        return "PICKAXE".equals(t);
    }

    public String getType(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(typeKey, PersistentDataType.STRING);
    }

    public EntityType getMob(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        String s = item.getItemMeta().getPersistentDataContainer().get(mobKey, PersistentDataType.STRING);
        if (s == null) return null;
        try {
            return EntityType.valueOf(s);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
