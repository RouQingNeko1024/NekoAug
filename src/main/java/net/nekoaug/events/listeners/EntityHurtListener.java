package net.nekoaug.events.listeners;

import net.nekoaug.events.EventEntityHurt;
import net.nekoaug.events.EventManager;
import net.minecraft.entity.EntityLivingBase;

public interface EntityHurtListener {
   EventEntityHurt ENTITY_HURT_EVENT = new EventEntityHurt();

   static void onEntityHurt2(EntityLivingBase entity) {
      EventEntityHurt.reset(ENTITY_HURT_EVENT, entity);
      EventManager.getEventBus().post(50, ENTITY_HURT_EVENT);
   }

   void onEntityHurt(EventEntityHurt event);
}
