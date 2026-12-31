package net.nekoaug.modules.modes.noweb;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.NoWeb;
import net.nekoaug.settings.SettingGroup;

public class LAACNoWebMode extends AbstractNoWebMode implements UpdateListener {
   public LAACNoWebMode(NoWeb noWeb, SettingGroup group) {
      super(noWeb, group, "LAAC");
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
      mc.thePlayer.jumpMovementFactor = mc.thePlayer.movementInput.moveStrafe != 0.0F ? 1.0F : 1.21F;
      if (!mc.gameSettings.keyBindSneak.isKeyDown()) {
         mc.thePlayer.motionY = 0.0;
      }
      if (mc.thePlayer.onGround) {
         mc.thePlayer.jump();
      }
   }
}