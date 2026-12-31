package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import org.lwjgl.input.Keyboard;

public class Aac3312FlyMode extends SimpleFlyMode {
   public Aac3312FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer.posY < -70.0) {
         mc.thePlayer.motionY = this.fly.aacMotion.getValue();
      }

      mc.getTimer().timerSpeed = 1.0F;

      if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) {
         mc.getTimer().timerSpeed = 0.2F;
         mc.rightClickDelayTimer = 0;
      }
   }
}