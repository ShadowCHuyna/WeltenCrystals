package com.sch.Crystals;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.potion.PotionEffectType;

public class CrystalConfig {
    public Map<String, Double> rangs = new HashMap<>();
    public Map<Double, NegativeEffect> negativeEffects = new HashMap<>();
    public Crystal[] crystals = new Crystal[0];
    public String crystalMenuName = "menu";
    public int maximumThingsInTheCauldron = 1;
    
    public CrystalConfig(){}
}

class NegativeEffect {
    public Map<Attribute, Double> attributes;
    public Map<PotionEffectType, Integer> effects;
    public Map<Attribute, AttributeModifier> modifiers;
}