package com.sch.Crystals.Conditions;

import org.bukkit.entity.EntityType;

import com.google.gson.JsonObject;
import com.sch.Crystals.CrystalCondition;
import com.sch.Crystals.CrystalCondition.CrystalConditionType;
import com.sch.Player.ConditionStats;

public class DamageCondition extends CrystalCondition {
    DamageConditionDirection direction;
    EntityType entity = null;
    int damage;

    @Override
    public boolean CheckCondition(ConditionStats conditionStats) {
        
        switch (direction) {
            case p2e:
            case player2entity:
                if(entity==null) return conditionStats.Damage_p2e >= damage;
                if(conditionStats.DamageStats.get(entity)==null) return false;
                return conditionStats.DamageStats.get(entity).p2e >= damage;
                
            case e2p:
            case entity2player:
                if(entity==null) return conditionStats.Damage_e2p >= damage;
                if(conditionStats.DamageStats.get(entity)==null) return false;
                return conditionStats.DamageStats.get(entity).e2p >= damage;
            default:
                return false;
        } 
    }

    @Override
    public void Init(JsonObject obj) {
        this.type = CrystalConditionType.valueOf(getString(obj, "type").toUpperCase());
        this.direction = DamageConditionDirection.valueOf(getString(obj, "direction"));
        if(getString(obj, "entity")!=null)
            this.entity = EntityType.valueOf(getString(obj, "entity").toUpperCase());
        this.damage = (int)getDouble(obj, "damage");
    }

    public enum DamageConditionDirection{
        p2e, player2entity,
        e2p, entity2player
    }
}
