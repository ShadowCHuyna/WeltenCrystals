package com.sch.Player;

import java.util.LinkedList;

import org.bukkit.event.Event;

public abstract class EventHandlerUtil {
    protected EventState state = new EventState();
    protected LinkedList<EventHandler> eventHandlers = new LinkedList<>();

    protected void addEventHandler(BiPredicate condition, Action action) {
        eventHandlers.add(new EventHandler(condition, action));
    }
    public synchronized void AddState(EventState.States add_state, Event object){
        AddState(add_state, object, true);
    }
    public synchronized void AddState(EventState.States add_state, Event object, boolean val){
        state.put(add_state, object, val);
        Update();
    }
    protected synchronized void Update(){
        // if (state.CLICK) System.out.println("CLICK: " + state.CLICK);
        // if (state.BLOCKBREAK) System.out.println("BLOCKBREAK: " + state.BLOCKBREAK);
        // if (state.BLOCKPLACE) System.out.println("BLOCKPLACE: " + state.BLOCKPLACE);
        // if (state.WALK) System.out.println("WALK: " + state.WALK);
        // if (state.HIT) System.out.println("HIT: " + state.HIT);
        // if (state.DAMAGE) System.out.println("DAMAGE: " + state.DAMAGE);
        // System.out.println("---------------------------------------");


        for (EventHandler handler : eventHandlers) {
            try {
                if (handler.condition.test()) {
                    handler.action.execute();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        state.Clear();
        // if (state.CLICK) System.out.println("CLICK: " + state.CLICK);
        // if (state.BLOCKBREAK) System.out.println("BLOCKBREAK: " + state.BLOCKBREAK);
        // if (state.BLOCKPLACE) System.out.println("BLOCKPLACE: " + state.BLOCKPLACE);
        // if (state.WALK) System.out.println("WALK: " + state.WALK);
        // if (state.HIT) System.out.println("HIT: " + state.HIT);
        // if (state.DAMAGE) System.out.println("DAMAGE: " + state.DAMAGE);
        // System.out.println("========================================");
    }

    @FunctionalInterface
    protected interface BiPredicate {
        boolean test();
    }

    @FunctionalInterface
    protected interface Action {
        void execute();
    }

    protected static class EventHandler {
        BiPredicate condition;
        Action action;

        EventHandler(BiPredicate condition, Action action) {
            this.condition = condition;
            this.action = action;
        }
    }
}
