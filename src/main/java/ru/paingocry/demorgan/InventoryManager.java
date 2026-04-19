package ru.paingocry.demorgan;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public class InventoryManager {

    private static final Map<Player, InventoryWrapper> inventories = new HashMap<>();

    public static void setInventoryWrapper(Player player, InventoryWrapper wrapper) {
        inventories.put(player, wrapper);
    }

    public static InventoryWrapper getInventoryWrapper(Player player) {
        return inventories.get(player);
    }

    public static void removeInventoryWrapper(Player player) {
        inventories.remove(player);
    }
}