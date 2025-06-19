package com.sch.Crystals;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.checkerframework.checker.units.qual.K;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.sch.WeltenCrystals;
import com.sch.Crystals.CrystalCondition.CrystalConditionType;
import com.sch.DB.DB;
import com.sch.Player.ConditionStats;

public class CrystalManager {
    private Crystal[] crystals;
    private Map<String, Crystal> crystals_map = new HashMap<>();
    private Map<String, LinkedList<Crystal>> crystals_bymaster_map = new HashMap<>();
    // private Map<Location, LinkedList<ItemStack>> cauldrons = new HashMap<>();
    private Map<Location, Map<String, Integer>> cauldrons = new HashMap<>();

    public Map<String, Double> rangs = new HashMap<>();
    public Map<Double, NegativeEffect> negativeEffects = new HashMap<>();

    private Crystal[] crystals_alchemy;
    private String crystalMenuName = "empty";

    private static CrystalManager self;
    private CrystalManager(){
        Reload();
    }
    public static CrystalManager PickMe(){
        if(CrystalManager.self==null){CrystalManager.self=new CrystalManager();
            DB.PickMe().initCrystals(CrystalManager.self.crystals);}
        return CrystalManager.self;
    }

    public void Reload(){
        CrystalConfig crystalConfig;
        try {
            crystalConfig = CrystalLoader.Load();
            // crystals = CrystalLoader.Load().crystals;
        } catch (Exception e) {
            e.printStackTrace();
            // crystals = new Crystal[0];
            crystalConfig = new CrystalConfig();
        }
        crystalMenuName = crystalConfig.crystalMenuName;
        crystals = crystalConfig.crystals;
        rangs = crystalConfig.rangs;
        negativeEffects = crystalConfig.negativeEffects;
        for (Map.Entry<Double, NegativeEffect> neEffect : negativeEffects.entrySet()) {
            neEffect.getValue().modifiers = new HashMap<>();
            for (Map.Entry<Attribute, Double> attr : neEffect.getValue().attributes.entrySet()) {
                neEffect.getValue().modifiers.put(attr.getKey(), new AttributeModifier(
                    UUID.nameUUIDFromBytes(("negativeEffect_POTATOM"+attr.getKey().toString()).getBytes(StandardCharsets.UTF_8)), 
                    attr.getKey().name(), attr.getValue(), Operation.ADD_NUMBER));
            }
        }

        System.out.println("\u001B[36m=============Load Crystals=============\u001B[0m");
        LinkedList<Crystal> ac = new LinkedList<>();
        for (Crystal crystal : crystals){ 
            crystals_map.put(crystal.getId(), crystal);
            System.out.println(crystal);
            if(crystal.getConditions()!=null){
                LinkedList<Crystal> ll = crystals_bymaster_map.get(crystal.getConditions()[0].getMasterCrystalID());
                if(ll==null)ll = new LinkedList<>();
                ll.add(crystal);
                crystals_bymaster_map.put(crystal.getConditions()[0].getMasterCrystalID(), ll);
                // crystals_bymaster_map.put(crystal.getConditions()[0].getMasterCrystalID(), crystal);
            }
            else if(crystal.getAlchemy()!=null)
                ac.add(crystal);
        }
        if(ac.size()!=0){
            crystals_alchemy = new Crystal[ac.size()];
            for (int i = 0; i < ac.size(); i++) {
                crystals_alchemy[i] = ac.get(i);
            }
        }
        System.out.println("\u001B[36m=============Load Crystals=============\u001B[0m");
    }

    public Double CountRangs(Crystal[] crystals){
        double count = 0.0;
        for (Crystal crystal : crystals) {
            count+=rangs.getOrDefault(crystal.getRang(), 0.0);
        }
        return count;
    }

