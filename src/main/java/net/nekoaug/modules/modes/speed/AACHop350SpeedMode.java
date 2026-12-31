package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class AACHop350SpeedMode extends SpeedMode {
   public AACHop350SpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
      if (mc.thePlayer != null && mc.thePlayer.onGround) {
         mc.thePlayer.motionX = 0.0;
         mc.thePlayer.motionZ = 0.0;
      }
   }

   @Override
   public void onDisable() {
      if (mc.thePlayer != null) {
         mc.thePlayer.jumpMovementFactor = 0.02F;
      }
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onPostUpdate() {
      if (mc.thePlayer == null) {
         return;
      }
      if (RefSpeedUtil.moving() && !RefSpeedUtil.isInLiquid() && !mc.thePlayer.isSneaking()) {
         mc.thePlayer.jumpMovementFactor += 0.00208F;
         if (mc.thePlayer.fallDistance <= 1.0F) {
            if (mc.thePlayer.onGround) {
               mc.thePlayer.jump();
               mc.thePlayer.motionX *= 1.0118F;
               mc.thePlayer.motionZ *= 1.0118F;
            } else {
               mc.thePlayer.motionY -= 0.0147F;
               mc.thePlayer.motionX *= 1.00138F;
               mc.thePlayer.motionZ *= 1.00138F;
            }
         }
      }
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