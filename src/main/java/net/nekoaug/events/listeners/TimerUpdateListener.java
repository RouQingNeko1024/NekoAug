package net.nekoaug.events.listeners;


import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventTimerUpdate;
public interface TimerUpdateListener {
   EventTimerUpdate TIMER_UPDATE_EVENT = new EventTimerUpdate();
   long Z = 132791004006738L;

   void onTimerUpdate(EventTimerUpdate event);

   static EventTimerUpdate onTimerUpdate(float f, int n) {
      EventTimerUpdate.reset(TIMER_UPDATE_EVENT, f, n);
      EventManager.getEventBus().post(42, TIMER_UPDATE_EVENT);
      return TIMER_UPDATE_EVENT;
   }
}
