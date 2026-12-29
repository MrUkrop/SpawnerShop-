package com.example.spawnershop;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.Spawner;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.SpawnerSpawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class SpawnerListener implements Listener {

    private final SpawnerShopPlugin plugin;

    public SpawnerListener(SpawnerShopPlugin plugin) { this.plugin = plugin; }

    @EventHandler
    public void onPlace(BlockPlaceEvent event) {
        ItemStack item = event.getItemInHand();
        ItemManager im = plugin.getItemManager();
        if (!"SPAWNER".equals(im.getType(item))) return;

        EntityType type = im.getMob(item);
        if (type == null) return;

        Block block = event.getBlockPlaced();

        if (!canBuild(event.getPlayer(), block.getLocation())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(Component.text("Вы не можете ставить спавнеры в чужом регионе!", NamedTextColor.RED));
            return;
        }

        // Резервная установка через 1 тик — если BlockEntityTag по какой-то причине не сработал
        Bukkit.getScheduler().runTask(plugin, () -> {
            BlockState state = block.getState();
            if (state instanceof Spawner spawner) {
                if (spawner.getSpawnedType() != type) {
                    spawner.setSpawnedType(type);
                    spawner.update(true, false);
                }
            }
        });
    }

    @EventHandler
    public void onSpawnerSpawn(SpawnerSpawnEvent event) {
        event.getEntity().getPersistentDataContainer().set(
                plugin.getItemManager().getSpawnedBySpawnerKey(),
                PersistentDataType.BYTE,
                (byte) 1
        );
    }

    @EventHandler
    public void onDeath(EntityDeathEvent event) {
        boolean spawnedBySpawner = event.getEntity().getPersistentDataContainer().has(
                plugin.getItemManager().getSpawnedBySpawnerKey(),
                PersistentDataType.BYTE
        );
        if (!spawnedBySpawner) return;

        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        int reward = plugin.getConfig().getInt("mob_kill_reward", 1000);
        plugin.getEconomy().depositPlayer(killer, reward);
        killer.sendMessage(Component.text("+" + reward + " монет за убийство моба со спавнера", NamedTextColor.GOLD));
    }

    @EventHandler
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.SPAWNER) return;

        ItemStack tool = event.getPlayer().getInventory().getItemInMainHand();
        if (!plugin.getItemManager().isPickaxe(tool)) return;

        EntityType type = EntityType.PIG;
        BlockState state = block.getState();
        if (state instanceof Spawner spawner && spawner.getSpawnedType() != null) {
            type = spawner.getSpawnedType();
        }

        event.setDropItems(false);
        block.getWorld().dropItemNaturally(block.getLocation(),
                plugin.getItemManager().createSpawner(type, 0));

        event.getPlayer().sendMessage(Component.text("Спавнер добыт!", NamedTextColor.GREEN));
    }

    private boolean canBuild(Player player, Location location) {
        if (Bukkit.getPluginManager().getPlugin("WorldGuard") == null) return true;

        com.sk89q.worldedit.util.Location loc = BukkitAdapter.adapt(location);
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        RegionQuery query = container.createQuery();
        LocalPlayer localPlayer = WorldGuardPlugin.inst().wrapPlayer(player);

        return query.testBuild(loc, localPlayer, Flags.BLOCK_PLACE);
    }
}
