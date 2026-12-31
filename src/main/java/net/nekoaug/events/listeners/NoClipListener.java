package net.nekoaug.events.listeners;


import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventNoClip;
public interface NoClipListener {
   EventNoClip NO_CLIP_EVENT = new EventNoClip();

   static void onNoClip() {
      EventManager.getEventBus().post(27, NO_CLIP_EVENT);
   }

   void onNoClip2();
}
