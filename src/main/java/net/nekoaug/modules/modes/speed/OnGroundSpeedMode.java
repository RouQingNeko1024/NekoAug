package net.nekoaug.modules.modes.speed;

import net.nekoaug.events.EventMotion;
import net.nekoaug.events.EventMoveEntity;
import net.nekoaug.events.EventMoveInput;
import net.nekoaug.modules.movement.Speed;

public class OnGroundSpeedMode extends SpeedMode {
   public OnGroundSpeedMode(String str, Speed speed2) {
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
      if (mc.thePlayer.fallDistance > 3.994F) {
         return;
      }
      if (mc.thePlayer.isInWater() || mc.thePlayer.isOnLadder() || mc.thePlayer.isCollidedHorizontally) {
         return;
      }

      mc.thePlayer.posY -= 0.3993000090122223;
      mc.thePlayer.motionY = -1000.0;
      mc.thePlayer.cameraPitch = 0.3F;
      mc.thePlayer.distanceWalkedModified = 44.0F;
      mc.getTimer().timerSpeed = 1.0F;

      if (mc.thePlayer.onGround) {
         mc.thePlayer.posY += 0.3993000090122223;
         mc.thePlayer.motionY = 0.3993000090122223;
         mc.thePlayer.distanceWalkedOnStepModified = 44.0F;
         mc.thePlayer.motionX *= 1.590000033378601;
         mc.thePlayer.motionZ *= 1.590000033378601;
         mc.thePlayer.cameraPitch = 0.0F;
         mc.getTimer().timerSpeed = 1.199F;
      }
   }

   @Override
   public void onMoveEntity(EventMoveEntity event) {
   }

   @Override
   public void onPreMoveInput(EventMoveInput event) {
   }
}