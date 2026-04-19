package ru.paingocry.demorgan;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class JailGUIListener implements Listener {

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;

        Inventory clickedInv = e.getClickedInventory();
        if (clickedInv == null) return;
        ItemStack clicked = e.getCurrentItem();
        if (clicked == null || clicked.getType().isAir()) return;

        String title = ChatColor.stripColor(e.getView().getTitle());
        boolean isJailMain = title.equalsIgnoreCase("Логи деморгана");
        boolean isMonthLogs = title.startsWith("Логи ");

        if (!isJailMain && !isMonthLogs) return;

        e.setCancelled(true);

        ItemMeta meta = clicked.getItemMeta();
        if (meta == null || !meta.hasDisplayName()) return;

        String name = ChatColor.stripColor(meta.getDisplayName());

        if (name.equalsIgnoreCase("Назад1") || name.equalsIgnoreCase("Вперед1")) {
            InventoryWrapper invWrapper = InventoryManager.getInventoryWrapper(player);
            if (invWrapper == null) return;

            int page = invWrapper.getPage();
            if (name.equalsIgnoreCase("Вперед1")) page++;
            else page = Math.max(1, page - 1);

            if (invWrapper.isMonthCategory()) {
                JailLogViewer.openMonthLogs(player, invWrapper.getYear(), invWrapper.getMonth(), page);
            } else {
                JailGUI.openLogsGUI(player, page);
            }
            InventoryManager.setInventoryWrapper(player, invWrapper.withPage(page));
            return;
        }

        if (name.matches("\\d{4}-\\d{1,2}")) {
            String[] parts = name.split("-");
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]);
            InventoryManager.setInventoryWrapper(player, new InventoryWrapper(year, month, 1, true));
            JailLogViewer.openMonthLogs(player, year, month, 1);
        }
    }
}
