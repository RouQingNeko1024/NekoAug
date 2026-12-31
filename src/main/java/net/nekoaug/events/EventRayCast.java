package net.nekoaug.events;

import net.nekoaug.events.listeners.RayCastListener;
import de.florianmichael.dietrichevents2.AbstractEvent;

public class EventRayCast extends AbstractEvent {
   public static final int ID = 29;

   public void call2(RayCastListener listener) {
      listener.onRayCast();
   }

   @Override
   public void call(Object obj) {
      this.call2((RayCastListener)obj);
   }
}
