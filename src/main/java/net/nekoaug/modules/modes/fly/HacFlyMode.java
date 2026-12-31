package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;

public class HacFlyMode extends SimpleFlyMode {
   public HacFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      mc.thePlayer.motionX *= 0.8;
      mc.thePlayer.motionZ *= 0.8;
      mc.thePlayer.motionY = mc.thePlayer.motionY <= -0.42 ? 0.42 : -0.42;
   }
}