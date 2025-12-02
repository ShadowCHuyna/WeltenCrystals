package com.sch.Crystals;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attributable;
import org.bukkit.attribute.Attribute;
import org.bukkit.inventory.ItemStack;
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

public class CrystalLoader {
    public static CrystalConfig Load() throws Exception{
        CrystalConfig crystalConfig = new CrystalConfig();
        JsonParser parser = new JsonParser();
        String jsonString = "";
        List<Crystal> crystals = new LinkedList<Crystal>();

        try {
            File file = new File(WeltenCrystals.PickMe().getDataFolder()+"/crystals.json"); 
            jsonString = new String(Files.readAllBytes(file.toPath()));
        } catch (Exception e) {
            System.out.println("Ошибка при чтении файла: " + e.getMessage());
            // throw new UnsupportedOperationException("Unimplemented method 'onCommand'");
            throw e;
        }

        JsonObject rootNode = parser.parse(jsonString).getAsJsonObject();
        // if (!rootNode.isJsonArray()) {
        //     System.out.println("JSON должен быть массивом");
        //     throw new Exception("JSON должен быть массивом");
        // }
        // rootNode.getAsJsonObject().get("crystals").getAsJsonArray()

        JsonArray crystalArray = rootNode.get("crystals").getAsJsonArray();

        for (JsonElement je : crystalArray) {
            if (je.isJsonObject()) {
                JsonObject obj = je.getAsJsonObject();

                Crystal crystal = parseCrystal(obj);
                // System.out.println(crystal);
                crystals.add(crystal);
            }
        }
        crystalConfig.crystals = crystals.toArray(new Crystal[0]);
        crystalConfig.rangs = parseRangs(rootNode);
        crystalConfig.negativeEffects = parseNegativeEffects(rootNode);

        String cmn = getString(rootNode, "crystalMenuName");
        if(cmn==null) cmn = "empty";
        crystalConfig.crystalMenuName = cmn;

        int maximumThingsInTheCauldron = getInt(rootNode, "maximumThingsInTheCauldron");
        crystalConfig.maximumThingsInTheCauldron = maximumThingsInTheCauldron;

        return crystalConfig;
    } 

    private static Map<String, Double> parseRangs(JsonObject obj){
        Map<String, Double> rangs = new HashMap<>();
        if (!obj.has("rangs") || !obj.get("rangs").isJsonObject()) return rangs;
        JsonObject rangObj = obj.getAsJsonObject("rangs");
        for (Map.Entry<String, JsonElement> entry : rangObj.entrySet()) {
            if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isNumber()) {
                rangs.put(entry.getKey(), entry.getValue().getAsDouble());
            }
        }

