package com.sch.Player;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.function.Consumer;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;

public class EventState{
    public boolean CLICK = false;
    public boolean BLOCKBREAK = false;
    public boolean BLOCKPLACE = false;
    public boolean WALK = false;
    public boolean HIT = false;
    public boolean DAMAGE = false;
    public boolean InventoryClick = false;
    public boolean InventoryClose = false;
    public boolean PlayerJoin = false;
    public boolean Swap = false;

    public boolean SHIFT = false;
    public boolean InventoryDragEvent = false;
    public boolean PlayerInteractAtEntityEvent = false;
    // public Event event = null;

    // private final Map<States, Consumer<Object>> stateActions = new EnumMap<>(States.class);
    private final Map<States, Event> stateEvents = new EnumMap<>(States.class);
    
    public Event event(States state){return stateEvents.get(state);}

    public EventState() {
        // stateActions.put(States.CLICK, value -> {this.CLICK = true;stateEvents.put(States.CLICK, (Event)value);});
        // stateActions.put(States.BLOCKBREAK, value -> {this.BLOCKBREAK = true;stateEvents.put(States.BLOCKBREAK, (Event)value);});
        // stateActions.put(States.BLOCKPLACE, value -> {this.BLOCKPLACE = true;stateEvents.put(States.BLOCKPLACE, (Event)value);});
        // stateActions.put(States.WALK, value -> {this.WALK = true;stateEvents.put(States.WALK, (Event)value);});
        // stateActions.put(States.HIT, value -> {this.HIT = true;stateEvents.put(States.HIT, (Event)value);});
        // stateActions.put(States.DAMAGE, value -> {this.DAMAGE = true;stateEvents.put(States.DAMAGE, (Event)value);});

        // stateActions.put(States.BLOCKBREAK, value -> this.BLOCKBREAK = true);
        // stateActions.put(States.BLOCKPLACE, value -> this.BLOCKPLACE = true);
        // stateActions.put(States.WALK, value -> this.WALK = true);
        // stateActions.put(States.HIT, value -> this.HIT = true);
        // stateActions.put(States.DAMAGE, value -> this.DAMAGE = true);

        // stateActions.put(States.EVENT, value -> this.event = (Event)value);
    }

    public void put(States state, Event event){
        put(state, event, true);
    }
    public void put(States state, Event event, boolean val){
        // Consumer<Object> action = stateActions.get(state);
        // action.accept(event);
        switch (state) {
            case CLICK:
                this.CLICK = val;
                stateEvents.put(States.CLICK, event);
                break;
    
            case BLOCKBREAK:
                this.BLOCKBREAK = val;
                stateEvents.put(States.BLOCKBREAK, event);
                break;
    
            case BLOCKPLACE:
                this.BLOCKPLACE = val;
                stateEvents.put(States.BLOCKPLACE, event);
                break;
    
            case WALK:
                this.WALK = val;
                stateEvents.put(States.WALK, event);
                break;
    
            case HIT:
                this.HIT = val;
                stateEvents.put(States.HIT, event);
                break;
    
            case DAMAGE:
                this.DAMAGE = val;
                stateEvents.put(States.DAMAGE, event);
                break;
            case InventoryClick:
                this.InventoryClick = val;
                stateEvents.put(States.InventoryClick, event);
                break;

            case InventoryClose:
                this.InventoryClose = val;
                stateEvents.put(States.InventoryClose, event);
                break;
            case PlayerJoin:
                this.PlayerJoin = val;
                stateEvents.put(States.PlayerJoin, event);
                break;
            case Swap:
                this.Swap = val;
                stateEvents.put(States.Swap, event);
                break;

            case SHIFT:
                this.SHIFT = val;
                stateEvents.put(States.SHIFT, event);
                break;
            case InventoryDragEvent:
                this.InventoryDragEvent = val;
                stateEvents.put(States.InventoryDragEvent, event);
                break;
            case PlayerInteractAtEntityEvent:
                this.PlayerInteractAtEntityEvent = val;
                stateEvents.put(States.PlayerInteractAtEntityEvent, event);
                break;
            default:
                throw new IllegalArgumentException("Unknown state: " + state);
        }
    }
    public void Clear(){
        CLICK = false;
        BLOCKBREAK = false;
        BLOCKPLACE = false;
        WALK = false;
        HIT = false;
        DAMAGE = false;
        InventoryClick = false;
        InventoryClose = false;
        PlayerJoin = false;
        Swap = false;
        InventoryDragEvent = false;
        PlayerInteractAtEntityEvent = false;
        

        // event = null;
    }
    public static enum States {
        CLICK,
        BLOCKBREAK,
        BLOCKPLACE,
        WALK,
        HIT,
        DAMAGE,
        InventoryClick,
        InventoryClose,
        PlayerJoin,
        Swap,
        SHIFT,
        InventoryDragEvent,
        PlayerInteractAtEntityEvent

        // EVENT
    }
}
