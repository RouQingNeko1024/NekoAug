package net.nekoaug.events.listeners;


import net.nekoaug.events.EventGuiScale;
import net.nekoaug.events.EventManager;
public interface GuiScaleListener {
   EventGuiScale GUI_SCALE_EVENT = new EventGuiScale();

   void onGuiScale();

   static void onGuiScale2() {
      EventManager.getEventBus().post(11, GUI_SCALE_EVENT);
   }
}
