package net.nekoaug.modules.modes.phase;

import net.minecraft.network.play.client.C03PacketPlayer;
import net.nekoaug.modules.player.Phase;

public class SpartanPhaseMode extends PhaseMode {
   private int ticks;

   public SpartanPhaseMode(Phase phase, String name) {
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
      mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
      mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(0.5, 0.0, 0.5, true));
      mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY, mc.thePlayer.posZ, true));
      mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX, mc.thePlayer.posY - 0.2, mc.thePlayer.posZ, true));
      mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(0.5, 0.0, 0.5, true));
      mc.getNetHandler().addToSendQueue(new C03PacketPlayer.C04PacketPlayerPosition(mc.thePlayer.posX + 0.5, mc.thePlayer.posY, mc.thePlayer.posZ + 0.5, true));
      double yaw = Math.toRadians((double)mc.thePlayer.rotationYaw);
      double x = -Math.sin(yaw) * 0.04;
      double z = Math.cos(yaw) * 0.04;
      mc.thePlayer.setPosition(mc.thePlayer.posX + x, mc.thePlayer.posY, mc.thePlayer.posZ + z);
      this.ticks = 0;
   }
}
