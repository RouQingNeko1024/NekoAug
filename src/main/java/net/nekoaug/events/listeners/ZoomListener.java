package net.nekoaug.events.listeners;


import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventZoom;
public interface ZoomListener {
   EventZoom ZOOM_EVENT = new EventZoom();

   void onZoom(EventZoom event);

   static EventZoom onZoom2(float f) {
      EventZoom.reset(ZOOM_EVENT, f);
      EventManager.getEventBus().post(46, ZOOM_EVENT);
      return ZOOM_EVENT;
   }
}