        return rangs;
    }

    private static Map<Double, NegativeEffect> parseNegativeEffects(JsonObject obj){
        Map<Double, NegativeEffect> negativeEffects = new HashMap<Double, NegativeEffect>();

        if (!obj.has("negativeEffects") || !obj.get("negativeEffects").isJsonObject()) return negativeEffects;
        JsonObject neeffObj = obj.getAsJsonObject("negativeEffects");
        for (Map.Entry<String, JsonElement> entry : neeffObj.entrySet()) {
            String key = entry.getKey(); 
            JsonObject effectObj = entry.getValue().getAsJsonObject();

            NegativeEffect effect = new NegativeEffect();
            effect.attributes = new HashMap<>();
            effect.effects = new HashMap<>();

            if (effectObj.has("attributes") && effectObj.get("attributes").isJsonObject()) {
                JsonObject attrObj = effectObj.getAsJsonObject("attributes");
                for (Map.Entry<String, JsonElement> attrEntry : attrObj.entrySet()) {
                    String attrName = attrEntry.getKey();
                    double value = attrEntry.getValue().getAsDouble();
                    Attribute attribute = Attribute.valueOf(attrName.toUpperCase()); 
                    effect.attributes.put(attribute, value);
                }
            }

            if (effectObj.has("effects") && effectObj.get("effects").isJsonObject()) {
                JsonObject effObj = effectObj.getAsJsonObject("effects");
                for (Map.Entry<String, JsonElement> effEntry : effObj.entrySet()) {
                    String effName = effEntry.getKey();
                    int level = effEntry.getValue().getAsInt();
                    PotionEffectType potionEffect = PotionEffectType.getByName(effName.toUpperCase()); 
                    if (potionEffect != null) {
                        effect.effects.put(potionEffect, level);
                    }
                }
            }

            negativeEffects.put(Double.parseDouble(key), effect);
        }

        return negativeEffects;
    }

    private static String getString(JsonObject obj, String key) {
        return obj.has(key) && obj.get(key).isJsonPrimitive() ?
               obj.getAsJsonPrimitive(key).getAsString() : null;
    }

    private static int getInt(JsonObject obj, String key) {
        return obj.has(key) && obj.get(key).isJsonPrimitive() ?
               obj.getAsJsonPrimitive(key).getAsInt() : null;
    }

    private static boolean getBoolean(JsonObject obj, String key){return getBoolean(obj, key, true);}
    private static boolean getBoolean(JsonObject obj, String key, boolean or) {
        return obj.has(key) && obj.get(key).isJsonPrimitive() ?
               obj.getAsJsonPrimitive(key).getAsBoolean() : or;
    }

    private static Crystal parseCrystal(JsonObject obj){
        Crystal crystal = new Crystal();
 
        // crystal.setId(getString(obj, "id"));
        // crystal.setDisplayName(getString(obj, "displayName"));
        // crystal.setLore(getString(obj, "lore"));
        // crystal.setMaterial(Material.matchMaterial(getString(obj, "material")));
        // crystal.setRang(getString(obj, "rang"));
        // crystal.setItemModel(getString(obj, "itemModel"));
        String id = getString(obj, "id");
        if (id != null) {
            crystal.setId(id.toLowerCase());
        }

        String displayName = getString(obj, "displayName");
        if (displayName != null) {
            crystal.setDisplayName(displayName);
        }

        String lore = getString(obj, "lore");
        if (lore != null) {
            crystal.setLore(lore);
        }

        String materialStr = getString(obj, "material");
        if (materialStr != null) {
            Material material = Material.matchMaterial(materialStr);
            if (material != null) {
                crystal.setMaterial(material);
            }
        }else{crystal.setMaterial(Material.EMERALD);}

        String rang = getString(obj, "rang");
        if (rang != null) {
            crystal.setRang(rang);
        }


        String itemModel = getString(obj, "itemModel");
        if (itemModel != null) {
            crystal.setItemModel(itemModel);
        }

        crystal.setSteal(getBoolean(obj, "steal"));
        crystal.setPyramid(getBoolean(obj, "pyramid", false));


        if (obj.has("attributes") && obj.get("attributes").isJsonObject()) {
            JsonObject attrObj = obj.getAsJsonObject("attributes");
            Map<Attribute, Double> attributes = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : attrObj.entrySet()) {
                if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isNumber()) {
                    attributes.put(Attribute.valueOf(entry.getKey()), entry.getValue().getAsDouble());
                }
            }
            crystal.setAttributes(attributes);
        }

        if (obj.has("effects") && obj.get("effects").isJsonObject()) {
            JsonObject effectsObj = obj.getAsJsonObject("effects");
            Map<PotionEffectType, Integer> effects = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : effectsObj.entrySet()) {
                if (entry.getValue().isJsonPrimitive()) {
                    JsonPrimitive prim = entry.getValue().getAsJsonPrimitive();
                    if (prim.isNumber()) {
                        effects.put(PotionEffectType.getByName(entry.getKey()), prim.getAsInt());
                    }
                }
            }
            crystal.setEffects(effects);
        }


        if (obj.has("reception") && obj.get("reception").isJsonObject()){
            JsonObject receptionObj = obj.getAsJsonObject("reception");
            // System.out.println(receptionObj);
            // System.out.println(getString(receptionObj, "type"));
            if (getString(receptionObj, "type").equals("mutation")) {
                String masterCrystalID = getString(receptionObj, "masterCrystal");
                JsonArray conditionsObj = receptionObj.getAsJsonArray("conditions");
                CrystalCondition[] conditions = new CrystalCondition[conditionsObj.size()];
                for (int i = 0; i < conditions.length; i++) {
                    JsonObject conditionJson = conditionsObj.get(i).getAsJsonObject();
                    try {
                        CrystalConditionType type = CrystalConditionType.valueOf(getString(conditionJson, "type").toUpperCase());
                        CrystalCondition condition = type.conditionClass.getDeclaredConstructor().newInstance();
                        condition.setMasterCrystalID(masterCrystalID);
                        condition.Init(conditionJson);

                        conditions[i] = condition;
                    } catch (InstantiationException | IllegalAccessException | IllegalArgumentException
                            | InvocationTargetException | NoSuchMethodException | SecurityException e) {
                        e.printStackTrace();
                    }
                }
                crystal.setConditions(conditions);
            }else if(getString(receptionObj, "type").equals("alchemy")){
                String boilerType = getString(receptionObj, "typeOfBoiler");
                Material cauldronType=null;// = Material.valueOf(boilerType.toUpperCase());
                if(boilerType.toUpperCase().equals("LAVA")) cauldronType = Material.LAVA_CAULDRON; 
                if(boilerType.toUpperCase().equals("SNOW")) cauldronType = Material.POWDER_SNOW_CAULDRON; 
                if (cauldronType == null) cauldronType = Material.WATER_CAULDRON; 
                
                crystal.setCauldron_type(cauldronType);

                if (receptionObj.has("ingredients") && receptionObj.get("ingredients").isJsonObject()) {
                    JsonObject ingredientsObj = receptionObj.getAsJsonObject("ingredients");
                    Map<String, Integer> ingredients = new HashMap<>();
                    for (Map.Entry<String, JsonElement> entry : ingredientsObj.entrySet()) {
                        ingredients.put(entry.getKey().toUpperCase(), entry.getValue().getAsInt());
                    }
                    crystal.setAlchemy(ingredients);
                }
            }
        }


        if (obj.has("onClickEffects") && obj.get("onClickEffects").isJsonObject()){
            JsonObject onClickEffectsObj = obj.getAsJsonObject("onClickEffects");

            if (onClickEffectsObj.has("RClick") && onClickEffectsObj.get("RClick").isJsonArray()) {
                JsonArray rClickArray = onClickEffectsObj.getAsJsonArray("RClick");
                ClickEffect[] rEffects = new ClickEffect[rClickArray.size()];
                
                for (int i = 0; i < rClickArray.size(); i++) {
                    JsonObject effectObj = rClickArray.get(i).getAsJsonObject();
                    String effectName = effectObj.keySet().iterator().next(); // например "HASTE"
                    int amplifier = effectObj.get(effectName).getAsInt();
                    int duration = effectObj.get("time").getAsInt();

                    PotionEffectType effectType = PotionEffectType.getByName(effectName);
                    if (effectType != null) {
                        rEffects[i] = new ClickEffect();
                        rEffects[i].effect = effectType;
                        rEffects[i].amplifier = amplifier;
                        rEffects[i].duration = duration;
                    }
                }

                crystal.setOnRClickEffects(rEffects);
            }


            if (onClickEffectsObj.has("LClick") && onClickEffectsObj.get("LClick").isJsonArray()) {
                JsonArray lClickArray = onClickEffectsObj.getAsJsonArray("LClick");
                ClickEffect[] lEffects = new ClickEffect[lClickArray.size()];
                
                for (int i = 0; i < lClickArray.size(); i++) {
                    JsonObject effectObj = lClickArray.get(i).getAsJsonObject();
                    String effectName = effectObj.keySet().iterator().next(); // например "HASTE"
                    int amplifier = effectObj.get(effectName).getAsInt();
                    int duration = effectObj.get("time").getAsInt();

                    PotionEffectType effectType = PotionEffectType.getByName(effectName);
                    if (effectType != null) {
                        lEffects[i] = new ClickEffect();
                        lEffects[i].effect = effectType;
                        lEffects[i].amplifier = amplifier;
                        lEffects[i].duration = duration;
                    }
                }

                crystal.setOnLClickEffects(lEffects);
            }


        }

        if (obj.has("onActivationCmds") && obj.get("onActivationCmds").isJsonArray()){
            JsonArray onActivationCmdsArr = obj.getAsJsonArray("onActivationCmds");
            LinkedList<String> cmdsll = new LinkedList<>();
            for (JsonElement jsonElement : onActivationCmdsArr) {
                cmdsll.add(jsonElement.getAsString());
            }
            String[] cmds = cmdsll.toArray(new String[0]);
            crystal.setCmds(cmds);
        }
        return crystal;
    }


}

