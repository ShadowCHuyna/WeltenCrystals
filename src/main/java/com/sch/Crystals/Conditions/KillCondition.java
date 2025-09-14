package com.sch.Crystals.Conditions;

import org.bukkit.entity.EntityType;

import com.google.gson.JsonObject;
import com.sch.Crystals.CrystalCondition;
import com.sch.Player.ConditionStats;

public class KillCondition extends CrystalCondition {
    EntityType entity = null;
    int count;

    @Override
    public boolean CheckCondition(ConditionStats conditionStats) {
        if(entity==null)return conditionStats.kills >= count;
        return conditionStats.KillStats.getOrDefault(entity, 0) >= count;
    }

    @Override
    public void Init(JsonObject obj) {
        this.type = CrystalConditionType.valueOf(getString(obj, "type").toUpperCase());
        if(getString(obj, "entity")!=null)
            this.entity = EntityType.valueOf(getString(obj, "entity").toUpperCase());
        this.count = (int)getDouble(obj, "count");
    }
}
