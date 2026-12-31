package net.nekoaug.events.listeners;


import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventPerspective;
public interface PerspectiveListener {
   EventPerspective PERSPECTIVE_EVENT = new EventPerspective();
   long I = 90536173886277L;

   void onPerspective(EventPerspective event);

   static EventPerspective onPerspective(float f, boolean flag) {
      EventPerspective.reset(PERSPECTIVE_EVENT, f, flag);
      EventManager.getEventBus().post(48, PERSPECTIVE_EVENT);
      return PERSPECTIVE_EVENT;
   }
}
