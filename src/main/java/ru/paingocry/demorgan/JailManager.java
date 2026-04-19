package ru.paingocry.demorgan;

import org.bukkit.Bukkit;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.scheduler.BukkitRunnable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;

public class JailManager implements Listener {

    private static final Map<UUID, BukkitRunnable> jailTasks = new HashMap<>();

    public static void jailPlayer(UUID uuid, String admin, String reason, int minutes) {
        long now = System.currentTimeMillis();
        long duration = minutes * 60L;

        try (Connection conn = Main.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO AstralDemorgan (uuid, jailed_by, reason, start_time, duration, active) VALUES (?, ?, ?, ?, ?, ?) " +
                             "ON DUPLICATE KEY UPDATE jailed_by=?, reason=?, start_time=?, duration=?, active=?")) {

            ps.setString(1, uuid.toString());
            ps.setString(2, admin);
            ps.setString(3, reason);
            ps.setLong(4, now);
            ps.setLong(5, duration);
            ps.setBoolean(6, true);

            ps.setString(7, admin);
            ps.setString(8, reason);
            ps.setLong(9, now);
            ps.setLong(10, duration);
            ps.setBoolean(11, true);

            ps.executeUpdate();

            try (PreparedStatement ps2 = conn.prepareStatement(
                    "INSERT INTO AstralDemorganLogs (uuid, jailed_by, reason, start_time, action) VALUES (?, ?, ?, ?, ?)")) {
                ps2.setString(1, uuid.toString());
                ps2.setString(2, admin);
                ps2.setString(3, reason);
                ps2.setLong(4, now);
                ps2.setString(5, "jail");
                ps2.executeUpdate();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            Location jailLoc = JailLocationManager.getJailLocation();
            if (jailLoc != null) player.teleport(jailLoc);

            Bukkit.broadcastMessage("§cАдминистратор " + admin + " посадил игрока " + player.getName() +
                    " в деморган на " + minutes + " минут.");

            startJailTask(player, duration, admin, reason);
        }
    }

