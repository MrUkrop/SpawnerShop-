package com.example.spawnershop;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class ShopHolder implements InventoryHolder {
    private final String menuType;
    private Inventory inventory;

    public ShopHolder(String menuType) { this.menuType = menuType; }
    public String getMenuType() { return menuType; }
    @Override public Inventory getInventory() { return inventory; }
    public void setInventory(Inventory inv) { this.inventory = inv; }
}
