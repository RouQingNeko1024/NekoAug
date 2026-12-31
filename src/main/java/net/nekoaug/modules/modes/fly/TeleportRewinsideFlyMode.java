package net.nekoaug.modules.modes.fly;

import net.nekoaug.modules.movement.Fly;
import net.minecraft.network.play.client.C03PacketPlayer;

public class TeleportRewinsideFlyMode extends SimpleFlyMode {
   public TeleportRewinsideFlyMode(String str, Fly fly2) {
      super(str, fly2);
   }

   @Override
   public void onUpdate() {
      if (mc.thePlayer == null) {
         return;
      }
      double startX = mc.thePlayer.posX;
      double startY = mc.thePlayer.posY;
      double startZ = mc.thePlayer.posZ;
      double yaw = -mc.thePlayer.rotationYaw;
      double pitch = -mc.thePlayer.rotationPitch;
      double length = 9.9;
      double endX = Math.sin(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)) * length + startX;
      double endY = Math.sin(Math.toRadians(pitch)) * length + startY;
      double endZ = Math.cos(Math.toRadians(yaw)) * Math.cos(Math.toRadians(pitch)) * length + startZ;

      mc.thePlayer.sendQueue.addToSendQueueUnchecked(
         new C03PacketPlayer.C04PacketPlayerPosition(endX, startY + 2.0, endZ, true)
      );
      mc.thePlayer.sendQueue.addToSendQueueUnchecked(
         new C03PacketPlayer.C04PacketPlayerPosition(startX, startY + 2.0, startZ, true)
      );
      mc.thePlayer.motionY = 0.0;
   }
}