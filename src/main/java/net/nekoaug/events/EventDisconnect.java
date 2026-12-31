package net.nekoaug.events;

import net.nekoaug.events.listeners.DisconnectListener;
import de.florianmichael.dietrichevents2.AbstractEvent;

public class EventDisconnect extends AbstractEvent {
   public static final int ID = 62;

   public void call2(DisconnectListener listener) {
      listener.onDisconnect2();
   }

   @Override
   public void call(Object obj) {
      this.call2((DisconnectListener)obj);
   }
}
