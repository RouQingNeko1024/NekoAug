package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;

public class VulcanOldFlyMode extends SimpleFlyMode {
   public VulcanOldFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      if (!mc.thePlayer.onGround && mc.thePlayer.fallDistance > 0.0F) {
         if (mc.thePlayer.ticksExisted % 2 == 0) {
            mc.thePlayer.motionY = -0.1;
            mc.thePlayer.jumpMovementFactor = 0.0265F;
         } else {
            mc.thePlayer.motionY = -0.16;
            mc.thePlayer.jumpMovementFactor = 0.0265F;
         }
      }
   }
}