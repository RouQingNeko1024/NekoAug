package net.nekoaug.modules.modes.nofall;

import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.network.Packet;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.nekoaug.utils.MoveUtil;
import net.nekoaug.utils.interfaces.MC;
import net.nekoaug.utils.player.PlayerUtil;

public final class NoFallUtils implements MC {
   public static void send(Packet packet) {
      mc.thePlayer.sendQueue.addToSendQueue(packet);
   }

   public static void sendUnchecked(Packet packet) {
      mc.thePlayer.sendQueue.addToSendQueueUnchecked(packet);
   }

   public static void stopXZ() {
      mc.thePlayer.motionX = 0.0;
      mc.thePlayer.motionZ = 0.0;
   }

   public static void strafe(float speed) {
      MoveUtil.strafe(speed);
   }

   public static Vec3 findCollision(int maxTicks) {
      EntityPlayerSP player = mc.thePlayer;
      if (player == null || mc.theWorld == null) {
         return null;
      }

      double posX = player.posX;
      double posY = player.posY;
      double posZ = player.posZ;
      double motionX = player.motionX;
      double motionY = player.motionY;
      double motionZ = player.motionZ;
      float forward = player.movementInput.moveForward;
      float strafe = player.movementInput.moveStrafe;

      for (int i = 0; i < maxTicks; i++) {
         double[] result = PlayerUtil.simulateSingleTickMotion(forward, strafe, motionX, motionY, motionZ, posX, posY, posZ, false);
         posX = result[0];
         posY = result[1];
         posZ = result[2];
         motionX = result[3];
         motionY = result[4];
         motionZ = result[5];
         AxisAlignedBB box = player.getEntityBoundingBox().offset(posX - player.posX, posY - player.posY, posZ - player.posZ);
         if (!mc.theWorld.getCollidingBoundingBoxes(player, box).isEmpty()) {
            return new Vec3(posX, posY, posZ);
         }
      }

      return null;
   }
}
