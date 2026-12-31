package net.nekoaug.events.listeners;


import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventSound;
public interface SoundListener {
   EventSound SOUND_EVENT = new EventSound();
   long S = 43322616502264L;

   static void onSound(double d, double d2, double d3, String str) {
      EventSound.reset(SOUND_EVENT, d, d2, d3, str);
      EventManager.getEventBus().post(35, SOUND_EVENT);
   }

   void onSound(EventSound event);
}
