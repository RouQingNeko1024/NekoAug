package net.nekoaug.events.listeners;

import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventRenderEntities;
import net.minecraft.client.renderer.culling.ICamera;

public interface RenderEntitiesListener {
   EventRenderEntities RENDER_ENTITIES_EVENT = new EventRenderEntities();

   void onRenderEntities(EventRenderEntities event);

   static void onRenderEntities(ICamera camera, double d, double d2, double d3, float f, boolean flag) {
      RENDER_ENTITIES_EVENT.reset(camera, d, d2, d3, f, flag);
      EventManager.getEventBus().post(57, RENDER_ENTITIES_EVENT);
   }
}
