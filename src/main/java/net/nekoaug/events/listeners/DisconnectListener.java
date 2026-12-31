package net.nekoaug.events.listeners;


import net.nekoaug.events.EventDisconnect;
import net.nekoaug.events.EventManager;
public interface DisconnectListener {
   EventDisconnect DISCONNECT_EVENT = new EventDisconnect();

   static void onDisconnect() {
      EventManager.getEventBus().post(62, DISCONNECT_EVENT);
   }

   void onDisconnect2();
}
