package com.sch.Crystals.Conditions;

import org.bukkit.Material;

import com.google.gson.JsonObject;
import com.sch.Crystals.CrystalCondition;
import com.sch.Player.ConditionStats;

public class WalkCondition extends CrystalCondition {
    private Material material = null;
    private double distance;

    public WalkCondition(){}

    @Override
    public boolean CheckCondition(ConditionStats conditionStats) {
        double stats = conditionStats.WalkingStats.getOrDefault(material, 0.0);
        if(material != null) return stats >= distance;
        else return conditionStats.Distation >= distance;
    }

    @Override
    public void Init(JsonObject obj) {
        this.type = CrystalConditionType.valueOf(getString(obj, "type").toUpperCase());
        if(getString(obj, "material")!=null)
            this.material = Material.valueOf(getString(obj, "material").toUpperCase());
        this.distance = getDouble(obj, "distance");
    }
}

