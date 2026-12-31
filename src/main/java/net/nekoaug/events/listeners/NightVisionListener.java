package net.nekoaug.events.listeners;


import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventNightVision;
import net.nekoaug.events.NightVisionPhase;
public interface NightVisionListener {
   EventNightVision NIGHT_VISION_EVENT = new EventNightVision();
   long C = 85557151592353L;

   static EventNightVision onNightVision(boolean flag, NightVisionPhase nightVisionPhase) {
      EventNightVision.reset(NIGHT_VISION_EVENT, flag, nightVisionPhase);
      EventManager.getEventBus().post(22, NIGHT_VISION_EVENT);
      return NIGHT_VISION_EVENT;
   }

   void onNightVision(EventNightVision event);

   void onNightVision2(EventNightVision event);
}
