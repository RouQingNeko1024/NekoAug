package net.nekoaug.modules.modes.noweb;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.NoWeb;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;

public class NewGrimNoWebMode extends AbstractNoWebMode implements UpdateListener {
   public NewGrimNoWebMode(NoWeb noWeb, SettingGroup group) {
      super(noWeb, group, "NewGrim");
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
         MoveUtil.setSpeed2(0.28F);
      }
   }
}