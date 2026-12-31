package net.nekoaug.modules.modes.phase;

import net.nekoaug.modules.player.Phase;

public class ClipPhaseMode extends PhaseMode {
   private int ticks;

   public ClipPhaseMode(Phase phase, String name) {
      super(phase, name);
   }

   @Override
   public void onEnable() {
      this.ticks = 0;
   }

   @Override
   public void onUpdate() {
      boolean inside = this.isInsideBlock();
      if (inside) {
         mc.thePlayer.noClip = true;
         mc.thePlayer.motionY = 0.0;
         mc.thePlayer.onGround = true;
      }
      this.ticks++;
      if (this.ticks < 2 || !mc.thePlayer.isCollidedHorizontally || !(!inside || mc.gameSettings.keyBindSneak.isKeyDown())) {
         return;
      }
      double yaw = Math.toRadians((double)mc.thePlayer.rotationYaw);
      double oldX = mc.thePlayer.posX;
      double oldZ = mc.thePlayer.posZ;
      for (int i = 1; i <= 10; i++) {
         double x = oldX + -Math.sin(yaw) * (double)i;
         double z = oldZ + Math.cos(yaw) * (double)i;
         if (this.isBlockAtAir(x, mc.thePlayer.posY, z) && this.isBlockAtAir(x, mc.thePlayer.posY + 1.0, z)) {
            mc.thePlayer.setPosition(x, mc.thePlayer.posY, z);
            break;
         }
      }
      this.ticks = 0;
   }
}
