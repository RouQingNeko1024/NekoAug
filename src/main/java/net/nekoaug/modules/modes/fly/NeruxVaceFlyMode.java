package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;

public class NeruxVaceFlyMode extends SimpleFlyMode {
   private int tick = 0;

   public NeruxVaceFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      if (!mc.thePlayer.onGround) {
         this.tick++;
      }

      if ((double)this.tick >= this.fly.neruxVaceTicks.getValue() && !mc.thePlayer.onGround) {
         this.tick = 0;
         mc.thePlayer.motionY = 0.015;
      }
   }
}