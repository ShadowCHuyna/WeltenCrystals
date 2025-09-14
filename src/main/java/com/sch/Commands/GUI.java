package com.sch.Commands;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;

import com.sch.Player.PlayerManager;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Collectors;

public class GUI implements CommandExecutor, TabCompleter {

    private PlayerManager playerManager = PlayerManager.PickMe();
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
            @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player)) return false;
        Player player = (Player)sender;

        if (args.length == 0){
            playerManager.GetPlayer(((player).getUniqueId())).OpenCrystalsMenu(player);
            return true;
        }
        if (args.length == 1){
            String playerName = args[0];
            OfflinePlayer p = Bukkit.getOfflinePlayer(playerName);
            playerManager.GetPlayer(((p).getUniqueId())).OpenCrystalsMenu(player);
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {

        return Bukkit.getOnlinePlayers()
                .stream()
                .map(Player::getName)
                .collect(Collectors.toList());
    }
}
