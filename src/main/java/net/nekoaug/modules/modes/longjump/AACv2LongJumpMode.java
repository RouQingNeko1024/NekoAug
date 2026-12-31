package net.nekoaug.modules.modes.longjump;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.LongJump;
import net.nekoaug.settings.SettingGroup;
import net.nekoaug.utils.MoveUtil;
import java.util.function.BiFunction;

public class AACv2LongJumpMode extends AbstractLongJumpMode implements UpdateListener {
   public AACv2LongJumpMode(LongJump longJump, SettingGroup settingGroup) {
      super(longJump, settingGroup, "AACv2");
   }

   @Override
   public void updateEventSubscriptions() {
      super.updateEventSubscriptions();
      this.toggleEventSubscription((byte)43);
   }


   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static BiFunction factory() {
      return (obj, obj2) -> new AACv2LongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      mc.thePlayer.jumpMovementFactor = 0.09F;
      mc.thePlayer.motionY += 0.01320999999999999;
      mc.thePlayer.jumpMovementFactor = 0.08F;
      MoveUtil.strafe();
   }
}
