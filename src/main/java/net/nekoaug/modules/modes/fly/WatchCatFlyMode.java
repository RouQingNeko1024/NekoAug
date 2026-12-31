package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.nekoaug.utils.MoveUtil;

public class WatchCatFlyMode extends SimpleFlyMode {
   public WatchCatFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      MoveUtil.strafe(0.15F);
      mc.thePlayer.setSprinting(true);
      if (mc.thePlayer.posY < this.startY + 2.0) {
         mc.thePlayer.motionY = Math.random() * 0.5;
         return;
      }
      if (this.startY > mc.thePlayer.posY) {
         mc.thePlayer.motionX = 0.0;
         mc.thePlayer.motionZ = 0.0;
      }
   }
}