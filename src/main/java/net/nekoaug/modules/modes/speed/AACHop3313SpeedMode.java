package net.nekoaug.modules.modes.speed;

import net.minecraft.block.BlockCarpet;
import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class AACHop3313SpeedMode extends SpeedMode {
   public AACHop3313SpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
      if (mc.thePlayer != null) {
         mc.thePlayer.jumpMovementFactor = 0.02F;
      }
   }

   @Override
   public void onPreUpdate() {
      if (mc.thePlayer == null) {
         return;
      }
      if (!RefSpeedUtil.moving()
         || RefSpeedUtil.isInLiquid()
         || mc.thePlayer.isOnLadder()
         || mc.thePlayer.isRiding()
         || mc.thePlayer.hurtTime > 0) {
         return;
      }
      if (mc.thePlayer.onGround && mc.thePlayer.isCollidedVertically) {
         double yawRad = Math.toRadians((double)mc.thePlayer.rotationYaw);
         mc.thePlayer.motionX -= Math.sin(yawRad) * 0.202F;
         mc.thePlayer.motionZ += Math.cos(yawRad) * 0.202F;
         mc.thePlayer.motionY = 0.405;
         RefSpeedUtil.strafe();
      } else if (mc.thePlayer.fallDistance < 0.31F) {
         if (mc.theWorld.getBlockState(
               mc.thePlayer.posX, Math.floor(mc.thePlayer.posY), mc.thePlayer.posZ
            ).getBlock() instanceof BlockCarpet) {
            return;
         }
         mc.thePlayer.jumpMovementFactor = mc.thePlayer.moveStrafing == 0.0F ? 0.027F : 0.021F;
         mc.thePlayer.motionX *= 1.001;
         mc.thePlayer.motionZ *= 1.001;
         if (!mc.thePlayer.isCollidedHorizontally) {
            mc.thePlayer.motionY -= 0.014999993F;
         }
      } else {
         mc.thePlayer.jumpMovementFactor = 0.02F;
      }
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}