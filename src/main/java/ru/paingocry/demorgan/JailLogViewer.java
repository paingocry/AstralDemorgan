package ru.paingocry.demorgan;


import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class JailLogViewer {

    private static final int ITEMS_PER_PAGE = 28;

    public static void openMonthLogs(Player player, int year, int month, int page) {
        Inventory inv = Bukkit.createInventory(null, 54, "§eЛоги " + year + "-" + month);

        Bukkit.getScheduler().runTaskAsynchronously(Main.getInstance(), () -> {
            try (Connection conn = Main.getInstance().getConnection();
                 PreparedStatement ps = conn.prepareStatement(
                         "SELECT * FROM AstralDemorganLogs WHERE YEAR(FROM_UNIXTIME(start_time/1000))=? AND MONTH(FROM_UNIXTIME(start_time/1000))=? ORDER BY start_time DESC"
                 )) {
                ps.setInt(1, year);
                ps.setInt(2, month);

                ResultSet rs = ps.executeQuery();
                List<ItemStack> items = new ArrayList<>();
                DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

                while (rs.next()) {
                    String uuid = rs.getString("uuid");
                    String admin = rs.getString("jailed_by");
                    String reason = rs.getString("reason");
                    String action = rs.getString("action");
                    long time = rs.getLong("start_time");

                    LocalDateTime dateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(time), ZoneId.systemDefault());

                    ItemStack item = new ItemStack(Material.PAPER);
                    ItemMeta meta = item.getItemMeta();
                    meta.setDisplayName((action.equals("jail") ? "§cПосадка: " : "§aОсвобождение: ") + uuid);
                    List<String> lore = new ArrayList<>();
                    lore.add("§eАдмин: " + admin);
                    lore.add("§eПричина: " + reason);
                    lore.add("§eВремя: " + dtf.format(dateTime));
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                    items.add(item);
                }

                int start = (page - 1) * ITEMS_PER_PAGE;
                int end = Math.min(start + ITEMS_PER_PAGE, items.size());
                List<ItemStack> pageItems = items.subList(start, end);

                for (int i = 0; i < pageItems.size(); i++) {
                    inv.setItem(i, pageItems.get(i));
                }

                ItemStack prev = new ItemStack(Material.SPECTRAL_ARROW);
                ItemMeta pm = prev.getItemMeta();
                pm.setDisplayName("§aНазад1");
                prev.setItemMeta(pm);
                inv.setItem(45, prev);

                ItemStack next = new ItemStack(Material.SPECTRAL_ARROW);
                ItemMeta nm = next.getItemMeta();
                nm.setDisplayName("§aВперед1");
                next.setItemMeta(nm);
                inv.setItem(53, next);

                Bukkit.getScheduler().runTask(Main.getInstance(), () -> player.openInventory(inv));

            } catch (Exception e) {
                e.printStackTrace();
                player.sendMessage("§cОшибка при загрузке логов!");
            }
        });
    }
}