    public static void unJailPlayer(UUID uuid, String admin, String reason) {
        try (Connection conn = Main.getInstance().getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM AstralDemorgan WHERE uuid = ?")) {
                ps.setString(1, uuid.toString());
                int rows = ps.executeUpdate();
                System.out.println("[DEBUG] Deleted rows: " + rows);
            }

            try (PreparedStatement ps2 = conn.prepareStatement(
                    "INSERT INTO AstralDemorganLogs (uuid, jailed_by, reason, start_time, action) VALUES (?, ?, ?, ?, ?)")) {
                ps2.setString(1, uuid.toString());
                ps2.setString(2, admin);
                ps2.setString(3, reason);
                ps2.setLong(4, System.currentTimeMillis());
                ps2.setString(5, "unjail");
                ps2.executeUpdate();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        Player player = Bukkit.getPlayer(uuid);
        if (player != null) {
            BukkitRunnable task = jailTasks.remove(uuid);
            if (task != null) task.cancel();

            Location afterJailLoc = JailLocationManager.getAfterJailLocation();
            if (afterJailLoc != null) {
                player.teleport(afterJailLoc);
            }

            Bukkit.broadcastMessage("§cАдминистратор " + admin + " амнистировал игрока " + player.getName() + " из деморгана.");
        }
    }

    private static void startJailTask(Player player, long remainingSeconds, String admin, String reason) {
        UUID uuid = player.getUniqueId();

        BukkitRunnable task = new BukkitRunnable() {
            long remaining = remainingSeconds;

            @Override
            public void run() {
                if (!player.isOnline()) {
                    cancel();
                    jailTasks.remove(uuid);
                    return;
                }

                if (remaining <= 0) {
                    cancel();
                    jailTasks.remove(uuid);
                    unJailPlayer(uuid, "CONSOLE", "Время отсидки закончилось");
                    return;
                }

                player.sendActionBar("§cПосадил: §e" + admin + " §cПричина: §e" + reason + " §cОсталось: §e" + remaining + " сек");

                remaining--;

                Bukkit.getScheduler().runTaskAsynchronously(Main.getInstance(), () -> {
                    try (Connection conn = Main.getInstance().getConnection();
                         PreparedStatement ps = conn.prepareStatement(
                                 "UPDATE AstralDemorgan SET duration=? WHERE uuid=? AND active=?")) {
                        ps.setLong(1, remaining);
                        ps.setString(2, uuid.toString());
                        ps.setBoolean(3, true);
                        ps.executeUpdate();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            }
        };

        task.runTaskTimer(Main.getInstance(), 0L, 20L);
        jailTasks.put(uuid, task);
    }

    /*@EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        UUID uuid = player.getUniqueId();

        Bukkit.getScheduler().runTaskAsynchronously(Main.getInstance(), () -> {
            try (Connection conn = Main.getInstance().getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT duration, active, jailed_by, reason FROM AstralDemorgan WHERE uuid=?")) {

                ps.setString(1, uuid.toString());
                ResultSet rs = ps.executeQuery();

                if (!rs.next()) {
                    return;
                }

                int activeInt = rs.getInt("active");
                boolean active = activeInt == 1;
                long remaining = rs.getLong("duration");
                String admin = rs.getString("jailed_by");
                String reason = rs.getString("reason");


                if (!active && remaining > 0) {

                    try (PreparedStatement updatePs = conn.prepareStatement(
                            "UPDATE AstralDemorgan SET active=1 WHERE uuid=?")) {
                        updatePs.setString(1, uuid.toString());
                        updatePs.executeUpdate();
                    }

                    active = true;
                }

                if (!active) {
                    return;
                }

                if (remaining <= 0) {
                    Bukkit.getScheduler().runTask(Main.getInstance(), () ->
                            unJailPlayer(uuid, "CONSOLE", "Время отсидки закончилось"));
                    return;
                }


                Bukkit.getScheduler().runTask(Main.getInstance(), () -> {
                    Location jailLoc = JailLocationManager.getJailLocation();
                    if (jailLoc == null) {
                        return;
                    }

                    player.teleport(jailLoc);
                    startJailTask(player, remaining, admin, reason);
                });

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }*/

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent e) {
        Player player = e.getPlayer();
        UUID uuid = player.getUniqueId();

        Bukkit.getScheduler().runTask(Main.getInstance(), () -> {
            boolean inJail = false;
            long remaining = 0;
            String admin = "";
            String reason = "";

            try (var conn = Main.getInstance().getConnection();
                 var ps = conn.prepareStatement("SELECT duration, active, jailed_by, reason FROM AstralDemorgan WHERE uuid=?")) {
                ps.setString(1, uuid.toString());
                var rs = ps.executeQuery();
                if (rs.next()) {
                    inJail = rs.getInt("active") == 1;
                    remaining = rs.getLong("duration");
                    admin = rs.getString("jailed_by");
                    reason = rs.getString("reason");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }

            Location loc = player.getLocation();
            if (!player.hasPermission("dmg.bypass") &&
                    !inJail &&
                    loc.getX() >= -1423 && loc.getX() <= -1380 &&
                    loc.getY() >= -5 && loc.getY() <= 21 &&
                    loc.getZ() >= -16 && loc.getZ() <= 28) {

                Location afterJail = JailLocationManager.getAfterJailLocation();
                if (afterJail != null) {
                    player.teleport(afterJail);
                }
                return;
            }

            if (inJail) {
                if (remaining <= 0) {
                    JailManager.unJailPlayer(uuid, "CONSOLE", "Время отсидки закончилось");
                } else {
                    Location jailLoc = JailLocationManager.getJailLocation();
                    if (jailLoc != null) {
                        player.teleport(jailLoc);
                        JailManager.startJailTask(player, remaining, admin, reason);
                    }
                }
            }
        });
    }



    @EventHandler
    public void onPlayerCommand(PlayerCommandPreprocessEvent e) {
        Player player = e.getPlayer();
        try (Connection conn = Main.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT active FROM AstralDemorgan WHERE uuid=?")) {
            ps.setString(1, player.getUniqueId().toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getBoolean("active")) {
                String msg = e.getMessage().toLowerCase();
                if (!msg.startsWith("/ticket")) {
                    e.setCancelled(true);
                    player.sendMessage("§cВы не можете использовать команды в деморгане!");
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}