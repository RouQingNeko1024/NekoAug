package net.nekoaug.modules.modes.noweb;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.NoWeb;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;

public class IntaveNewNoWebMode extends AbstractNoWebMode implements UpdateListener {
   public IntaveNewNoWebMode(NoWeb noWeb, SettingGroup group) {
      super(noWeb, group, "IntaveNew");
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
      if (MoveUtil.isMoving() && mc.thePlayer.moveStrafing == 0.0F && mc.thePlayer.onGround) {
         if (mc.thePlayer.ticksExisted % 3 == 0) {
            MoveUtil.setSpeed2(0.734F);
         } else {
            mc.thePlayer.jump();
            MoveUtil.setSpeed2(0.346F);
         }
      }
   }
}