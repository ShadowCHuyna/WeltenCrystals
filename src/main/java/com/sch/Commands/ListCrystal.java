package com.sch.Commands;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import com.sch.Crystals.Crystal;
import com.sch.Crystals.CrystalManager;

// import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.ClickEvent.Action;

public class ListCrystal implements CommandExecutor {

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command arg1, @NotNull String arg2,
            @NotNull String @NotNull [] arg3) {
                Player player = (Player)sender;

                Crystal[] crystals = CrystalManager.PickMe().GetCrystals();
                for (Crystal crystal : crystals) {
                    // player.sendMessage(crystal.toString());
                    // TextComponent message = new TextComponent(crystal.toString());
                    // message.setClickEvent(new ClickEvent(Action.RUN_COMMAND, "givecrystal"));

                    TextComponent message = (TextComponent)TextComponent.fromLegacy(crystal.getDisplayName());//Component.text(crystal.getDisplayName()); //new TextComponent(crystal.getDisplayName());
                    
                    message.setClickEvent(new ClickEvent(Action.RUN_COMMAND, "/givecrystal "+crystal.getId()));
                    player.sendMessage(message);
                }

                return true;
    }

}
