package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import org.lwjgl.input.Keyboard;

public class Aac3313FlyMode extends SimpleFlyMode {
   private boolean wasDead;

   public Aac3313FlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer.isDead) {
         this.wasDead = true;
      }

      if (this.wasDead || mc.thePlayer.onGround) {
         this.wasDead = false;
         mc.thePlayer.motionY = this.fly.aacMotion2.getValue();
         mc.thePlayer.onGround = false;
      }

      mc.getTimer().timerSpeed = 1.0F;

      if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL)) {
         mc.getTimer().timerSpeed = 0.2F;
         mc.rightClickDelayTimer = 0;
      }
   }

   @Override
   public void onDisable() {
      this.wasDead = false;
   }
}