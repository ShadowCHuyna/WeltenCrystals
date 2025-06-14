package com.sch.Player;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.potion.PotionEffect;

import com.sch.WeltenCrystals;
import com.sch.Crystals.Crystal;
import com.sch.Crystals.CrystalManager;
import com.sch.DB.DB;
import com.sch.DB.GetCrystalsC;
import com.sch.Player.ConditionStats.BlockStats;
import com.sch.Player.ConditionStats.DamageStats;
import com.sch.Player.EventState.States;


public class PlayerData extends EventHandlerUtil {
    Player player;
    ConditionStats conditionStats = new ConditionStats();
    boolean record = false;
    CrystalManager crystalManager = CrystalManager.PickMe();
    DB db = DB.PickMe();
    Inventory virtualChest;
    boolean menuOpen = false;
    GetCrystalsC[] activeCrystals = new GetCrystalsC[0];
    double negativePoints = 0;

    public PlayerData(Player player){
        this.player = player;

{
        addEventHandler(()->{
            if(!record)return false;
            return state.CLICK && CheckCristalInHand() && state.event(States.CLICK) instanceof PlayerInteractEvent && ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock()!=null;
        }, ()->{
            PlayerInteractEvent e = (PlayerInteractEvent)state.event(States.CLICK);
            BlockStats bs = conditionStats.BlockStats.get(e.getClickedBlock().getType());
            bs.click++;
            giveCrystalByCondition();
        });

        addEventHandler(()->{
            if(!record)return false;
            return state.BLOCKBREAK && CheckCristalInHand();
        }, ()->{
            BlockBreakEvent e = (BlockBreakEvent)state.event(States.BLOCKBREAK);
            BlockStats bs = conditionStats.BlockStats.get(e.getBlock().getType());
            bs.destroy++;
            giveCrystalByCondition();
        });

        addEventHandler(()->{
            if(!record)return false;
            return state.BLOCKPLACE && CheckCristalInHand();
        }, ()->{
            BlockPlaceEvent e = (BlockPlaceEvent)state.event(States.BLOCKPLACE);
            BlockStats bs = conditionStats.BlockStats.get(e.getBlock().getType());
            bs.placement++;
            giveCrystalByCondition();
        });


        addEventHandler(()->{
            if(!record)return false;
            return state.WALK && CheckCristalInHand();
        }, ()->{
            PlayerMoveEvent e = (PlayerMoveEvent)state.event(States.WALK);
            double l = e.getTo().clone().subtract(e.getFrom()).length();
            Material m = e.getTo().clone().subtract(0, 1, 0).getBlock().getType();
            conditionStats.WalkingStats.put(m, conditionStats.WalkingStats.get(m)+l);
            conditionStats.Distation+=l;
            giveCrystalByCondition();
        });

        addEventHandler(()->{
            if(!record)return false;
            return state.DAMAGE && CheckCristalInHand();
        }, ()->{
            EntityDamageByEntityEvent e = (EntityDamageByEntityEvent)state.event(States.DAMAGE);
            DamageStats ds = conditionStats.DamageStats.get(e.getDamager().getType());
            ds.e2p+=e.getDamage();
            conditionStats.Damage_e2p+=e.getDamage();
            giveCrystalByCondition();
        });

        addEventHandler(()->{
            if(!record)return false;
            return state.HIT && CheckCristalInHand();
        }, ()->{
            EntityDamageByEntityEvent e = (EntityDamageByEntityEvent)state.event(States.HIT);
            DamageStats ds = conditionStats.DamageStats.get(e.getEntity().getType());
            ds.e2p+=e.getDamage();
            conditionStats.Damage_p2e+=e.getDamage();
            giveCrystalByCondition();
        });


        addEventHandler(()->{
            return state.InventoryClick && ((InventoryClickEvent)state.event(States.InventoryClick)).getRawSlot()==45;
        }, ()->{
            InventoryClickEvent event = (InventoryClickEvent)state.event(States.InventoryClick);
            if(event.getCursor().getItemMeta()!=null && crystalManager.GetCrystalByMaster(event.getCursor().getItemMeta().getItemName()) != null){
                StartRecord();
            }else{
                StopRecord();
            }
        });
}

        // CAULDRONs
{
        addEventHandler(()->{
            return state.CLICK 
            && ((PlayerInteractEvent)state.event(States.CLICK)).getAction() == org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK
            && (
                ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.LAVA_CAULDRON
            || ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.WATER_CAULDRON
            )
            && (inOffHand().getItemMeta()!= null
            || player.getInventory().getItemInMainHand().getItemMeta() !=null);
        }, ()->{
            PlayerInteractEvent e = (PlayerInteractEvent)state.event(States.CLICK);
            // player.getWorld().spawnParticle(Particle.COMPOSTER, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
            if(e.getClickedBlock().getType() == Material.LAVA_CAULDRON)
            player.getWorld().spawnParticle(Particle.LAVA, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
            else
            player.getWorld().spawnParticle(Particle.RAIN, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
            
            if(player.getInventory().getItemInMainHand().getItemMeta() !=null && e.getHand() == EquipmentSlot.HAND){
                crystalManager.AddToCauldron(e.getClickedBlock().getLocation(), player.getInventory().getItemInMainHand());
                player.getInventory().getItemInMainHand().subtract();
                // System.out.println(player.getInventory().getItemInMainHand());
            }else if(inOffHand().getItemMeta()!=null && e.getHand() == EquipmentSlot.OFF_HAND){
                crystalManager.AddToCauldron(e.getClickedBlock().getLocation(), inOffHand());
                inOffHand().subtract();
                // System.out.println(inOffHand());
            }
            giveCrystalByAlchemy(e.getClickedBlock().getLocation(), e.getClickedBlock().getType());
        });

        addEventHandler(()->{
            return state.CLICK
            && ((PlayerInteractEvent)state.event(States.CLICK)).getAction() == org.bukkit.event.block.Action.LEFT_CLICK_BLOCK
            && (
                ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.LAVA_CAULDRON
            || ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.WATER_CAULDRON
            || ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.CAULDRON
            )
            && inOffHand().getItemMeta()== null
            && player.getInventory().getItemInMainHand().getItemMeta() ==null;
        }, ()->{
            PlayerInteractEvent e = (PlayerInteractEvent)state.event(States.CLICK);
            crystalManager.ClearCauldron(e.getClickedBlock().getLocation());
            
            if(e.getClickedBlock().getType() == Material.LAVA_CAULDRON)
                player.getWorld().spawnParticle(Particle.LAVA, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
            else if(e.getClickedBlock().getType() == Material.WATER_CAULDRON)
                player.getWorld().spawnParticle(Particle.RAIN, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
        
        });
}


        // menu
        addEventHandler(()->{
            return menuOpen && state.InventoryClick;
        }, ()->{
            InventoryClickEvent e = (InventoryClickEvent)state.event(States.InventoryClick);

            if (e.getInventory() == null) return;
            e.setCancelled(true); 
            ItemStack clickedItem = e.getCurrentItem();
            ItemStack cursorItem = e.getCursor();

            // int slot = e.getRawSlot();

            if(
                (clickedItem!=null&&clickedItem.getItemMeta() != null && crystalManager.GetCrystalByID(clickedItem.getItemMeta().getItemName())!=null)
                || (cursorItem!=null&&cursorItem.getItemMeta() != null && crystalManager.GetCrystalByID(cursorItem.getItemMeta().getItemName())!=null)
            ){
                e.setCancelled(false);
                ItemStack item;
                if(clickedItem==null)item = cursorItem; else item = clickedItem;

                if(cursorItem.getType() == Material.AIR && e.getClickedInventory() == e.getView().getTopInventory() &&
                    !crystalManager.GetCrystalByID(item.getItemMeta().getItemName()).getSteal())
                    e.setCancelled(true);
            }
            
        });

        addEventHandler(()->{
            return menuOpen && state.InventoryClose;
        }, ()->{
            menuOpen = false;
            for (GetCrystalsC crystal : activeCrystals) {
                crystal.crystal.Deactivation(player);
                db.removeCrystalFromPlayer(player.getUniqueId(), crystal.crystal, crystal.position);
            }
            crystalManager.DeactivationNegativeEffects(player, negativePoints);


            LinkedList<GetCrystalsC> nC = new LinkedList<>();
            ItemStack[] vcc = virtualChest.getContents();
            for (int i = 0; i < vcc.length; i++) {
                ItemStack item = vcc[i];
                if(item==null) continue;
                Crystal crystal = crystalManager.GetCrystalByID(item.getItemMeta().getItemName());
                // System.out.println(crystal);
                // System.out.println(i);
                // System.out.println("===================================");

                crystal.Activation(player);
                nC.add(new GetCrystalsC(crystal, i));
                
                db.addCrystalToPlayer(player.getUniqueId(), crystal, i);
            }
            activeCrystals = nC.toArray(new GetCrystalsC[0]);
            Crystal[] crystals = new Crystal[activeCrystals.length];
            for (int i = 0; i < crystals.length; i++) {
                crystals[i] = activeCrystals[i].crystal;
            }

            negativePoints = crystalManager.CountRangs(crystals);
            crystalManager.ActivationNegativeEffects(player, negativePoints);
        });


        addEventHandler(()->{
            return state.PlayerJoin;
        }, ()->{
            GetCrystalsC[] crystalsC = db.getCrystalsByPlayer(player.getUniqueId());
            Crystal[] crystals = new Crystal[crystalsC.length];
            for (int i = 0; i < crystals.length; i++) {
                crystals[i] = crystalsC[i].crystal;
            }
            negativePoints = crystalManager.CountRangs(crystals);
        });
    }

    void giveCrystalByAlchemy(Location location, Material cauldron_type){
        Crystal crystal = crystalManager.GiveByAlchemy(location, cauldron_type);
        if(crystal==null) return;
        conditionStats.Reset();
        // System.out.println("AAAAAAAAAAAAAAAAAAAAAAAAAa");
        player.getInventory().addItem(crystal.toItemStack());
    }

    void giveCrystalByCondition(){
        Crystal crystal = crystalManager.GiveByCondition(conditionStats, inOffHand().getItemMeta().getItemName());
        if(crystal==null) return;
        conditionStats.Reset();
        player.getInventory().addItem(crystal.toItemStack());
        inOffHand().subtract();
    }
    boolean CheckCristalInHand(){
        return crystalManager.GetCrystalByID(inOffHand().getItemMeta().getItemName()) != null;
    }
    ItemStack inOffHand(){return player.getInventory().getItemInOffHand();}

    public void StartRecord(){
        conditionStats.Reset();
        state.Clear();
        record = true;
    }
    public void StopRecord(){
        conditionStats.Reset();
        record = false;
    }


    
    public void OpenCrystalsMenu(){
        virtualChest = Bukkit.createInventory(null, 27, "меню кристалов");

        GetCrystalsC[] crystals = db.getCrystalsByPlayer(player.getUniqueId());
        // activeCrystals = new Crystal[crystals.length];
        for (GetCrystalsC cc : crystals) {
            // System.out.println(cc.position);
            virtualChest.setItem(cc.position, cc.crystal.toItemStack());
        }
        // System.out.println("===================================");
        activeCrystals = crystals;
        // for (int i = 0; i < crystals.length; i++) {
        //     GetCrystalsC cc = crystals[i];
        //     virtualChest.setItem(cc.position, cc.crystal.toItemStack());
        //     activeCrystals[i] = cc.crystal;
        // }

        player.openInventory(virtualChest);
        menuOpen = true;
    }
}


