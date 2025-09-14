package com.sch.Player;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;


public class ConditionStats {
    public Map<Material, BlockStats> BlockStats = new HashMap<>();
    public Map<Material, Double> WalkingStats = new HashMap<>();
    public double Distation = 0;
    public Map<EntityType, DamageStats> DamageStats = new HashMap<>();
    public double Damage_e2p = 0;
    public double Damage_p2e = 0;

    public Map<EntityType, Integer> KillStats = new HashMap<>();
    public int kills = 0;

    public ConditionStats(){
        Reset();
    }

    public void Reset(){
        for (Material k : Material.values()) {
            BlockStats.put(k, new BlockStats());
            WalkingStats.put(k, 0.0);
        }
        for (EntityType k : EntityType.values()) {
            DamageStats.put(k, new DamageStats());
            KillStats.put(k, 0);
        }
        Damage_e2p = 0;
        Damage_p2e = 0;
        Distation = 0;
        kills = 0;
    }


    public class BlockStats {
        public int placement = 0;
        public int destroy = 0;
        public int click = 0;
    }
    
    public class DamageStats {
        public double e2p = 0;
        public double p2e = 0;    
    }
}
