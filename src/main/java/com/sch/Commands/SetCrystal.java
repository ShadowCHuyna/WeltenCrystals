package com.sch.Commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import com.sch.Crystals.Crystal;
import com.sch.Crystals.CrystalManager;
import com.sch.Player.PlayerData;
import com.sch.Player.PlayerManager;

public class SetCrystal implements CommandExecutor{

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if (args.length != 3) {
            sender.sendMessage("§cИспользование: /setcrystal <nick> <crystal_id> <pos>");
            return false;
        }
        Player player = Bukkit.getPlayer(args[0]);
        if(player == null) {
            sender.sendMessage("§cчто за перец???");
            return false;    
        }

        Crystal crystal = CrystalManager.PickMe().GetCrystalByID(args[1]);
        if(crystal==null){
            sender.sendMessage("§c<crystal_id> дебильный");
            return false;
        }

        int pos = Integer.parseInt(args[2]);

        PlayerData pd = PlayerManager.PickMe().GetPlayer(player.getUniqueId());
        pd.SetCrystal(crystal, pos);
        sender.sendMessage("опа разгон");

        return true;
    }

}
