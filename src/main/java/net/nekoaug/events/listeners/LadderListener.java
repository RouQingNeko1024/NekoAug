package net.nekoaug.events.listeners;


import net.nekoaug.events.EventLadder;
import net.nekoaug.events.EventManager;
public interface LadderListener {
   EventLadder LADDER_EVENT = new EventLadder();

   static EventLadder onLadder2(double d) {
      EventLadder.reset(LADDER_EVENT, d);
      EventManager.getEventBus().post(15, LADDER_EVENT);
      return LADDER_EVENT;
   }

   void onLadder(EventLadder event);
}
