package net.nekoaug.modules.modes.phase;

import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.util.MathHelper;
import net.nekoaug.events.EventPacket;
import net.nekoaug.modules.player.Phase;
import net.nekoaug.utils.MoveUtil;

public class AAC350PhaseMode extends PhaseMode {
   private int ticks;

   public AAC350PhaseMode(Phase phase, String name) {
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
      mc.thePlayer.setPosition(oldX + -Math.sin(yaw), mc.thePlayer.posY, oldZ + Math.cos(yaw));
      this.ticks = 0;
   }

   @Override
   public void onPacket(EventPacket event) {
      if (event.getPacket() instanceof C03PacketPlayer) {
         C03PacketPlayer packet = (C03PacketPlayer)event.getPacket();
         float yaw = MoveUtil.getMovementYaw();
         packet.setPositionX(packet.getPositionX() - (double)MathHelper.sin(yaw) * 1.0E-8);
         packet.setPositionZ(packet.getPositionZ() + (double)MathHelper.cos(yaw) * 1.0E-8);
      }
   }
}
