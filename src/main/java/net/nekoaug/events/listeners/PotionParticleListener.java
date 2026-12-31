package net.nekoaug.events.listeners;

import net.nekoaug.events.EventManager;
import net.nekoaug.events.EventPotionParticle;
import net.minecraft.entity.Entity;

public interface PotionParticleListener {
   EventPotionParticle POTION_PARTICLE_EVENT = new EventPotionParticle();

   static EventPotionParticle onPotionParticle2(Entity entity) {
      EventPotionParticle.reset(POTION_PARTICLE_EVENT, entity);
      EventManager.getEventBus().post(65, POTION_PARTICLE_EVENT);
      return POTION_PARTICLE_EVENT;
   }

   void onPotionParticle(EventPotionParticle event);
}
