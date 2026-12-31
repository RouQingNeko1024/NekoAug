package net.nekoaug.modules.modes.jesus;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.modules.movement.Jesus;
import net.nekoaug.settings.SettingGroup;

public class IntaveJesusMode extends AbstractJesusMode implements UpdateListener {
   public IntaveJesusMode(Jesus jesus, SettingGroup doubleValue) {
      super(jesus, doubleValue, "Intave");
   }

   @Override
   public void updateEventSubscriptions() {
      this.toggleEventSubscription((byte)43);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public void onUpdate2() {
      if (this.shouldApplyJesus() && mc.thePlayer.isInWater() && MoveUtil.isMoving() && mc.thePlayer.ticksExisted % 3 == 0 && mc.thePlayer.hurtTime < 7) {
         MoveUtil.setSpeed2(0.26F);
      }
   }

}
