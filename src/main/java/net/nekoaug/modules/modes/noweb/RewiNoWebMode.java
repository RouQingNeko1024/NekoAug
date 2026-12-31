package net.nekoaug.modules.modes.noweb;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.NoWeb;
import net.nekoaug.settings.SettingGroup;

public class RewiNoWebMode extends AbstractNoWebMode implements UpdateListener {
   public RewiNoWebMode(NoWeb noWeb, SettingGroup group) {
      super(noWeb, group, "Rewi");
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onUpdate2() {
      if (!mc.thePlayer.isInWeb()) {
         return;
      }
      mc.thePlayer.jumpMovementFactor = 0.42F;
      if (mc.thePlayer.onGround) {
         mc.thePlayer.jump();
      }
   }
}