package com.sch.Commands;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import com.sch.Player.PlayerData;
import com.sch.Player.PlayerManager;

public class Clear implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command arg1, @NotNull String arg2,
            @NotNull String @NotNull [] args) {

                if (args.length != 1) {
                    sender.sendMessage("§cкакойто кал с параметрами /clearcrystals <nick>");
                    return false;
                }
                String nick = args[0];
                Player player = Bukkit.getPlayer(nick);
                if(player == null) {
                    sender.sendMessage("§cчто за перец???");
                    return false;    
                }
                PlayerData pd = PlayerManager.PickMe().GetPlayer(player.getUniqueId());
                pd.ClearCrystals();
                sender.sendMessage("чулан чист у "+nick);

                return true;
    }

}
