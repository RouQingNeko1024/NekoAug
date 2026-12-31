package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;

public class VerusGlideFlyMode extends SimpleFlyMode {
   public VerusGlideFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer.isInWater() || mc.thePlayer.isInLava() || mc.thePlayer.isInWeb || mc.thePlayer.isOnLadder()) {
         return;
      }
      if (!mc.thePlayer.onGround && mc.thePlayer.fallDistance > 1.0F) {
         mc.thePlayer.motionY = -0.09800000190734863;
         if (mc.thePlayer.movementInput.moveForward != 0.0F && mc.thePlayer.movementInput.moveStrafe != 0.0F) {
            MoveUtil.strafe(0.334F);
         } else {
            MoveUtil.strafe(0.3345F);
         }
      }
   }
}