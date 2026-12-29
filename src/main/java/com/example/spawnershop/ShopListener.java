package com.example.spawnershop;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class ShopListener implements Listener {

    private final SpawnerShopPlugin plugin;

    public ShopListener(SpawnerShopPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof ShopHolder)) return;
        if (event.getClickedInventory() == null) return;
        if (!event.getClickedInventory().equals(event.getInventory())) return;

        event.setCancelled(true);
        if (event.getCurrentItem() == null || event.getCurrentItem().getType().isAir()) return;
        if (!(event.getWhoClicked() instanceof Player player)) return;

        ItemStack clicked = event.getCurrentItem();
        ItemManager im = plugin.getItemManager();

        // Кирка
        if (im.isPickaxe(clicked)) {
            int price = plugin.getConfig().getInt("pickaxe_price", 100000);
            if (tryBuy(player, price)) {
                give(player, im.createPickaxe(price));
            }
            return;
        }

        // Спавнер
        EntityType type = im.getMob(clicked);
        if (type == null) return;

        int price = plugin.getConfig().getInt("spawner_price", 100000);
        if (tryBuy(player, price)) {
            give(player, im.createSpawner(type, price));
        }
    }

    private boolean tryBuy(Player player, int price) {
        var econ = plugin.getEconomy();
        if (econ.getBalance(player) < price) {
            player.sendMessage(Component.text("Недостаточно монет! Нужно: " + price, NamedTextColor.RED));
            return false;
        }
        econ.withdrawPlayer(player, price);
        player.sendMessage(Component.text("Покупка успешна (-" + price + " монет)", NamedTextColor.GREEN));
        return true;
    }

    private void give(Player player, ItemStack item) {
        if (player.getInventory().firstEmpty() == -1) {
            player.getWorld().dropItemNaturally(player.getLocation(), item);
        } else {
            player.getInventory().addItem(item);
        }
    }
}
