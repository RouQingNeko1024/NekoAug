package net.nekoaug.events.listeners;


import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventSlowDown;
public interface SlowDownListener {
   EventSlowDown SLOW_DOWN_EVENT = new EventSlowDown();
   long D = 55763132275836L;

   static EventSlowDown onSlowDown(float f, float f2) {
      EventSlowDown.reset(SLOW_DOWN_EVENT, f, f2);
      EventManager.getEventBus().post(23, SLOW_DOWN_EVENT);
      return SLOW_DOWN_EVENT;
   }

   void onSlowDown(EventSlowDown event);
}
