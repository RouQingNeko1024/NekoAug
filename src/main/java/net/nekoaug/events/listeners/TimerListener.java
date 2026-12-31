package net.nekoaug.events.listeners;


import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventTimer;
import net.nekoaug.events.TimerEventType;
public interface TimerListener {
   EventTimer TIMER_EVENT = new EventTimer();
   long Y = 94879371394454L;

   static EventTimer onTimer(int n, float f, TimerEventType timerEventType) {
      EventTimer.reset(TIMER_EVENT, n, f, timerEventType);
      EventManager.getEventBus().post(41, TIMER_EVENT);
      return TIMER_EVENT;
   }

   void onTimer(EventTimer event);

   void onTimer2(EventTimer event);
}
