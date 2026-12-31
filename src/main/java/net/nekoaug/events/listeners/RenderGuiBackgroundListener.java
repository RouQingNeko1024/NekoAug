package net.nekoaug.events.listeners;

import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventRenderGuiBackground;
import net.minecraft.client.gui.GuiScreen;

public interface RenderGuiBackgroundListener {
   EventRenderGuiBackground RENDER_GUI_BACKGROUND_EVENT = new EventRenderGuiBackground();

   void onRenderGuiBackground(EventRenderGuiBackground event);

   static EventRenderGuiBackground onRenderGuiBackground2(GuiScreen screen) {
      RENDER_GUI_BACKGROUND_EVENT.setCancelled(false);
      EventRenderGuiBackground.setGuiScreen(RENDER_GUI_BACKGROUND_EVENT, screen);
      EventManager.getEventBus().post(54, RENDER_GUI_BACKGROUND_EVENT);
      return RENDER_GUI_BACKGROUND_EVENT;
   }
}
