package net.nekoaug.modules.modes.phase;

import net.nekoaug.modules.player.Phase;
import net.nekoaug.utils.MoveUtil;

public class OldMatrixPhaseMode extends PhaseMode {
   public OldMatrixPhaseMode(Phase phase, String name) {
      super(phase, name);
   }

   @Override
   public void onUpdate() {
      mc.thePlayer.setPosition(mc.thePlayer.posX, mc.thePlayer.posY - 3.0, mc.thePlayer.posZ);
      mc.gameSettings.keyBindForward.setPressed(true);
      MoveUtil.strafe(0.1F);
      mc.gameSettings.keyBindForward.setPressed(false);
   }
}
