package com.sch.EventListeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import com.sch.Crystals.CrystalManager;
import com.sch.Player.EventState;
import com.sch.Player.PlayerData;
import com.sch.Player.PlayerManager;


public class EventListener implements Listener {
    private PlayerManager playerManager = PlayerManager.PickMe();
    private CrystalManager crystalManager = CrystalManager.PickMe();

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        event.getPlayer().sendMessage("§aТЕсТОВый Кал!");
        playerManager.PutMe(event.getPlayer().getUniqueId(), event.getPlayer());

        PlayerData pd = playerManager.GetPlayer(event.getPlayer().getUniqueId());
        Player player = event.getPlayer();
        if(player.getInventory().getItemInOffHand().getItemMeta()!=null 
            && crystalManager.GetCrystalByMaster(player.getInventory().getItemInOffHand().getItemMeta().getItemName()) != null){
                pd.StartRecord();
        }
        
        pd.AddState(EventState.States.PlayerJoin, event);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event){
        playerManager.Unload(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event){
        PlayerData pd = playerManager.GetPlayer(event.getPlayer().getUniqueId());
        pd.StopRecord();
    }

    @EventHandler
    public void onClick(PlayerInteractEvent event) {
        // if (event.getHand() != EquipmentSlot.OFF_HAND) return;
        PlayerData pd = playerManager.GetPlayer(event.getPlayer().getUniqueId());
        pd.AddState(EventState.States.CLICK, event);
        // pd.Update();
    }

    @EventHandler
    public void onDestroy(BlockBreakEvent event){
        PlayerData pd = playerManager.GetPlayer(event.getPlayer().getUniqueId());
        pd.AddState(EventState.States.BLOCKBREAK, event);
        // pd.AddState(EventState.States.EVENT, event);
        // // pd.Update();
    }
    @EventHandler
    public void onPlace(BlockPlaceEvent event){
        PlayerData pd = playerManager.GetPlayer(event.getPlayer().getUniqueId());
        pd.AddState(EventState.States.BLOCKPLACE, event);
        // pd.AddState(EventState.States.EVENT, event);
        // pd.Update();
    }

    @EventHandler
    public void onMove(PlayerMoveEvent event){
        PlayerData pd = playerManager.GetPlayer(event.getPlayer().getUniqueId());
        pd.AddState(EventState.States.WALK, event);
        // pd.AddState(EventState.States.EVENT, event);
        // pd.Update();
    }

    @EventHandler
    public void onDamage(EntityDamageByEntityEvent event){
        if(!(event.getEntity() instanceof Player)) return;
        PlayerData pd = playerManager.GetPlayer(event.getEntity().getUniqueId());
        pd.AddState(EventState.States.DAMAGE, event);
        // pd.AddState(EventState.States.EVENT, event);
        // pd.Update();
    }
    @EventHandler
    public void onHit(EntityDamageByEntityEvent event){
        if(!(event.getDamager() instanceof Player)) return;
        PlayerData pd = playerManager.GetPlayer(event.getDamager().getUniqueId());
        pd.AddState(EventState.States.HIT, event);
        // pd.AddState(EventState.States.EVENT, event);
        // pd.Update();
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        ItemStack mainHand = player.getInventory().getItemInMainHand();
        ItemStack offHand = player.getInventory().getItemInOffHand();

    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        PlayerData pd = playerManager.GetPlayer(event.getView().getPlayer().getUniqueId());
        if(pd==null) return;
        pd.AddState(EventState.States.InventoryClick, event);
        // if (event.getRawSlot() != 45) return; 
        // if(event.getCursor().getItemMeta()!=null && crystalManager.GetCrystalByMaster(event.getCursor().getItemMeta().getItemName()) != null){
        //     pd.StartRecord();
        // }else{
        //     pd.StopRecord();
        // }
        // ItemStack newItem = event.getCursor();
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        PlayerData pd = playerManager.GetPlayer(event.getView().getPlayer().getUniqueId());
        if(pd==null) return;
        pd.AddState(EventState.States.InventoryClose, event);
    }
}
