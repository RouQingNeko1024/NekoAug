package net.nekoaug.modules.modes.phase;

import net.minecraft.network.play.client.C03PacketPlayer;
import net.nekoaug.modules.player.Phase;
import net.nekoaug.utils.MoveUtil;

public class SkipPhaseMode extends PhaseMode {
   private int ticks;

   public SkipPhaseMode(Phase phase, String name) {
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
      if (!mc.thePlayer.onGround || this.ticks < 2 || !mc.thePlayer.isCollidedHorizontally || !(!inside || mc.gameSettings.keyBindSneak.isKeyDown())) {
         return;
      }
      double direction = MoveUtil.getDirection();
      double posX = -Math.sin(direction) * 0.3;
      double posZ = Math.cos(direction) * 0.3;
      for (int i = 0; i < 3; i++) {
         mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY + 0.06, mc.thePlayer.posZ, true));
         mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX + posX * (double)i, mc.thePlayer.posY, mc.thePlayer.posZ + posZ * (double)i, true));
      }
      mc.thePlayer.setPositionAndUpdate(mc.thePlayer.posX + posX, mc.thePlayer.posY, mc.thePlayer.posZ + posZ);
      this.ticks = 0;
   }
}
