package net.nekoaug.events.listeners;


import net.nekoaug.events.EventBlockBreak;
import net.nekoaug.events.EventManager;
public interface BlockBreakListener {
   EventBlockBreak BLOCK_BREAK_EVENT = new EventBlockBreak();

   void onBlockBreak(EventBlockBreak event);

   static EventBlockBreak onBlockBreak() {
      BLOCK_BREAK_EVENT.setCancelled(false);
      EventManager.getEventBus().post(59, BLOCK_BREAK_EVENT);
      return BLOCK_BREAK_EVENT;
   }
}
