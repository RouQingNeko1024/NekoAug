package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;

public class Aac305FlyMode extends SimpleFlyMode {
   private int tick;

   public Aac305FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      if (this.tick == 2) {
         mc.thePlayer.motionY = 0.1;
      } else if (this.tick > 2) {
         this.tick = 0;
      }

      if (this.fly.aacFast.getValue()) {
         if (mc.thePlayer.movementInput.moveStrafe == 0.0F) {
            mc.thePlayer.jumpMovementFactor = 0.08F;
         } else {
            mc.thePlayer.jumpMovementFactor = 0.0F;
         }
      }

      this.tick++;
   }
}