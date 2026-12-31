package net.nekoaug.events.listeners;


import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventRayCast;
public interface RayCastListener {
   EventRayCast RAY_CAST_EVENT = new EventRayCast();

   void onRayCast();

   static void onRayCast2() {
      EventManager.getEventBus().post(29, RAY_CAST_EVENT);
   }
}
