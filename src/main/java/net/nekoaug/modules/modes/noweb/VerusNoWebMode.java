package net.nekoaug.modules.modes.noweb;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.NoWeb;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;

public class VerusNoWebMode extends AbstractNoWebMode implements UpdateListener {
   public VerusNoWebMode(NoWeb noWeb, SettingGroup group) {
      super(noWeb, group, "Verus");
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
      if (!mc.thePlayer.isInWeb() || !MoveUtil.isMoving()) {
         return;
      }
      if (mc.thePlayer.onGround) {
         mc.thePlayer.jump();
         MoveUtil.setSpeed2(0.42F);
      } else {
         MoveUtil.setSpeed2(0.3F);
      }
   }
}