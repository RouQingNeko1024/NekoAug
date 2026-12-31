package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;

public class SmoothVanillaFlyMode extends SimpleFlyMode {
   public SmoothVanillaFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      mc.thePlayer.capabilities.isFlying = true;
      this.fly.handleVanillaKickBypass();
   }
}