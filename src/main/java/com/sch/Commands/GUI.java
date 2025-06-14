package com.sch.Commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.jetbrains.annotations.NotNull;

import com.sch.Player.PlayerManager;

public class GUI implements CommandExecutor {

    private PlayerManager playerManager = PlayerManager.PickMe();
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
            @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player)) return false;
        playerManager.GetPlayer((((Player)sender).getUniqueId())).OpenCrystalsMenu();
        return true;
    }
}
