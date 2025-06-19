package com.sch.Commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import com.sch.Crystals.Crystal;
import com.sch.Crystals.CrystalManager;

public class GiveCrystal implements CommandExecutor{
    CrystalManager crystalManager = CrystalManager.PickMe();

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cТолько игрок может взять кристал.");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage("§cИспользование: /givecrystal <crystal_id>");
            return true;
        }

        // System.out.println(args);
        Crystal crystal = crystalManager.GetCrystalByID(args[0]);
        if(crystal==null){
            sender.sendMessage("§c<crystal_id> дебильный");
            return false;
        }
        Player player = (Player)sender;
        player.getInventory().addItem(crystal.toItemStack());
        return true;
    }

}
