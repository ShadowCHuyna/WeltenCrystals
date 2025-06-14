package com.sch.Crystals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import com.sch.WeltenCrystals;
import com.sch.Player.ConditionStats;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;


public class Crystal {
    private String id;
    private String displayName;
    private String lore;
    private Material material;
    private Map<Attribute, Double> attributes;
    private Map<PotionEffectType, Integer> effects;
    private String rang;
    // private Map<String, Object> special;

    private CrystalCondition[] crystalConditions;
    private Map<String, Integer> crystalAlchemy;
    private Material cauldron_type;

    private boolean steal = true;

    /*public void setToPlayer(Player player) {
        // Установка атрибутов
        if (attributes != null) {
            for (Map.Entry<String, Integer> entry : attributes.entrySet()) {
                try {
                    Attribute attr = Attribute.valueOf(entry.getKey());
                    player.getAttribute(attr).setBaseValue(entry.getValue());
                } catch (IllegalArgumentException | NullPointerException e) {
                    // Обработка ошибок
                }
            }
        }

        // Установка эффектов
        if (effects != null) {
            for (PotionEffectType effect : effects) {
                player.addPotionEffect(new PotionEffect(effect, 60, 1, false, false, true));
            }
        }

        // Установка специальных атрибутов
        if (special != null) {
            for (Map.Entry<String, Object> entry : special.entrySet()) {
                try {
                    SpecialAttribute sa = SpecialAttribute.valueOf(entry.getKey());
                    sa.apply(player, entry.getValue());
                } catch (IllegalArgumentException e) {
                    // Игнорировать неизвестные специальные атрибуты
                }
            }
        }
    }

    public enum SpecialAttribute {
        FLYING, FLYINGSPEED;

        public void apply(Player player, Object value) {
            switch (this) {
                case FLYING:
                    if (value instanceof Boolean) {
                        // player.setAllowFlight((Boolean) value);
                    }
                    break;
                case FLYINGSPEED:
                    if (value instanceof Integer) {
                        // player.setFlySpeed(((Integer) value) / 10.0f);
                    }
                    break;
            }
        }
    }*/

    public boolean CheckAlchemy(Map<String, Integer> items, Material cauldron_type){
        if (crystalAlchemy==null) return false;
        if(cauldron_type!=this.cauldron_type) return false;
        // Map<String, Integer> countMap_items = new HashMap<>();
        // for (ItemStack s : items) {
        //     String id = s.getItemMeta().getItemName().trim().toUpperCase();
        //     if(id.equals("")) id = s.getType().toString().toUpperCase();
        //     countMap_items.put(id, countMap_items.getOrDefault(s, 0) + 1);
        // }
        
        for (Map.Entry<String, Integer> c : crystalAlchemy.entrySet()) {
            if(c.getValue() != items.get(c.getKey())) return false;
        }

        return true;
    }

    public boolean CheckConditions(ConditionStats conditionStats){
        for (CrystalCondition condition : crystalConditions) {
            if(!condition.CheckCondition(conditionStats)) return false;
        }

        return true;
    }

    @Override
    public String toString() {
        return "Crystal{" +
            "id='" + id + "\'\n" +
            ", displayName='" + displayName + "\'\n" +
            ", lore='" + lore + "\'\n" +
            ", material='" + material + "\'\n" +
            ", attributes=" + attributes + "\'\n" +
            ", effects=" + effects + "\'\n" +
            // ", special=" + special +
            ", crystalConditions=" + crystalConditions + "\'\n" +
            ", crystalAlchemy=" + crystalAlchemy + "\'\n" +
            ", cauldron_type=" + cauldron_type + "\'\n" +
            '}';
    }


    public void Activation(Player player){
        // System.err.println("Activation");
        if (attributes != null) {
            // System.out.println("AAAAAAAAAAAAAAAAAAAAAAAAAa");
            for (Map.Entry<Attribute, Double> entry : attributes.entrySet()) {
                Attribute attr = entry.getKey();//Attribute.valueOf(entry.getKey());
                player.getAttribute(attr).setBaseValue(player.getAttribute(attr).getBaseValue() + entry.getValue());
                // System.out.println(attr);
                // System.out.println(player.getAttribute(attr).getBaseValue());
                // System.out.println("=============================");
            }
        }

        if (effects != null) {
            for (Map.Entry<PotionEffectType, Integer> effect : effects.entrySet()) {
                player.addPotionEffect(new PotionEffect(effect.getKey(), -1, effect.getValue(), false, false, true));
            }
        }
    }
    public void Deactivation(Player player){    
        if (attributes != null) {
            for (Map.Entry<Attribute, Double> entry : attributes.entrySet()) {
                Attribute attr = entry.getKey();//Attribute.valueOf(entry.getKey());
                player.getAttribute(attr).setBaseValue(player.getAttribute(attr).getBaseValue() - entry.getValue());
            }
        }

        if (effects != null) {
            for (Map.Entry<PotionEffectType, Integer> effect : effects.entrySet()) {
                player.removePotionEffect(effect.getKey());
            }
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getLore() { return lore; }
    public void setLore(String lore) { this.lore = lore; }

    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }

    public Map<Attribute, Double> getAttributes() { return attributes; }
    public void setAttributes(Map<Attribute, Double> attributes) { this.attributes = attributes; }

    public Map<PotionEffectType, Integer> getEffects() { return effects; }
    public void setEffects(Map<PotionEffectType, Integer> effects) { this.effects = effects; }

    // public void AddCondition(CrystalCondition condition){crystalConditions.add(condition);}
    public CrystalCondition[] getConditions() {return crystalConditions;}
    public void setConditions(CrystalCondition[] conditions) { crystalConditions = conditions;}

    public Map<String, Integer> getAlchemy() {return crystalAlchemy;}
    public void setAlchemy(Map<String, Integer> alchemy){crystalAlchemy=alchemy;}
    public void setCauldron_type(Material cauldron_type){this.cauldron_type=cauldron_type;}


    public void setRang(String rang){this.rang = rang;}
    public String getRang(){return rang;}

    public void setSteal(boolean steal){this.steal = steal;}
    public boolean getSteal(){return steal;}
    
    // public Map<String, Object> getSpecial() { return special; }
    // public void setSpecial(Map<String, Object> special) { this.special = special; }


    public ItemStack toItemStack(){
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        meta.setDisplayName(displayName);
        meta.setLore(Arrays.asList(lore.split("\n")));
        meta.getPersistentDataContainer().set(
            new NamespacedKey(WeltenCrystals.PickMe(), "crystal_id"), 
            PersistentDataType.STRING, 
            id);
        meta.setItemName(id);

        item.setItemMeta(meta);

        return item;
    }

}
