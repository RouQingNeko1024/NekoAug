package net.nekoaug.events.listeners;


import net.nekoaug.events.EventAsyncTick;
import net.nekoaug.events.EventManager;
public interface AsyncTickListener {
   EventAsyncTick ASYNC_TICK_EVENT = new EventAsyncTick();

   void onAsyncTick();

   static void onAsyncTick2() {
      EventManager.getEventBus().post(61, ASYNC_TICK_EVENT);
   }
}
