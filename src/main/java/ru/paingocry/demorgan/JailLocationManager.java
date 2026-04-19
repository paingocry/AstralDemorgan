package ru.paingocry.demorgan;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class JailLocationManager {

    private static final Main plugin = Main.getInstance();

    public static void setJailLocation(Location loc) {
        plugin.getConfig().set("jail.world", loc.getWorld().getName());
        plugin.getConfig().set("jail.x", loc.getX());
        plugin.getConfig().set("jail.y", loc.getY());
        plugin.getConfig().set("jail.z", loc.getZ());
        plugin.getConfig().set("jail.yaw", loc.getYaw());
        plugin.getConfig().set("jail.pitch", loc.getPitch());
        plugin.saveConfig();
    }

    public static void setAfterJailLocation(Location loc) {
        plugin.getConfig().set("afterjail.world", loc.getWorld().getName());
        plugin.getConfig().set("afterjail.x", loc.getX());
        plugin.getConfig().set("afterjail.y", loc.getY());
        plugin.getConfig().set("afterjail.z", loc.getZ());
        plugin.getConfig().set("afterjail.yaw", loc.getYaw());
        plugin.getConfig().set("afterjail.pitch", loc.getPitch());
        plugin.saveConfig();
    }

    public static Location getJailLocation() {
        String worldName = plugin.getConfig().getString("jail.world");
        double x = plugin.getConfig().getDouble("jail.x");
        double y = plugin.getConfig().getDouble("jail.y");
        double z = plugin.getConfig().getDouble("jail.z");
        float yaw = (float) plugin.getConfig().getDouble("jail.yaw");
        float pitch = (float) plugin.getConfig().getDouble("jail.pitch");

        World world = Bukkit.getWorld(worldName);
        if (world == null) world = Bukkit.getWorlds().get(0);
        return new Location(world, x, y, z, yaw, pitch);
    }

    public static Location getAfterJailLocation() {
        String worldName = plugin.getConfig().getString("afterjail.world");
        double x = plugin.getConfig().getDouble("afterjail.x");
        double y = plugin.getConfig().getDouble("afterjail.y");
        double z = plugin.getConfig().getDouble("afterjail.z");
        float yaw = (float) plugin.getConfig().getDouble("afterjail.yaw");
        float pitch = (float) plugin.getConfig().getDouble("afterjail.pitch");

        World world = Bukkit.getWorld(worldName);
        if (world == null) world = Bukkit.getWorlds().get(0);
        return new Location(world, x, y, z, yaw, pitch);
    }
}