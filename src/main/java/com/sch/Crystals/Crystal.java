package com.sch.Crystals;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import com.sch.WeltenCrystals;
import com.sch.Player.ConditionStats;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;

class ClickEffect {
    public PotionEffectType effect;
    public int amplifier;
    public int duration;
    
}

public class Crystal {
    private String id;
    private String displayName = "";
    private String lore = "";
    private Material material;
    private Map<Attribute, Double> attributes;
    private Map<Attribute, AttributeModifier> modifiers = new HashMap<>();
    private Map<PotionEffectType, Integer> effects;

    private ClickEffect[] onRClickEffects = new ClickEffect[0];
    private ClickEffect[] onLClickEffects = new ClickEffect[0];

    private String rang;
    // private Map<String, Object> special;

    private CrystalCondition[] crystalConditions;
    private Map<String, Integer> crystalAlchemy;
    private Material cauldron_type;

    private boolean steal = true;
    private String itemModel = null;

    private String[] cmds = new String[0];
    private boolean pyramid = false;

    public boolean CheckItem(ItemStack item){
        String id = item.getItemMeta().getItemName().trim().toUpperCase();
        if(id.equals("")) id = item.getType().toString().toUpperCase();

        return crystalAlchemy.containsKey(id);
    }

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
            ", cmds=" + cmds + "\'\n" +
            ", RClick=" + onRClickEffects + "\'\n" +
            ", LClick=" + onLClickEffects + "\'\n" +
            // ", special=" + special +
            ", crystalConditions=" + crystalConditions + "\'\n" +
            ", crystalAlchemy=" + crystalAlchemy + "\'\n" +
            ", cauldron_type=" + cauldron_type + "\'\n" +
            '}';
    }

    public void ClickActivation(boolean isLeft, LivingEntity entity){
        if(isLeft){
            for (ClickEffect effect : onLClickEffects) {
                entity.addPotionEffect(new PotionEffect(effect.effect, effect.duration, effect.amplifier, false, false, true));
            }
        }else{
            for (ClickEffect effect : onRClickEffects) {
                entity.addPotionEffect(new PotionEffect(effect.effect, effect.duration, effect.amplifier, false, false, true));
            }
        }
    }

    public void CmdActivation(Player player){
        try {
            if(cmds.length!=0){
                for (String cmd : cmds) {
                    Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd.replace("{nick}", player.getName()));
                }
            }
        } catch (Exception e) {
            // TODO: handle exception
        }
    }

    public void Activation(Player player){
        // System.err.println(id + ": Activation");
        

        try {
            if (attributes != null) {
                for (Map.Entry<Attribute, Double> entry : attributes.entrySet()) {
                    Attribute attr = entry.getKey();
                    AttributeModifier m = modifiers.get(entry.getKey());
                    player.getAttribute(attr).addModifier(m);
                }
            }
        } catch (Exception e) {
            // TODO: handle exception
        }

        try {
            if (effects != null) {
                for (Map.Entry<PotionEffectType, Integer> effect : effects.entrySet()) {
                    boolean e = player.addPotionEffect(new PotionEffect(effect.getKey(), -1, effect.getValue(), false, false, true));
                   
                }
            }
        } catch (Exception e) {
            // TODO: handle exception
        }
    }
    public void Deactivation(Player player){    
        // System.err.println(id + ": Deactivation");
        if (attributes != null) {
            for (Map.Entry<Attribute, Double> entry : attributes.entrySet()) {
                Attribute attr = entry.getKey();//Attribute.valueOf(entry.getKey());
                // player.getAttribute(attr).setBaseValue(player.getAttribute(attr).getBaseValue() - entry.getValue());
                // player.getAttribute(attr).addModifier(new AttributeModifier(entry.getKey().name(), -entry.getValue(), Operation.ADD_NUMBER));
                AttributeModifier m = modifiers.get(entry.getKey());
                player.getAttribute(attr).removeModifier(m.getUniqueId());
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
    public void setAttributes(Map<Attribute, Double> attributes) { 
        this.attributes = attributes; 
        modifiers = new HashMap<>();
        for (Map.Entry<Attribute, Double> entry : attributes.entrySet()) {
            modifiers.put(entry.getKey(), 
            // new AttributeModifier(UUID.randomUUID(), entry.getValue(), Operation.ADD_NUMBER)
            // new UUID(0, 0)
            
            new AttributeModifier(UUID.nameUUIDFromBytes((id+entry.getKey().toString()).getBytes(StandardCharsets.UTF_8)), entry.getKey().name(), entry.getValue(), Operation.ADD_NUMBER)
            );
        }
    }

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

    public String getItemModel(){return itemModel;}
    public void setItemModel(String itemModel){this.itemModel=itemModel;}

    public void setOnLClickEffects(ClickEffect[] cEffects){onLClickEffects=cEffects;}
    public void setOnRClickEffects(ClickEffect[] cEffects){onRClickEffects=cEffects;}

    public void setCmds(String[] cmds){this.cmds=cmds;}
    public void setPyramid(boolean pyramid){this.pyramid=pyramid;}
    public boolean getPyramid(){return this.pyramid;}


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

        if(itemModel!=null){
            String[] im = itemModel.split(":");
            meta.setItemModel(new NamespacedKey(im[0], im[1]));
        }

        // val meta = itemStack.itemMeta
        // meta?.itemModel = NamespacedKey("w3s", "race/kodama/kodama_ball")


        item.setItemMeta(meta);

        return item;
    }

}
