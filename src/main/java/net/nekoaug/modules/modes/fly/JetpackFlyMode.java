package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.minecraft.util.EnumParticleTypes;

public class JetpackFlyMode extends SimpleFlyMode {
   public JetpackFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      if (!mc.gameSettings.keyBindJump.isKeyDown()) {
         return;
      }
      mc.effectRenderer.spawnEffectParticle(
         EnumParticleTypes.FLAME.getParticleID(),
         mc.thePlayer.posX,
         mc.thePlayer.posY + 0.2,
         mc.thePlayer.posZ,
         -mc.thePlayer.motionX,
         -0.5,
         -mc.thePlayer.motionZ,
         (int[])null
      );
      mc.thePlayer.motionY += 0.15;
      mc.thePlayer.motionX *= 1.1;
      mc.thePlayer.motionZ *= 1.1;
   }
}