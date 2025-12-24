package com.sch.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;

public class PlayerManager {
    private static PlayerManager self;

    private Map<UUID, PlayerData> players = new HashMap<UUID,PlayerData>();

    private PlayerManager(){}

    public static PlayerManager PickMe() {
        if(PlayerManager.self == null) PlayerManager.self = new PlayerManager();
        return PlayerManager.self;
    }

    public PlayerData GetPlayer(UUID uuid){
        return players.get(uuid);
    }
    public void PutMe(UUID uuid, Player player){
        PlayerData pd = new PlayerData(player);
        players.put(uuid, pd);
    }

    public void Unload(UUID uuid){
        players.remove(uuid);
    }

    public Collection<PlayerData> GetPlayers(){
        return players.values();
    }
}