    public void ActivationNegativeEffects(Player player, double nc){
        for (Map.Entry<Double, NegativeEffect> neEffect : negativeEffects.entrySet()) {
            if(nc<neEffect.getKey()) continue;
            for (Map.Entry<Attribute, Double> entry : neEffect.getValue().attributes.entrySet()) {
                Attribute attr = entry.getKey();
                // player.getAttribute(attr).setBaseValue(player.getAttribute(attr).getBaseValue() + entry.getValue());
                // player.getAttribute(attr).addModifier(new AttributeModifier(entry.getKey().name(), entry.getValue(), Operation.ADD_NUMBER));
                player.getAttribute(attr).addModifier(neEffect.getValue().modifiers.get(entry.getKey()));
            }

            for (Map.Entry<PotionEffectType, Integer> effect : neEffect.getValue().effects.entrySet()) {
                player.addPotionEffect(new PotionEffect(effect.getKey(), -1, effect.getValue(), false, false, true));
            }
        }
    }

    public void DeactivationNegativeEffects(Player player, double nc){
        for (Map.Entry<Double, NegativeEffect> neEffect : negativeEffects.entrySet()) {
            if(nc<neEffect.getKey()) continue;
            for (Map.Entry<Attribute, Double> entry : neEffect.getValue().attributes.entrySet()) {
                Attribute attr = entry.getKey();
                // player.getAttribute(attr).setBaseValue(player.getAttribute(attr).getBaseValue() - entry.getValue());
                // player.getAttribute(attr).addModifier(new AttributeModifier(entry.getKey().name(), -entry.getValue(), Operation.ADD_NUMBER));
                player.getAttribute(attr).removeModifier(neEffect.getValue().modifiers.get(entry.getKey()).getUniqueId());
            }

            for (Map.Entry<PotionEffectType, Integer> effect : neEffect.getValue().effects.entrySet()) {
                player.removePotionEffect(effect.getKey());
            }
        }
    }

    public void AddToCauldron(Location loc, ItemStack item){
        // LinkedList<ItemStack> ll = cauldrons.getOrDefault(loc, null);
        // if(ll==null) {
        //     ll = new LinkedList<ItemStack>();
        //     cauldrons.put(loc, ll);
        // }
        // ll.add(item);

        Map<String, Integer> ll = cauldrons.getOrDefault(loc, null);
        if(ll==null){
            ll = new HashMap<>();
            cauldrons.put(loc, ll);
        }
        String id = item.getItemMeta().getItemName().trim().toUpperCase();
        if(id.equals("")) id = item.getType().toString().toUpperCase();
        ll.put(id, ll.getOrDefault(id, 0)+1);

        // for (Map.Entry<String, Integer> i : ll.entrySet()) {
        //     System.out.println(i.getKey()+" : "+i.getValue());
        // }
        // System.out.println("===========================");
    }
    
    public Crystal GiveByAlchemy(Location location, Material cauldron_type){
        if(crystals_alchemy==null)return null;
        // LinkedList<ItemStack> items = cauldrons.get(location);
        Map<String, Integer> items = cauldrons.get(location);
        if(items==null) return null;
        for (Crystal crystal : crystals_alchemy) {
            if(crystal.CheckAlchemy(items, cauldron_type)) {
                cauldrons.remove(location);
                return crystal;
            }
        }
        return null;
    }
    public void ClearCauldron(Location location){
        cauldrons.put(location, null);
    }

    public Crystal GetCrystalByID(String id){
        return crystals_map.get(id.toLowerCase());
    }

    public LinkedList<Crystal> GetCrystalByMaster(String id){
        return crystals_bymaster_map.get(id);
    }

    public Crystal GiveByCondition(ConditionStats conditionStats, String masterCrystalID){
        // Crystal crystal = crystals_bymaster_map.get(masterCrystalID); 
        LinkedList<Crystal> crystals = crystals_bymaster_map.get(masterCrystalID);
        if(crystals == null) return null;
        for (Crystal crystal : crystals) {
            if(crystal.CheckConditions(conditionStats)) return crystal;
        }
        return null;
    }

    public Map<String, Integer> GetCrystalsInCauldron(Location location){
        return cauldrons.get(location);
    }
    
    public Crystal[] GetCrystals(){return crystals;}
    public String GetCrystalMenuName(){return crystalMenuName;}
}

