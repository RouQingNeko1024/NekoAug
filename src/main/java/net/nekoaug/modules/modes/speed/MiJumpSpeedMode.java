package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class MiJumpSpeedMode extends SpeedMode {
   public MiJumpSpeedMode(String str, Speed speed2) {
      super(str, speed2);
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   @Override
   public void onPreUpdate() {
   }

   @Override
   public void onPostUpdate() {
   }

   @Override
   public void onMotion(EventMotion event) {
      if (mc.thePlayer == null || !RefSpeedUtil.moving()) {
         return;
      }
      if (mc.thePlayer.onGround && !mc.thePlayer.movementInput.jump) {
         mc.thePlayer.motionY += 0.1;
         double multiplier = 1.8;
         mc.thePlayer.motionX *= multiplier;
         mc.thePlayer.motionZ *= multiplier;
         double currentSpeed = RefSpeedUtil.horizontalSpeed();
         double maxSpeed = 0.66;
         if (currentSpeed > maxSpeed) {
            mc.thePlayer.motionX = mc.thePlayer.motionX / currentSpeed * maxSpeed;
            mc.thePlayer.motionZ = mc.thePlayer.motionZ / currentSpeed * maxSpeed;
         }
      }
      RefSpeedUtil.strafe();
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}