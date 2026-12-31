package net.nekoaug.events.listeners;


import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventWorldTime;
public interface WorldTimeListener {
   EventWorldTime WORLD_TIME_EVENT = new EventWorldTime();

   void onWorldTime(EventWorldTime event);

   static EventWorldTime onWorldTime2(long l) {
      EventWorldTime.reset(WORLD_TIME_EVENT, l);
      EventManager.getEventBus().post(45, WORLD_TIME_EVENT);
      return WORLD_TIME_EVENT;
   }
}
