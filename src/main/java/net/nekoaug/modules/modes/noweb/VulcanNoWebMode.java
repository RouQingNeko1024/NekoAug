package net.nekoaug.modules.modes.noweb;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.NoWeb;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;

public class VulcanNoWebMode extends AbstractNoWebMode implements UpdateListener {
   public VulcanNoWebMode(NoWeb noWeb, SettingGroup group) {
      super(noWeb, group, "Vulcan");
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
      mc.thePlayer.jumpMovementFactor = 0.05F;
      if (mc.thePlayer.onGround) {
         mc.thePlayer.jump();
      }
      if (mc.thePlayer.ticksExisted % 2 == 0) {
         MoveUtil.setSpeed2(0.4F);
      }
   }
}