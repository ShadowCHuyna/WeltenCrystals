package com.sch.Player;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Map;
import java.util.function.Consumer;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapelessRecipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;

import com.sch.WeltenCrystals;
import com.sch.Crystals.Crystal;
import com.sch.Crystals.CrystalManager;
import com.sch.DB.DB;
import com.sch.DB.GetCrystalsC;
import com.sch.Player.ConditionStats.BlockStats;
import com.sch.Player.ConditionStats.DamageStats;
import com.sch.Player.EventState.States;

import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.chat.TextComponent;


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
            
            if(e.getDamager()==player){
                ds.p2e+=e.getDamage();
                conditionStats.Damage_p2e+=e.getDamage();
            }else{
                ds.e2p+=e.getDamage();
                conditionStats.Damage_e2p+=e.getDamage();
            }
            // ds.e2p+=e.getDamage();
            // conditionStats.Damage_p2e+=e.getDamage();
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


        addEventHandler(()->{
            return state.HIT && CheckCristalInHand() && ((EntityDamageByEntityEvent)state.event(States.HIT)).getDamager()==player
            && ((EntityDamageByEntityEvent)state.event(States.HIT)).getEntity() instanceof LivingEntity;
        }, ()->{
            EntityDamageByEntityEvent e = (EntityDamageByEntityEvent)state.event(States.HIT);
            LivingEntity le = (LivingEntity)e.getEntity();
            
            if(le.getHealth()<=e.getDamage()){
                conditionStats.kills++;
                conditionStats.KillStats.put(e.getEntity().getType(), 
                    conditionStats.KillStats.get(e.getEntity().getType())+1); 
                
                // System.out.println(conditionStats.KillStats.get(e.getEntity().getType()));
                
                    giveCrystalByCondition();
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
            || ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.POWDER_SNOW_CAULDRON
            )
            && (inOffHand().getItemMeta()!= null
            || player.getInventory().getItemInMainHand().getItemMeta() !=null);
        }, ()->{
            PlayerInteractEvent e = (PlayerInteractEvent)state.event(States.CLICK);
            Block c = e.getClickedBlock().getRelative(BlockFace.DOWN);
            if(c.getType()!=Material.CRYING_OBSIDIAN) return;


            if(player.getInventory().getItemInMainHand().getItemMeta() !=null && e.getHand() == EquipmentSlot.HAND){
                if(!crystalManager.CheckItemInHand(player.getInventory().getItemInMainHand())) return;
                if(!crystalManager.AddToCauldron(e.getClickedBlock().getLocation(), player.getInventory().getItemInMainHand())) return;
                player.getInventory().getItemInMainHand().subtract();
            }else if(inOffHand().getItemMeta()!=null && e.getHand() == EquipmentSlot.OFF_HAND){
                if(!crystalManager.CheckItemInHand(inOffHand())) return;
                if(!crystalManager.AddToCauldron(e.getClickedBlock().getLocation(), inOffHand())) return;
                inOffHand().subtract();
            }else{
                return;
            }

            // player.getWorld().spawnParticle(Particle.COMPOSTER, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
            if(e.getClickedBlock().getType() == Material.LAVA_CAULDRON)
            player.getWorld().spawnParticle(Particle.LAVA, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
            else if(e.getClickedBlock().getType() == Material.WATER_CAULDRON)
            player.getWorld().spawnParticle(Particle.RAIN, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
            else if(e.getClickedBlock().getType() == Material.POWDER_SNOW_CAULDRON)
            player.getWorld().spawnParticle(Particle.SNOWFLAKE, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
            
            

            giveCrystalByAlchemy(e.getClickedBlock().getLocation(), e.getClickedBlock().getType());
        });

        addEventHandler(()->{
            return state.CLICK
            && ((PlayerInteractEvent)state.event(States.CLICK)).getAction() == org.bukkit.event.block.Action.LEFT_CLICK_BLOCK
            && (
                ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.LAVA_CAULDRON
            || ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.WATER_CAULDRON
            || ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.POWDER_SNOW_CAULDRON
            || ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.CAULDRON
            )
            && inOffHand().getItemMeta()== null
            && player.getInventory().getItemInMainHand().getItemMeta() ==null;
        }, ()->{
            PlayerInteractEvent e = (PlayerInteractEvent)state.event(States.CLICK);

            Map<String, Integer> cc = crystalManager.GetCrystalsInCauldron(e.getClickedBlock().getLocation()); 
            // System.out.println(cc);
            if(cc!=null){
            for (Map.Entry<String, Integer> entry : cc.entrySet()) {
                String key = entry.getKey();
                Integer value = entry.getValue();
            
                Crystal c = crystalManager.GetCrystalByID(key); 
                if(c!=null){
                    ItemStack cis = c.toItemStack();
                    cis = cis.add(value-1);
                    player.getInventory().addItem(cis);
                    continue;
                }
                Material material = Material.getMaterial(key);
                Map<Integer, ItemStack> leftovers = player.getInventory().addItem(new ItemStack(material, value));
                leftovers.values().forEach(leftover ->
                        player.getWorld().dropItemNaturally(player.getLocation(), leftover)
                );

            }
            }
            

            crystalManager.ClearCauldron(e.getClickedBlock().getLocation());
            
            // if(e.getClickedBlock().getType() == Material.LAVA_CAULDRON)
            //     player.getWorld().spawnParticle(Particle.LAVA, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
            // else if(e.getClickedBlock().getType() == Material.WATER_CAULDRON)
            //     player.getWorld().spawnParticle(Particle.RAIN, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
            if(e.getClickedBlock().getType() == Material.LAVA_CAULDRON)
            player.getWorld().spawnParticle(Particle.LAVA, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
            else if(e.getClickedBlock().getType() == Material.WATER_CAULDRON)
            player.getWorld().spawnParticle(Particle.RAIN, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
            else if(e.getClickedBlock().getType() == Material.POWDER_SNOW_CAULDRON)
            player.getWorld().spawnParticle(Particle.SNOWFLAKE, e.getClickedBlock().getLocation().clone().add(0.5, 0.5, 0.5), 20, 0.25, 1.0, 0.25, 0.0);
        

            // System.out.println(crystalManager.GetCrystalsInCauldron(e.getClickedBlock().getLocation()));
        });



        addEventHandler(()->{
            return state.SHIFT && state.CLICK &&
            ((PlayerInteractEvent)state.event(States.CLICK)).getAction() == org.bukkit.event.block.Action.RIGHT_CLICK_BLOCK
            && (
                ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.LAVA_CAULDRON
            || ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.WATER_CAULDRON
            || ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.POWDER_SNOW_CAULDRON
            || ((PlayerInteractEvent)state.event(States.CLICK)).getClickedBlock().getType() == Material.CAULDRON
            )
            && ((PlayerInteractEvent)state.event(States.CLICK)).getHand() == EquipmentSlot.HAND;
        },  ()->{
            PlayerInteractEvent e = (PlayerInteractEvent)state.event(States.CLICK);
            Map<String, Integer> items = crystalManager.GetCrystalsInCauldron(e.getClickedBlock().getLocation()); 
            if(items==null) return;
            for (Map.Entry<String, Integer> item : items.entrySet()) {
                if(crystalManager.GetCrystalByID(item.getKey()) == null){
                    player.sendMessage((new ItemStack(Material.matchMaterial(item.getKey()))).displayName().append(Component.text(": "+item.getValue())));
                }else{
                    // TextComponent message = new TextComponent(crystalManager.GetCrystalByID(item.getKey()).getDisplayName() + ": "+item.getValue());
                    player.sendMessage(crystalManager.GetCrystalByID(item.getKey()).getDisplayName() + ": "+item.getValue());
                } 
            }
        });
}

        // menu
{
        addEventHandler(()->{
            return menuOpen && state.InventoryClick;
        }, ()->{
            InventoryClickEvent e = (InventoryClickEvent)state.event(States.InventoryClick);
            

            if (e.getInventory() == null) return;
            e.setCancelled(true); 
            ItemStack clickedItem = e.getCurrentItem();
            ItemStack cursorItem = e.getCursor();


            int slot = e.getRawSlot();
            if(
                (clickedItem!=null&&clickedItem.getItemMeta() != null && crystalManager.GetCrystalByID(clickedItem.getItemMeta().getItemName())!=null)
                || (cursorItem!=null&&cursorItem.getItemMeta() != null && crystalManager.GetCrystalByID(cursorItem.getItemMeta().getItemName())!=null)

                && (clickedItem==null || cursorItem==null)
            ){
                e.setCancelled(false);
                ItemStack item;
                if(clickedItem==null)item = cursorItem; else item = clickedItem;

                if(cursorItem.getType() == Material.AIR && e.getClickedInventory() == e.getView().getTopInventory() &&
                    !crystalManager.GetCrystalByID(item.getItemMeta().getItemName()).getSteal())
                    e.setCancelled(true);
                // if(cursorItem!=null&&cursorItem.getItemMeta() != null && crystalManager.GetCrystalByID(cursorItem.getItemMeta().getItemName())!=null
                //   && )
            }
            
            if (slot < 9 || e.isShiftClick() || e.getClick()==ClickType.NUMBER_KEY) {
                e.setCancelled(true); 
            }
            if(slot==4 && !e.isShiftClick()
                && cursorItem!=null&&cursorItem.getItemMeta() != null && crystalManager.GetCrystalByID(cursorItem.getItemMeta().getItemName())!=null){
                    Crystal crystal = crystalManager.GetCrystalByID(cursorItem.getItemMeta().getItemName());
                    if(crystal.getPyramid())e.setCancelled(false); 
            }else if(slot!=4 && !e.isShiftClick() 
            && cursorItem!=null&&cursorItem.getItemMeta() != null && crystalManager.GetCrystalByID(cursorItem.getItemMeta().getItemName())!=null){
                Crystal crystal = crystalManager.GetCrystalByID(cursorItem.getItemMeta().getItemName());
                if(crystal.getPyramid())e.setCancelled(true); 
            }
            // System.out.println("AAAAAAAAAAAAAAAa");
            // System.out.println(clickedItem);
            // System.out.println(cursorItem);
            // System.out.println(e.getEventName());
            // System.out.println(e.getAction());
            // System.out.println(e.getClick());
            // System.out.println(e);
            // System.out.println("======================");
            // System.out.println();
        });
        addEventHandler(()->{
            return menuOpen && state.InventoryDragEvent;
        },  ()->{
            InventoryDragEvent e = (InventoryDragEvent)state.event(States.InventoryDragEvent);
            for (int s : e.getRawSlots()) {
                if(s<9) e.setCancelled(true);
            }
            
            
        });

        addEventHandler(()->{
            return menuOpen && state.InventoryClose;
        }, ()->{
            menuOpen = false;

            // ух Артём
            HashSet<String> activeCrystalSet = new HashSet<>();
            for (GetCrystalsC crystal : activeCrystals) {
                activeCrystalSet.add(crystal.crystal.getId());
                db.removeCrystalFromPlayer(player.getUniqueId(), crystal.crystal, crystal.position);
            }
            try {
                crystalManager.DeactivationNegativeEffects(player, negativePoints);
            } catch (Exception e) {
                // TODO: handle exception
            }

            HashSet<String> newActiveCrystalSet = new HashSet<>();
            ItemStack[] vcc = virtualChest.getContents();
            LinkedList<GetCrystalsC> nC = new LinkedList<>();
            for (int i = 0; i < vcc.length; i++){
                ItemStack item = vcc[i];
                if(item==null) continue;
                nC.add(new GetCrystalsC(crystalManager.GetCrystalByID(item.getItemMeta().getItemName()), i, item.getAmount()));
                newActiveCrystalSet.add(item.getItemMeta().getItemName());
                db.addCrystalToPlayer(player.getUniqueId(), crystalManager.GetCrystalByID(item.getItemMeta().getItemName()), i, item.getAmount());
            }

            for (String crystalid : activeCrystalSet) {
                if(!newActiveCrystalSet.contains(crystalid)){
                    try {
                        crystalManager.GetCrystalByID(crystalid).Deactivation(player);
                    } catch (Exception e) {
                        // TODO: handle exception
                    }
                }
            }

            for (String crystalid : newActiveCrystalSet) {
                if(!activeCrystalSet.contains(crystalid)){
                    try {
                        crystalManager.GetCrystalByID(crystalid).Activation(player);
                        crystalManager.GetCrystalByID(crystalid).CmdActivation(player);
                    } catch (Exception e) {
                        // TODO: handle exception
                    }
                }
            }

            activeCrystals = nC.toArray(new GetCrystalsC[0]);
            Crystal[] crystals = new Crystal[activeCrystals.length];
            for (int i = 0; i < crystals.length; i++) {
                crystals[i] = activeCrystals[i].crystal;
            }

            negativePoints = crystalManager.CountRangs(crystals);
            try {
                crystalManager.ActivationNegativeEffects(player, negativePoints);
            } catch (Exception e) {
                // TODO: handle exception
            }

            /* 


            for (GetCrystalsC crystal : activeCrystals) {
                crystal.crystal.Deactivation(player);
                db.removeCrystalFromPlayer(player.getUniqueId(), crystal.crystal, crystal.position);
            }
            try {
                crystalManager.DeactivationNegativeEffects(player, negativePoints);
            } catch (Exception e) {
                // TODO: handle exception
            }


            LinkedList<GetCrystalsC> nC = new LinkedList<>();
            ItemStack[] vcc = virtualChest.getContents();
            for (int i = 0; i < vcc.length; i++) {
                ItemStack item = vcc[i];
                if(item==null) continue;
                Crystal crystal = crystalManager.GetCrystalByID(item.getItemMeta().getItemName());

                try {
                    crystal.Activation(player);
                } catch (Exception e) {
                    // TODO: handle exception
                }
                nC.add(new GetCrystalsC(crystal, i, item.getAmount()));
                
                db.addCrystalToPlayer(player.getUniqueId(), crystal, i, item.getAmount());
            }
            activeCrystals = nC.toArray(new GetCrystalsC[0]);
            Crystal[] crystals = new Crystal[activeCrystals.length];
            for (int i = 0; i < crystals.length; i++) {
                crystals[i] = activeCrystals[i].crystal;
            }

            negativePoints = crystalManager.CountRangs(crystals);
            crystalManager.ActivationNegativeEffects(player, negativePoints);
            */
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
            activeCrystals = crystalsC;

            ReloadCrystal();
        });
    }
    
{
    addEventHandler(()->{
        return state.Swap;
    }, ()->{
        // PlayerSwapHandItemsEvent event = (PlayerSwapHandItemsEvent)state.event(States.Swap);
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        ItemStack offHand = player.getInventory().getItemInOffHand();
        if(mainHand.getItemMeta() != null && crystalManager.GetCrystalByID(mainHand.getItemMeta().getItemName())!=null){
            StartRecord();
        }else{
            StopRecord();
        }
    });


    addEventHandler(()->{
        return state.HIT && activeCrystals.length!=0;
    }, ()->{
        EntityDamageByEntityEvent e = (EntityDamageByEntityEvent)state.event(States.HIT);
        if(e.getDamager()!=player || !(e.getEntity() instanceof LivingEntity))return;

        for (GetCrystalsC c : activeCrystals) {
            c.crystal.ClickActivation(true, (LivingEntity)e.getEntity());
        }
    });

    addEventHandler(()->{
        return state.PlayerInteractAtEntityEvent && activeCrystals.length!=0;
    }, ()->{
        PlayerInteractAtEntityEvent e = (PlayerInteractAtEntityEvent)state.event(States.PlayerInteractAtEntityEvent);
        if(!(e.getRightClicked() instanceof LivingEntity)) return;
        LivingEntity entity = (LivingEntity)e.getRightClicked();
        for (GetCrystalsC c : activeCrystals) {
            c.crystal.ClickActivation(false, entity);
        }
    });
}
    }

    void giveCrystalByAlchemy(Location location, Material cauldron_type){
        Crystal crystal = crystalManager.GiveByAlchemy(location, cauldron_type);
        if(crystal==null) return;
        StopRecord();
        player.getInventory().addItem(crystal.toItemStack());
    }

    void giveCrystalByCondition(){
        Crystal crystal = crystalManager.GiveByCondition(conditionStats, inOffHand().getItemMeta().getItemName());
        if(crystal==null) return;
        StopRecord();
        player.getInventory().addItem(crystal.toItemStack());
        inOffHand().subtract();
    }
    boolean CheckCristalInHand(){
        if(inOffHand().getItemMeta()==null) return false;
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

    public void ReloadCrystal(){

        for (GetCrystalsC c : activeCrystals) {
            try {
                c.crystal.Deactivation(player);
                c.crystal.Activation(player);
            } catch (Exception e) {
                // TODO: handle exception
                e.printStackTrace();
            }
        }
        try {
            
            crystalManager.ActivationNegativeEffects(player, negativePoints);
        } catch (Exception e) {
            // TODO: handle exception
        }
    }

    public void DeactivationCrystal(){
        for (GetCrystalsC c : activeCrystals) {
            try {
                c.crystal.Deactivation(player);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    public void OpenCrystalsMenu(){
        virtualChest = Bukkit.createInventory(null, 18, crystalManager.GetCrystalMenuName());

        GetCrystalsC[] crystals = db.getCrystalsByPlayer(player.getUniqueId());
        // activeCrystals = new Crystal[crystals.length];
        for (GetCrystalsC cc : crystals) {
            virtualChest.setItem(cc.position, cc.crystal.toItemStack().add(cc.count-1));
        }
        activeCrystals = crystals;
        // for (int i = 0; i < crystals.length; i++) {
        //     GetCrystalsC cc = crystals[i];
        //     virtualChest.setItem(cc.position, cc.crystal.toItemStack());
        //     activeCrystals[i] = cc.crystal;
        // }

        player.openInventory(virtualChest);
        menuOpen = true;
    }


    public void ClearCrystals(){
        for (GetCrystalsC crystal : activeCrystals) {
            crystal.crystal.Deactivation(player);
            db.removeCrystalFromPlayer(player.getUniqueId(), crystal.crystal, crystal.position);
        }
        try {
            crystalManager.DeactivationNegativeEffects(player, negativePoints);
        } catch (Exception e) {}

        activeCrystals = new GetCrystalsC[0];
        Crystal[] crystals = new Crystal[0];

        negativePoints = crystalManager.CountRangs(crystals);
        try {
            crystalManager.ActivationNegativeEffects(player, negativePoints);
        } catch (Exception e) {}
    }

    public void SetCrystal(Crystal scrystal, int pos){
        for (GetCrystalsC crystal : activeCrystals) {
            crystal.crystal.Deactivation(player);
            db.removeCrystalFromPlayer(player.getUniqueId(), crystal.crystal, crystal.position);
        }
        try {
            crystalManager.DeactivationNegativeEffects(player, negativePoints);
        } catch (Exception e) {}

        LinkedList<GetCrystalsC> cc = new LinkedList<>();
        for (GetCrystalsC getCrystalsC : activeCrystals) {
            if(pos!=getCrystalsC.position)cc.add(getCrystalsC);
        }

        cc.add(new GetCrystalsC(scrystal, pos, 1));
        GetCrystalsC[] carr = cc.toArray(new GetCrystalsC[0]);

        activeCrystals = carr;


        Crystal[] crystals = new Crystal[activeCrystals.length];
        for (int i = 0; i < crystals.length; i++) {
            crystals[i] = activeCrystals[i].crystal;
            activeCrystals[i].crystal.Activation(player);
            db.addCrystalToPlayer(player.getUniqueId(), activeCrystals[i].crystal, activeCrystals[i].position, activeCrystals[i].count);
        }
        negativePoints = crystalManager.CountRangs(crystals);
        crystalManager.ActivationNegativeEffects(player, negativePoints);

    }

    public void RemoveCrystal(int pos){
        for (GetCrystalsC crystal : activeCrystals) {
            crystal.crystal.Deactivation(player);
            db.removeCrystalFromPlayer(player.getUniqueId(), crystal.crystal, crystal.position);
        }
        try {
            crystalManager.DeactivationNegativeEffects(player, negativePoints);
        } catch (Exception e) {}

        LinkedList<GetCrystalsC> cc = new LinkedList<>();
        for (GetCrystalsC getCrystalsC : activeCrystals) {
            if(pos!=getCrystalsC.position)cc.add(getCrystalsC);
        }

        GetCrystalsC[] carr = cc.toArray(new GetCrystalsC[0]);
        activeCrystals = carr;

        Crystal[] crystals = new Crystal[activeCrystals.length];
        for (int i = 0; i < crystals.length; i++) {
            crystals[i] = activeCrystals[i].crystal;
            activeCrystals[i].crystal.Activation(player);
            db.addCrystalToPlayer(player.getUniqueId(), activeCrystals[i].crystal, activeCrystals[i].position, activeCrystals[i].count);
        }
        negativePoints = crystalManager.CountRangs(crystals);
        crystalManager.ActivationNegativeEffects(player, negativePoints);
    }
}


