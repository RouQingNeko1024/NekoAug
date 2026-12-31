package net.nekoaug.modules.modes.phase;

import net.nekoaug.events.EventMove;
import net.nekoaug.modules.player.Phase;
import net.nekoaug.utils.MoveUtil;

public class VanillaPhaseMode extends PhaseMode {
   private boolean mineplexClip;
   private int ticks;

   public VanillaPhaseMode(Phase phase, String name) {
      super(phase, name);
   }

   @Override
   public void onEnable() {
      this.mineplexClip = false;
      this.ticks = 0;
   }

   @Override
   public void onMove(EventMove event) {
      if (mc.thePlayer.isCollidedHorizontally) {
         this.mineplexClip = true;
      }
      if (!this.mineplexClip) {
         return;
      }
      this.ticks++;
      event.setForward(0.0F);
      event.setStrafe(0.0F);
      if (this.ticks >= 3) {
         this.ticks = 0;
         this.mineplexClip = false;
      } else if (this.ticks >= 1) {
         double offset = this.ticks >= 2 ? 1.6 : 0.06;
         double direction = MoveUtil.getDirection();
         mc.thePlayer.setPosition(mc.thePlayer.posX + -Math.sin(direction) * offset, mc.thePlayer.posY, mc.thePlayer.posZ + Math.cos(direction) * offset);
      }
   }
}
