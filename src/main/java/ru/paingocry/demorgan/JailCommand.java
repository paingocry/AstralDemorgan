package ru.paingocry.demorgan;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.Arrays;

public class JailCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("astralrp.admin.jail")) {
            sender.sendMessage("§c[i] §fУ вас нет прав!");
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "logs" -> {
                JailGUI.openLogsGUI(sender, 1);
                return true;
            }
            case "setjail" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("§c[i] §fТолько игрок может использовать эту команду!");
                    return true;
                }
                JailLocationManager.setJailLocation(player.getLocation());
                sender.sendMessage("§a[i] §fУстановлена точка тюрьмы!");
                return true;
            }
            case "setafterjail" -> {
                if (!(sender instanceof Player player)) {
                    sender.sendMessage("§c[i] §fТолько игрок может использовать эту команду!");
                    return true;
                }
                JailLocationManager.setAfterJailLocation(player.getLocation());
                sender.sendMessage("§a[i] §fУстановлена точка после тюрьмы!");
                return true;
            }
        }

        if (args.length < 3) {
            sendHelp(sender);
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        if (target == null || (target.getName() == null && !target.hasPlayedBefore())) {
            sender.sendMessage("§c[i] §fИгрок не найден!");
            return true;
        }

        int minutes;
        try {
            minutes = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            sender.sendMessage("§c[i] §fВремя должно быть числом!");
            return true;
        }

        String reason = String.join(" ", Arrays.copyOfRange(args, 2, args.length));

        JailManager.jailPlayer(target.getUniqueId(), sender.getName(), reason, minutes);

        sender.sendMessage("§a[i] §fИгрок §e" + target.getName() + " §fпосажен в деморган на §e" + minutes + " минут§f.");

        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§a[i] §f/ajail [игрок] [время в минутах] [причина]");
        sender.sendMessage("§a[i] §f/aunjail [игрок] [причина]");
        sender.sendMessage("§a[i] §f/jail setjail");
        sender.sendMessage("§a[i] §f/jail setafterjail");
        sender.sendMessage("§a[i] §f/jail logs");
    }
}