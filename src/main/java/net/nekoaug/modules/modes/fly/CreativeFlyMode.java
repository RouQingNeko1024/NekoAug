package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;

public class CreativeFlyMode extends SimpleFlyMode {
   public CreativeFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onEnable() {
      mc.thePlayer.capabilities.isFlying = true;
   }

   @Override
   public void onUpdate() {
      mc.thePlayer.capabilities.isFlying = true;
   }
}