package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;

public class SentinelFlyMode extends SimpleFlyMode {
   public SentinelFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer == null) {
         return;
      }
      if (mc.gameSettings.keyBindJump.isKeyDown()) {
         mc.thePlayer.motionY = 0.2;
      } else if (mc.gameSettings.keyBindSneak.isKeyDown()) {
         mc.thePlayer.motionY = -0.2;
      } else {
         mc.thePlayer.motionY = 0.0;
      }
      MoveUtil.strafe(mc.thePlayer.hurtTime > 0 ? 0.4F : 0.3F);
   }
}