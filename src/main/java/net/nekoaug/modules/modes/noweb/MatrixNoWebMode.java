package net.nekoaug.modules.modes.noweb;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.NoWeb;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;

public class MatrixNoWebMode extends AbstractNoWebMode implements UpdateListener {
   public MatrixNoWebMode(NoWeb noWeb, SettingGroup group) {
      super(noWeb, group, "Matrix");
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
      if (!mc.thePlayer.isInWeb() || !MoveUtil.isMoving() || !mc.thePlayer.onGround) {
         return;
      }
      if (mc.thePlayer.ticksExisted % 2 == 0) {
         MoveUtil.setSpeed2(0.6F);
      } else {
         mc.thePlayer.jump();
         MoveUtil.setSpeed2(0.3F);
      }
   }
}