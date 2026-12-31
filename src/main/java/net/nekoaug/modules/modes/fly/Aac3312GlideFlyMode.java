package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;

public class Aac3312GlideFlyMode extends SimpleFlyMode {
   private int tick;

   public Aac3312GlideFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      if (!mc.thePlayer.onGround) {
         this.tick++;
      }

      if (this.tick == 2) {
         mc.getTimer().timerSpeed = 1.0F;
      } else if (this.tick == 12) {
         mc.getTimer().timerSpeed = 0.1F;
      } else if (this.tick >= 12 && !mc.thePlayer.onGround) {
         this.tick = 0;
         mc.thePlayer.motionY = 0.015;
      }
   }
}