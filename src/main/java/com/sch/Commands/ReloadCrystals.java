package com.sch.Commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import com.sch.Crystals.CrystalManager;

public class ReloadCrystals implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
            @NotNull String @NotNull [] args) {
                CrystalManager.PickMe().Reload();
                Player player = (Player)sender;
                player.sendMessage("кристалы перезагружены.");
                return true;
    }

}
