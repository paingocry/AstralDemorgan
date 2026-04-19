package ru.paingocry.demorgan;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import java.util.Arrays;
import java.util.UUID;

public class UnJailCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("astralrp.admin.jail")) {
            sender.sendMessage("§c[i] §fУ вас нет прав!");
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage("§a[i] §f/ajail [игрок] [время в минутах] [причина]");
            sender.sendMessage("§a[i] §f/aunjail [игрок] [причина]");
            sender.sendMessage("§a[i] §f/jail setjail");
            sender.sendMessage("§a[i] §f/jail setafterjail");
            sender.sendMessage("§a[i] §f/jail logs");
            return true;
        }

        OfflinePlayer target = Bukkit.getOfflinePlayer(args[0]);
        if (target == null || (target.getName() == null && !target.hasPlayedBefore())) {
            sender.sendMessage("§c[i] §fИгрок не найден!");
            return true;
        }

        String reason = args.length >= 2 ? String.join(" ", Arrays.copyOfRange(args, 1, args.length))
                : "Освобожден администратором";

        JailManager.unJailPlayer(target.getUniqueId(), sender.getName(), reason);
        sender.sendMessage("§a[i] §fИгрок §e" + target.getName() + " §fамнистирован из деморгана.");

        return true;
    }
}