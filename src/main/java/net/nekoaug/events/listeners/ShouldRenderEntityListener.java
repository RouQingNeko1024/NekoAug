package net.nekoaug.events.listeners;

import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventShouldRenderEntity;
import net.minecraft.entity.Entity;

public interface ShouldRenderEntityListener {
   EventShouldRenderEntity SHOULD_RENDER_ENTITY_EVENT = new EventShouldRenderEntity();

   static boolean onShouldRenderEntity2(Entity entity) {
      EventShouldRenderEntity.reset(SHOULD_RENDER_ENTITY_EVENT, entity);
      EventManager.getEventBus().post(58, SHOULD_RENDER_ENTITY_EVENT);
      return EventShouldRenderEntity.isShouldRender(SHOULD_RENDER_ENTITY_EVENT);
   }

   void onShouldRenderEntity(EventShouldRenderEntity event);
}
