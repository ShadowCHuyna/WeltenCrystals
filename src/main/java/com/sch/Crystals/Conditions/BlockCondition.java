package com.sch.Crystals.Conditions;

import org.bukkit.Material;

import com.google.gson.JsonObject;
import com.sch.Crystals.CrystalCondition;
import com.sch.Player.ConditionStats;
import com.sch.Player.ConditionStats.BlockStats;

public class BlockCondition extends CrystalCondition {
    private Material material;
    private BlockConditionActions action;
    private int count;

    public BlockCondition(){}

    @Override
    public boolean CheckCondition(ConditionStats conditionStats) {
        BlockStats stats = conditionStats.BlockStats.get(material);
        if(stats == null) return false;
        switch (action) {
            case CLICK:
                return stats.click >= count;
            case DESTROY:
                return stats.destroy >= count;
            case PLACEMENT:
                return stats.placement >= count;
            default:
                return false;
        }
    }

    @Override
    public void Init(JsonObject obj) {
        this.type = CrystalConditionType.valueOf(getString(obj, "type").toUpperCase());
        this.material = Material.valueOf(getString(obj, "material").toUpperCase());
        this.action = BlockConditionActions.valueOf(getString(obj, "action").toUpperCase());
        this.count = (int)getDouble(obj, "count");
    }

    public enum BlockConditionActions{
        CLICK,
        DESTROY,
        PLACEMENT
    }
}
