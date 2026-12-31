package net.nekoaug.events.listeners;


import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventSwim;
public interface SwimListener {
   EventSwim SWIM_EVENT = new EventSwim();
   long V = 51744749325516L;

   void onSwim(EventSwim event);

   static EventSwim onSwim(float f, float f2) {
      EventSwim.reset(SWIM_EVENT, f, f2);
      EventManager.getEventBus().post(38, SWIM_EVENT);
      return SWIM_EVENT;
   }
}
