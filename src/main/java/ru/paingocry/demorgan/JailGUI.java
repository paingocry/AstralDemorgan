package ru.paingocry.demorgan;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class JailGUI {

    private static final int ITEMS_PER_PAGE = 28;

    public static void openLogsGUI(CommandSender sender, int page) {
        Inventory inv = Bukkit.createInventory(null, 54, "§eЛоги деморгана");

        Bukkit.getScheduler().runTaskAsynchronously(Main.getInstance(), () -> {
            try (Connection conn = Main.getInstance().getConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT DISTINCT YEAR(FROM_UNIXTIME(start_time/1000)) AS y, MONTH(FROM_UNIXTIME(start_time/1000)) AS m FROM AstralDemorganLogs ORDER BY y DESC, m DESC")) {

                ResultSet rs = ps.executeQuery();
                List<String> months = new ArrayList<>();
                while (rs.next()) {
                    int year = rs.getInt("y");
                    int month = rs.getInt("m");
                    months.add(year + "-" + month);
                }

                int start = (page - 1) * ITEMS_PER_PAGE;
                int end = Math.min(start + ITEMS_PER_PAGE, months.size());
                List<String> pageMonths = months.subList(start, end);

                for (int i = 0; i < pageMonths.size(); i++) {
                    String ym = pageMonths.get(i);
                    ItemStack item = new ItemStack(Material.PAPER);
                    ItemMeta meta = item.getItemMeta();
                    meta.setDisplayName(ChatColor.GREEN + ym);
                    meta.setLore(List.of("§eНажмите чтобы открыть логи за этот месяц"));
                    item.setItemMeta(meta);
                    inv.setItem(i, item);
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

                Bukkit.getScheduler().runTask(Main.getInstance(), () -> {
                    if (sender instanceof Player player) {
                        player.openInventory(inv);
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                sender.sendMessage("§cОшибка при открытии GUI!");
            }
        });
    }
}