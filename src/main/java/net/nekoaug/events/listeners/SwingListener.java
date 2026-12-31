package net.nekoaug.events.listeners;


import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventSwing;
public interface SwingListener {
   EventSwing SWING_EVENT = new EventSwing();
   long W = 62512418023039L;

   static EventSwing onSwing() {
      EventSwing.reset(SWING_EVENT);
      EventManager.getEventBus().post(39, SWING_EVENT);
      return SWING_EVENT;
   }

   void onSwing(EventSwing event);
}
