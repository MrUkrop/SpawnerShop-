package com.example.spawnershop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;

public class ShopGUI {

    private final SpawnerShopPlugin plugin;

    public ShopGUI(SpawnerShopPlugin plugin) { this.plugin = plugin; }

    public void openMain(Player player) {
        ShopHolder holder = new ShopHolder("MAIN");
        Inventory inv = Bukkit.createInventory(holder, 54, Component.text("Магазин спавнеров"));
        holder.setInventory(inv);

        ItemStack glass = createGlass();
        for (int i = 0; i < 54; i++) {
            inv.setItem(i, glass);
        }

        List<String> mobs = plugin.getConfig().getStringList("mobs");
        int price = plugin.getConfig().getInt("spawner_price", 100000);

        int[] centerSlots = {
                10, 11, 12, 13, 14, 15, 16,
                19, 20, 21, 22, 23, 24, 25,
                28, 29, 30, 31, 32, 33, 34
        };

        int index = 0;
        for (String mobName : mobs) {
            if (index >= centerSlots.length) break;
            EntityType type;
            try {
                type = EntityType.valueOf(mobName);
            } catch (IllegalArgumentException e) {
                continue;
            }
            ItemStack spawner = plugin.getItemManager().createSpawner(type, price);
            inv.setItem(centerSlots[index], spawner);
            index++;
        }

        int pickaxePrice = plugin.getConfig().getInt("pickaxe_price", 100000);
        inv.setItem(49, plugin.getItemManager().createPickaxe(pickaxePrice));

        player.openInventory(inv);
    }

    private ItemStack createGlass() {
        ItemStack glass = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta meta = glass.getItemMeta();
        meta.displayName(Component.text(" ").decoration(TextDecoration.ITALIC, false));
        glass.setItemMeta(meta);
        return glass;
    }
}
