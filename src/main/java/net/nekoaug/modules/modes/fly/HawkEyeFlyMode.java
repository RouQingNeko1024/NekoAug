package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;

public class HawkEyeFlyMode extends SimpleFlyMode {
   public HawkEyeFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      mc.thePlayer.motionY = mc.thePlayer.motionY <= -0.42 ? 0.42 : -0.42;
   }
}