package net.nekoaug.events.listeners;


import net.nekoaug.events.EventDropItem;
import net.nekoaug.events.EventManager;
public interface DropItemListener {
   EventDropItem DROP_ITEM_EVENT = new EventDropItem();

   static void onDropItem() {
      EventManager.getEventBus().post(9, DROP_ITEM_EVENT);
   }

   void onDropItem2();
}
