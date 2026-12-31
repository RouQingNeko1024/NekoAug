package net.nekoaug.modules.modes.noweb;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.NoWeb;
import net.nekoaug.settings.SettingGroup;

public class AACNoWebMode extends AbstractNoWebMode implements UpdateListener {
   public AACNoWebMode(NoWeb noWeb, SettingGroup group) {
      super(noWeb, group, "AAC");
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
      mc.thePlayer.jumpMovementFactor = 0.59F;
      if (!mc.gameSettings.keyBindSneak.isKeyDown()) {
         mc.thePlayer.motionY = 0.0;
      }
   }
}