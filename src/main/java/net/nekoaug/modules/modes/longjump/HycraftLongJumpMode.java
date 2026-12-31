package net.nekoaug.modules.modes.longjump;

import net.nekoaug.events.listeners.UpdateListener;
import net.nekoaug.modules.movement.LongJump;
import net.nekoaug.settings.SettingGroup;
import java.util.function.BiFunction;

public class HycraftLongJumpMode extends AbstractLongJumpMode implements UpdateListener {
   public HycraftLongJumpMode(LongJump longJump, SettingGroup settingGroup) {
      super(longJump, settingGroup, "Hycraft");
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
      return (obj, obj2) -> new HycraftLongJumpMode((LongJump)obj, (SettingGroup)obj2);
   }

   @Override
   public void onUpdate2() {
      if (mc.thePlayer.motionY < 0.0) {
         mc.thePlayer.motionY *= 0.75;
         mc.thePlayer.jumpMovementFactor = 0.055F;
      } else {
         mc.thePlayer.motionY += 0.02;
         mc.thePlayer.jumpMovementFactor = 0.08F;
      }
   }
}
