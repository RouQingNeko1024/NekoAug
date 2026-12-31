package net.nekoaug.modules.modes.phase;

import net.nekoaug.modules.player.Phase;

public class FastFallPhaseMode extends PhaseMode {
   public FastFallPhaseMode(Phase phase, String name) {
      super(phase, name);
   }

   @Override
   public void onUpdate() {
      mc.thePlayer.noClip = true;
      mc.thePlayer.motionY -= 10.0;
      mc.thePlayer.setPositionAndUpdate(mc.thePlayer.posX, mc.thePlayer.posY - 0.5, mc.thePlayer.posZ);
      mc.thePlayer.onGround = this.isInsideBlock();
   }
}
