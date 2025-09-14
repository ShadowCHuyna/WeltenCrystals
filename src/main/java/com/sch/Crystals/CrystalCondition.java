package com.sch.Crystals;

import java.util.Map;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import com.google.gson.JsonObject;
import com.sch.Crystals.Conditions.BlockCondition;
import com.sch.Crystals.Conditions.DamageCondition;
import com.sch.Crystals.Conditions.KillCondition;
import com.sch.Crystals.Conditions.WalkCondition;
import com.sch.Player.ConditionStats;
import com.sch.Player.ConditionStats.BlockStats;

public abstract class CrystalCondition {
    protected String masterCrystalID;
    protected CrystalConditionType type;
    public CrystalConditionType GetType(){return type;}
    public boolean CheckCondition(ConditionStats conditionStats){return false;}
    public void Init(JsonObject obj){}

    public String getMasterCrystalID(){return masterCrystalID;}
    public void setMasterCrystalID(String masterCrystalID){this.masterCrystalID = masterCrystalID;}

    protected String getString(JsonObject obj, String key) {
        return obj.has(key) && obj.get(key).isJsonPrimitive() ?
               obj.getAsJsonPrimitive(key).getAsString() : null;
    }
    protected double getDouble(JsonObject obj, String key) {
        return obj.has(key) && obj.get(key).isJsonPrimitive() ?
               obj.getAsJsonPrimitive(key).getAsDouble() : null;
    }

    @Override
    public String toString(){
        return "CrystalCondition: "+type;
    }

    public enum CrystalConditionType{
        BLOCKS(BlockCondition.class),
        WALKING(WalkCondition.class),
        DAMAGE(DamageCondition.class),
        KILL(KillCondition.class);

        public final Class<? extends CrystalCondition> conditionClass;

        CrystalConditionType(Class<? extends CrystalCondition> conditionClass) {
            this.conditionClass = conditionClass;
        }
    }
}